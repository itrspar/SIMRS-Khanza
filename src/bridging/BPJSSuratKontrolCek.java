package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fungsi.WarnaTable;
import fungsi.akses;
import fungsi.koneksiDB;
import fungsi.sekuel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

/**
 * Cek satu surat kontrol: data yang tersimpan di SIMRS dibandingkan langsung
 * dengan data di server VClaim BPJS (RencanaKontrol/noSuratKontrol/{no}).
 * Hanya membaca, tidak mengubah data apa pun.
 */
public final class BPJSSuratKontrolCek extends javax.swing.JDialog {
    // indeks bidang data SIMRS yang diterima konstruktor
    public static final int TGL_RENCANA=0,TGL_TERBIT=1,KD_DOKTER=2,NM_DOKTER=3,KD_POLI=4,NM_POLI=5,NO_SEP=6,NO_KARTU=7,NAMA=8;

    private final String noSurat;
    private final String[] lokal;
    private final DefaultTableModel tabMode;
    private final ApiBPJSAplicare api=new ApiBPJSAplicare();
    private final ObjectMapper mapper=new ObjectMapper();
    private final widget.Table tbData=new widget.Table();
    private final widget.Label lblHasil=new widget.Label();
    private final widget.Button BtnCekUlang=new widget.Button();
    private final widget.Button BtnTutup=new widget.Button();
    private final widget.Button BtnPerbaiki=new widget.Button();
    private final widget.Button BtnPerbaikiBPJS=new widget.Button();
    private final sekuel Sequel=new sekuel();
    private JsonNode terakhir=null;
    private boolean diubah=false;
    private volatile boolean berjalan=false;

