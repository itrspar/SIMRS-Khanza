package khanzaanjunganmandiri;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;

/**
 * Pendaftaran mandiri pasien lama: No. RM -> poli -> dokter -> cetak bukti register.
 * Khusus cara bayar Umum (non-BPJS); notifnya tampil di layar pertama.
 */
public class DlgPasienLama extends DlgKiosk {

    private final PapanAngka papan;
    private final JLabel judulPoli = new JLabel(" ", SwingConstants.CENTER);
    private final JPanel gridPoli = new JPanel();
    private final JLabel judulDokter = new JLabel(" ", SwingConstants.CENTER);
    private final JPanel gridDokter = new JPanel();
    private final JLabel judulBayar = new JLabel(" ", SwingConstants.CENTER);
    private final JPanel gridBayar = new JPanel();

    private PasienLama.Pasien pasien;
    private String kdPoli, nmPoli;
    private PasienLama.Pilihan dokterDipilih;

    public DlgPasienLama(JFrame induk) {
        super(induk, "Daftar Pasien Lama", "Pendaftaran mandiri dengan nomor rekam medis atau NIK");
        papan = new PapanAngka("Ketuk angka: No. RM atau NIK", 16, this::cekPasien);
        isi.add(layarNoRM(), "norm");
        isi.add(layarPilih(judulPoli, gridPoli, "KEMBALI", e -> kembaliKeNoRM()), "poli");
        isi.add(layarPilih(judulDokter, gridDokter, "KEMBALI", e -> tampilPoli()), "dokter");
        isi.add(layarPilih(judulBayar, gridBayar, "KEMBALI", e -> tampilDokter()), "bayar");
        isi.add(layarVerifikasi(), "verifikasi");
        tampil("norm");
    }

    // ---- layar 1: No. RM ----

    private JPanel layarNoRM() {
        JPanel p = halaman();
        JPanel atas = new JPanel(new BorderLayout(0, Tema.px(12)));
        atas.setOpaque(false);
        atas.add(judulHalaman("Masukkan Nomor Rekam Medis atau NIK Anda",
                "No. rekam medis tertera pada kartu berobat, NIK (16 digit) pada KTP"), BorderLayout.NORTH);
        Tema.Banner info = new Tema.Banner("<b>Layanan ini untuk pasien NON-BPJS (umum, asuransi, atau perusahaan).</b><br>"
                + "Pasien BPJS silakan menggunakan <b>Check-In Mobile JKN</b> atau menuju loket pendaftaran.");
        JPanel bungkus = new JPanel(new GridBagLayout());
        bungkus.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        info.setPreferredSize(new Dimension(Tema.px(760), Tema.px(84)));
        c.insets = new java.awt.Insets(0, Tema.px(120), 0, Tema.px(120));
        bungkus.add(info, c);
        atas.add(bungkus, BorderLayout.CENTER);
        p.add(atas, BorderLayout.NORTH);
        p.add(papan.dipusatkan(), BorderLayout.CENTER);
        p.add(barisTombol(tombolTiketLoket(), tombolBatal("BATAL / KEMBALI")), BorderLayout.SOUTH);
        return p;
    }

    private void kembaliKeNoRM() {
        papan.kosongkan();
        tampil("norm");
    }

    private void cekPasien(String dicari) {
        if (dicari.isEmpty()) {
            papan.info("Silakan masukkan nomor rekam medis atau NIK.", true);
            return;
        }
        if (dicari.length() > 12 && dicari.length() < 16) {
            papan.info("NIK harus 16 digit, periksa kembali nomor Anda.", true);
            return;
        }
        papan.info("Mohon tunggu...", false);
        new SwingWorker<List<PasienLama.Pasien>, Void>() {
            @Override
            protected List<PasienLama.Pasien> doInBackground() {
                return PasienLama.cariKunci(dicari);
            }

            @Override
            protected void done() {
                try {
                    List<PasienLama.Pasien> hasil = get();
                    if (hasil.isEmpty()) {
                        papan.info("Data tidak ditemukan. Periksa nomor Anda atau ambil tiket loket.", true);
                    } else if (hasil.size() > 1) {
                        papan.info("", false);
                        alihkanKeLoket("Data Anda perlu dicocokkan oleh petugas karena nomor tersebut dipakai lebih dari satu data.");
                    } else {
                        pasien = hasil.get(0);
                        papan.info("", false);
                        tampilPoli();
                    }
                } catch (Exception e) {
                    papan.info("Terjadi gangguan. Silakan ambil tiket loket.", true);
                }
            }
        }.execute();
    }

