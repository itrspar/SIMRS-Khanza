package khanzaanjunganmandiri;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 * Check-in pasien Mobile JKN: nomor kartu BPJS / No. RM -> konfirmasi -> check-in -> cetak bukti.
 * SEP dan validasi biometrik dikerjakan petugas di loket SEP.
 */
public class DlgCheckinMJKN extends DlgKiosk {

    private final PapanAngka papan;
    private final JLabel konfirmasiIsi = new JLabel(" ", SwingConstants.CENTER);
    private MobileJKN.Booking booking;

    public DlgCheckinMJKN(JFrame induk) {
        super(induk, "Check-In Mobile JKN", "Konfirmasi kedatangan Anda untuk pelayanan hari ini");
        papan = new PapanAngka("Ketuk angka: kartu BPJS, NIK, atau No. RM", 20, this::cari);
        isi.add(layarKunci(), "kunci");
        isi.add(layarKonfirmasi(), "konfirmasi");
        tampil("kunci");
    }

    private JPanel layarKunci() {
        JPanel p = halaman();
        p.add(judulHalaman("Masukkan Nomor Kartu BPJS, NIK, atau Nomor Rekam Medis",
                "Check-in mandiri khusus pasien lama. Pasien baru silakan menuju loket pendaftaran"), BorderLayout.NORTH);
        p.add(papan.dipusatkan(), BorderLayout.CENTER);
        p.add(barisTombol(tombolTiketLoket(), tombolBatal("BATAL / KEMBALI")), BorderLayout.SOUTH);
        return p;
    }

    private void cari(String dicari) {
        if (dicari.isEmpty()) {
            papan.info("Silakan masukkan nomor kartu BPJS, NIK, atau nomor rekam medis.", true);
            return;
        }
        papan.info("Mohon tunggu...", false);
        new SwingWorker<MobileJKN.Booking, Void>() {
            @Override
            protected MobileJKN.Booking doInBackground() {
                return MobileJKN.cari(dicari);
            }

            @Override
            protected void done() {
                try {
                    booking = get();
                    if (booking == null) {
                        papan.info("Booking Mobile JKN hari ini tidak ditemukan. Silakan menuju loket.", true);
                    } else if (booking.sudahCheckin) {
                        tampilHasil(true, "Anda sudah check-in", "Silakan menunggu panggilan di ruang tunggu poliklinik.", 10);
                    } else if (booking.belumLengkap) {
                        // pasien baru dari Mobile JKN: data diri dilengkapi petugas dulu, tidak bisa check-in mandiri
                        alihkanKeLoket("Anda terdaftar sebagai pasien baru dan data diri Anda perlu dilengkapi petugas. "
                                + "Silakan menuju loket pendaftaran dengan membawa KTP dan kartu BPJS.");
                    } else {
                        papan.info("", false);
                        konfirmasiIsi.setText("<html><div style='text-align:center'><span style='font-size:" + Tema.px(36)
                                + "px;color:#134F86'><b>" + esc(booking.nama) + "</b></span><br><br>"
                                + baris("Poliklinik", booking.poli) + baris("Dokter", booking.dokter)
                                + baris("Jam praktek", booking.jam) + baris("Nomor antrean", "<b>" + esc(booking.noAntrean) + "</b>")
                                + "</div></html>");
                        tampil("konfirmasi");
                    }
                } catch (Exception e) {
                    papan.info("Terjadi gangguan. Silakan menuju loket.", true);
                }
            }
        }.execute();
    }

    private static String baris(String label, String nilai) {
        String v = nilai.startsWith("<b>") ? nilai : esc(nilai);
        return "<span style='color:#62768A'>" + label + ":</span> " + v + "<br>";
    }

