package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fungsi.akses;
import fungsi.koneksiDB;
import java.awt.Component;
import java.awt.Cursor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

/**
 * [juli] Daftar antrean Mobile JKN dari Surat Kontrol VClaim (rawat jalan; kontrol pasca rawat inap sejak 9 Des 2026).
 *
 * Meniru persis WS ambilantrean (api-bpjsfktl/index.php): membuat reg_periksa (stts 'Belum')
 * + referensi_mobilejkn_bpjs (no_rawat terisi), lalu POST /antrean/add. Setelah tersimpan,
 * baris ini diperlakukan sama dengan booking dari aplikasi: check-in loket, taskid dan
 * auto-batal oleh KhanzaHMSServiceMobileJKN. Bila /antrean/add gagal, service mengirim
 * ulang pada hari H (statuskirim tetap 'Belum').
 *
 * Rancangan: RANCANGAN_ADD_ANTREAN_SURAT_KONTROL.md
 */
public final class AntreanMJKNSuratKontrol {
    /** sama dengan $waktutunggu di api-bpjsfktl/index.php */
    private static final int MENIT_PER_ANTREAN=5;
    private static final ZoneId WIB=ZoneId.of("Asia/Jakarta");

    private final Component parent;
    private final Connection koneksi=koneksiDB.condb();
    private final ObjectMapper mapper=new ObjectMapper();
    private final ApiBPJS apiVClaim=new ApiBPJS();
    private final ApiMobileJKN apiJKN=new ApiMobileJKN();

    private static final class Surat {
        String noSurat,kdDokterBpjs,nmDokterBpjs,kdPoliBpjs,nmPoliBpjs,noSep,noRawatAsal,norm,noKartu,nama,jnsPelayanan;
        LocalDate tglRencana;
    }

    private static final class Pasien {
        String norm,nik,noPeserta,noTlp,pj,alamatPj,hubunganPj,sttsUmur;
        int umur;
    }

    private static final class Jadwal {
        String kdPoli,nmPoli,jamMulai,jamSelesai;
        int kuota;
        @Override public String toString(){
            return nmPoli+"  "+jamMulai.substring(0,5)+"-"+jamSelesai.substring(0,5)+"  (kuota "+kuota+")";
        }
    }

    public AntreanMJKNSuratKontrol(Component parent){
        this.parent=parent;
    }

    // ================================================================ DAFTAR