    // ---- layar 2 dan 3: pilih poli, pilih dokter ----

    private JPanel layarPilih(JLabel judul, JPanel grid, String teksKembali, java.awt.event.ActionListener kembali) {
        JPanel p = halaman();
        judul.setFont(Tema.font(Font.BOLD, 28));
        judul.setForeground(Tema.TEKS);
        p.add(judul, BorderLayout.NORTH);
        grid.setOpaque(false);
        JPanel bungkusGrid = new JPanel(new BorderLayout());
        bungkusGrid.setOpaque(false);
        bungkusGrid.add(grid, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(bungkusGrid);
        sp.setBorder(null);
        sp.getViewport().setOpaque(false);
        sp.setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(Tema.px(32));
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(Tema.px(22), 10));
        p.add(sp, BorderLayout.CENTER);
        Tema.Tombol kemb = new Tema.Tombol(teksKembali, Tema.Gaya.NETRAL, 21);
        kemb.addActionListener(kembali);
        p.add(barisTombol(kemb, tombolBatal("BATAL")), BorderLayout.SOUTH);
        return p;
    }

    private void tampilPoli() {
        judulPoli.setText("<html><div style='text-align:center'>Selamat datang, <b>" + esc(pasien.nama)
                + "</b><br><span style='font-size:" + Tema.px(18) + "px;color:#62768A'>Pilih poliklinik tujuan</span></div></html>");
        isiGrid(gridPoli, "Memuat poliklinik...");
        tampil("poli");
        new SwingWorker<List<PasienLama.Pilihan>, Void>() {
            @Override
            protected List<PasienLama.Pilihan> doInBackground() {
                return PasienLama.daftarPoli();
            }

            @Override
            protected void done() {
                try {
                    isiPilihan(gridPoli, get(), "Tidak ada jadwal dokter hari ini. Silakan menuju loket.",
                            pil -> {
                                kdPoli = pil.kode;
                                nmPoli = pil.nama;
                                tampilDokter();
                            }, 3);
                } catch (Exception e) {
                    isiGrid(gridPoli, "Terjadi gangguan. Silakan menuju loket.");
                }
            }
        }.execute();
    }

    private void tampilDokter() {
        judulDokter.setText("<html><div style='text-align:center'>Poliklinik <b>" + esc(nmPoli)
                + "</b><br><span style='font-size:" + Tema.px(18) + "px;color:#62768A'>Pilih dokter</span></div></html>");
        isiGrid(gridDokter, "Memuat dokter...");
        tampil("dokter");
        final String poli = kdPoli;
        new SwingWorker<List<PasienLama.Pilihan>, Void>() {
            @Override
            protected List<PasienLama.Pilihan> doInBackground() {
                return PasienLama.daftarDokter(poli);
            }

            @Override
            protected void done() {
                try {
                    isiPilihan(gridDokter, get(), "Tidak ada dokter praktek saat ini. Silakan menuju loket.",
                            pil -> {
                                dokterDipilih = pil;
                                tampilCaraBayar();
                            }, 2);
                } catch (Exception e) {
                    isiGrid(gridDokter, "Terjadi gangguan. Silakan menuju loket.");
                }
            }
        }.execute();
    }

