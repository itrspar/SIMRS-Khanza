package rekammedis;

import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamPanel;
import fungsi.koneksiDB;
import fungsi.sekuel;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Ambil gambar USG langsung dari capture card (mis. UGREEN HDMI-to-USB, terdeteksi
 * sbg webcam UVC). Device dipegang {@link WebcamSessionUSG}, dialog ini hanya
 * meminjam panelnya.
 *
 * Tabel gambar pakai no_rawat sbg PRIMARY KEY -> 1 gambar per pemeriksaan; boleh
 * jepret berkali-kali, yang dikirim hanya jepretan terakhir.
 *
 * Upload meniru persis klik "Simpan" di halaman upload manual (login.php lalu POST
 * multipart ke index.php?act=List) supaya memakai kode server yang sudah terbukti,
 * tanpa file baru di server.
 */
public class DlgAmbilGambarUSG extends JDialog {

    private final String noRawat;
    private final String noRM;
    private final String namaPasien;
    private final String webappFolder;
    private final String tabelGambar;
    private final java.util.function.Consumer<String> setelahSimpanSukses;

    private JPanel panelPreview;
    private JComboBox<Webcam> comboDevice;
    private boolean abaikanEventCombo=false;

    private JLabel lblHasilJepretan;
    private BufferedImage gambarTerambil;
    private String namaFileTerambil;

    private JButton btnJepret;
    private JButton btnSimpan;
    private JLabel lblStatus;

    private boolean berhasilSimpan=false;

    /**
     * @param webappFolder folder webapp di server, mis. "hasilpemeriksaanusg"
     * @param tabelGambar tabel foto, mis. "hasil_pemeriksaan_usg_gambar"
     * @param setelahSimpanSukses dipanggil dgn no_rawat setelah upload berhasil (mis. kirim PACS); boleh null
     */
    public DlgAmbilGambarUSG(Window owner,String noRawat,String noRM,String namaPasien,
            String webappFolder,String tabelGambar,
            java.util.function.Consumer<String> setelahSimpanSukses){
        super(owner,"Ambil Gambar USG Dari Kamera",ModalityType.APPLICATION_MODAL);
        this.noRawat=noRawat;
        this.noRM=noRM;
        this.namaPasien=namaPasien;
        this.webappFolder=webappFolder;
        this.tabelGambar=tabelGambar;
        this.setelahSimpanSukses=setelahSimpanSukses;
        initUI();
        cekGambarSudahAda();
        WebcamSessionUSG.pinjam();
        muatDaftarDevice();
    }

    public boolean isBerhasilSimpan(){
        return berhasilSimpan;
    }

    private void initUI(){
        // default JDialog cuma HIDE saat tombol X -> dispose() tidak jalan & kamera tidak dikembalikan
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(5,5));
        setSize(820,650);

        JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Pasien: "+noRM+" - "+namaPasien+"   |   No.Rawat: "+noRawat));
        top.add(new JLabel("     Kamera:"));
        comboDevice=new JComboBox<>();
        comboDevice.setPreferredSize(new Dimension(260,26));
        comboDevice.addActionListener(e->gantiDevice());
        top.add(comboDevice);
        JButton btnMuatUlang=new JButton("Muat Ulang Kamera");
        btnMuatUlang.setToolTipText("Lepas kamera lalu buka dari awal - pakai kalau preview beku/hitam atau kabel habis dicabut-colok");
        btnMuatUlang.addActionListener(e->muatUlangKamera());
        top.add(btnMuatUlang);
        add(top,BorderLayout.NORTH);

        panelPreview=new JPanel(new BorderLayout());
        panelPreview.setBorder(BorderFactory.createTitledBorder("Live Preview"));
        panelPreview.add(new JLabel("Memuat daftar kamera...",SwingConstants.CENTER),BorderLayout.CENTER);
        add(panelPreview,BorderLayout.CENTER);

        JPanel kanan=new JPanel(new BorderLayout());
        kanan.setPreferredSize(new Dimension(260,0));
        kanan.setBorder(BorderFactory.createTitledBorder("Hasil Jepretan (yang akan disimpan)"));
        lblHasilJepretan=new JLabel("Belum ada gambar",SwingConstants.CENTER);
        lblHasilJepretan.setVerticalAlignment(SwingConstants.CENTER);
        kanan.add(new JScrollPane(lblHasilJepretan),BorderLayout.CENTER);
        add(kanan,BorderLayout.EAST);