    /**
     * Daftarkan antrean Mobile JKN untuk satu surat kontrol.
     * @return true bila ada data yang tersimpan/berubah (pemanggil sebaiknya memuat ulang daftar)
     */
    public boolean daftar(String noSurat){
        if(!"yes".equalsIgnoreCase(n(koneksiDB.ANTREANMOBILEJKNSURATKONTROL()))){
            pesan("Fitur Daftar Antrean Mobile JKN dari Surat Kontrol belum diaktifkan.\n"+
                  "Hubungi IT (pengaturan ANTREANMOBILEJKNSURATKONTROL).");
            return false;
        }
        if(!"yes".equalsIgnoreCase(n(koneksiDB.ADDANTRIANAPIMOBILEJKN()))){
            pesan("Pengiriman antrean ke BPJS (ADDANTRIANAPIMOBILEJKN) belum diaktifkan.\nHubungi IT.");
            return false;
        }
        Surat s=muatSurat(noSurat);
        if(s==null){
            pesan("Data surat kontrol "+noSurat+" atau SEP asalnya tidak ditemukan di SIMRS.");
            return false;
        }
        // 2 = SEP rawat jalan, 1 = SEP rawat inap (kontrol pasca rawat inap, 9 Des 2026)
        boolean pascaRanap="1".equals(s.jnsPelayanan);
        if(!"2".equals(s.jnsPelayanan)&&!pascaRanap){
            pesan("Jenis pelayanan SEP asal surat kontrol ini tidak dikenali ("+n(s.jnsPelayanan)+").");
            return false;
        }
        LocalDate hariIni=hariIniDB();
        if(s.tglRencana==null||!s.tglRencana.isAfter(hariIni)){
            pesan("Tanggal rencana kontrol ("+s.tglRencana+") harus paling cepat besok.\n"+
                  "Untuk kontrol hari ini, daftarkan pasien lewat loket seperti biasa.");
            return false;
        }

        String[] ada=antreanAktif(noSurat);
        if(ada!=null){
            if("Sudah".equals(ada[2])){
                pesan("Surat kontrol ini sudah punya antrean Mobile JKN.\nKode booking : "+ada[0]+"\nStatus : "+ada[1]);
                return false;
            }
            if(tanya("Antrean "+ada[0]+" untuk surat kontrol ini sudah tersimpan tetapi belum diterima BPJS.\nKirim ulang ke BPJS sekarang?")){
                kirimAdd(ada[0]);
                return true;
            }
            return false;
        }

        // bukti pasien pengguna Mobile JKN: kunjungan asal surat ini daftar lewat MJKN & sudah check-in
        // Kontrol pasca rawat inap: kunjungan asal (ranap) tidak lewat MJKN, jadi bukti = riwayat check-in MJKN
        // pasien dalam 1 tahun terakhir. Rawat jalan: kunjungan asal MJKN, bila tidak ada pakai riwayat yang sama.
        boolean buktiMJKN=!pascaRanap&&!n(s.noRawatAsal).isEmpty()&&
                angka("select count(*) from referensi_mobilejkn_bpjs where no_rawat=? and status='Checkin'",s.noRawatAsal)>0;
        if(!buktiMJKN){
            buktiMJKN=angka("select count(*) from referensi_mobilejkn_bpjs where norm=? and status='Checkin' "+
                    "and tanggalperiksa>=date_sub(curdate(),interval 1 year)",s.norm)>0;
        }
        if(!buktiMJKN&&!tanya((pascaRanap?"Kontrol pasca rawat inap: pasien BELUM PERNAH check-in Mobile JKN dalam 1 tahun terakhir.\n":
                "Kunjungan asal surat kontrol ini BUKAN pendaftaran Mobile JKN dan pasien belum pernah check-in Mobile JKN\ndalam 1 tahun terakhir.\n")+
                "Pastikan pasien memiliki aplikasi Mobile JKN.\n\nLanjutkan pendaftaran antrean?")){
            return false;
        }

        Pasien p=muatPasien(s.norm);
        if(p==null){
            pesan("Data pasien No.RM "+s.norm+" tidak ditemukan.");
            return false;
        }
        if(!n(p.noPeserta).equals(n(s.noKartu))){
            pesan("No. kartu BPJS di data pasien ("+n(p.noPeserta)+") berbeda dengan No. kartu di SEP ("+n(s.noKartu)+").\n"+
                  "Perbaiki data pasien terlebih dahulu.");
            return false;
        }
        if(!n(p.nik).matches("\\d{16}")){
            pesan("NIK pasien belum valid (harus 16 digit angka). Perbaiki data pasien terlebih dahulu.");
            return false;
        }
        String nohp=n(p.noTlp).replaceAll("[^0-9]","");
        if(nohp.length()<9){
            String isian=JOptionPane.showInputDialog(parent,"No. HP pasien belum ada / tidak valid.\nMasukkan No. HP aktif pasien :","No. HP Pasien",JOptionPane.QUESTION_MESSAGE);
            if(isian==null){
                return false;
            }
            nohp=isian.replaceAll("[^0-9]","");
            if(nohp.length()<9){
                pesan("No. HP tidak valid.");
                return false;
            }
        }
        if(nohp.length()>15){
            nohp=nohp.substring(0,15);
        }

        String kdDokter=satu("select kd_dokter from maping_dokter_dpjpvclaim where kd_dokter_bpjs=?",s.kdDokterBpjs);
        if(kdDokter.isEmpty()){
            pesan("Mapping dokter BPJS "+s.kdDokterBpjs+" ("+s.nmDokterBpjs+") ke dokter RS belum ada.");
            return false;
        }
        String hari=namaHari(s.tglRencana);
        List<Jadwal> daftarJadwal=muatJadwal(s.kdPoliBpjs,kdDokter,hari);
        if(daftarJadwal.isEmpty()){
            pesan("Dokter "+s.nmDokterBpjs+" tidak punya jadwal hari "+hari+" di poli "+s.nmPoliBpjs+"\n"+
                  "(cek tabel jadwal dan mapping poli BPJS). Antrean tidak dibuat.");
            return false;
        }
        Jadwal j=daftarJadwal.get(0);
        if(daftarJadwal.size()>1){
            Object pilih=JOptionPane.showInputDialog(parent,"Dokter punya lebih dari satu jadwal pada hari "+hari+".\nPilih jadwal :",
                    "Pilih Jadwal",JOptionPane.QUESTION_MESSAGE,null,daftarJadwal.toArray(),daftarJadwal.get(0));
            if(pilih==null){
                return false;
            }
            j=(Jadwal)pilih;
        }
        String tgl=s.tglRencana.toString();

        if(angka("select count(*) from reg_periksa where no_rkm_medis=? and kd_poli=? and kd_dokter=? and tgl_registrasi=?",p.norm,j.kdPoli,kdDokter,tgl)>0){
            pesan("Pasien sudah terdaftar di poli dan dokter yang sama pada "+tgl+".");
            return false;
        }
        String[] booking=baris("select kd_poli,kd_dokter,no_reg,status from booking_registrasi where no_rkm_medis=? and tanggal_periksa=?",4,p.norm,tgl);
        if(booking!=null&&!"Batal".equals(booking[3])){
            if(!booking[0].equals(j.kdPoli)||!booking[1].equals(kdDokter)){
                pesan("Pasien sudah punya booking registrasi lain pada "+tgl+" (poli "+booking[0]+", dokter "+booking[1]+").\n"+
                      "Selesaikan/batalkan booking itu terlebih dahulu.");
                return false;
            }
            if(!"Belum".equals(booking[3])){
                pesan("Booking registrasi pasien pada "+tgl+" berstatus "+booking[3]+". Antrean tidak dibuat.");
                return false;
            }
        }else{
            booking=null;
        }
        int terisi=angka("select count(no_rawat) from reg_periksa where no_rawat like ? and kd_poli=? and kd_dokter=? and tgl_registrasi=?",awalanRawat(tgl),j.kdPoli,kdDokter,tgl);
        if(terisi>=j.kuota){
            pesan("Kuota "+j.nmPoli+" pada "+tgl+" sudah penuh ("+terisi+"/"+j.kuota+").");
            return false;
        }

        // pastikan data surat kontrol di SIMRS sama dengan VClaim (dilakukan terakhir agar data paling baru)
        String selisih=cekVClaim(s);
        if(selisih==null){
            return false;
        }
        if(!selisih.isEmpty()){
            pesan("Data surat kontrol di SIMRS BERBEDA dengan VClaim BPJS:\n"+selisih+"\n\n"+
                  "Antrean tidak dibuat. Samakan dulu lewat menu \"Cek Data VClaim\".");
            return false;
        }

        if(!tanya("Daftarkan antrean Mobile JKN?\n\n"+
                "Jenis       : "+(pascaRanap?"Kontrol pasca rawat inap":"Kontrol rawat jalan")+"\n"+
                "Pasien      : "+s.nama+" ("+p.norm+")\n"+
                "Tanggal     : "+tgl+" ("+hari+")\n"+
                "Poli        : "+j.nmPoli+"\n"+
                "Dokter      : "+s.nmDokterBpjs+"\n"+
                "Jam praktek : "+j.jamMulai.substring(0,5)+"-"+j.jamSelesai.substring(0,5)+"\n"+
                "No. Surat   : "+s.noSurat+"\n"+
                "No. HP      : "+nohp)){
            return false;
        }

        String nobooking=simpan(s,p,j,kdDokter,nohp,booking);
        if(nobooking==null){
            return false;
        }
        catatLog(nobooking,s.noSurat,buktiMJKN);
        kirimAdd(nobooking);
        return true;
    }