    private JPanel layarKonfirmasi() {
        JPanel p = halaman();
        p.add(judulHalaman("Apakah data berikut benar?", null), BorderLayout.NORTH);
        konfirmasiIsi.setFont(Tema.font(Font.PLAIN, 26));
        konfirmasiIsi.setForeground(Tema.TEKS);
        JPanel tengah = new JPanel(new GridBagLayout());
        tengah.setOpaque(false);
        tengah.add(konfirmasiIsi);
        p.add(tengah, BorderLayout.CENTER);
        Tema.Tombol ya = new Tema.Tombol("YA, CHECK-IN", Tema.Gaya.HIJAU, 28);
        ya.addActionListener(e -> prosesCheckin());
        Tema.Tombol bukan = new Tema.Tombol("ADA YANG TIDAK SESUAI", Tema.Gaya.NETRAL, 28);
        bukan.addActionListener(e -> alihkanKeLoket(
                "Data Anda perlu diperiksa oleh petugas. Mohon sampaikan bagian yang tidak sesuai di loket."));
        p.add(barisTombol(ya, bukan), BorderLayout.SOUTH);
        return p;
    }

    private void prosesCheckin() {
        final MobileJKN.Booking b = booking;
        tampilTunggu("Memproses check-in Anda...");
        new SwingWorker<String[], Void>() {
            @Override
            protected String[] doInBackground() {
                String gagal = MobileJKN.checkin(b);
                if (gagal != null) {
                    return new String[]{"gagal", gagal};
                }
                boolean cetak = PasienLama.cetak(b.noRawat);
                return new String[]{cetak ? "ok" : "printer", ""};
            }

            @Override
            protected void done() {
                try {
                    String[] h = get();
                    if (h[0].equals("gagal")) {
                        tampilHasil(false, "Check-in belum berhasil", esc(h[1]), 10);
                        return;
                    }
                    String lanjut = !b.bpjs || b.sudahSEP
                            ? "Silakan menunggu panggilan di ruang tunggu poliklinik."
                            : "Silakan menuju loket SEP untuk penerbitan SEP.";
                    String cetak = h[0].equals("printer")
                            ? "Printer bermasalah, tunjukkan layar ini ke petugas."
                            : "Silakan ambil bukti pendaftaran Anda.";
                    String urut = b.noReg == null || b.noReg.isEmpty() ? esc(b.noAntrean) : esc(b.noReg);
                    ringkasan = "Nomor urut Anda di poli<br><span style='font-size:" + Tema.px(72) + "px;color:#134F86'><b>" + urut
                            + "</b></span><br>" + esc(b.poli) + " - " + esc(b.dokter)
                            + "<br><span style='color:#62768A'>Nomor antrean Mobile JKN: " + esc(b.noAntrean) + "</span>";
                    // Verifikasi wajah (Frista) hanya untuk booking BPJS dan bila diaktifkan (FRISTA=yes); pasien yang
                    // memilihnya menekan tombol, jadi check-in tidak pernah tertahan oleh Frista.
                    Tema.Tombol wajah = Frista.aktif() && b.bpjs && !b.nomorKartu.isEmpty() ? tombolWajah(b) : null;
                    tampilHasil(true, "Check-in berhasil", ringkasan + "<br><br>" + lanjut
                            + "<br><span style='color:#62768A'>" + cetak + "</span>", wajah != null ? 45 : 20, wajah);
                } catch (Exception e) {
                    tampilHasil(false, "Terjadi gangguan", "Silakan menuju loket pendaftaran.", 10);
                }
            }
        }.execute();
    }

    /** Ringkasan check-in (nomor urut poli dan dokter), ditampilkan kembali bersama hasil verifikasi wajah. */
    private String ringkasan = "";

    /** Berapa kali pasien menekan "COBA LAGI" pada layar check-in ini (dibatasi supaya tidak berputar tanpa henti). */
    private int cobaLagiKe = 0;

    private Tema.Tombol tombolWajah(MobileJKN.Booking b) {
        Tema.Tombol t = new Tema.Tombol("LANJUT VERIFIKASI WAJAH", Tema.Gaya.HIJAU, 24);
        t.addActionListener(e -> verifikasiWajah(b));
        return t;
    }