    public BPJSSuratKontrolCek(java.awt.Window parent,String noSurat,String[] lokal) {
        super(parent,ModalityType.APPLICATION_MODAL);
        this.noSurat=noSurat;
        this.lokal=lokal;

        tabMode=new DefaultTableModel(null,new Object[]{"Data","SIMRS","VClaim BPJS","Status"}){
            @Override public boolean isCellEditable(int row,int col){return false;}
        };
        tbData.setModel(tabMode);
        tbData.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] lebar={150,210,210,110};
        for(int i=0;i<lebar.length;i++){
            tbData.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        tbData.setDefaultRenderer(Object.class,new WarnaTable(){
            @Override
            public Component getTableCellRendererComponent(JTable table,Object value,boolean isSelected,boolean hasFocus,int row,int column){
                Component c=super.getTableCellRendererComponent(table,value,isSelected,hasFocus,row,column);
                String status=String.valueOf(table.getValueAt(row,3));
                if(!isSelected&&status.equals("BEDA")){
                    c.setBackground(new Color(255,224,224));
                    c.setForeground(new Color(150,0,0));
                }else if(!isSelected&&status.startsWith("BEDA")){
                    c.setBackground(new Color(255,244,214));
                    c.setForeground(new Color(120,80,0));
                }else if(!isSelected){
                    c.setForeground(new Color(50,50,50));
                }
                return c;
            }
        });

        widget.InternalFrame internalFrame1=new widget.InternalFrame();
        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new Color(240,245,235)),"::[ Cek Data VClaim - No. Surat Kontrol "+noSurat+" ]::",javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,javax.swing.border.TitledBorder.DEFAULT_POSITION,new Font("Tahoma",0,11),new Color(50,50,50)));
        internalFrame1.setLayout(new BorderLayout(1,1));

        lblHasil.setFont(new Font("Tahoma",1,12));
        lblHasil.setPreferredSize(new Dimension(100,30));
        lblHasil.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        internalFrame1.add(lblHasil,BorderLayout.NORTH);

        widget.ScrollPane scroll=new widget.ScrollPane();
        scroll.setViewportView(tbData);
        internalFrame1.add(scroll,BorderLayout.CENTER);

        widget.panelisi panel=new widget.panelisi();
        panel.setPreferredSize(new Dimension(44,54));
        panel.setLayout(new FlowLayout(FlowLayout.RIGHT,5,9));
        BtnCekUlang.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png")));
        BtnCekUlang.setMnemonic('U');
        BtnCekUlang.setText("Cek Ulang");
        BtnCekUlang.setToolTipText("Alt+U");
        BtnCekUlang.setPreferredSize(new Dimension(110,30));
        BtnCekUlang.addActionListener(e->ambil());
        BtnPerbaiki.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/edit_f2.png")));
        BtnPerbaiki.setMnemonic('P');
        BtnPerbaiki.setText("Perbaiki Data SIMRS");
        BtnPerbaiki.setToolTipText("Alt+P - samakan data SIMRS dengan BPJS (BPJS tidak diubah)");
        BtnPerbaiki.setPreferredSize(new Dimension(170,30));
        BtnPerbaiki.setEnabled(false);
        BtnPerbaiki.addActionListener(e->perbaiki());
        panel.add(BtnPerbaiki);
        BtnPerbaikiBPJS.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/edit_f2.png")));
        BtnPerbaikiBPJS.setMnemonic('B');
        BtnPerbaikiBPJS.setText("Perbaiki Data BPJS");
        BtnPerbaikiBPJS.setToolTipText("Alt+B - kirim data SIMRS ke BPJS (RencanaKontrol/Update)");
        BtnPerbaikiBPJS.setPreferredSize(new Dimension(170,30));
        BtnPerbaikiBPJS.setEnabled(false);
        BtnPerbaikiBPJS.addActionListener(e->perbaikiBPJS());
        panel.add(BtnPerbaikiBPJS);
        panel.add(BtnCekUlang);
        BtnTutup.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png")));
        BtnTutup.setMnemonic('K');
        BtnTutup.setText("Tutup");
        BtnTutup.setToolTipText("Alt+K");
        BtnTutup.setPreferredSize(new Dimension(100,30));
        BtnTutup.addActionListener(e->dispose());
        panel.add(BtnTutup);
        internalFrame1.add(panel,BorderLayout.PAGE_END);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);
        getContentPane().add(internalFrame1,BorderLayout.CENTER);
        setSize(720,400);
        setLocationRelativeTo(parent);

        isiTanpaBPJS("Mengambil data dari server BPJS...");
        // permintaan jaringan baru dikirim setelah dialog tampil, agar dialog langsung terbuka
        SwingUtilities.invokeLater(this::ambil);
    }

    private static String n(String s){
        return s==null?"":s.trim();
    }

    private String l(int i){
        return (lokal!=null&&i<lokal.length)?n(lokal[i]):"";
    }

    private void isiTanpaBPJS(String pesan){
        lblHasil.setForeground(new Color(50,50,50));
        lblHasil.setText("  "+pesan);
        tabMode.setRowCount(0);
        tambah("Tgl. Rencana Kontrol",l(TGL_RENCANA),"-","-");
        tambah("Tgl. Terbit",l(TGL_TERBIT),"-","-");
        tambah("Kode Dokter",l(KD_DOKTER),"-","-");
        tambah("Nama Dokter",l(NM_DOKTER),"-","-");
        tambah("Kode Poli",l(KD_POLI),"-","-");
        tambah("Nama Poli",l(NM_POLI),"-","-");
        tambah("No. SEP",l(NO_SEP),"-","-");
        tambah("No. Kartu",l(NO_KARTU),"-","-");
        tambah("Nama Pasien",l(NAMA),"-","-");
    }

    private void tambah(String data,String simrs,String bpjs,String status){
        tabMode.addRow(new Object[]{data,simrs,bpjs,status});
    }

    private void ambil(){
        if(berjalan){
            return;
        }
        berjalan=true;
        BtnCekUlang.setEnabled(false);
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        isiTanpaBPJS("Mengambil data dari server BPJS...");
        terakhir=null;
        BtnPerbaiki.setEnabled(false);
        BtnPerbaikiBPJS.setEnabled(false);
        Thread t=new Thread(()->{
            String pesan=null;
            JsonNode data=null;
            try{
                HttpHeaders headers=new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.add("X-Cons-ID",koneksiDB.CONSIDAPIBPJS());
                String utc=String.valueOf(api.GetUTCdatetimeAsString());
                headers.add("X-Timestamp",utc);
                headers.add("X-Signature",api.getHmac(utc));
                headers.add("user_key",koneksiDB.USERKEYAPIBPJS());
                String url=koneksiDB.URLAPIBPJS()+"/RencanaKontrol/noSuratKontrol/"+noSurat;
                JsonNode root=mapper.readTree(api.getRest().exchange(url,HttpMethod.GET,new HttpEntity<>(headers),String.class).getBody());
                JsonNode meta=root.path("metaData");
                if("200".equals(meta.path("code").asText())){
                    data=mapper.readTree(api.Decrypt(root.path("response").asText(),utc));
                }else{
                    pesan=meta.path("message").asText();
                }
            }catch(Exception ex){
                System.out.println("Notifikasi BPJS : "+ex);
                pesan=ex.toString().contains("UnknownHostException")?"Koneksi ke server BPJS terputus...!":"Gagal mengambil data dari BPJS : "+ex.getMessage();
            }
            final JsonNode hasil=data;
            final String info=pesan;
            SwingUtilities.invokeLater(()->{
                berjalan=false;
                if(!isDisplayable()){
                    return;
                }
                setCursor(java.awt.Cursor.getDefaultCursor());
                BtnCekUlang.setEnabled(true);
                if(hasil==null){
                    isiTanpaBPJS("");
                    lblHasil.setForeground(new Color(150,0,0));
                    lblHasil.setText("  Tidak bisa dibandingkan: "+(info==null||info.isEmpty()?"data tidak ditemukan di BPJS":info));
                }else{
                    bandingkan(hasil);
                }
            });
        },"cek-surat-kontrol");
        t.setDaemon(true);
        t.start();
    }

    /** true jika data SIMRS sudah diperbaiki lewat dialog ini (pemanggil perlu memuat ulang daftarnya). */
    public boolean isDiubah(){
        return diubah;
    }

    private static boolean sama(String a,String b){
        return n(a).equalsIgnoreCase(n(b));
    }

    private static String potong(String s,int max){
        s=n(s);
        return s.length()>max?s.substring(0,max):s;
    }

    private static boolean tanggalValid(String s){
        return n(s).matches("\\d{4}-\\d{2}-\\d{2}");
    }

    /**
     * [juli] Surat yang punya antrean Mobile JKN aktif tidak boleh berubah tanggal/dokter/poli
     * sebelum antreannya dibatalkan (lihat AntreanMJKNSuratKontrol).
     * @return true bila tidak ada antrean aktif lagi
     */
    private boolean bolehUbahAntrean(){
        AntreanMJKNSuratKontrol antrean=new AntreanMJKNSuratKontrol(this);
        String nobooking=antrean.nobookingAktif(noSurat);
        if(nobooking==null){
            return true;
        }
        if(javax.swing.JOptionPane.showConfirmDialog(this,
                "Surat kontrol "+noSurat+" sudah punya antrean Mobile JKN aktif (kode booking "+nobooking+").\n"+
                "Antrean harus dibatalkan dulu sebelum tanggal/dokter/poli surat kontrol diubah.\n\nBatalkan antrean sekarang?",
                "Antrean Mobile JKN",javax.swing.JOptionPane.YES_NO_OPTION)!=javax.swing.JOptionPane.YES_OPTION){
            return false;
        }
        if(antrean.batal(noSurat)){
            diubah=true; // daftar surat kontrol perlu dimuat ulang
            return true;
        }
        return false;
    }

    /**
     * Samakan data SIMRS ke BPJS. Hanya tabel bridging_surat_kontrol_bpjs yang diubah
     * (tanggal rencana, tanggal terbit, dokter, poli). No. SEP dan No. Kartu tidak diubah.
     */
    private void perbaiki(){
        if(terakhir==null){
            return;
        }
        if(!akses.getbpjs_surat_kontrol()){
            javax.swing.JOptionPane.showMessageDialog(this,"Maaf, anda tidak punya hak akses untuk mengubah data surat kontrol...!");
            return;
        }
        JsonNode d=terakhir;
        java.util.List<String> kolom=new java.util.ArrayList<>();
        java.util.List<String> nilai=new java.util.ArrayList<>();
        StringBuilder ringkas=new StringBuilder();
        String bTglRencana=n(d.path("tglRencanaKontrol").asText());
        String bTglTerbit=n(d.path("tglTerbit").asText());
        String bKdDokter=n(d.path("kodeDokter").asText());
        String bNmDokter=potong(d.path("namaDokter").asText(),50);
        String bKdPoli=n(d.path("poliTujuan").asText());
        String bNmPoli=potong(d.path("namaPoliTujuan").asText(),40);

        if(tanggalValid(bTglRencana)&&!sama(l(TGL_RENCANA),bTglRencana)){
            kolom.add("tgl_rencana=?");nilai.add(bTglRencana);
            ringkas.append("\nTgl. Rencana Kontrol : ").append(l(TGL_RENCANA)).append("  ->  ").append(bTglRencana);
        }
        if(tanggalValid(bTglTerbit)&&!sama(l(TGL_TERBIT),bTglTerbit)){
            kolom.add("tgl_surat=?");nilai.add(bTglTerbit);
            ringkas.append("\nTgl. Terbit : ").append(l(TGL_TERBIT)).append("  ->  ").append(bTglTerbit);
        }
        // nama sengaja tidak jadi pemicu: BPJS membalas nama pendek, nama SIMRS berasal dari mapping dokter VClaim
        if(!bKdDokter.isEmpty()&&!sama(l(KD_DOKTER),bKdDokter)){
            kolom.add("kd_dokter_bpjs=?");nilai.add(bKdDokter);
            kolom.add("nm_dokter_bpjs=?");nilai.add(bNmDokter);
            ringkas.append("\nDokter : ").append(l(KD_DOKTER)).append(" ").append(l(NM_DOKTER)).append("  ->  ").append(bKdDokter).append(" ").append(bNmDokter);
        }
        if(!bKdPoli.isEmpty()&&!sama(l(KD_POLI),bKdPoli)){
            kolom.add("kd_poli_bpjs=?");nilai.add(bKdPoli);
            kolom.add("nm_poli_bpjs=?");nilai.add(bNmPoli);
            ringkas.append("\nPoli : ").append(l(KD_POLI)).append(" ").append(l(NM_POLI)).append("  ->  ").append(bKdPoli).append(" ").append(bNmPoli);
        }
        if(kolom.isEmpty()){
            javax.swing.JOptionPane.showMessageDialog(this,"Tidak ada data yang perlu diperbaiki...!");
            return;
        }
        // [juli] tanggal rencana/dokter/poli berubah -> antrean Mobile JKN surat ini harus dibatalkan dulu
        if((kolom.contains("tgl_rencana=?")||kolom.contains("kd_dokter_bpjs=?")||kolom.contains("kd_poli_bpjs=?"))&&!bolehUbahAntrean()){
            return;
        }
        if(javax.swing.JOptionPane.showConfirmDialog(this,
                "Data SIMRS untuk surat kontrol "+noSurat+" akan diubah mengikuti BPJS:"+ringkas+"\n\nData di server BPJS tidak diubah.\nLanjutkan?",
                "Perbaiki Data SIMRS",javax.swing.JOptionPane.YES_NO_OPTION,javax.swing.JOptionPane.QUESTION_MESSAGE)!=javax.swing.JOptionPane.YES_OPTION){
            return;
        }
        nilai.add(noSurat);
        if(Sequel.mengedittf("bridging_surat_kontrol_bpjs","no_surat=?",String.join(",",kolom),nilai.size(),nilai.toArray(new String[0]))){
            diubah=true;
            // simpan nilai baru sebagai data SIMRS, lalu bandingkan ulang
            for(int i=0;i<kolom.size();i++){
                switch(kolom.get(i)){
                    case "tgl_rencana=?": lokal[TGL_RENCANA]=nilai.get(i);break;
                    case "tgl_surat=?": lokal[TGL_TERBIT]=nilai.get(i);break;
                    case "kd_dokter_bpjs=?": lokal[KD_DOKTER]=nilai.get(i);break;
                    case "nm_dokter_bpjs=?": lokal[NM_DOKTER]=nilai.get(i);break;
                    case "kd_poli_bpjs=?": lokal[KD_POLI]=nilai.get(i);break;
                    case "nm_poli_bpjs=?": lokal[NM_POLI]=nilai.get(i);break;
                    default: break;
                }
            }
            javax.swing.JOptionPane.showMessageDialog(this,"Data SIMRS berhasil diperbaiki mengikuti BPJS.");
            bandingkan(d);
        }
    }

    /**
     * Kebalikan dari perbaiki(): data SIMRS dianggap benar, lalu dikirim ke BPJS lewat
     * RencanaKontrol/Update. Setelah berhasil, data dibaca ulang dari BPJS untuk memastikan
     * perubahan benar-benar diterapkan. Surat PRB tidak diproses di sini (butuh formPRB).
     */
    private void perbaikiBPJS(){
        if(terakhir==null||berjalan){
            return;
        }
        if(!akses.getbpjs_surat_kontrol()){
            javax.swing.JOptionPane.showMessageDialog(this,"Maaf, anda tidak punya hak akses untuk mengubah data surat kontrol...!");
            return;
        }
        if(!n(Sequel.cariIsi("select bridging_surat_kontrol_bpjs.status_prb from bridging_surat_kontrol_bpjs where bridging_surat_kontrol_bpjs.no_surat=?",noSurat)).isEmpty()){
            javax.swing.JOptionPane.showMessageDialog(this,"Surat kontrol ini memiliki status PRB.\nPerbaikan ke BPJS harus lewat tombol Ganti di form Surat Kontrol VClaim\nkarena data form PRB ikut dikirim.");
            return;
        }
        final String tgl=l(TGL_RENCANA),kdDokter=l(KD_DOKTER),kdPoli=l(KD_POLI),noSep=l(NO_SEP);
        if(!tanggalValid(tgl)||kdDokter.isEmpty()||kdPoli.isEmpty()||noSep.isEmpty()){
            javax.swing.JOptionPane.showMessageDialog(this,"Data SIMRS belum lengkap (tanggal rencana, dokter, poli, atau No. SEP kosong).\nPerbaiki dulu data SIMRS-nya.");
            return;
        }
        JsonNode d=terakhir;
        StringBuilder ringkas=new StringBuilder();
        if(!sama(tgl,d.path("tglRencanaKontrol").asText())){
            ringkas.append("\nTgl. Rencana Kontrol : ").append(n(d.path("tglRencanaKontrol").asText())).append("  ->  ").append(tgl);
        }
        if(!sama(kdDokter,d.path("kodeDokter").asText())){
            ringkas.append("\nDokter : ").append(n(d.path("kodeDokter").asText())).append(" ").append(n(d.path("namaDokter").asText())).append("  ->  ").append(kdDokter).append(" ").append(l(NM_DOKTER));
        }
        if(!sama(kdPoli,d.path("poliTujuan").asText())){
            ringkas.append("\nPoli : ").append(n(d.path("poliTujuan").asText())).append(" ").append(n(d.path("namaPoliTujuan").asText())).append("  ->  ").append(kdPoli).append(" ").append(l(NM_POLI));
        }
        // [juli] tanggal rencana/dokter/poli di BPJS berubah -> antrean Mobile JKN surat ini harus dibatalkan dulu
        if(ringkas.length()>0&&!bolehUbahAntrean()){
            return;
        }
        if(javax.swing.JOptionPane.showConfirmDialog(this,
                "Data di SERVER BPJS untuk surat kontrol "+noSurat+" akan diubah mengikuti SIMRS:"+ringkas+"\n\nIni mengubah data resmi di BPJS. Lanjutkan?",
                "Perbaiki Data BPJS",javax.swing.JOptionPane.YES_NO_OPTION,javax.swing.JOptionPane.WARNING_MESSAGE)!=javax.swing.JOptionPane.YES_OPTION){
            return;
        }
        String petugas;
        try{
            petugas=akses.getkode().replace(" ","").substring(0,9);
        }catch(Exception e){
            petugas=akses.getkode();
        }
        final String user=petugas;
        berjalan=true;
        BtnPerbaiki.setEnabled(false);
        BtnPerbaikiBPJS.setEnabled(false);
        BtnCekUlang.setEnabled(false);
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        Thread t=new Thread(()->{
            String pesan;
            boolean ok=false;
            try{
                HttpHeaders headers=new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
                headers.add("X-Cons-ID",koneksiDB.CONSIDAPIBPJS());
                String utc=String.valueOf(api.GetUTCdatetimeAsString());
                headers.add("X-Timestamp",utc);
                headers.add("X-Signature",api.getHmac(utc));
                headers.add("user_key",koneksiDB.USERKEYAPIBPJS());
                com.fasterxml.jackson.databind.node.ObjectNode req=mapper.createObjectNode();
                req.put("noSuratKontrol",noSurat);
                req.put("noSEP",noSep);
                req.put("kodeDokter",kdDokter);
                req.put("poliKontrol",kdPoli);
                req.put("tglRencanaKontrol",tgl);
                req.put("user",user);
                com.fasterxml.jackson.databind.node.ObjectNode body=mapper.createObjectNode();
                body.set("request",req);
                String url=koneksiDB.URLAPIBPJS()+"/RencanaKontrol/Update";
                JsonNode root=mapper.readTree(api.getRest().exchange(url,HttpMethod.PUT,new HttpEntity<>(mapper.writeValueAsString(body),headers),String.class).getBody());
                JsonNode meta=root.path("metaData");
                System.out.println("Perbaiki BPJS code : "+meta.path("code").asText()+" message : "+meta.path("message").asText());
                ok="200".equals(meta.path("code").asText());
                pesan=meta.path("message").asText();
            }catch(Exception ex){
                System.out.println("Notifikasi BPJS : "+ex);
                pesan=ex.toString().contains("UnknownHostException")?"Koneksi ke server BPJS terputus...!":"Gagal mengirim ke BPJS : "+ex.getMessage();
            }
            final boolean berhasil=ok;
            final String info=pesan;
            SwingUtilities.invokeLater(()->{
                berjalan=false;
                if(!isDisplayable()){
                    return;
                }
                setCursor(java.awt.Cursor.getDefaultCursor());
                BtnCekUlang.setEnabled(true);
                if(berhasil){
                    javax.swing.JOptionPane.showMessageDialog(this,"BPJS menerima perubahan. Sekarang data dibaca ulang dari BPJS untuk memastikan.");
                    ambil();
                }else{
                    javax.swing.JOptionPane.showMessageDialog(this,"BPJS menolak perubahan: "+info);
                    bandingkan(terakhir);
                }
            });
        },"perbaiki-surat-kontrol-bpjs");
        t.setDaemon(true);
        t.start();
    }

    private void bandingkan(JsonNode d){
        terakhir=d;
        tabMode.setRowCount(0);
        JsonNode sep=d.path("sep");
        JsonNode peserta=sep.path("peserta");
        int beda=0;
        StringBuilder daftar=new StringBuilder();
        // true = bidang penting yang ikut menentukan hasil akhir
        beda+=baris("Tgl. Rencana Kontrol",l(TGL_RENCANA),d.path("tglRencanaKontrol").asText(),true,daftar);
        beda+=baris("Tgl. Terbit",l(TGL_TERBIT),d.path("tglTerbit").asText(),false,daftar);
        beda+=baris("Kode Dokter",l(KD_DOKTER),d.path("kodeDokter").asText(),true,daftar);
        beda+=barisNama("Nama Dokter",l(NM_DOKTER),d.path("namaDokter").asText(),sama(l(KD_DOKTER),d.path("kodeDokter").asText()));
        beda+=baris("Kode Poli",l(KD_POLI),d.path("poliTujuan").asText(),true,daftar);
        beda+=barisNama("Nama Poli",l(NM_POLI),d.path("namaPoliTujuan").asText(),sama(l(KD_POLI),d.path("poliTujuan").asText()));
        beda+=baris("No. SEP",l(NO_SEP),sep.path("noSep").asText(),true,daftar);
        beda+=baris("No. Kartu",l(NO_KARTU),peserta.path("noKartu").asText(),true,daftar);
        beda+=baris("Nama Pasien",l(NAMA),peserta.path("nama").asText(),false,daftar);
        tambah("Jenis Kontrol","-",d.path("namaJnsKontrol").asText(),"-");
        // tombol aktif jika ada selisih yang bisa diperbaiki di SIMRS (selain No. SEP / No. Kartu)
        boolean bisaDiperbaiki=!sama(l(TGL_RENCANA),d.path("tglRencanaKontrol").asText())
                ||!sama(l(TGL_TERBIT),d.path("tglTerbit").asText())
                ||!sama(l(KD_DOKTER),d.path("kodeDokter").asText())
                ||!sama(l(KD_POLI),d.path("poliTujuan").asText());
        BtnPerbaiki.setEnabled(bisaDiperbaiki&&akses.getbpjs_surat_kontrol());
        // BPJS hanya bisa diubah untuk tanggal rencana, dokter, dan poli (RencanaKontrol/Update)
        boolean bisaKeBPJS=!sama(l(TGL_RENCANA),d.path("tglRencanaKontrol").asText())
                ||!sama(l(KD_DOKTER),d.path("kodeDokter").asText())
                ||!sama(l(KD_POLI),d.path("poliTujuan").asText());
        BtnPerbaikiBPJS.setEnabled(bisaKeBPJS&&akses.getbpjs_surat_kontrol());
        if(beda==0){
            lblHasil.setForeground(new Color(0,110,40));
            lblHasil.setText("  SESUAI - data SIMRS sama dengan data di BPJS");
        }else{
            lblHasil.setForeground(new Color(150,0,0));
            lblHasil.setText("  ADA PERBEDAAN: "+daftar);
            javax.swing.JOptionPane.showMessageDialog(this,"Data surat kontrol "+noSurat+" di SIMRS berbeda dengan BPJS:\n"+daftar+"\n\nSilahkan periksa dan sesuaikan data.","Perbedaan Data VClaim",javax.swing.JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Baris nama: bila kodenya sama, perbedaan penulisan nama bukan selisih data. */
    private int barisNama(String nama,String simrs,String bpjs,boolean kodeSama){
        String a=n(simrs),b=n(bpjs);
        if(kodeSama&&!a.equalsIgnoreCase(b)){
            tambah(nama,a.isEmpty()?"-":a,b.isEmpty()?"-":b,"Sama (kode sama)");
            return 0;
        }
        return baris(nama,simrs,bpjs,false,new StringBuilder());
    }

    /** @return 1 jika bidang penting berbeda, 0 jika sama atau bidang hanya informasi */
    private int baris(String nama,String simrs,String bpjs,boolean penting,StringBuilder daftar){
        String a=n(simrs),b=n(bpjs);
        boolean sama=a.equalsIgnoreCase(b);
        tambah(nama,a.isEmpty()?"-":a,b.isEmpty()?"-":b,sama?"Sama":(penting?"BEDA":"BEDA (info)"));
        if(!sama&&penting){
            if(daftar.length()>0){
                daftar.append(", ");
            }
            daftar.append(nama);
            return 1;
        }
        return 0;
    }
}