    /**
     * Simpan dengan kunci per nomor surat (GET_LOCK, berlaku antar PC): dua petugas yang menekan
     * Yes bersamaan untuk surat yang sama tidak membuat dua antrean. @return nobooking atau null
     */
    private String simpan(Surat s,Pasien p,Jadwal j,String kdDokter,String nohp,String[] booking){
        String kunci="antrean_sk_"+s.noSurat;
        if(angka("select ifnull(get_lock(?,10),0)",kunci)!=1){
            pesan("Surat kontrol "+s.noSurat+" sedang diproses petugas lain.\nTunggu sebentar lalu coba lagi.");
            return null;
        }
        try{
            return simpanTerkunci(s,p,j,kdDokter,nohp,booking);
        }finally{
            angka("select ifnull(release_lock(?),0)",kunci);
        }
    }

    /** Simpan reg_periksa + referensi_mobilejkn_bpjs dalam satu transaksi (dipanggil di dalam kunci). @return nobooking atau null */
    private String simpanTerkunci(Surat s,Pasien p,Jadwal j,String kdDokter,String nohp,String[] booking){
        String tgl=s.tglRencana.toString();
        String pesanGagal="";
        for(int coba=1;coba<=5;coba++){
            boolean autoAwal=true;
            try{
                autoAwal=koneksi.getAutoCommit();
                koneksi.setAutoCommit(false);

                // cek ulang tepat sebelum simpan: bisa saja sudah didaftarkan petugas lain / lewat HP
                // selama petugas ini menunggu cek VClaim & konfirmasi
                String[] sudah=antreanAktif(s.noSurat);
                if(sudah!=null){
                    throw new IllegalStateException("Antrean untuk surat kontrol ini sudah dibuat (kode booking "+sudah[0]+", status "+sudah[1]+").");
                }
                if(angka("select count(*) from reg_periksa where no_rkm_medis=? and kd_poli=? and kd_dokter=? and tgl_registrasi=?",p.norm,j.kdPoli,kdDokter,tgl)>0){
                    throw new IllegalStateException("Pasien sudah terdaftar di poli dan dokter yang sama pada "+tgl+".");
                }

                String noReg=null;
                if(booking!=null&&!n(booking[2]).isEmpty()&&
                        angka("select count(*) from reg_periksa where no_rawat like ? and kd_poli=? and kd_dokter=? and tgl_registrasi=? and no_reg=?",awalanRawat(tgl),j.kdPoli,kdDokter,tgl,booking[2])==0){
                    noReg=booking[2];
                }
                if(noReg==null){
                    noReg=noRegPoli(j.kdPoli,kdDokter,tgl);
                }
                int angkaAntrean=Integer.parseInt(noReg);
                String noRawat=tgl.replace("-","/")+"/"+String.format("%06d",
                        angka("select ifnull(max(convert(right(no_rawat,6),signed)),0)+1 from reg_periksa where no_rawat like ?",awalanRawat(tgl)));
                String nobooking=tgl.replace("-","")+String.format("%06d",
                        angka("select ifnull(max(convert(right(nobooking,6),signed)),0)+1 from referensi_mobilejkn_bpjs where nobooking like ?",tgl.replace("-","")+"%"));
                int terisi=angka("select count(no_rawat) from reg_periksa where no_rawat like ? and kd_poli=? and kd_dokter=? and tgl_registrasi=?",awalanRawat(tgl),j.kdPoli,kdDokter,tgl);
                if(terisi>=j.kuota){
                    throw new IllegalStateException("Kuota sudah penuh ("+terisi+"/"+j.kuota+")");
                }
                int sisa=Math.max(0,j.kuota-terisi-1);
                String statusPoli=angka("select count(*) from reg_periksa where no_rkm_medis=? and kd_poli=?",p.norm,j.kdPoli)>0?"Lama":"Baru";
                String biaya=satu("select registrasilama from poliklinik where kd_poli=?",j.kdPoli);
                String kdPj=satu("select kd_pj from password_asuransi limit 1");
                if(kdPj.isEmpty()){
                    throw new IllegalStateException("Kode cara bayar BPJS (password_asuransi) belum diatur");
                }
                long estimasi=s.tglRencana.atTime(LocalTime.parse(j.jamMulai))
                        .plusMinutes((long)angkaAntrean*MENIT_PER_ANTREAN).atZone(WIB).toInstant().toEpochMilli();

                ubah("insert into reg_periksa(no_reg,no_rawat,tgl_registrasi,jam_reg,kd_dokter,no_rkm_medis,kd_poli,p_jawab,almt_pj,hubunganpj,"+
                     "biaya_reg,stts,stts_daftar,status_lanjut,kd_pj,umurdaftar,sttsumur,status_bayar,status_poli) "+
                     "values(?,?,?,?,?,?,?,?,?,?,?,'Belum','Lama','Ralan',?,?,?,'Belum Bayar',?)",
                     noReg,noRawat,tgl,j.jamMulai,kdDokter,p.norm,j.kdPoli,p.pj,p.alamatPj,p.hubunganPj,
                     biaya.isEmpty()?"0":biaya,kdPj,String.valueOf(p.umur),p.sttsUmur,statusPoli);
                ubah("insert into referensi_mobilejkn_bpjs(nobooking,no_rawat,nomorkartu,nik,nohp,kodepoli,pasienbaru,norm,tanggalperiksa,"+
                     "kodedokter,jampraktek,jeniskunjungan,nomorreferensi,nomorantrean,angkaantrean,estimasidilayani,sisakuotajkn,kuotajkn,"+
                     "sisakuotanonjkn,kuotanonjkn,status,validasi,statuskirim) "+
                     "values(?,?,?,?,?,?,'0',?,?,?,?,'3 (Kontrol)',?,?,?,?,?,?,?,?,'Belum','0000-00-00 00:00:00','Belum')",
                     nobooking,noRawat,s.noKartu,p.nik,nohp,s.kdPoliBpjs,p.norm,tgl,
                     s.kdDokterBpjs,j.jamMulai.substring(0,5)+"-"+j.jamSelesai.substring(0,5),s.noSurat,
                     j.kdPoli+"-"+noReg,String.valueOf(angkaAntrean),String.valueOf(estimasi),
                     String.valueOf(sisa),String.valueOf(j.kuota),String.valueOf(sisa),String.valueOf(j.kuota));
                if(booking!=null){
                    ubah("update booking_registrasi set status='Terdaftar' where no_rkm_medis=? and tanggal_periksa=? and status='Belum'",p.norm,tgl);
                }
                koneksi.commit();
                return nobooking;
            }catch(Exception e){
                rollback();
                if(duplikat(e)&&coba<5){
                    System.out.println("Notif : nomor bentrok, coba lagi ("+coba+")");
                    continue;
                }
                System.out.println("Notif Simpan Antrean Surat Kontrol : "+e);
                pesanGagal=e.getMessage();
                break;
            }finally{
                try{ koneksi.setAutoCommit(autoAwal); }catch(Exception e){ System.out.println("Notif : "+e); }
            }
        }
        pesan("Gagal menyimpan antrean, tidak ada data yang tersimpan.\n"+n(pesanGagal));
        return null;
    }