        JPanel bawah=new JPanel(new BorderLayout());
        JPanel tombol=new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnJepret=new JButton("Jepret");
        btnJepret.setEnabled(false);
        btnJepret.addActionListener(e->jepret());
        btnSimpan=new JButton("Simpan");
        btnSimpan.setEnabled(false);
        btnSimpan.addActionListener(e->simpan());
        JButton btnTutup=new JButton("Tutup Tanpa Simpan");
        btnTutup.addActionListener(e->dispose());
        tombol.add(btnJepret);
        tombol.add(btnSimpan);
        tombol.add(btnTutup);
        bawah.add(tombol,BorderLayout.CENTER);
        lblStatus=new JLabel(" ",SwingConstants.CENTER);
        bawah.add(lblStatus,BorderLayout.SOUTH);
        add(bawah,BorderLayout.SOUTH);
    }

    private void cekGambarSudahAda(){
        String photoAda=new sekuel().cariIsi("select photo from "+tabelGambar+" where no_rawat=?",noRawat);
        if(photoAda!=null&&!photoAda.trim().equals("")&&!photoAda.trim().equals("-")){
            lblStatus.setText("Catatan: pemeriksaan ini SUDAH punya gambar tersimpan. "
                    +"Sistem hanya mendukung 1 gambar/pemeriksaan - Simpan di sini akan GAGAL "
                    +"kecuali gambar lama dihapus dulu lewat menu Ambil > [hapus].");
            lblStatus.setForeground(new Color(180,90,0));
        }
    }

    private void muatDaftarDevice(){
        // Sesi dari pasien sebelumnya masih aktif -> langsung pakai panel yg sama, tanpa reopen device
        final Webcam aktifSekarang=WebcamSessionUSG.deviceAktif();
        if(aktifSekarang!=null){
            pasangPanel(aktifSekarang);
        }else{
            lblStatus.setText("Mencari kamera...");
        }
        comboDevice.setEnabled(false);

        new SwingWorker<List<Webcam>,Void>(){
            @Override
            protected List<Webcam> doInBackground() throws Exception{
                return WebcamSessionUSG.daftarDevice(10);
            }
            @Override
            protected void done(){
                if(!isDisplayable()){
                    return;
                }
                try{
                    List<Webcam> webcams=get();
                    abaikanEventCombo=true;
                    comboDevice.removeAllItems();
                    for(Webcam w:webcams){
                        comboDevice.addItem(w);
                    }
                    if(aktifSekarang!=null){
                        comboDevice.setSelectedItem(aktifSekarang);
                    }
                    abaikanEventCombo=false;
                    comboDevice.setEnabled(true);
                    if(aktifSekarang==null){
                        if(webcams.isEmpty()){
                            panelPreview.removeAll();
                            panelPreview.add(new JLabel("Tidak ada kamera terdeteksi. "
                                    +"Pastikan converter HDMI-to-USB sudah terpasang.",SwingConstants.CENTER),BorderLayout.CENTER);
                            panelPreview.revalidate();
                            panelPreview.repaint();
                            lblStatus.setText("Tidak ada kamera terdeteksi.");
                        }else{
                            int pilih=WebcamSessionUSG.cariDeviceTerakhir(webcams);
                            abaikanEventCombo=true;
                            comboDevice.setSelectedIndex(pilih);
                            abaikanEventCombo=false;
                            pasangPanel(webcams.get(pilih));
                        }
                    }
                }catch(Exception ex){
                    abaikanEventCombo=false;
                    if(aktifSekarang==null){
                        lblStatus.setText("Gagal memuat daftar kamera: "+ex.getMessage());
                    }
                }
            }
        }.execute();
    }

    private void gantiDevice(){
        if(abaikanEventCombo){
            return;
        }
        Webcam dipilih=(Webcam)comboDevice.getSelectedItem();
        if(dipilih!=null){
            pasangPanel(dipilih);
        }
    }

    private void pasangPanel(Webcam w){
        try{
            WebcamPanel panel=WebcamSessionUSG.bukaAtauSambung(w);
            panelPreview.removeAll();
            panelPreview.add(panel,BorderLayout.CENTER);
            panelPreview.revalidate();
            panelPreview.repaint();
            btnJepret.setEnabled(true);
            lblStatus.setText("Kamera aktif: "+w.getName());
        }catch(Exception ex){
            btnJepret.setEnabled(false);
            lblStatus.setText("Kamera gagal dibuka: "+ex.getMessage()
                    +" (pastikan tidak sedang dipakai aplikasi lain, lalu klik Muat Ulang Kamera)");
        }
    }

    private void muatUlangKamera(){
        WebcamSessionUSG.tutupSemua();
        btnJepret.setEnabled(false);
        panelPreview.removeAll();
        panelPreview.add(new JLabel("Memuat ulang kamera...",SwingConstants.CENTER),BorderLayout.CENTER);
        panelPreview.revalidate();
        panelPreview.repaint();
        muatDaftarDevice();
    }

    private void jepret(){
        BufferedImage img=WebcamSessionUSG.ambilGambar();
        if(img==null){
            JOptionPane.showMessageDialog(this,"Gagal mengambil gambar dari kamera.\n"
                    +"Coba klik \"Muat Ulang Kamera\" lalu Jepret lagi.");
            return;
        }
        gambarTerambil=img;
        namaFileTerambil="usg_"+noRawat.replaceAll("[^A-Za-z0-9]","_")+"_"
                +new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date())+".jpg";
        lblHasilJepretan.setIcon(new ImageIcon(img.getScaledInstance(230,-1,Image.SCALE_SMOOTH)));
        lblHasilJepretan.setText(null);
        btnSimpan.setEnabled(true);
        lblStatus.setText("Gambar diambil. Klik Jepret lagi untuk ambil ulang, atau Simpan untuk upload.");
    }

    private void simpan(){
        if(gambarTerambil==null){
            JOptionPane.showMessageDialog(this,"Belum ada gambar yang diambil.");
            return;
        }
        btnJepret.setEnabled(false);
        btnSimpan.setEnabled(false);
        comboDevice.setEnabled(false);
        lblStatus.setText("Mengupload gambar...");

        final BufferedImage img=gambarTerambil;
        final String namaFile=namaFileTerambil;

        new SwingWorker<String,Void>(){
            @Override
            protected String doInBackground() throws Exception{
                return uploadGambar(img,namaFile);
            }
            @Override
            protected void done(){
                btnJepret.setEnabled(true);
                comboDevice.setEnabled(true);
                try{
                    get();
                    berhasilSimpan=true;
                    if(setelahSimpanSukses!=null){
                        lblStatus.setText("Gambar terupload. Mengirim ke PACS...");
                        setelahSimpanSukses.accept(noRawat);
                    }else{
                        JOptionPane.showMessageDialog(DlgAmbilGambarUSG.this,"Gambar berhasil diupload.");
                    }
                    dispose();
                }catch(Exception ex){
                    btnSimpan.setEnabled(true);
                    String pesan=ex.getCause()!=null?ex.getCause().getMessage():ex.getMessage();
                    lblStatus.setText("Gagal upload: "+pesan);
                    JOptionPane.showMessageDialog(DlgAmbilGambarUSG.this,
                            "Gagal upload gambar:\n"+pesan,"Gagal",JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private static boolean cookieManagerSiap=false;

    private static synchronized void pastikanCookieManager(){
        if(!cookieManagerSiap){
            CookieHandler.setDefault(new CookieManager(null,CookiePolicy.ACCEPT_ALL));
            cookieManagerSiap=true;
        }
    }

    // Pakai HttpURLConnection bawaan JDK: Apache HttpClient di lib/ bentrok versi (NoSuchFieldError: INSTANCE)
    private String uploadGambar(BufferedImage img,String namaFile) throws Exception{
        pastikanCookieManager();

        ByteArrayOutputStream baos=new ByteArrayOutputStream();
        ImageIO.write(img,"jpg",baos);
        byte[] isiJpg=baos.toByteArray();

        String baseUrl="http://"+koneksiDB.HOSTHYBRIDWEB()+":"+koneksiDB.PORTWEB()+"/"
                +koneksiDB.HYBRIDWEB()+"/"+webappFolder+"/";

        // 1. login supaya session admin webapp aktif (tanpa ini index.php?act=List redirect ke Home)
        String loginUrl=baseUrl+"login.php?act=login"
                +"&usere="+URLEncoder.encode(koneksiDB.USERHYBRIDWEB(),"UTF-8")
                +"&passwordte="+URLEncoder.encode(koneksiDB.PASHYBRIDWEB(),"UTF-8")
                +"&no_rawat="+URLEncoder.encode(noRawat,"UTF-8");
        HttpURLConnection loginConn=(HttpURLConnection)new URL(loginUrl).openConnection();
        loginConn.setInstanceFollowRedirects(false);
        loginConn.setConnectTimeout(15000);
        loginConn.setReadTimeout(30000);
        bacaHabis(loginConn);
        loginConn.disconnect();

        // 2. POST multipart dengan field yang sama persis dgn form list.php
        String boundary="----KhanzaUSG"+System.currentTimeMillis();
        String uploadUrl=baseUrl+"index.php?act=List&no_rawat="+URLEncoder.encode(noRawat,"UTF-8");
        HttpURLConnection uploadConn=(HttpURLConnection)new URL(uploadUrl).openConnection();
        uploadConn.setRequestMethod("POST");
        uploadConn.setDoOutput(true);
        uploadConn.setConnectTimeout(15000);
        uploadConn.setReadTimeout(30000);
        uploadConn.setRequestProperty("Content-Type","multipart/form-data; boundary="+boundary);

        try(OutputStream os=uploadConn.getOutputStream()){
            tulisFieldTeks(os,boundary,"no_rawat",noRawat);
            tulisFieldTeks(os,boundary,"action","");
            tulisFieldTeks(os,boundary,"BtnSimpan","Simpan");
            os.write(("--"+boundary+"\r\n").getBytes(StandardCharsets.UTF_8));
            os.write(("Content-Disposition: form-data; name=\"gambar\"; filename=\""+namaFile+"\"\r\n")
                    .getBytes(StandardCharsets.UTF_8));
            os.write("Content-Type: image/jpeg\r\n\r\n".getBytes(StandardCharsets.UTF_8));
            os.write(isiJpg);
            os.write("\r\n".getBytes(StandardCharsets.UTF_8));
            os.write(("--"+boundary+"--\r\n").getBytes(StandardCharsets.UTF_8));
        }

        int kode=uploadConn.getResponseCode();
        String html=bacaHabis(uploadConn);
        uploadConn.disconnect();

        if(html.contains("act=Home")){
            throw new Exception("Login/session gagal (server menolak & redirect ke Home) - "
                    +"gambar TIDAK tersimpan. Cek USERHYBRIDWEB/PASHYBRIDWEB di database.xml.");
        }
        if(html.contains("Data gambar sudah ada")){
            throw new Exception("Data gambar sudah ada untuk pemeriksaan ini. "
                    +"Hapus dulu gambar lama lewat menu Ambil (browser) kalau mau ganti.");
        }
        if(html.contains("harus JPEG/JPG")){
            throw new Exception("Server menolak file (harus JPEG/JPG).");
        }
        if(html.contains("Semua field harus isi")){
            throw new Exception("Field tidak lengkap saat upload (kemungkinan session login gagal).");
        }
        if(html.contains("Gagal menyimpan")){
            throw new Exception("Gagal menyimpan di server (cek log PHP / koneksi DB).");
        }
        if(kode<200||kode>=300){
            String cuplikan=html.length()>300?html.substring(0,300)+"...":html;
            throw new Exception("HTTP "+kode+" dari server:\n"+cuplikan);
        }

        // Cek ke DB langsung, jangan cuma percaya teks HTML
        String photoTersimpan=new sekuel().cariIsi("select photo from "+tabelGambar+" where no_rawat=?",noRawat);
        if(photoTersimpan==null||photoTersimpan.trim().isEmpty()){
            throw new Exception("Upload tidak menunjukkan pesan error, tapi data foto belum "
                    +"ketemu di database untuk No.Rawat ini. Cek manual lewat menu Ambil.");
        }
        return photoTersimpan;
    }

    private void tulisFieldTeks(OutputStream os,String boundary,String nama,String nilai) throws Exception{
        os.write(("--"+boundary+"\r\n").getBytes(StandardCharsets.UTF_8));
        os.write(("Content-Disposition: form-data; name=\""+nama+"\"\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        os.write((nilai+"\r\n").getBytes(StandardCharsets.UTF_8));
    }

    private String bacaHabis(HttpURLConnection conn) throws Exception{
        int kode=conn.getResponseCode();
        InputStream is=(kode>=200&&kode<300)?conn.getInputStream():conn.getErrorStream();
        if(is==null){
            return "";
        }
        try(InputStream in=is){
            ByteArrayOutputStream buf=new ByteArrayOutputStream();
            byte[] chunk=new byte[4096];
            int n;
            while((n=in.read(chunk))!=-1){
                buf.write(chunk,0,n);
            }
            return new String(buf.toByteArray(),StandardCharsets.UTF_8);
        }
    }

    @Override
    public void dispose(){
        // device TIDAK ditutup, cuma dikembalikan ke sesi (pause + mulai hitung idle)
        WebcamSessionUSG.kembalikan();
        super.dispose();
    }
}