    private void verifikasiWajah(final MobileJKN.Booking b) {
        tampilTunggu("Membuka Frista...");
        new SwingWorker<Frista.Hasil, String>() {
            @Override
            protected Frista.Hasil doInBackground() {
                // FRISTANOMOR: nomor yang diketik ke kolom "No. BPJS Kesehatan/NIK" di Frista (kartu atau nik)
                String pilihan = Pengaturan.get("FRISTANOMOR", "kartu").equalsIgnoreCase("nik") ? b.nik : b.nomorKartu;
                if (pilihan == null || pilihan.isEmpty()) {
                    pilihan = b.nomorKartu;
                }
                System.out.println("[Frista] mengisi kolom Frista dengan " + (pilihan.equals(b.nik) && !pilihan.equals(b.nomorKartu)
                        ? "NIK (" + pilihan.length() + " digit)" : "nomor kartu (" + pilihan.length() + " digit)"));
                long mulai = System.currentTimeMillis();
                Frista.Hasil v = Frista.verifikasi(pilihan, teks -> publish(teks),
                        () -> SwingUtilities.invokeLater(DlgCheckinMJKN.this::jagaAktif));
                Frista.catat("Pasien " + b.noRawat, v, System.currentTimeMillis() - mulai);
                Notifikasi.verifikasi(b.nama, v); // bunyi + spanduk untuk satpam di layar utama
                System.out.println("[Frista] verifikasi wajah " + b.noRawat + ": " + v.status
                        + (v.status == Frista.Status.SUKSES ? "" : " (" + v.pesan + ")"));
                return v;
            }

            @Override
            protected void process(java.util.List<String> tahap) {
                String teks = tahap.get(tahap.size() - 1);
                tampilTunggu("<html><div style='text-align:center'>" + esc(teks) + "</div></html>");
            }

            @Override
            protected void done() {
                try {
                    Frista.Hasil v = get();
                    if (v.status == Frista.Status.SUKSES) {
                        tampilHasil(true, Frista.sudahTercatat(v) ? "Verifikasi wajah sudah tercatat" : "Verifikasi wajah berhasil", ringkasan
                                + "<br><br>Silakan menunggu panggilan di ruang tunggu poliklinik.", 20);
                    } else if (v.status == Frista.Status.NOMOR_SALAH) {
                        // bukan masalah wajah: nomor tidak dikenal di sistem verifikasi, jadi data perlu dicek petugas
                        tampilInfo("Data Anda perlu diperiksa di loket SEP", ringkasan + "<br><br>"
                                + "Nomor identitas Anda tidak ditemukan di sistem verifikasi wajah BPJS.<br>"
                                + "Petugas loket SEP akan memeriksa data Anda.", 25);
                    } else {
                        String sebab = v.status == Frista.Status.TIDAK_SIAP
                                ? "Verifikasi wajah belum dapat dilakukan di anjungan."
                                : "Verifikasi wajah belum tercatat" + (v.percobaan > 1 ? " setelah " + v.percobaan + " kali percobaan." : ".");
                        // pasien boleh mencoba lagi (maksimal 2 kali per layar ini); bila Frista bermasalah, Frista
                        // dimuat ulang dulu pada percobaan berikutnya
                        Tema.Tombol lagi = null;
                        if (cobaLagiKe < 2) {
                            final boolean muatUlang = v.status == Frista.Status.TIDAK_SIAP;
                            lagi = new Tema.Tombol("COBA LAGI", Tema.Gaya.HIJAU, 24);
                            lagi.addActionListener(e -> {
                                cobaLagiKe++;
                                if (muatUlang) {
                                    Frista.mintaMuatUlang();
                                }
                                verifikasiWajah(b);
                            });
                        }
                        tampilInfo("Silakan verifikasi wajah di loket SEP", ringkasan + "<br><br>" + sebab
                                + "<br>Petugas loket SEP akan membantu Anda." + (lagi != null ? "<br>Anda juga dapat mencoba lagi." : ""),
                                lagi != null ? 40 : 25, lagi);
                    }
                } catch (Exception e) {
                    System.out.println("verifikasiWajah: " + e);
                    tampilInfo("Silakan verifikasi wajah di loket SEP", ringkasan, 25);
                }
            }
        }.execute();
    }
}