    /** sama dengan noRegPoli() di api-bpjsfktl/conf.php */
    private String noRegPoli(String kdPoli,String kdDokter,String tgl){
        int dariBooking=angka("select ifnull(max(convert(no_reg,signed)),0)+1 from booking_registrasi where kd_poli=? and kd_dokter=? and tanggal_periksa=?",kdPoli,kdDokter,tgl);
        int dariReg=angka("select ifnull(max(convert(no_reg,signed)),0)+1 from reg_periksa where no_rawat like ? and kd_poli=? and kd_dokter=? and tgl_registrasi=?",awalanRawat(tgl),kdPoli,kdDokter,tgl);
        return String.format("%03d",Math.max(dariBooking,dariReg));
    }

    // ================================================================ KIRIM KE BPJS

    /** POST /antrean/add untuk satu nobooking. @return true bila diterima BPJS */
    public boolean kirimAdd(String nobooking){
        String sql="select r.nobooking,r.nomorkartu,r.nik,r.nohp,r.kodepoli,pl.nm_poli,r.pasienbaru,g.no_rkm_medis,r.tanggalperiksa,"+
                "r.kodedokter,d.nm_dokter,r.jampraktek,r.jeniskunjungan,r.nomorreferensi,r.nomorantrean,r.angkaantrean,r.estimasidilayani,"+
                "r.sisakuotajkn,r.kuotajkn,r.sisakuotanonjkn,r.kuotanonjkn from referensi_mobilejkn_bpjs r "+
                "inner join reg_periksa g on r.no_rawat=g.no_rawat inner join poliklinik pl on g.kd_poli=pl.kd_poli "+
                "inner join dokter d on g.kd_dokter=d.kd_dokter where r.nobooking=?";
        ObjectNode body=mapper.createObjectNode();
        try(PreparedStatement ps=koneksi.prepareStatement(sql)){
            ps.setString(1,nobooking);
            try(ResultSet rs=ps.executeQuery()){
                if(!rs.next()){
                    pesan("Data antrean "+nobooking+" tidak ditemukan.");
                    return false;
                }
                body.put("kodebooking",rs.getString("nobooking"));
                body.put("jenispasien","JKN");
                body.put("nomorkartu",rs.getString("nomorkartu"));
                body.put("nik",rs.getString("nik"));
                body.put("nohp",rs.getString("nohp"));
                body.put("kodepoli",rs.getString("kodepoli"));
                body.put("namapoli",rs.getString("nm_poli"));
                body.put("pasienbaru",Integer.parseInt(rs.getString("pasienbaru")));
                body.put("norm",rs.getString("no_rkm_medis"));
                body.put("tanggalperiksa",rs.getString("tanggalperiksa"));
                angkaAtauTeks(body,"kodedokter",rs.getString("kodedokter"));
                body.put("namadokter",rs.getString("nm_dokter"));
                body.put("jampraktek",rs.getString("jampraktek"));
                body.put("jeniskunjungan",Integer.parseInt(rs.getString("jeniskunjungan").substring(0,1)));
                body.put("nomorreferensi",rs.getString("nomorreferensi"));
                body.put("nomorantrean",rs.getString("nomorantrean"));
                body.put("angkaantrean",Integer.parseInt(rs.getString("angkaantrean")));
                body.put("estimasidilayani",Long.parseLong(rs.getString("estimasidilayani")));
                body.put("sisakuotajkn",rs.getInt("sisakuotajkn"));
                body.put("kuotajkn",rs.getInt("kuotajkn"));
                body.put("sisakuotanonjkn",rs.getInt("sisakuotanonjkn"));
                body.put("kuotanonjkn",rs.getInt("kuotanonjkn"));
                body.put("keterangan","Peserta harap 30 menit lebih awal guna pencatatan administrasi.");
            }
        }catch(Exception e){
            System.out.println("Notif : "+e);
            pesan("Gagal membaca data antrean : "+e.getMessage());
            return false;
        }

        String[] hasil=postJKN("/antrean/add",body);
        boolean ok="200".equals(hasil[0])||"208".equals(hasil[0])||"Ok".equalsIgnoreCase(hasil[1]);
        if(ok){
            try{
                ubah("update referensi_mobilejkn_bpjs set statuskirim='Sudah' where nobooking=?",nobooking);
            }catch(Exception e){
                System.out.println("Notif : "+e);
            }
        }
        catatPesan(nobooking,hasil[0]+" "+hasil[1]);
        if(ok){
            pesan("Antrean Mobile JKN berhasil didaftarkan ke BPJS.\n\n"+
                  "Kode booking : "+body.path("kodebooking").asText()+"\n"+
                  "No. antrean  : "+body.path("nomorantrean").asText()+"\n"+
                  "Tanggal      : "+body.path("tanggalperiksa").asText()+"  jam "+body.path("jampraktek").asText());
        }else{
            pesan("Antrean sudah tersimpan di SIMRS (kode booking "+nobooking+"), tetapi BPJS belum menerimanya:\n"+
                  hasil[0]+" "+hasil[1]+"\n\n"+
                  "Coba kirim ulang lewat menu yang sama. Bila tetap gagal, service Mobile JKN akan mengirim ulang pada hari kontrol.");
        }
        return ok;
    }