    private void tampilCaraBayar() {
        judulBayar.setText("<html><div style='text-align:center'>Dokter <b>" + esc(dokterDipilih.nama)
                + "</b><br><span style='font-size:" + Tema.px(18) + "px;color:#62768A'>Pilih cara bayar</span></div></html>");
        isiGrid(gridBayar, "Memuat cara bayar...");
        tampil("bayar");
        new SwingWorker<List<PasienLama.Pilihan>, Void>() {
            @Override
            protected List<PasienLama.Pilihan> doInBackground() {
                return PasienLama.daftarPenjab();
            }

            @Override
            protected void done() {
                try {
                    isiPilihan(gridBayar, get(), "Cara bayar belum tersedia. Silakan menuju loket.",
                            pil -> tampilVerifikasi(pil), 3);
                } catch (Exception e) {
                    isiGrid(gridBayar, "Terjadi gangguan. Silakan menuju loket.");
                }
            }
        }.execute();
    }

    // ---- layar verifikasi: periksa data sebelum mendaftar ----

    private final JLabel verifikasiIsi = new JLabel(" ", SwingConstants.LEFT);
    private PasienLama.Pilihan bayarDipilih;

    private JPanel layarVerifikasi() {
        JPanel p = halaman();
        p.add(judulHalaman("Periksa Data Anda", "Pastikan semua data di bawah ini sudah sesuai"), BorderLayout.NORTH);
        Tema.Kartu kartuData = new Tema.Kartu(new BorderLayout());
        verifikasiIsi.setFont(Tema.font(Font.PLAIN, 22));
        verifikasiIsi.setForeground(Tema.TEKS);
        kartuData.add(verifikasiIsi, BorderLayout.CENTER);
        JPanel tengah = new JPanel(new GridBagLayout());
        tengah.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 1;
        c.weighty = 1;
        c.insets = new java.awt.Insets(Tema.px(4), Tema.px(110), Tema.px(4), Tema.px(110));
        tengah.add(kartuData, c);
        p.add(tengah, BorderLayout.CENTER);
        Tema.Tombol ya = new Tema.Tombol("DATA SUDAH BENAR, DAFTAR", Tema.Gaya.HIJAU, 24);
        ya.addActionListener(e -> daftar(dokterDipilih, bayarDipilih));
        Tema.Tombol tidak = new Tema.Tombol("ADA YANG TIDAK SESUAI", Tema.Gaya.NETRAL, 24);
        tidak.addActionListener(e -> alihkanKeLoket(
                "Data Anda perlu diperiksa oleh petugas. Mohon sampaikan bagian yang tidak sesuai di loket."));
        Tema.Tombol ubah = new Tema.Tombol("UBAH PILIHAN", Tema.Gaya.NETRAL, 24);
        ubah.addActionListener(e -> tampilCaraBayar());
        p.add(barisTombol(ya, ubah, tidak), BorderLayout.SOUTH);
        return p;
    }

    private static String baris(String label, String nilai) {
        return "<tr><td style='color:#62768A;padding:" + Tema.px(5) + "px " + Tema.px(24) + "px " + Tema.px(5) + "px 0'>" + label
                + "</td><td style='padding:" + Tema.px(5) + "px 0'><b>" + esc(nilai) + "</b></td></tr>";
    }

    private void tampilVerifikasi(PasienLama.Pilihan bayar) {
        bayarDipilih = bayar;
        PasienLama.Pasien p = pasien;
        verifikasiIsi.setText("<html><table>"
                + baris("Nama", p.nama)
                + baris("No. Rekam Medis", p.noRM)
                + baris("Tanggal lahir", p.tglLahir + " (" + p.umur + " " + p.sttsUmur + ")")
                + baris("Alamat", p.alamat)
                + "<tr><td colspan='2'><hr></td></tr>"
                + baris("Poliklinik", nmPoli)
                + baris("Dokter", dokterDipilih.nama)
                + baris("Cara bayar", bayar.nama)
                + "</table></html>");
        tampil("verifikasi");
    }

