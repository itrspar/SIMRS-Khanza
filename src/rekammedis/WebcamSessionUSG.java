package rekammedis;

import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamPanel;

import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.prefs.Preferences;

/**
 * Sesi kamera USG yang dipakai bersama semua dialog "Ambil Kamera" -- device TIDAK
 * dibuka-tutup per pasien, karena reopen cepat device fisik yg sama di Windows
 * lewat sarxos webcam-capture rapuh (jepret gagal setelah pasien pertama).
 *
 * Dialog memanggil {@link #pinjam()} saat tampil dan {@link #kembalikan()} saat
 * ditutup. Selama tidak dipinjam, preview di-pause (tidak memakan CPU) dan device
 * baru benar-benar dilepas setelah idle {@link #IDLE_TIMEOUT_MENIT} menit, saat
 * user Log Out (frmUtama), atau saat aplikasi ditutup (shutdown hook).
 */
public final class WebcamSessionUSG {

    private static final int IDLE_TIMEOUT_MENIT=30;
    private static final Dimension UKURAN_AWAL=new Dimension(640,480);

    private static Webcam webcam;
    private static WebcamPanel webcamPanel;
    private static javax.swing.Timer timerIdle;
    private static final Preferences prefs=Preferences.userNodeForPackage(WebcamSessionUSG.class);

    static{
        Runtime.getRuntime().addShutdownHook(new Thread(WebcamSessionUSG::tutupSemua,"WebcamSessionUSG-shutdown"));
    }

    private WebcamSessionUSG(){
    }

    public static List<Webcam> daftarDevice(long timeoutDetik) throws Exception{
        return Webcam.getWebcams(timeoutDetik,TimeUnit.SECONDS);
    }

    public static synchronized Webcam deviceAktif(){
        return (webcam!=null&&webcam.isOpen()&&webcamPanel!=null)?webcam:null;
    }

    public static int cariDeviceTerakhir(List<Webcam> webcams){
        String terakhir=prefs.get("lastDevice","");
        for(int i=0;i<webcams.size();i++){
            if(webcams.get(i).getName().equals(terakhir)){
                return i;
            }
        }
        for(int i=0;i<webcams.size();i++){
            String n=webcams.get(i).getName().toLowerCase();
            if(n.contains("capture")||n.contains("ugreen")||n.contains("hdmi")||n.contains("usb video")){
                return i;
            }
        }
        return 0;
    }

    /** Dialog kamera mulai dipakai. */
    public static synchronized void pinjam(){
        hentikanIdle();
        if(webcamPanel!=null){
            webcamPanel.resume();
            System.out.println("WebcamSessionUSG: kamera dilanjutkan (sesi sebelumnya dipakai lagi).");
        }
    }

    /** Dialog kamera ditutup: pause preview, device tetap terbuka sampai idle-timeout. */
    public static synchronized void kembalikan(){
        if(webcamPanel!=null){
            webcamPanel.pause();
            mulaiIdle();
            System.out.println("WebcamSessionUSG: dialog ditutup, kamera dijeda (tetap terbuka, dilepas otomatis setelah "
                    +IDLE_TIMEOUT_MENIT+" menit tidak dipakai).");
        }
    }

    /**
     * Sambung ke device pilihan. Device yg sama & sudah aktif -> panel yg ada dipakai
     * lagi TANPA reopen. Device beda / belum ada sesi -> yg lama ditutup, yg baru dibuka.
     */
    public static synchronized WebcamPanel bukaAtauSambung(Webcam pilihan){
        hentikanIdle();
        if(webcam==pilihan&&webcamPanel!=null&&webcam.isOpen()){
            webcamPanel.resume();
            return webcamPanel;
        }
        tutupInternal();
        webcam=pilihan;
        try{
            bukaDenganUkuranAsli(webcam);
        }catch(RuntimeException e){
            tutupInternal();
            throw e;
        }
        webcamPanel=new WebcamPanel(webcam);
        webcamPanel.setFPSDisplayed(true);
        webcamPanel.setImageSizeDisplayed(true);
        webcamPanel.setMirrored(false);
        prefs.put("lastDevice",webcam.getName());
        return webcamPanel;
    }

    /** Frame langsung dari device (bukan cache panel); fallback ke gambar terakhir panel. */
    public static synchronized BufferedImage ambilGambar(){
        BufferedImage img=null;
        if(webcam!=null&&webcam.isOpen()){
            img=webcam.getImage();
        }
        if(img==null&&webcamPanel!=null){
            img=webcamPanel.getImage();
        }
        return img;
    }

    /** Lepas device sepenuhnya -- Log Out, aplikasi ditutup, atau idle-timeout. */
    public static synchronized void tutupSemua(){
        hentikanIdle();
        tutupInternal();
    }

    /**
     * Buka device di resolusi ASLI-nya. Kalau diminta ukuran yg tidak didukung (mis. 640x480
     * ke UGREEN yg mengirim 720x480), sarxos mengoreksi ukuran di sisi Java tapi buffer driver
     * native tetap ukuran lama -> "SampleCB() - buffer sizes do not match", semua frame dibuang,
     * Jepret gagal. Jadi: kalau ukuran didapat != diminta, buka ulang tepat di ukuran didapat,
     * lalu ingat ukuran itu per device supaya berikutnya langsung benar.
     */
    private static void bukaDenganUkuranAsli(Webcam w){
        String kunci="ukuran:"+w.getName();
        Dimension diminta=bacaUkuran(prefs.get(kunci,""));
        if(diminta==null){
            diminta=UKURAN_AWAL;
        }
        if(w.isOpen()){
            w.close();
        }
        pakaiUkuran(w,diminta);
        w.open();
        Dimension didapat=w.getViewSize();
        if(didapat!=null&&!didapat.equals(diminta)){
            System.out.println("WebcamSessionUSG: "+w.getName()+" mengirim "+didapat.width+"x"+didapat.height
                    +" (diminta "+diminta.width+"x"+diminta.height+"), buka ulang di ukuran asli.");
            w.close();
            pakaiUkuran(w,didapat);
            w.open();
            didapat=w.getViewSize();
        }
        if(didapat!=null){
            prefs.put(kunci,didapat.width+"x"+didapat.height);
        }
    }

    private static void pakaiUkuran(Webcam w,Dimension d){
        w.setCustomViewSizes(new Dimension[]{d});
        w.setViewSize(d);
    }

    private static Dimension bacaUkuran(String s){
        String[] p=s.split("x");
        if(p.length!=2){
            return null;
        }
        try{
            return new Dimension(Integer.parseInt(p[0].trim()),Integer.parseInt(p[1].trim()));
        }catch(NumberFormatException e){
            return null;
        }
    }

    private static void mulaiIdle(){
        hentikanIdle();
        timerIdle=new javax.swing.Timer(IDLE_TIMEOUT_MENIT*60*1000,e->{
            System.out.println("WebcamSessionUSG: idle "+IDLE_TIMEOUT_MENIT+" menit, kamera dilepas.");
            tutupSemua();
        });
        timerIdle.setRepeats(false);
        timerIdle.start();
    }

    private static void hentikanIdle(){
        if(timerIdle!=null){
            timerIdle.stop();
            timerIdle=null;
        }
    }

    private static void tutupInternal(){
        if(webcam!=null){
            System.out.println("WebcamSessionUSG: kamera dilepas: "+webcam.getName());
        }
        if(webcamPanel!=null){
            webcamPanel.stop();
            webcamPanel=null;
        }
        if(webcam!=null&&webcam.isOpen()){
            webcam.close();
        }
        webcam=null;
    }
}