    /** @return {kode, pesan}; kode "500" bila gagal tersambung */
    private String[] postJKN(String path,ObjectNode body){
        Cursor awal=parent==null?null:parent.getCursor();
        try{
            if(parent!=null){
                parent.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            }
            HttpHeaders headers=new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("x-cons-id",koneksiDB.CONSIDAPIMOBILEJKN());
            String utc=String.valueOf(apiJKN.GetUTCdatetimeAsString());
            headers.add("x-timestamp",utc);
            headers.add("x-signature",apiJKN.getHmac(utc));
            headers.add("user_key",koneksiDB.USERKEYAPIMOBILEJKN());
            String url=koneksiDB.URLAPIMOBILEJKN()+path;
            JsonNode root=mapper.readTree(apiJKN.getRest().exchange(url,HttpMethod.POST,
                    new HttpEntity<>(mapper.writeValueAsString(body),headers),String.class).getBody());
            JsonNode meta=root.path("metadata");
            System.out.println("respon WS BPJS "+path+" : "+meta.path("code").asText()+" "+meta.path("message").asText());
            return new String[]{meta.path("code").asText(),meta.path("message").asText()};
        }catch(Exception e){
            System.out.println("Notif "+path+" : "+e);
            return new String[]{"500",e.toString().contains("UnknownHostException")?"Koneksi ke server BPJS terputus":"Gagal terhubung ke BPJS"};
        }finally{
            if(parent!=null){
                parent.setCursor(awal);
            }
        }
    }

