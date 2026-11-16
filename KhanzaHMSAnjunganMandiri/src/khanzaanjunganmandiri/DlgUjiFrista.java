package khanzaanjunganmandiri;

import java.awt.BorderLayout;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 * Layar uji Frista untuk petugas IT: dilindungi PIN (FRISTAPINUJI), membuka Frista, login, memastikan jendela
 * utamanya tampil, lalu menampilkan hasil beserta riwayat 8 kejadian terakhir (uji dan verifikasi pasien).
 * Tidak mengetik nomor apa pun, jadi tidak menyentuh data pasien.
 */
public class DlgUjiFrista extends DlgKiosk {

    private final PapanAngka papan;

    public DlgUjiFrista(JFrame induk) {
        super(induk, "Uji Frista", "Khusus petugas IT");
        papan = new PapanAngka("Ketik PIN petugas", 12, this::periksaPin);
        papanNomor = new PapanAngka("NIK atau No. kartu BPJS Anda", 20, this::ujiLengkap);
        isi.add(layarPin(), "pin");
        isi.add(layarPilihan(), "pilih");
        isi.add(layarNomor(), "nomor");
        tampil("pin");
    }

    private final PapanAngka papanNomor;

    /** Pilihan jenis uji: cek siap saja (tanpa wajah) atau uji lengkap sampai pengambilan foto. */
    private JPanel layarPilihan() {
        JPanel p = halaman();
        p.add(judulHalaman("Pilih Jenis Uji", "Uji lengkap memerlukan petugas menghadap kamera dan menekan Ambil Foto di Frista"),
                BorderLayout.NORTH);
        Tema.Tombol siap = new Tema.Tombol("CEK SIAP SAJA", Tema.Gaya.HIJAU, 28);
        siap.addActionListener(e -> jalankanUji(false));
        Tema.Tombol muat = new Tema.Tombol("MUAT ULANG FRISTA", Tema.Gaya.NETRAL, 28);
        muat.addActionListener(e -> jalankanUji(true));
        Tema.Tombol lengkap = new Tema.Tombol("UJI LENGKAP DENGAN WAJAH", Tema.Gaya.UTAMA, 28);
        lengkap.addActionListener(e -> {
            papanNomor.kosongkan();
            tampil("nomor");
        });
        JPanel tengah = new JPanel(new java.awt.GridBagLayout());
        tengah.setOpaque(false);
        java.awt.GridBagConstraints c = new java.awt.GridBagConstraints();
        c.gridy = 0;
        c.insets = new java.awt.Insets(Tema.px(10), 0, Tema.px(10), 0);
        c.ipadx = Tema.px(60);
        c.ipady = Tema.px(30);
        tengah.add(siap, c);
        c.gridy = 1;
        tengah.add(lengkap, c);
        c.gridy = 2;
        tengah.add(muat, c);
        p.add(tengah, BorderLayout.CENTER);
        p.add(barisTombol(tombolBatal("BATAL / KEMBALI")), BorderLayout.SOUTH);
        return p;
    }

    private JPanel layarNomor() {
        JPanel p = halaman();
        p.add(judulHalaman("Masukkan NIK atau No. Kartu BPJS Petugas",
                "Pakai data petugas sendiri. Nomor hanya diketik ke Frista, tidak disimpan di log"), BorderLayout.NORTH);
        p.add(papanNomor.dipusatkan(), BorderLayout.CENTER);
        Tema.Tombol kembali = new Tema.Tombol("KEMBALI", Tema.Gaya.NETRAL, 21);
        kembali.addActionListener(e -> tampil("pilih"));
        p.add(barisTombol(kembali), BorderLayout.SOUTH);
        return p;
    }

    /** Uji sampai foto: sama seperti verifikasi pasien, hasilnya dicatat sebagai "Uji petugas (wajah)". */
    private void ujiLengkap(String nomor) {
        if (nomor.length() < 10) {
            papanNomor.info("Nomor terlalu pendek", true);
            return;
        }
        tampilTunggu("Membuka Frista...");
        new SwingWorker<Frista.Hasil, String>() {
            @Override
            protected Frista.Hasil doInBackground() {
                long mulai = System.currentTimeMillis();
                Frista.Hasil v = Frista.verifikasi(nomor, teks -> publish(teks),
                        () -> SwingUtilities.invokeLater(DlgUjiFrista.this::jagaAktif));
                Frista.catat("Uji petugas (wajah)", v, System.currentTimeMillis() - mulai);
                Notifikasi.verifikasi("Uji petugas", v);
                return v;
            }

            @Override
            protected void process(List<String> tahap) {
                tampilTunggu("<html><div style='text-align:center'>" + esc(tahap.get(tahap.size() - 1)) + "</div></html>");
            }

            @Override
            protected void done() {
                try {
                    Frista.Hasil h = get();
                    boolean baik = h.status == Frista.Status.SUKSES;
                    Tema.Tombol ulang = new Tema.Tombol("UJI LAGI", Tema.Gaya.HIJAU, 24);
                    ulang.addActionListener(e -> tampil("pilih"));
                    String rincian = baik ? (Frista.sudahTercatat(h)
                            ? "Frista merespons: peserta ini sudah tercatat hari ini, jadi wajah tidak diuji ulang. Pakai peserta lain untuk menguji pengenalan wajah."
                            : "Pengenalan wajah di anjungan berfungsi.") : esc(namaStatus(h.status) + ": " + h.pesan);
                    tampilHasil(baik, baik ? "Uji wajah berhasil" : "Uji wajah belum berhasil",
                            rincian + "<br><br>" + riwayatHtml(), 180, ulang);
                } catch (Exception e) {
                    tampilHasil(false, "Uji gagal dijalankan", esc(String.valueOf(e)), 60);
                }
            }
        }.execute();
    }