    private void daftar(PasienLama.Pilihan dokter, PasienLama.Pilihan bayar) {
        tampilTunggu("Memproses pendaftaran Anda...");
        final PasienLama.Pasien p = pasien;
        final String poli = kdPoli;
        new SwingWorker<PasienLama.Hasil, Void>() {
            @Override
            protected PasienLama.Hasil doInBackground() {
                PasienLama.Hasil h = PasienLama.daftar(p, poli, dokter.kode, bayar.kode);
                if (h.noRawat != null && !PasienLama.cetak(h.noRawat)) {
                    h.pesan = "PRINTER";
                }
                return h;
            }

            @Override
            protected void done() {
                try {
                    PasienLama.Hasil h = get();
                    if (h.noRawat == null) {
                        tampilHasil(false, "Pendaftaran belum berhasil", esc(h.pesan), 10);
                    } else {
                        String catatan = "PRINTER".equals(h.pesan)
                                ? "Printer bermasalah, catat nomor ini dan tunjukkan ke loket."
                                : "Silakan ambil bukti pendaftaran Anda.";
                        tampilHasil(true, "Pendaftaran berhasil",
                                "Nomor antrian poli<br><span style='font-size:" + Tema.px(72) + "px;color:#134F86'><b>"
                                + esc(h.noReg) + "</b></span><br>" + esc(nmPoli) + " - " + esc(dokter.nama)
                                + "<br>Cara bayar: " + esc(bayar.nama)
                                + "<br><br><span style='color:#B3261E;font-size:" + Tema.px(26) + "px'><b>"
                                + (PasienLama.umum(bayar.kode)
                                        ? "Silakan menuju loket pendaftaran<br>untuk menandatangani surat persetujuan pembayaran umum."
                                        : "Silakan menuju loket pendaftaran<br>untuk verifikasi penjamin dan melengkapi berkas.")
                                + "</b></span>"
                                + "<br><br><span style='color:#62768A'>" + catatan + "</span>", 20);
                    }
                } catch (Exception e) {
                    tampilHasil(false, "Terjadi gangguan", "Silakan menuju loket pendaftaran.", 10);
                }
            }
        }.execute();
    }

    // ---- bantu tampilan daftar pilihan ----

    private void isiGrid(JPanel grid, String pesan) {
        grid.removeAll();
        grid.setLayout(new BorderLayout());
        JLabel l = new JLabel(pesan, SwingConstants.CENTER);
        l.setFont(Tema.font(Font.BOLD, 24));
        l.setForeground(Tema.REDUP);
        l.setBorder(BorderFactory.createEmptyBorder(Tema.px(60), 0, 0, 0));
        grid.add(l, BorderLayout.CENTER);
        grid.revalidate();
        grid.repaint();
    }

    private void isiPilihan(JPanel grid, List<PasienLama.Pilihan> daftar, String kosong,
            Consumer<PasienLama.Pilihan> aksi, int kolom) {
        if (daftar.isEmpty()) {
            isiGrid(grid, kosong);
            return;
        }
        grid.removeAll();
        grid.setLayout(new GridLayout(0, kolom, Tema.px(16), Tema.px(16)));
        for (PasienLama.Pilihan pil : daftar) {
            String ket = pil.ket.isEmpty() ? "" : "<br><span style='font-size:" + Tema.px(15)
                    + "px;font-weight:normal;color:#62768A'>" + esc(pil.ket) + "</span>";
            Tema.Tombol b = new Tema.Tombol("<html><div style='text-align:center'>" + esc(pil.nama) + ket + "</div></html>",
                    Tema.Gaya.PILIHAN, 22);
            b.setPreferredSize(new Dimension(Tema.px(280), Tema.px(104)));
            b.addActionListener(e -> aksi.accept(pil));
            grid.add(b);
        }
        grid.revalidate();
        grid.repaint();
    }
}