    /** Bandingkan surat kontrol SIMRS dengan VClaim. @return null bila gagal (pesan sudah tampil), "" bila sama, selain itu daftar selisih */
    private String cekVClaim(Surat s){
        JsonNode d;
        Cursor awal=parent==null?null:parent.getCursor();
        try{
            if(parent!=null){
                parent.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            }
            HttpHeaders headers=new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("X-Cons-ID",koneksiDB.CONSIDAPIBPJS());
            String utc=String.valueOf(apiVClaim.GetUTCdatetimeAsString());
            headers.add("X-Timestamp",utc);
            headers.add("X-Signature",apiVClaim.getHmac(utc));
            headers.add("user_key",koneksiDB.USERKEYAPIBPJS());
            String url=koneksiDB.URLAPIBPJS()+"/RencanaKontrol/noSuratKontrol/"+s.noSurat;
            JsonNode root=mapper.readTree(apiVClaim.getRest().exchange(url,HttpMethod.GET,new HttpEntity<>(headers),String.class).getBody());
            JsonNode meta=root.path("metaData");
            if(!"200".equals(meta.path("code").asText())){
                pesan("Surat kontrol tidak bisa dicek ke VClaim: "+meta.path("message").asText()+"\nAntrean tidak dibuat.");
                return null;
            }
            d=mapper.readTree(apiVClaim.Decrypt(root.path("response").asText(),utc));
        }catch(Exception e){
            System.out.println("Notif Cek VClaim : "+e);
            pesan("Gagal mengecek surat kontrol ke VClaim"+(e.toString().contains("UnknownHostException")?" (koneksi BPJS terputus)":"")+".\nAntrean tidak dibuat.");
            return null;
        }finally{
            if(parent!=null){
                parent.setCursor(awal);
            }
        }
        StringBuilder beda=new StringBuilder();
        if("1".equals(d.path("jnsKontrol").asText())){
            beda.append("- Nomor ini SPRI (Surat Perintah Rawat Inap), bukan surat kontrol.\n");
        }
        bandingkan(beda,"Tgl. Rencana Kontrol",s.tglRencana.toString(),d.path("tglRencanaKontrol").asText());
        bandingkan(beda,"Kode Dokter",s.kdDokterBpjs,d.path("kodeDokter").asText());
        bandingkan(beda,"Kode Poli",s.kdPoliBpjs,d.path("poliTujuan").asText());
        bandingkan(beda,"No. SEP",s.noSep,d.path("sep").path("noSep").asText());
        bandingkan(beda,"No. Kartu",s.noKartu,d.path("sep").path("peserta").path("noKartu").asText());
        return beda.toString();
    }

    private static void bandingkan(StringBuilder beda,String nama,String simrs,String bpjs){
        if(!n(simrs).equalsIgnoreCase(n(bpjs))){
            beda.append("- ").append(nama).append(" : SIMRS ").append(n(simrs).isEmpty()?"-":n(simrs))
                .append(" / VClaim ").append(n(bpjs).isEmpty()?"-":n(bpjs)).append("\n");
        }
    }

    // ================================================================ BATAL

    /** No.booking antrean aktif (status Belum/Checkin) untuk surat kontrol, atau null. */
    public String nobookingAktif(String noSurat){
        String[] a=antreanAktif(noSurat);
        return a==null?null:a[0];
    }

    /**
     * Batalkan antrean Mobile JKN milik surat kontrol (pola WS batalantrean).
     * @return true bila surat ini tidak lagi punya antrean aktif (aman untuk diubah/dihapus)
     */
    public boolean batal(String noSurat){
        String[] a=antreanAktif(noSurat);
        if(a==null){
            return true;
        }
        if("Checkin".equals(a[1])){
            pesan("Pasien sudah check-in untuk antrean "+a[0]+". Antrean tidak bisa dibatalkan.");
            return false;
        }
        String ket=(String)JOptionPane.showInputDialog(parent,"Batalkan antrean Mobile JKN "+a[0]+" ("+a[5]+").\nAlasan pembatalan :",
                "Batal Antrean Mobile JKN",JOptionPane.QUESTION_MESSAGE,null,null,"Surat kontrol dibatalkan/diubah");
        if(ket==null){
            return false;
        }
        ket=n(ket).isEmpty()?"Surat kontrol dibatalkan/diubah":n(ket);
        if(ket.length()>200){
            ket=ket.substring(0,200);
        }
        String statusKirimBatal="Sudah"; // antrean yang belum pernah diterima BPJS tidak perlu dibatalkan di BPJS
        if("Sudah".equals(a[2])){
            ObjectNode body=mapper.createObjectNode();
            body.put("kodebooking",a[0]);
            body.put("keterangan",ket);
            String[] hasil=postJKN("/antrean/batal",body);
            catatPesan(a[0],"batal: "+hasil[0]+" "+hasil[1]);
            if(!"200".equals(hasil[0])){
                if(!tanya("BPJS belum menerima pembatalan: "+hasil[0]+" "+hasil[1]+"\n\n"+
                        "Tetap batalkan di SIMRS? Service Mobile JKN akan mengirim ulang pembatalan ke BPJS.")){
                    return false;
                }
                statusKirimBatal="Belum";
            }
        }
        boolean autoAwal=true;
        try{
            autoAwal=koneksi.getAutoCommit();
            koneksi.setAutoCommit(false);
            if(angka("select count(*) from reg_periksa where no_rawat=? and stts<>'Belum'",a[3])>0){
                throw new IllegalStateException("Registrasi "+a[3]+" sudah dilayani, tidak dihapus");
            }
            ubah("update referensi_mobilejkn_bpjs set status='Batal',validasi=now() where nobooking=?",a[0]);
            ubah("delete from reg_periksa where no_rawat=? and stts='Belum'",a[3]);
            ubah("insert into referensi_mobilejkn_bpjs_batal(no_rkm_medis,no_rawat_batal,nomorreferensi,tanggalbatal,keterangan,statuskirim,nobooking) "+
                 "values(?,?,?,now(),?,?,?)",a[4],a[3],noSurat,ket,statusKirimBatal,a[0]);
            koneksi.commit();
        }catch(Exception e){
            rollback();
            System.out.println("Notif Batal Antrean Surat Kontrol : "+e);
            pesan("Gagal membatalkan antrean di SIMRS : "+e.getMessage());
            return false;
        }finally{
            try{ koneksi.setAutoCommit(autoAwal); }catch(Exception e){ System.out.println("Notif : "+e); }
        }
        pesan("Antrean Mobile JKN "+a[0]+" sudah dibatalkan"+("Belum".equals(statusKirimBatal)?" di SIMRS (pembatalan ke BPJS dikirim ulang oleh service).":"."));
        return true;
    }