    private JPanel layarPin() {
        JPanel p = halaman();
        p.add(judulHalaman("Masukkan PIN Petugas", "Layar ini untuk menguji apakah Frista di anjungan berfungsi"), BorderLayout.NORTH);
        p.add(papan.dipusatkan(), BorderLayout.CENTER);
        p.add(barisTombol(tombolBatal("BATAL / KEMBALI")), BorderLayout.SOUTH);
        return p;
    }

    private void periksaPin(String dimasukkan) {
        String pin = Pengaturan.get("FRISTAPINUJI", "");
        if (!pin.isEmpty() && pin.equals(dimasukkan)) {
            tampil("pilih");
        } else {
            papan.kosongkan();
            papan.info("PIN salah", true);
        }
    }

    /** @param muatUlang true = Frista ditutup dan dibuka ulang dulu (untuk Frista yang macet atau tidak mau tampil) */
    private void jalankanUji(boolean muatUlang) {
        tampilTunggu(muatUlang ? "Memuat ulang Frista..." : "Menguji Frista...");
        new SwingWorker<Frista.Hasil, String>() {
            @Override
            protected Frista.Hasil doInBackground() {
                return Frista.uji(teks -> publish(teks), () -> SwingUtilities.invokeLater(DlgUjiFrista.this::jagaAktif), muatUlang);
            }

            @Override
            protected void process(List<String> tahap) {
                tampilTunggu("<html><div style='text-align:center'>" + esc(tahap.get(tahap.size() - 1)) + "</div></html>");
            }

            @Override
            protected void done() {
                try {
                    Frista.Hasil h = get();
                    boolean baik = h.status == Frista.Status.SUKSES;
                    Tema.Tombol ulang = new Tema.Tombol("UJI LAGI", Tema.Gaya.HIJAU, 24);
                    ulang.addActionListener(e -> tampil("pilih"));
                    tampilHasil(baik, baik ? "Frista siap dipakai" : "Frista belum siap",
                            (baik ? "Login berhasil, jendela utama Frista terbuka dan dapat dimunculkan di depan. Kamera dan "
                                    + "pengenalan wajah belum diuji; pilih UJI LENGKAP untuk itu." : esc(h.pesan)) + "<br><br>" + riwayatHtml(),
                            180, ulang);
                } catch (Exception e) {
                    tampilHasil(false, "Uji gagal dijalankan", esc(String.valueOf(e)), 60);
                }
            }
        }.execute();
    }

    private static String namaStatus(Frista.Status s) {
        switch (s) {
            case SUKSES: return "Berhasil";
            case GAGAL: return "Gagal";
            case NOMOR_SALAH: return "Nomor tidak ditemukan";
            case TIDAK_PASTI: return "Tidak pasti";
            case WAKTU_HABIS: return "Waktu habis";
            default: return "Tidak siap";
        }
    }

    /** Tabel kecil riwayat kejadian terakhir (sejak aplikasi dijalankan). */
    private static String riwayatHtml() {
        SimpleDateFormat jam = new SimpleDateFormat("dd/MM HH:mm:ss");
        StringBuilder sb = new StringBuilder("<span style='font-size:" + Tema.px(15) + "px;color:#62768A'>"
                + "Riwayat terakhir (lengkapnya di folder log)</span><br>"
                + "<table style='font-size:" + Tema.px(15) + "px' cellpadding='2'>");
        List<Frista.Kejadian> daftar = Frista.riwayat();
        int n = 0;
        for (Frista.Kejadian k : daftar) {
            if (n++ >= 8) {
                break;
            }
            String warna = k.status == Frista.Status.SUKSES ? "#1E9E6A"
                    : k.status == Frista.Status.TIDAK_SIAP ? "#C0392B" : "#B26A00";
            sb.append("<tr><td>").append(jam.format(new Date(k.waktu))).append("</td><td>").append(esc(k.jenis))
                    .append("</td><td style='color:").append(warna).append("'><b>").append(namaStatus(k.status))
                    .append("</b></td><td>").append(k.percobaan > 1 ? k.percobaan + " foto, " : "")
                    .append(String.format("%.1f", k.ms / 1000.0)).append(" dtk</td></tr>");
        }
        return sb.append("</table>").toString();
    }
}
