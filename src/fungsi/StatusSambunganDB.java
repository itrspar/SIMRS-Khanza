package fungsi;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Toolkit;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JWindow;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * [juli] Pita status sambungan database di tepi atas layar (selalu di atas, tidak mengambil fokus,
 * tetap terlihat walau ada dialog modal terbuka) + dialog "data belum tersimpan" untuk petugas.
 * Dipanggil oleh PenjagaKoneksiDB; tidak melakukan apa pun di lingkungan headless.
 */
final class StatusSambunganDB {
    private static final Color MERAH=new Color(198,40,40), HIJAU=new Color(46,125,50);
    private static JWindow jendela;
    private static JLabel label;
    private static Timer detik, sembunyi;
    private static long sejak;
    private static boolean dialogTampil=false;
    private static long dialogTerakhir=0, kejadianDitampilkan=-1;

    private StatusSambunganDB(){}

    static void putus(long sejakMs){
        if(GraphicsEnvironment.isHeadless()){
            return;
        }
        SwingUtilities.invokeLater(()->{
            try {
                sejak=sejakMs;
                siapkan();
                if(sembunyi!=null){
                    sembunyi.stop();
                }
                label.setBackground(MERAH);
                perbaruiTeksPutus();
                tampil();
                if(detik==null){
                    detik=new Timer(1000,e->perbaruiTeksPutus());
                }
                detik.start();
                Toolkit.getDefaultToolkit().beep();
            } catch (Throwable t) {
                System.out.println("Notifikasi : StatusSambunganDB "+t);
            }
        });
    }

    static void pulih(){
        if(GraphicsEnvironment.isHeadless()){
            return;
        }
        SwingUtilities.invokeLater(()->{
            try {
                siapkan();
                if(detik!=null){
                    detik.stop();
                }
                label.setBackground(HIJAU);
                label.setText("Sambungan ke server database PULIH. Silakan ulangi menyimpan data yang tadi gagal.");
                tampil();
                if(sembunyi==null){
                    sembunyi=new Timer(10000,e->jendela.setVisible(false));
                    sembunyi.setRepeats(false);
                }
                sembunyi.restart();
            } catch (Throwable t) {
                System.out.println("Notifikasi : StatusSambunganDB "+t);
            }
        });
    }

    /**
     * Dialog untuk petugas saat menyimpan/mengubah/menghapus gagal karena sambungan putus.
     * Tidak ditumpuk: selama dialog terbuka atau 15 detik setelah ditutup, pemanggilan berikutnya diabaikan
     * (pita merah tetap memberi tahu).
     */
    static void dialogBelumTersimpan(boolean transaksi,long kejadian){
        if(GraphicsEnvironment.isHeadless()){
            return;
        }
        Runnable r=()->{
            if(dialogTampil||System.currentTimeMillis()-dialogTerakhir<15000){
                return;
            }
            // sekali per kejadian putus; kegagalan berikutnya (mis. penyimpanan otomatis berkala) cukup pita merah
            if(kejadian>0&&kejadian==kejadianDitampilkan){
                return;
            }
            kejadianDitampilkan=kejadian;
            dialogTampil=true;
            try {
                JOptionPane.showMessageDialog(null,
                    "Sambungan ke server database TERPUTUS.\n\n"+
                    (transaksi?"Proses penyimpanan dibatalkan seluruhnya (tidak ada yang tersimpan sebagian).\n":
                               "Data yang barusan disimpan / diubah / dihapus BELUM masuk ke server.\n")+
                    "Jangan tutup form ini agar isian tidak hilang.\n\n"+
                    "Aplikasi menyambung ulang secara otomatis. Setelah pita di atas layar\n"+
                    "berubah HIJAU, tekan Simpan sekali lagi.",
                    "Sambungan Server Terputus",JOptionPane.WARNING_MESSAGE);
            } finally {
                dialogTampil=false;
                dialogTerakhir=System.currentTimeMillis();
            }
        };
        if(SwingUtilities.isEventDispatchThread()){
            r.run();
        }else{
            SwingUtilities.invokeLater(r);
        }
    }

    private static void perbaruiTeksPutus(){
        long d=Math.max(0,(System.currentTimeMillis()-sejak)/1000);
        label.setText(String.format("PERHATIAN: sambungan ke server database TERPUTUS (%02d:%02d). Menyambung ulang otomatis... "+
                "Data yang disimpan saat ini TIDAK masuk, jangan tutup form.",d/60,d%60));
    }

    private static void siapkan(){
        if(jendela!=null){
            return;
        }
        label=new JLabel("",SwingConstants.CENTER);
        label.setOpaque(true);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Tahoma",Font.BOLD,13));
        label.setBorder(BorderFactory.createEmptyBorder(6,14,6,14));
        jendela=new JWindow();
        jendela.setAlwaysOnTop(true);
        jendela.setFocusableWindowState(false);
        jendela.getContentPane().add(label);
    }

    private static void tampil(){
        Dimension uk=label.getPreferredSize();
        Rectangle layar=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int lebar=Math.min(layar.width,uk.width+20);
        jendela.setSize(lebar,uk.height);
        jendela.setLocation(layar.x+(layar.width-lebar)/2,layar.y);
        if(!jendela.isVisible()){
            jendela.setVisible(true);
        }
        jendela.toFront();
    }
}