    /** {nobooking,status,statuskirim,no_rawat,norm,tanggalperiksa} antrean aktif surat kontrol, atau null */
    private String[] antreanAktif(String noSurat){
        return baris("select nobooking,status,statuskirim,ifnull(no_rawat,''),norm,tanggalperiksa from referensi_mobilejkn_bpjs "+
                "where nomorreferensi=? and status in ('Belum','Checkin') order by nobooking desc limit 1",6,noSurat);
    }

    // ================================================================ MUAT DATA

    private Surat muatSurat(String noSurat){
        String[] r=baris("select k.no_surat,k.tgl_rencana,k.kd_dokter_bpjs,k.nm_dokter_bpjs,k.kd_poli_bpjs,k.nm_poli_bpjs,"+
                "s.no_sep,ifnull(s.no_rawat,''),s.nomr,s.no_kartu,s.nama_pasien,s.jnspelayanan "+
                "from bridging_surat_kontrol_bpjs k inner join bridging_sep s on k.no_sep=s.no_sep where k.no_surat=?",12,noSurat);
        if(r==null){
            return null;
        }
        Surat s=new Surat();
        s.noSurat=r[0];
        try{ s.tglRencana=LocalDate.parse(r[1]); }catch(Exception e){ s.tglRencana=null; }
        s.kdDokterBpjs=r[2]; s.nmDokterBpjs=r[3]; s.kdPoliBpjs=r[4]; s.nmPoliBpjs=r[5];
        s.noSep=r[6]; s.noRawatAsal=r[7]; s.norm=r[8]; s.noKartu=r[9]; s.nama=r[10]; s.jnsPelayanan=r[11];
        return s;
    }

    private Pasien muatPasien(String norm){
        String[] r=baris("select no_rkm_medis,no_ktp,no_peserta,no_tlp,namakeluarga,"+
                "concat_ws(', ',alamatpj,kelurahanpj,kecamatanpj,kabupatenpj,propinsipj),keluarga,"+
                "timestampdiff(year,tgl_lahir,curdate()),"+
                "timestampdiff(month,tgl_lahir,curdate())-((timestampdiff(month,tgl_lahir,curdate()) div 12)*12),"+
                "timestampdiff(day,date_add(date_add(tgl_lahir,interval timestampdiff(year,tgl_lahir,curdate()) year),"+
                "interval timestampdiff(month,tgl_lahir,curdate())-((timestampdiff(month,tgl_lahir,curdate()) div 12)*12) month),curdate()) "+
                "from pasien where no_rkm_medis=?",10,norm);
        if(r==null){
            return null;
        }
        Pasien p=new Pasien();
        p.norm=r[0]; p.nik=r[1]; p.noPeserta=r[2]; p.noTlp=r[3]; p.pj=r[4]; p.alamatPj=r[5]; p.hubunganPj=r[6];
        int tahun=keAngka(r[7]),bulan=keAngka(r[8]),hari=keAngka(r[9]);
        if(tahun>0){
            p.umur=tahun; p.sttsUmur="Th";
        }else if(bulan>0){
            p.umur=bulan; p.sttsUmur="Bl";
        }else{
            p.umur=hari; p.sttsUmur="Hr";
        }
        return p;
    }

    /** Poli RS dicari lewat join maping_poli_bpjs x jadwal (pola "double poli" WS ambilantrean). */
    private List<Jadwal> muatJadwal(String kdPoliBpjs,String kdDokter,String hari){
        List<Jadwal> hasil=new ArrayList<>();
        String sql="select j.kd_poli,p.nm_poli,j.jam_mulai,j.jam_selesai,j.kuota from maping_poli_bpjs m "+
                "inner join jadwal j on m.kd_poli_rs=j.kd_poli inner join poliklinik p on p.kd_poli=j.kd_poli "+
                "where m.kd_poli_bpjs=? and j.kd_dokter=? and j.hari_kerja=? order by j.jam_mulai";
        try(PreparedStatement ps=koneksi.prepareStatement(sql)){
            ps.setString(1,kdPoliBpjs);
            ps.setString(2,kdDokter);
            ps.setString(3,hari);
            try(ResultSet rs=ps.executeQuery()){
                while(rs.next()){
                    Jadwal j=new Jadwal();
                    j.kdPoli=rs.getString(1);
                    j.nmPoli=rs.getString(2);
                    j.jamMulai=rs.getString(3);
                    j.jamSelesai=rs.getString(4);
                    j.kuota=rs.getInt(5);
                    hasil.add(j);
                }
            }
        }catch(Exception e){
            System.out.println("Notif Jadwal : "+e);
        }
        return hasil;
    }

    private LocalDate hariIniDB(){
        try{
            return LocalDate.parse(satu("select curdate()"));
        }catch(Exception e){
            return LocalDate.now(WIB);
        }
    }

    /** Awalan no_rawat (yyyy/MM/dd/) agar MariaDB membaca lewat PK, bukan memindai seluruh reg_periksa (tgl_registrasi tak ber-index). */
    private static String awalanRawat(String tgl){
        return tgl.replace("-","/")+"/%";
    }

    private static String namaHari(LocalDate tgl){
        DayOfWeek h=tgl.getDayOfWeek();
        switch(h){
            case MONDAY: return "SENIN";
            case TUESDAY: return "SELASA";
            case WEDNESDAY: return "RABU";
            case THURSDAY: return "KAMIS";
            case FRIDAY: return "JUMAT";
            case SATURDAY: return "SABTU";
            default: return "AKHAD";
        }
    }

    // ================================================================ LOG (tabel referensi_mobilejkn_bpjs_sumber, tidak wajib)

    private void catatLog(String nobooking,String noSurat,boolean buktiMJKN){
        try{
            ubah("insert into referensi_mobilejkn_bpjs_sumber(nobooking,no_surat,sumber,bukti_mjkn,petugas,waktu,pesan_bpjs) "+
                 "values(?,?,'surat_kontrol',?,?,now(),'')",nobooking,noSurat,buktiMJKN?"Ya":"Tidak",akses.getkode());
        }catch(Exception e){
            System.out.println("Notif Log Antrean Surat Kontrol (jalankan migrasi_antrean_surat_kontrol_20261207.sql) : "+e);
        }
    }

    private void catatPesan(String nobooking,String pesanBPJS){
        try{
            String p=n(pesanBPJS);
            ubah("update referensi_mobilejkn_bpjs_sumber set pesan_bpjs=? where nobooking=?",p.length()>200?p.substring(0,200):p,nobooking);
        }catch(Exception e){
            System.out.println("Notif : "+e);
        }
    }

    // ================================================================ BANTUAN SQL

    private String satu(String sql,String... p){
        String[] r=baris(sql,1,p);
        return r==null?"":n(r[0]);
    }

    private int angka(String sql,String... p){
        return keAngka(satu(sql,p));
    }

    private String[] baris(String sql,int kolom,String... p){
        try(PreparedStatement ps=koneksi.prepareStatement(sql)){
            for(int i=0;i<p.length;i++){
                ps.setString(i+1,p[i]);
            }
            try(ResultSet rs=ps.executeQuery()){
                if(rs.next()){
                    String[] r=new String[kolom];
                    for(int i=0;i<kolom;i++){
                        r[i]=n(rs.getString(i+1));
                    }
                    return r;
                }
            }
        }catch(Exception e){
            System.out.println("Notif : "+e);
        }
        return null;
    }

    private void ubah(String sql,String... p) throws SQLException{
        try(PreparedStatement ps=koneksi.prepareStatement(sql)){
            for(int i=0;i<p.length;i++){
                ps.setString(i+1,p[i]);
            }
            ps.executeUpdate();
        }
    }

    private void rollback(){
        try{
            koneksi.rollback();
        }catch(Exception e){
            System.out.println("Notif Rollback : "+e);
        }
    }

    private static boolean duplikat(Throwable e){
        while(e!=null){
            if(e instanceof SQLException){
                SQLException s=(SQLException)e;
                if(s.getErrorCode()==1062||(s.getSQLState()!=null&&s.getSQLState().startsWith("23"))){
                    return true;
                }
            }
            e=e.getCause();
        }
        return false;
    }

    private static void angkaAtauTeks(ObjectNode node,String nama,String nilai){
        try{
            node.put(nama,Long.parseLong(n(nilai)));
        }catch(NumberFormatException e){
            node.put(nama,n(nilai));
        }
    }

    private static int keAngka(String s){
        try{
            return Integer.parseInt(n(s));
        }catch(Exception e){
            return 0;
        }
    }

    private static String n(String s){
        return s==null?"":s.trim();
    }

    private void pesan(String isi){
        JOptionPane.showMessageDialog(parent,isi,"Antrean Mobile JKN",JOptionPane.INFORMATION_MESSAGE);
    }

    private boolean tanya(String isi){
        return JOptionPane.showConfirmDialog(parent,isi,"Antrean Mobile JKN",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
    }
}
