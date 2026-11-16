/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

/*
 * DlgKamar.java
 *
 * Created on May 23, 2010, 12:07:21 AM
 */

package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fungsi.MagicHelper;
import fungsi.WarnaTable;
import java.awt.Dimension;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import fungsi.koneksiDB;
import fungsi.validasi;
import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import javax.swing.JOptionPane;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.KeyStroke;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

/**
 *
 * @author dosen
 */
public final class BPJSCekKepesertaan extends javax.swing.JDialog {
    private final DefaultTableModel tabMode, tabModeHistory, tabModeRiwayat,tabModeSuratKontrol, tabModeSPRI;
    private validasi Valid=new validasi();
    private validasi ValidRanap=new validasi(); // dipakai lajur DB (suratKontrol/spri) agar tidak balapan SetTgl dgn lajur BPJS
    private Connection koneksi=koneksiDB.condb();
    private BPJSCekNoKartu cekViaBPJSKartu=new BPJSCekNoKartu();
    private BPJSCekNIK cekViaBPJS=new BPJSCekNIK();
    private PreparedStatement ps;
    private ResultSet rs;
    private Calendar cal = Calendar.getInstance();
    private String URL="",link="",utc="",noPeserta="";
    private HttpHeaders headers ;
    private HttpEntity requestEntity;
    private ObjectMapper mapper = new ObjectMapper().configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
    private JsonNode root;
    private JsonNode nameNode;
    private JsonNode response;
    private ApiBPJS api=new ApiBPJS();
    private Date tglPelayanan;
    private String tglPelayananFormatted;
    private javax.swing.JLabel lblProses;
    private javax.swing.Timer timerProses;
    private javax.swing.Timer timerBatasWaktu;
    private int tikProses = 0;
    private int lajurSelesai = 0;
    private static final int TOTAL_LAJUR = 3;
    private int totalLajurDitunggu = TOTAL_LAJUR;
    private volatile boolean adaGangguanKoneksi = false;
    private boolean sudahLaporGangguan = false;
    private static final int BATAS_WAKTU_MUAT_DETIK = 35;


    /** Creates new form DlgKamar
     * @param parent
     * @param modal */
    public BPJSCekKepesertaan(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        Object[] row={"",""};
        tabMode=new DefaultTableModel(null,row){
              @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbKamar.setModel(tabMode);

        //tbKamar.setDefaultRenderer(Object.class, new WarnaTable(panelJudul.getBackground(),tbKamar.getBackground()));
        tbKamar.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbKamar.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (int i = 0; i < 2; i++) {
            TableColumn column = tbKamar.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(170);
            }else if(i==1){
                column.setPreferredWidth(500);
            }
        }
        
        tbKamar.setDefaultRenderer(Object.class, new WarnaTable());

        initPopupSalinPeserta();

        tabModeHistory=new DefaultTableModel(null,new Object[]
        {"No.","Diagnosa","Jenis Pelayanan","Kelas Rawat","Nama Peserta","No.Kartu","No.SEP","No.Rujukan","Poli","PPK Pelayanan","Pulang SEP","Tgl.SEP"}){
              @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbHistory.setModel(tabModeHistory);

        tbHistory.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbHistory.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (int i = 0; i < 12; i++) {
            TableColumn column = tbHistory.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(35);
            }else if(i==1){
                column.setPreferredWidth(230);
            }else if(i==2){
                column.setPreferredWidth(88);
            }else if(i==3){
                column.setPreferredWidth(70);
            }else if(i==4){
                column.setPreferredWidth(160);
            }else if(i==5){
                column.setPreferredWidth(85);
            }else if(i==6){
                column.setPreferredWidth(125);
            }else if(i==7){
                column.setPreferredWidth(125);
            }else if(i==8){
                column.setPreferredWidth(115);
            }else if(i==9){
                column.setPreferredWidth(160);
            }else if(i==10){
                column.setPreferredWidth(65);
            }else if(i==11){
                column.setPreferredWidth(65);
            }
        }
        
        tbHistory.setDefaultRenderer(Object.class, new WarnaTable());
        
        tabModeRiwayat=new DefaultTableModel(null,new Object[]
        {"ICD 10","Nama Diagnosa","No.Rujukan","Kode Tujuan","Nama Tujuan","Tgl.Rujukan","Kode PPK","Nama PPK","Status"}){
              @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbRiwayat.setModel(tabModeRiwayat);

        tbRiwayat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbRiwayat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (int i = 0; i < 9; i++) {
            TableColumn column = tbRiwayat.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(60);
            }else if(i==1){
                column.setPreferredWidth(160);
            }else if(i==2){
                column.setPreferredWidth(125);
            }else if(i==3){
                column.setPreferredWidth(70);
            }else if(i==4){
                column.setPreferredWidth(160);
            }else if(i==5){
                column.setPreferredWidth(65);
            }else if(i==6){
                column.setPreferredWidth(70);
            }else if(i==7){
                column.setPreferredWidth(160);
            }else if(i==8){
                column.setPreferredWidth(50);
            }
        }

        tbRiwayat.setDefaultRenderer(Object.class, new WarnaTable());
        
        tabModeSuratKontrol=new DefaultTableModel(null,new Object[]{
                "No.Rawat","No.SEP","No.Kartu","No.RM","Nama Pasien","Tgl.Lahir","J.K.","Diagnosa","Tgl.Surat",
                "No.Surat","Tgl.Kontrol","Kode Dokter","Nama Dokter/Sepesialis","Kode Poli","Nama Poli/Unit"
            }){
              @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbSuratKontrol.setModel(tabModeSuratKontrol);

        //tbSuratKontrol.setDefaultRenderer(Object.class, new WarnaTable(panelJudul.getBackground(),tbSuratKontrol.getBackground()));
        tbSuratKontrol.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbSuratKontrol.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (int i = 0; i < 15; i++) {
            TableColumn column = tbSuratKontrol.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(105);
            }else if(i==1){
                column.setPreferredWidth(125);
            }else if(i==2){
                column.setPreferredWidth(100);
            }else if(i==3){
                column.setPreferredWidth(80);
            }else if(i==4){
                column.setPreferredWidth(150);
            }else if(i==5){
                column.setPreferredWidth(65);
            }else if(i==6){
                column.setPreferredWidth(25);
            }else if(i==7){
                column.setPreferredWidth(150);
            }else if(i==8){
                column.setPreferredWidth(65);
            }else if(i==9){
                column.setPreferredWidth(125);
            }else if(i==10){
                column.setPreferredWidth(65);
            }else if(i==11){
                column.setPreferredWidth(70);
            }else if(i==12){
                column.setPreferredWidth(150);
            }else if(i==13){
                column.setPreferredWidth(70);
            }else if(i==14){
                column.setPreferredWidth(150);
            }
        }
        tbSuratKontrol.setDefaultRenderer(Object.class, new WarnaTable());
        
        tabModeSPRI=new DefaultTableModel(null,new Object[]{
                "No.Rawat","No.Kartu","No.RM","Nama Pasien","Tgl.Lahir","J.K.","Diagnosa","Tgl.Surat",
                "No.Surat","Tgl.Kontrol","Kode Dokter","Nama Dokter/Sepesialis","Kode Poli","Nama Poli/Unit","No.SEP"
            }){
              @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbSPRI.setModel(tabModeSPRI);
        tbSPRI.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbSPRI.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (int i = 0; i < 15; i++) {
            TableColumn column = tbSPRI.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(105);
            }else if(i==1){
                column.setPreferredWidth(100);
            }else if(i==2){
                column.setPreferredWidth(80);
            }else if(i==3){
                column.setPreferredWidth(150);
            }else if(i==4){
                column.setPreferredWidth(65);
            }else if(i==5){
                column.setPreferredWidth(25);
            }else if(i==6){
                column.setPreferredWidth(150);
            }else if(i==7){
                column.setPreferredWidth(65);
            }else if(i==8){
                column.setPreferredWidth(125);
            }else if(i==9){
                column.setPreferredWidth(65);
            }else if(i==10){
                column.setPreferredWidth(70);
            }else if(i==11){
                column.setPreferredWidth(150);
            }else if(i==12){
                column.setPreferredWidth(70);
            }else if(i==13){
                column.setPreferredWidth(150);
            }else if(i==14){
                column.setMinWidth(0);
                column.setMaxWidth(0);
            }
        }
        tbSPRI.setDefaultRenderer(Object.class, new WarnaTable());
        
        try {
            link=koneksiDB.URLAPIBPJS();
        } catch (Exception e) {
            System.out.println("E : "+e);
        }

        aturTampilanPanelKanan();
        initIndikatorProses();
    }

    /**
     * Label kecil di bar bawah sebagai feedback ke user selama data dimuat:
     * "Memuat data BPJS (n/3)..." dengan titik beranimasi, lalu berubah jadi
     * "Selesai" (hijau) ketika ketiga lajur rampung.
     */
    private void initIndikatorProses(){
        lblProses = new javax.swing.JLabel(" ");
        lblProses.setFont(new java.awt.Font("Tahoma", java.awt.Font.BOLD, 13));
        lblProses.setForeground(new java.awt.Color(0,102,204));
        lblProses.setPreferredSize(new Dimension(300,26));
        jLabel1.setPreferredSize(new Dimension(500,30)); // beri ruang untuk lblProses
        panelGlass6.add(lblProses, 1); // setelah tombol Keluar, sebelum jLabel1
        panelGlass6.revalidate();

        timerProses = new javax.swing.Timer(400, e -> {
            tikProses = (tikProses + 1) % 4;
            StringBuilder titik = new StringBuilder();
            for(int i=0;i<tikProses;i++){
                titik.append('.');
            }
            lblProses.setText("Memuat data BPJS ("+lajurSelesai+"/"+TOTAL_LAJUR+") "+titik);
        });
        timerProses.setInitialDelay(0);

        // Pengaman: kalau server BPJS menerima koneksi tapi tidak merespons
        // (hang), lajur tidak akan pernah "selesai". Setelah batas waktu,
        // hentikan indikator supaya user tidak menunggu selamanya.
        timerBatasWaktu = new javax.swing.Timer(BATAS_WAKTU_MUAT_DETIK*1000, e -> {
            if(lajurSelesai < totalLajurDitunggu){
                adaGangguanKoneksi = true;
                hentikanIndikatorProses("Sebagian data belum termuat - jaringan lambat/terganggu",
                        new java.awt.Color(200,120,0));
            }
        });
        timerBatasWaktu.setRepeats(false);
    }

    private void mulaiIndikatorProses(){
        lajurSelesai = 0;
        tikProses = 0;
        totalLajurDitunggu = TOTAL_LAJUR;
        adaGangguanKoneksi = false;
        sudahLaporGangguan = false;
        lblProses.setForeground(new java.awt.Color(0,102,204));
        lblProses.setText("Memuat data BPJS (0/"+TOTAL_LAJUR+")");
        timerProses.start();
        timerBatasWaktu.restart();
    }

    private void hentikanIndikatorProses(String pesan, java.awt.Color warna){
        timerProses.stop();
        timerBatasWaktu.stop();
        lblProses.setForeground(warna);
        lblProses.setText(pesan);
    }

    /** Dipanggil dari done() tiap lajur (selalu di EDT). */
    private void tandaiLajurSelesai(){
        lajurSelesai++;
        if(lajurSelesai >= totalLajurDitunggu){
            if(adaGangguanKoneksi){
                hentikanIndikatorProses(
                        "Sebagian data gagal dimuat - periksa koneksi BPJS/internet",
                        new java.awt.Color(200,0,0));
                laporGangguanKoneksiSekali();
            }else{
                hentikanIndikatorProses("Selesai - semua data BPJS dimuat", new java.awt.Color(0,140,0));
                javax.swing.Timer bersih = new javax.swing.Timer(6000, e -> lblProses.setText(" "));
                bersih.setRepeats(false);
                bersih.start();
            }
        }
    }

    /** Catat kalau exception-nya bau masalah jaringan (bukan "data tidak ada"). */
    private void catatGangguanKoneksi(Throwable ex){
        String s = String.valueOf(ex);
        if(s.contains("UnknownHostException") || s.contains("ConnectException")
           || s.contains("SocketTimeoutException") || s.contains("ConnectTimeoutException")
           || s.contains("NoRouteToHostException") || s.contains("SocketException")
           || s.contains("timed out") || s.contains("Connection refused")
           || s.contains("Read timed out") || s.contains("HttpHostConnectException")){
            adaGangguanKoneksi = true;
        }
    }

    /** Satu notifikasi saja walau beberapa lajur gagal. */
    private void laporGangguanKoneksiSekali(){
        if(sudahLaporGangguan){
            return;
        }
        sudahLaporGangguan = true;
        JOptionPane.showMessageDialog(rootPane,
            "Koneksi ke server BPJS / internet terganggu.\n\n"
          + "Sebagian data (status peserta, riwayat rujukan, history, finger)\n"
          + "mungkin tidak tampil atau tidak lengkap. Data surat kontrol & SPRI\n"
          + "dari database lokal tetap ditampilkan.\n\n"
          + "Silakan coba lagi (tutup lalu buka ulang) setelah jaringan pulih.");
    }

    /** Probe cepat: apakah host API BPJS bisa dijangkau? (timeout 4 detik) */
    private boolean bpjsTerjangkau(){
        try {
            java.net.URL u = new java.net.URL(link);
            int port = u.getPort() == -1 ? (u.getDefaultPort() == -1 ? 443 : u.getDefaultPort()) : u.getPort();
            try (java.net.Socket s = new java.net.Socket()) {
                s.connect(new java.net.InetSocketAddress(u.getHost(), port), 4000);
            }
            return true;
        } catch (Exception e) {
            System.out.println("Probe BPJS gagal : "+e);
            return false;
        }
    }

    /**
     * Memperbesar tiap seksi pada kolom kanan (Status Finger, Riwayat Rujukan
     * VClaim, History Pelayanan, Surat Kontrol, dan Surat Perintah Rawat Inap)
     * lalu membungkus seluruh kolom dengan scroll vertikal supaya isinya
     * mudah dibaca user walau totalnya lebih tinggi dari layar.
     */
    private void aturTampilanPanelKanan() {
        final int LEBAR_KANAN = 1000;   // lebar area kanan
        final int TINGGI_SEKSI = 330;   // tinggi tiap tabel/seksi
        final int TINGGI_STATUS = 150;  // tinggi panel status finger

        // batalkan preferredSize bawaan [1000,12] agar BoxLayout menghitung
        // ulang dari isi masing-masing seksi
        panelBiasa3.setPreferredSize(null);
        panelBiasa3.setMinimumSize(null);
        panelBiasa3.setMaximumSize(null);

        panelStatusFinger.setAlignmentX(0f);
        panelStatusFinger.setPreferredSize(new Dimension(LEBAR_KANAN, TINGGI_STATUS));
        panelStatusFinger.setMinimumSize(new Dimension(300, TINGGI_STATUS));
        panelStatusFinger.setMaximumSize(new Dimension(Integer.MAX_VALUE, TINGGI_STATUS));

        widget.PanelBiasa[] seksi = { panelRiwayat, panelHistory, panelSukon, panelSPRI };
        for (widget.PanelBiasa p : seksi) {
            p.setAlignmentX(0f);
            p.setPreferredSize(new Dimension(LEBAR_KANAN, TINGGI_SEKSI));
            p.setMinimumSize(new Dimension(300, TINGGI_SEKSI));
            p.setMaximumSize(new Dimension(Integer.MAX_VALUE, TINGGI_SEKSI));
        }

        // pindahkan kolom kanan ke dalam scroll pane vertikal
        panelBiasa1.remove(panelBiasa3);

        widget.ScrollPane scrollKanan = new widget.ScrollPane();
        scrollKanan.setName("scrollKanan");
        scrollKanan.setViewportView(panelBiasa3);
        scrollKanan.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollKanan.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        scrollKanan.getVerticalScrollBar().setUnitIncrement(20);
        scrollKanan.setPreferredSize(new Dimension(LEBAR_KANAN + 20, TINGGI_STATUS));

        panelBiasa1.add(scrollKanan, java.awt.BorderLayout.LINE_END);
        panelBiasa1.revalidate();
        panelBiasa1.repaint();

        // Scroll pane bawaan tiap tabel "menelan" event roda mouse, sehingga
        // scrollKanan tidak ikut bergulir saat kursor berada di atas tabel.
        // Teruskan event ke scrollKanan bila tabel di dalam sudah mentok.
        for (widget.ScrollPane dalam : new widget.ScrollPane[]{ Scroll1, Scroll2, Scroll3, Scroll4 }) {
            teruskanRodaKeScrollLuar(dalam, scrollKanan);
        }
    }

    /**
     * Mengganti penanganan roda mouse pada scroll pane bagian dalam: selama
     * tabel di dalamnya masih bisa digulir ke arah roda, gulir tabel itu;
     * begitu mentok (atas/bawah), teruskan ke scroll pane luar.
     */
    private void teruskanRodaKeScrollLuar(final javax.swing.JScrollPane dalam, final javax.swing.JScrollPane luar) {
        for (java.awt.event.MouseWheelListener l : dalam.getMouseWheelListeners()) {
            dalam.removeMouseWheelListener(l);
        }
        dalam.addMouseWheelListener(new java.awt.event.MouseWheelListener() {
            @Override public void mouseWheelMoved(java.awt.event.MouseWheelEvent e) {
                if (e.getScrollType() != java.awt.event.MouseWheelEvent.WHEEL_UNIT_SCROLL) {
                    luar.dispatchEvent(e);
                    return;
                }
                javax.swing.JScrollBar bar = e.isShiftDown()
                        ? dalam.getHorizontalScrollBar() : dalam.getVerticalScrollBar();
                int rot = e.getWheelRotation();
                int maksGulir = bar.getMaximum() - bar.getVisibleAmount();
                boolean bisaDalam = maksGulir > 0
                        && ((rot < 0 && bar.getValue() > bar.getMinimum())
                         || (rot > 0 && bar.getValue() < maksGulir));
                if (bisaDalam) {
                    bar.setValue(bar.getValue() + e.getUnitsToScroll() * bar.getUnitIncrement());
                } else {
                    javax.swing.JScrollBar barLuar = luar.getVerticalScrollBar();
                    barLuar.setValue(barLuar.getValue() + e.getUnitsToScroll() * barLuar.getUnitIncrement());
                }
            }
        });
    }



    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        internalFrame1 = new widget.InternalFrame();
        panelBiasa1 = new widget.PanelBiasa();
        panelBiasa2 = new widget.PanelBiasa();
        panelStatus = new widget.PanelBiasa();
        labelStatus = new javax.swing.JLabel();
        panelBiasa7 = new widget.PanelBiasa();
        Scroll = new widget.ScrollPane();
        tbKamar = new widget.Table();
        panelBiasa3 = new widget.PanelBiasa();
        panelStatusFinger = new widget.PanelBiasa();
        labelStatusFinger = new javax.swing.JLabel();
        panelRiwayat = new widget.PanelBiasa();
        Scroll2 = new widget.ScrollPane();
        tbRiwayat = new widget.Table();
        panelHistory = new widget.PanelBiasa();
        Scroll1 = new widget.ScrollPane();
        tbHistory = new widget.Table();
        panelGlass7 = new widget.panelisi();
        jLabel19 = new widget.Label();
        DTPCari1 = new widget.Tanggal();
        jLabel21 = new widget.Label();
        DTPCari2 = new widget.Tanggal();
        BtnCari = new widget.Button();
        jLabel17 = new widget.Label();
        panelSukon = new widget.PanelBiasa();
        Scroll3 = new widget.ScrollPane();
        tbSuratKontrol = new widget.Table();
        panelGlass8 = new widget.panelisi();
        jLabel20 = new widget.Label();
        DTPCari3 = new widget.Tanggal();
        jLabel22 = new widget.Label();
        DTPCari4 = new widget.Tanggal();
        BtnCari1 = new widget.Button();
        jLabel18 = new widget.Label();
        panelSPRI = new widget.PanelBiasa();
        Scroll4 = new widget.ScrollPane();
        tbSPRI = new widget.Table();
        panelGlass9 = new widget.panelisi();
        jLabel23 = new widget.Label();
        DTPCari5 = new widget.Tanggal();
        jLabel24 = new widget.Label();
        DTPCari6 = new widget.Tanggal();
        BtnCari2 = new widget.Button();
        jLabel25 = new widget.Label();
        panelGlass6 = new widget.panelisi();
        BtnKeluar = new widget.Button();
        jLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setIconImage(null);
        setIconImages(null);
        setUndecorated(true);
        setResizable(false);

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Cek Kepesertaan BPJS ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        panelBiasa1.setName("panelBiasa1"); // NOI18N
        panelBiasa1.setLayout(new java.awt.BorderLayout());

        panelBiasa2.setName("panelBiasa2"); // NOI18N
        panelBiasa2.setLayout(new java.awt.BorderLayout());

        panelStatus.setBackground(new java.awt.Color(0, 0, 0));
        panelStatus.setToolTipText("");
        panelStatus.setName("panelStatus"); // NOI18N
        panelStatus.setPreferredSize(new java.awt.Dimension(195, 150));
        panelStatus.setWarnaAtas(new java.awt.Color(0, 0, 0));
        panelStatus.setWarnaBawah(new java.awt.Color(0, 0, 0));
        panelStatus.setLayout(new java.awt.BorderLayout());

        labelStatus.setBackground(new java.awt.Color(255, 255, 255));
        labelStatus.setFont(new java.awt.Font("Tahoma", 1, 60)); // NOI18N
        labelStatus.setForeground(new java.awt.Color(255, 255, 255));
        labelStatus.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelStatus.setText("Status");
        labelStatus.setName("labelStatus"); // NOI18N
        labelStatus.setPreferredSize(new java.awt.Dimension(193, 150));
        panelStatus.add(labelStatus, java.awt.BorderLayout.CENTER);

        panelBiasa2.add(panelStatus, java.awt.BorderLayout.PAGE_START);

        panelBiasa7.setName("panelBiasa7"); // NOI18N
        panelBiasa7.setLayout(new java.awt.BorderLayout());

        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);

        tbKamar.setAutoCreateRowSorter(true);
        tbKamar.setToolTipText("");
        tbKamar.setName("tbKamar"); // NOI18N
        Scroll.setViewportView(tbKamar);

        panelBiasa7.add(Scroll, java.awt.BorderLayout.CENTER);

        panelBiasa2.add(panelBiasa7, java.awt.BorderLayout.CENTER);

        panelBiasa1.add(panelBiasa2, java.awt.BorderLayout.CENTER);

        panelBiasa3.setName("panelBiasa3"); // NOI18N
        panelBiasa3.setPreferredSize(new java.awt.Dimension(1000, 12));
        panelBiasa3.setLayout(new javax.swing.BoxLayout(panelBiasa3, javax.swing.BoxLayout.PAGE_AXIS));

        panelStatusFinger.setBackground(new java.awt.Color(0, 0, 0));
        panelStatusFinger.setToolTipText("");
        panelStatusFinger.setName("panelStatusFinger"); // NOI18N
        panelStatusFinger.setPreferredSize(new java.awt.Dimension(195, 150));
        panelStatusFinger.setWarnaAtas(new java.awt.Color(0, 0, 0));
        panelStatusFinger.setWarnaBawah(new java.awt.Color(0, 0, 0));
        panelStatusFinger.setLayout(new java.awt.BorderLayout());

        labelStatusFinger.setBackground(new java.awt.Color(255, 255, 255));
        labelStatusFinger.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        labelStatusFinger.setForeground(new java.awt.Color(255, 255, 255));
        labelStatusFinger.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelStatusFinger.setText("Status Finger");
        labelStatusFinger.setName("labelStatusFinger"); // NOI18N
        labelStatusFinger.setPreferredSize(new java.awt.Dimension(193, 150));
        panelStatusFinger.add(labelStatusFinger, java.awt.BorderLayout.CENTER);

        panelBiasa3.add(panelStatusFinger);

        panelRiwayat.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "::[ Riwayat Rujukan VClaim ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        panelRiwayat.setName("panelRiwayat"); // NOI18N
        panelRiwayat.setLayout(new java.awt.BorderLayout());

        Scroll2.setName("Scroll2"); // NOI18N
        Scroll2.setOpaque(true);

        tbRiwayat.setAutoCreateRowSorter(true);
        tbRiwayat.setToolTipText("");
        tbRiwayat.setName("tbRiwayat"); // NOI18N
        Scroll2.setViewportView(tbRiwayat);

        panelRiwayat.add(Scroll2, java.awt.BorderLayout.CENTER);

        panelBiasa3.add(panelRiwayat);

        panelHistory.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "::[ History Pelayanan BPJS ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        panelHistory.setName("panelHistory"); // NOI18N
        panelHistory.setLayout(new java.awt.BorderLayout());

        Scroll1.setName("Scroll1"); // NOI18N
        Scroll1.setOpaque(true);

        tbHistory.setAutoCreateRowSorter(true);
        tbHistory.setToolTipText("");
        tbHistory.setName("tbHistory"); // NOI18N
        Scroll1.setViewportView(tbHistory);

        panelHistory.add(Scroll1, java.awt.BorderLayout.CENTER);

        panelGlass7.setName("panelGlass7"); // NOI18N
        panelGlass7.setPreferredSize(new java.awt.Dimension(44, 40));
        panelGlass7.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel19.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel19.setText("Periode :");
        jLabel19.setName("jLabel19"); // NOI18N
        jLabel19.setPreferredSize(new java.awt.Dimension(50, 23));
        panelGlass7.add(jLabel19);

        DTPCari1.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "17-04-2025" }));
        DTPCari1.setDisplayFormat("dd-MM-yyyy");
        DTPCari1.setName("DTPCari1"); // NOI18N
        DTPCari1.setOpaque(false);
        DTPCari1.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass7.add(DTPCari1);

        jLabel21.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel21.setText("s.d.");
        jLabel21.setName("jLabel21"); // NOI18N
        jLabel21.setPreferredSize(new java.awt.Dimension(23, 23));
        panelGlass7.add(jLabel21);

        DTPCari2.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "17-04-2025" }));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setName("DTPCari2"); // NOI18N
        DTPCari2.setOpaque(false);
        DTPCari2.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass7.add(DTPCari2);

        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png"))); // NOI18N
        BtnCari.setMnemonic('6');
        BtnCari.setToolTipText("Alt+6");
        BtnCari.setName("BtnCari"); // NOI18N
        BtnCari.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnCari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnCariActionPerformed(evt);
            }
        });
        panelGlass7.add(BtnCari);

        jLabel17.setName("jLabel17"); // NOI18N
        jLabel17.setPreferredSize(new java.awt.Dimension(15, 23));
        panelGlass7.add(jLabel17);

        panelHistory.add(panelGlass7, java.awt.BorderLayout.PAGE_END);

        panelBiasa3.add(panelHistory);

        panelSukon.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "::[ Surat Kontrol ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        panelSukon.setName("panelSukon"); // NOI18N
        panelSukon.setLayout(new java.awt.BorderLayout());

        Scroll3.setName("Scroll3"); // NOI18N
        Scroll3.setOpaque(true);

        tbSuratKontrol.setAutoCreateRowSorter(true);
        tbSuratKontrol.setToolTipText("");
        tbSuratKontrol.setName("tbSuratKontrol"); // NOI18N
        Scroll3.setViewportView(tbSuratKontrol);

        panelSukon.add(Scroll3, java.awt.BorderLayout.CENTER);

        panelGlass8.setName("panelGlass8"); // NOI18N
        panelGlass8.setPreferredSize(new java.awt.Dimension(44, 40));
        panelGlass8.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel20.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel20.setText("Tanggal Kontrol :");
        jLabel20.setName("jLabel20"); // NOI18N
        jLabel20.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass8.add(jLabel20);

        DTPCari3.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari3.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "17-04-2025" }));
        DTPCari3.setDisplayFormat("dd-MM-yyyy");
        DTPCari3.setName("DTPCari3"); // NOI18N
        DTPCari3.setOpaque(false);
        DTPCari3.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass8.add(DTPCari3);

        jLabel22.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel22.setText("s.d.");
        jLabel22.setName("jLabel22"); // NOI18N
        jLabel22.setPreferredSize(new java.awt.Dimension(23, 23));
        panelGlass8.add(jLabel22);

        DTPCari4.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari4.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "17-04-2025" }));
        DTPCari4.setDisplayFormat("dd-MM-yyyy");
        DTPCari4.setName("DTPCari4"); // NOI18N
        DTPCari4.setOpaque(false);
        DTPCari4.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass8.add(DTPCari4);

        BtnCari1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png"))); // NOI18N
        BtnCari1.setMnemonic('6');
        BtnCari1.setToolTipText("Alt+6");
        BtnCari1.setName("BtnCari1"); // NOI18N
        BtnCari1.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnCari1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnCari1ActionPerformed(evt);
            }
        });
        panelGlass8.add(BtnCari1);

        jLabel18.setName("jLabel18"); // NOI18N
        jLabel18.setPreferredSize(new java.awt.Dimension(15, 23));
        panelGlass8.add(jLabel18);

        panelSukon.add(panelGlass8, java.awt.BorderLayout.PAGE_END);

        panelBiasa3.add(panelSukon);

        panelSPRI.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "::[ Surat Perintah Rawat Inap ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        panelSPRI.setName("panelSPRI"); // NOI18N
        panelSPRI.setLayout(new java.awt.BorderLayout());

        Scroll4.setName("Scroll4"); // NOI18N
        Scroll4.setOpaque(true);

        tbSPRI.setAutoCreateRowSorter(true);
        tbSPRI.setToolTipText("");
        tbSPRI.setName("tbSPRI"); // NOI18N
        Scroll4.setViewportView(tbSPRI);

        panelSPRI.add(Scroll4, java.awt.BorderLayout.CENTER);

        panelGlass9.setName("panelGlass9"); // NOI18N
        panelGlass9.setPreferredSize(new java.awt.Dimension(44, 40));
        panelGlass9.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel23.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel23.setText("Tanggal Ranap :");
        jLabel23.setName("jLabel23"); // NOI18N
        jLabel23.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass9.add(jLabel23);

        DTPCari5.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari5.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "17-04-2025" }));
        DTPCari5.setDisplayFormat("dd-MM-yyyy");
        DTPCari5.setName("DTPCari5"); // NOI18N
        DTPCari5.setOpaque(false);
        DTPCari5.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass9.add(DTPCari5);

        jLabel24.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel24.setText("s.d.");
        jLabel24.setName("jLabel24"); // NOI18N
        jLabel24.setPreferredSize(new java.awt.Dimension(23, 23));
        panelGlass9.add(jLabel24);

        DTPCari6.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari6.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "17-04-2025" }));
        DTPCari6.setDisplayFormat("dd-MM-yyyy");
        DTPCari6.setName("DTPCari6"); // NOI18N
        DTPCari6.setOpaque(false);
        DTPCari6.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass9.add(DTPCari6);

        BtnCari2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png"))); // NOI18N
        BtnCari2.setMnemonic('6');
        BtnCari2.setToolTipText("Alt+6");
        BtnCari2.setName("BtnCari2"); // NOI18N
        BtnCari2.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnCari2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnCari2ActionPerformed(evt);
            }
        });
        panelGlass9.add(BtnCari2);

        jLabel25.setName("jLabel25"); // NOI18N
        jLabel25.setPreferredSize(new java.awt.Dimension(15, 23));
        panelGlass9.add(jLabel25);

        panelSPRI.add(panelGlass9, java.awt.BorderLayout.PAGE_END);

        panelBiasa3.add(panelSPRI);

        panelBiasa1.add(panelBiasa3, java.awt.BorderLayout.LINE_END);

        internalFrame1.add(panelBiasa1, java.awt.BorderLayout.CENTER);

        panelGlass6.setName("panelGlass6"); // NOI18N
        panelGlass6.setPreferredSize(new java.awt.Dimension(44, 45));
        panelGlass6.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 5));

        BtnKeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnKeluar.setMnemonic('K');
        BtnKeluar.setText("Keluar");
        BtnKeluar.setToolTipText("Alt+K");
        BtnKeluar.setGlassColor(new java.awt.Color(255, 0, 0));
        BtnKeluar.setName("BtnKeluar"); // NOI18N
        BtnKeluar.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnKeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnKeluarActionPerformed(evt);
            }
        });
        panelGlass6.add(BtnKeluar);

        jLabel1.setFont(new java.awt.Font("Arial Rounded MT Bold", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 204));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("FKTP");
        jLabel1.setName("jLabel1"); // NOI18N
        jLabel1.setPreferredSize(new java.awt.Dimension(800, 30));
        panelGlass6.add(jLabel1);

        internalFrame1.add(panelGlass6, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluarActionPerformed
        dispose();
    }//GEN-LAST:event_BtnKeluarActionPerformed

    @Override
    public void dispose(){
        if(timerProses != null){
            timerProses.stop();
        }
        if(timerBatasWaktu != null){
            timerBatasWaktu.stop();
        }
        super.dispose();
    }

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCariActionPerformed
       history();
    }//GEN-LAST:event_BtnCariActionPerformed

    private void BtnCari1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCari1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnCari1ActionPerformed

    private void BtnCari2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCari2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnCari2ActionPerformed

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            BPJSCekKepesertaan dialog = new BPJSCekKepesertaan(new javax.swing.JFrame(), true);
            dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    System.exit(0);
                }
            });
            dialog.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private widget.Button BtnCari;
    private widget.Button BtnCari1;
    private widget.Button BtnCari2;
    private widget.Button BtnKeluar;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.Tanggal DTPCari3;
    private widget.Tanggal DTPCari4;
    private widget.Tanggal DTPCari5;
    private widget.Tanggal DTPCari6;
    private widget.ScrollPane Scroll;
    private widget.ScrollPane Scroll1;
    private widget.ScrollPane Scroll2;
    private widget.ScrollPane Scroll3;
    private widget.ScrollPane Scroll4;
    private widget.InternalFrame internalFrame1;
    private javax.swing.JLabel jLabel1;
    private widget.Label jLabel17;
    private widget.Label jLabel18;
    private widget.Label jLabel19;
    private widget.Label jLabel20;
    private widget.Label jLabel21;
    private widget.Label jLabel22;
    private widget.Label jLabel23;
    private widget.Label jLabel24;
    private widget.Label jLabel25;
    private javax.swing.JLabel labelStatus;
    private javax.swing.JLabel labelStatusFinger;
    private widget.PanelBiasa panelBiasa1;
    private widget.PanelBiasa panelBiasa2;
    private widget.PanelBiasa panelBiasa3;
    private widget.PanelBiasa panelBiasa7;
    private widget.panelisi panelGlass6;
    private widget.panelisi panelGlass7;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.PanelBiasa panelHistory;
    private widget.PanelBiasa panelRiwayat;
    private widget.PanelBiasa panelSPRI;
    private widget.PanelBiasa panelStatus;
    private widget.PanelBiasa panelStatusFinger;
    private widget.PanelBiasa panelSukon;
    private widget.Table tbHistory;
    private widget.Table tbKamar;
    private widget.Table tbRiwayat;
    private widget.Table tbSPRI;
    private widget.Table tbSuratKontrol;
    // End of variables declaration//GEN-END:variables

    /**
     * Menu klik kanan pada tabel data peserta untuk menyalin identitas pasien
     * dengan format siap kirim ke BPJS. Bisa juga lewat tombol Ctrl+C.
     */
    private void initPopupSalinPeserta() {
        JMenuItem menuSalin = new JMenuItem("Copy Data Peserta");
        menuSalin.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/copy.png")));
        menuSalin.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK));
        menuSalin.addActionListener(e -> salinDataPeserta());

        JPopupMenu popupSalin = new JPopupMenu();
        popupSalin.add(menuSalin);

        tbKamar.setComponentPopupMenu(popupSalin);
        Scroll.setComponentPopupMenu(popupSalin);

        tbKamar.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
               .put(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK), "salinDataPeserta");
        tbKamar.getActionMap().put("salinDataPeserta", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                salinDataPeserta();
            }
        });
    }

    /**
     * Mengambil nilai pada kolom kedua tabel peserta berdasarkan label di kolom
     * pertama, sekaligus membuang tanda titik dua di depan nilai.
     */
    private String nilaiPeserta(String label) {
        for (int i = 0; i < tabMode.getRowCount(); i++) {
            Object judul = tabMode.getValueAt(i, 0);
            if (judul != null && judul.toString().trim().equalsIgnoreCase(label)) {
                Object isi = tabMode.getValueAt(i, 1);
                String nilai = (isi == null) ? "" : isi.toString().trim();
                if (nilai.startsWith(":")) {
                    nilai = nilai.substring(1).trim();
                }
                return nilai.equalsIgnoreCase("null") ? "" : nilai;
            }
        }
        return "";
    }

    private void salinDataPeserta() {
        if (tabMode.getRowCount() == 0) {
            JOptionPane.showMessageDialog(rootPane, "Maaf, data peserta masih kosong...!!!");
            return;
        }

        String data = "Nama : " + nilaiPeserta("Nama") + "\n"
                    + "NIK : " + nilaiPeserta("NIK") + "\n"
                    + "Nomor kartu : " + nilaiPeserta("Nomor Kartu") + "\n"
                    + "Nomor telp : " + nilaiPeserta("Nomor Telp");

        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(data), null);
        JOptionPane.showMessageDialog(rootPane, "Data peserta berhasil disalin :\n\n" + data);
    }

    private void tampil() {
        try {
            Valid.tabelKosong(tabMode);
            cekViaBPJSKartu.tampil(noPeserta.trim());
            if(cekViaBPJSKartu.informasi.equals("OK")){
                tabMode.addRow(new Object[]{
                    "Nama",": "+cekViaBPJSKartu.nama
                });
                tabMode.addRow(new Object[]{
                    "NIK",": "+cekViaBPJSKartu.nik
                });
                tabMode.addRow(new Object[]{
                    "Nomor Kartu",": "+cekViaBPJSKartu.noKartu
                });
                tabMode.addRow(new Object[]{
                    "Nomor MR",": "+cekViaBPJSKartu.mrnoMR
                });
                tabMode.addRow(new Object[]{
                    "Nomor Telp",": "+cekViaBPJSKartu.mrnoTelepon
                });
                tabMode.addRow(new Object[]{
                    "Pisa",": "+cekViaBPJSKartu.pisa
                });
                tabMode.addRow(new Object[]{
                    "Jenis Kelamin",": "+cekViaBPJSKartu.sex.replaceAll("L","Laki-Laki").replaceAll("P","Perempuan")
                });
                tabMode.addRow(new Object[]{
                    "Status Peserta",":"
                });
                tabMode.addRow(new Object[]{
                    "       Keterangan",": "+cekViaBPJSKartu.statusPesertaketerangan
                });
                tabMode.addRow(new Object[]{
                    "       Kode",": "+cekViaBPJSKartu.statusPesertakode
                });
                tabMode.addRow(new Object[]{
                    "Jenis Peserta",":"
                });
                tabMode.addRow(new Object[]{
                    "       Kode Jenis Peserta",": "+cekViaBPJSKartu.jenisPesertakode
                });
                tabMode.addRow(new Object[]{
                    "       Nama Jenis Peserta",": "+cekViaBPJSKartu.jenisPesertaketerangan
                });            
                tabMode.addRow(new Object[]{
                    "Kelas Tanggungan",":"
                });
                tabMode.addRow(new Object[]{
                    "       Kode Kelas",": "+cekViaBPJSKartu.hakKelaskode
                });
                tabMode.addRow(new Object[]{
                    "       Nama Kelas",": "+cekViaBPJSKartu.hakKelasketerangan
                });
                tabMode.addRow(new Object[]{
                    "Provider Umum",":"
                });
                tabMode.addRow(new Object[]{
                    "       Kode Provider",": "+cekViaBPJSKartu.provUmumkdProvider
                });                
                tabMode.addRow(new Object[]{
                    "       Nama Provider",": "+cekViaBPJSKartu.provUmumnmProvider
                });
                jLabel1.setText("Faskes : " + cekViaBPJSKartu.provUmumnmProvider);
                tabMode.addRow(new Object[]{
                    "Tanggal Cetak Kartu",": "+cekViaBPJSKartu.tglCetakKartu
                });
                tabMode.addRow(new Object[]{
                    "Tanggal Lahir",": "+cekViaBPJSKartu.tglLahir
                });
                tabMode.addRow(new Object[]{
                    "Tanggal TAT",": "+cekViaBPJSKartu.tglTAT
                });
                tabMode.addRow(new Object[]{
                    "Tanggal TMT",": "+cekViaBPJSKartu.tglTMT
                });
                tabMode.addRow(new Object[]{
                    "Umur",":"
                });
                tabMode.addRow(new Object[]{
                    "       Umur Saat Pelayanan",": "+cekViaBPJSKartu.umurumurSaatPelayanan
                });
                tabMode.addRow(new Object[]{
                    "       Umur Sekarang",": "+cekViaBPJSKartu.umurumurSekarang.replaceAll("tahun","Th ").replaceAll("bulan","Bl ").replaceAll("hari","Hr")
                });
                tabMode.addRow(new Object[]{
                    "Informasi",":"
                });
                tabMode.addRow(new Object[]{
                    "       Dinsos",": "+cekViaBPJSKartu.informasidinsos
                });
                tabMode.addRow(new Object[]{
                    "       No.SKTM",": "+cekViaBPJSKartu.informasinoSKTM
                });
                tabMode.addRow(new Object[]{
                    "       Prolanis PRB",": "+cekViaBPJSKartu.informasiprolanisPRB
                });
                tabMode.addRow(new Object[]{
                    "COB",":"
                });
                tabMode.addRow(new Object[]{
                    "       Nama Asuransi",": "+cekViaBPJSKartu.cobnmAsuransi
                });
                tabMode.addRow(new Object[]{
                    "       No Asuransi",": "+cekViaBPJSKartu.cobnoAsuransi
                });
                tabMode.addRow(new Object[]{
                    "       Tanggal TAT",": "+cekViaBPJSKartu.cobtglTAT
                });
                tabMode.addRow(new Object[]{
                    "       Tanggal TMT",": "+cekViaBPJSKartu.cobtglTMT
                });
                
                labelStatus.setText(cekViaBPJSKartu.statusPesertaketerangan);
                MagicHelper.adjustFontSize(labelStatus);
                if(cekViaBPJSKartu.statusPesertaketerangan.startsWith("AKTIF")){
                    panelStatus.setWarnaAtas(new Color(0,153,0));
                    panelStatus.setWarnaBawah(new Color(0,153,0));
                }else{
                    panelStatus.setWarnaAtas(new Color(255,0,0));
                    panelStatus.setWarnaBawah(new Color(255,0,0));
                }
            }else if(adaGangguanKoneksi){
                labelStatus.setText("Jaringan BPJS terganggu");
                MagicHelper.adjustFontSize(labelStatus);
                panelStatus.setWarnaAtas(new Color(110,110,110));
                panelStatus.setWarnaBawah(new Color(110,110,110));
            }else{
                labelStatus.setText("Peserta tidak ditemukan");
                MagicHelper.adjustFontSize(labelStatus);
                panelStatus.setWarnaAtas(new Color(0,0,255));
                panelStatus.setWarnaBawah(new Color(0,0,255));
            }
        } catch (Exception ex) {
            System.out.println("Notifikasi Peserta : "+ex);
            catatGangguanKoneksi(ex);
        }
    }

    public void setNomorPeserta(String setNoPeserta){
        clearAll();

        // Tampilkan indikator loading; form langsung tampil tanpa membeku.
        labelStatus.setText("Memuat...");
        MagicHelper.adjustFontSize(labelStatus);
        labelStatusFinger.setText("Memuat...");
        MagicHelper.adjustFontSize(labelStatusFinger);
        mulaiIndikatorProses();

        final String input = setNoPeserta == null ? "" : setNoPeserta.trim();

        // Resolusi NIK -> No.Kartu dilakukan di background (1 request), lalu
        // seluruh seksi dimuat paralel.
        new javax.swing.SwingWorker<String,Void>(){
            @Override protected String doInBackground() {
                if(input.length() == 16){
                    if(!bpjsTerjangkau()){
                        adaGangguanKoneksi = true;
                        return "";
                    }
                    cekViaBPJS.tampil(input);
                    System.out.println("Memeriksa berdasarkan NIK");
                    return cekViaBPJS.noKartu;
                }
                System.out.println("Memeriksa berdasarkan No BPJS");
                return input;
            }
            @Override protected void done() {
                try {
                    noPeserta = get();
                } catch (Exception e) {
                    noPeserta = "";
                }
                if(noPeserta == null || noPeserta.trim().isEmpty()){
                    if(adaGangguanKoneksi){
                        labelStatus.setText("Jaringan BPJS terganggu");
                        MagicHelper.adjustFontSize(labelStatus);
                        panelStatus.setWarnaAtas(new Color(110,110,110));
                        panelStatus.setWarnaBawah(new Color(110,110,110));
                        labelStatusFinger.setText("Status Finger");
                        MagicHelper.adjustFontSize(labelStatusFinger);
                        hentikanIndikatorProses("Gagal - jaringan BPJS/internet terganggu",
                                new java.awt.Color(200,0,0));
                        laporGangguanKoneksiSekali();
                        return;
                    }
                    labelStatus.setText("Peserta tidak ditemukan");
                    MagicHelper.adjustFontSize(labelStatus);
                    panelStatus.setWarnaAtas(new Color(0,0,255));
                    panelStatus.setWarnaBawah(new Color(0,0,255));
                    labelStatusFinger.setText("Status Finger");
                    MagicHelper.adjustFontSize(labelStatusFinger);
                    hentikanIndikatorProses("Peserta tidak ditemukan", new java.awt.Color(200,0,0));
                    return;
                }
                muatSeksiAsync();
            }
        }.execute();
    }

    /**
     * Memuat data di background lewat 3 lajur yang berjalan PARALEL, tapi tiap
     * lajur berurutan di dalamnya. Pembagian lajur menghindari balapan field:
     *
     *  Lajur 1 : tampil()                    -> pakai objek cekViaBPJSKartu (ApiBPJS sendiri)
     *  Lajur 2 : cekFinger, riwayat, history -> berbagi api/headers/root/mapper
     *  Lajur 3 : suratKontrol, spri          -> berbagi koneksi/ps/rs + ValidRanap
     *
     * Efeknya total waktu ~= lajur terlama (biasanya lajur 2), bukan jumlah
     * semua request. Kalau server VClaim lambat, hanya lajur itu yang menunggu.
     *
     * Sebelum menembak VClaim, dilakukan probe koneksi cepat. Kalau server BPJS
     * / internet tidak terjangkau, lajur BPJS di-skip (biar tidak menggantung),
     * hanya lajur data lokal (surat kontrol & SPRI) yang tetap jalan, dan user
     * diberi tahu.
     */
    private void muatSeksiAsync(){
        new javax.swing.SwingWorker<Boolean,Void>(){
            @Override protected Boolean doInBackground(){
                return bpjsTerjangkau();
            }
            @Override protected void done(){
                boolean online;
                try {
                    online = get();
                } catch (Exception e) {
                    online = true; // kalau ragu, tetap dicoba
                }

                if(!online){
                    adaGangguanKoneksi = true;
                    totalLajurDitunggu = 1; // hanya lajur data lokal

                    labelStatus.setText("Jaringan BPJS terganggu");
                    MagicHelper.adjustFontSize(labelStatus);
                    panelStatus.setWarnaAtas(new Color(110,110,110));
                    panelStatus.setWarnaBawah(new Color(110,110,110));
                    labelStatusFinger.setText("Jaringan terganggu");
                    MagicHelper.adjustFontSize(labelStatusFinger);
                    jLabel1.setText("Jaringan BPJS terganggu");

                    jalankanLajur(BPJSCekKepesertaan.this::suratKontrol, BPJSCekKepesertaan.this::spri);
                    return;
                }

                totalLajurDitunggu = TOTAL_LAJUR;
                jalankanLajur(BPJSCekKepesertaan.this::tampil);
                jalankanLajur(BPJSCekKepesertaan.this::cekFinger, BPJSCekKepesertaan.this::riwayat, BPJSCekKepesertaan.this::history);
                jalankanLajur(BPJSCekKepesertaan.this::suratKontrol, BPJSCekKepesertaan.this::spri);
            }
        }.execute();
    }

    private void jalankanLajur(final Runnable... tugas){
        new javax.swing.SwingWorker<Void,Void>(){
            @Override protected Void doInBackground(){
                for(Runnable t : tugas){
                    try {
                        t.run();
                    } catch (Exception e) {
                        System.out.println("Notif : "+e);
                    }
                }
                return null;
            }
            @Override protected void done(){
                tandaiLajurSelesai();
            }
        }.execute();
    }
    
    public void setTanggalPelayanan(Date tgl) {
        this.tglPelayanan = tgl;
        this.tglPelayananFormatted = new SimpleDateFormat("yyyy-MM-dd").format(tgl);
        System.out.println("Tanggal pelayanan diformat: " + tglPelayananFormatted);
    }

    
    
    private void clearAll(){
        noPeserta = "";
        labelStatus.setText("Status");
        labelStatusFinger.setText("Status Finger");
        jLabel1.setText("FKTP");
        
        panelStatus.setWarnaAtas(new Color(0,0,0));
        panelStatus.setWarnaBawah(new Color(0,0,0));
        panelStatusFinger.setWarnaAtas(new Color(0,0,0));
        panelStatusFinger.setWarnaBawah(new Color(0,0,0));
    }
    
    private void riwayat(){
        try {
            System.out.println("Memeriksa Riwayat Rujukan VClaim");
            Valid.tabelKosong(tabModeRiwayat);
            headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
	    headers.add("X-Cons-ID",koneksiDB.CONSIDAPIBPJS());
	    utc=String.valueOf(api.GetUTCdatetimeAsString());
	    headers.add("X-Timestamp",utc);
	    headers.add("X-Signature",api.getHmac(utc));
            headers.add("user_key",koneksiDB.USERKEYAPIBPJS());
	    requestEntity = new HttpEntity(headers);
            URL = link+"/Rujukan/List/Peserta/"+noPeserta;	
	    root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.GET, requestEntity, String.class).getBody());
            nameNode = root.path("metaData");
            if(nameNode.path("code").asText().equals("200")){
                response = mapper.readTree(api.Decrypt(root.path("response").asText(),utc)).path("rujukan");
                //response = root.path("response").path("rujukan");
                if(response.isArray()){
                    for(JsonNode list:response){
                        tabModeRiwayat.addRow(new Object[]{
                            list.path("diagnosa").path("kode").asText(),list.path("diagnosa").path("nama").asText(),list.path("noKunjungan").asText(),
                            list.path("poliRujukan").path("kode").asText(),list.path("poliRujukan").path("nama").asText(),list.path("tglKunjungan").asText(),
                            list.path("provPerujuk").path("kode").asText(),list.path("provPerujuk").path("nama").asText(),"FKTP"
                        });
                    }
                }
            }
            
            headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
	    headers.add("X-Cons-ID",koneksiDB.CONSIDAPIBPJS());
	    utc=String.valueOf(api.GetUTCdatetimeAsString());
	    headers.add("X-Timestamp",utc);
	    headers.add("X-Signature",api.getHmac(utc));
            headers.add("user_key",koneksiDB.USERKEYAPIBPJS());
	    requestEntity = new HttpEntity(headers);
            URL = link+"/Rujukan/RS/List/Peserta/"+noPeserta;	
            root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.GET, requestEntity, String.class).getBody());
            nameNode = root.path("metaData");
            if(nameNode.path("code").asText().equals("200")){
                response = mapper.readTree(api.Decrypt(root.path("response").asText(),utc)).path("rujukan");
                //response = root.path("response").path("rujukan");
                if(response.isArray()){
                    for(JsonNode list:response){
                        tabModeRiwayat.addRow(new Object[]{
                            list.path("diagnosa").path("kode").asText(),list.path("diagnosa").path("nama").asText(),list.path("noKunjungan").asText(),
                            list.path("poliRujukan").path("kode").asText(),list.path("poliRujukan").path("nama").asText(),list.path("tglKunjungan").asText(),
                            list.path("provPerujuk").path("kode").asText(),list.path("provPerujuk").path("nama").asText(),"FKTL"
                        });
                    }
                }
            }
        } catch (Exception ex) {
            System.out.println("Notifikasi Peserta : "+ex);
            catatGangguanKoneksi(ex); // dilaporkan sekali di akhir, bukan popup per-method
        }
    }

    private void history(){
        try {
            System.out.println("Memeriksa History Pelayanan BPJS");
            Calendar cal = Calendar.getInstance();
            cal.set(cal.get(Calendar.YEAR),cal.get(Calendar.MONTH)-2,1); // to get previous year add -1
            Date Year = cal.getTime();
            DTPCari1.setDate(Year);
        
            headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
	    headers.add("X-Cons-ID",koneksiDB.CONSIDAPIBPJS());
	    utc=String.valueOf(api.GetUTCdatetimeAsString());
	    headers.add("X-Timestamp",utc);
	    headers.add("X-Signature",api.getHmac(utc));
            headers.add("user_key",koneksiDB.USERKEYAPIBPJS());
	    requestEntity = new HttpEntity(headers);
            URL = link+"/monitoring/HistoriPelayanan/NoKartu/"+noPeserta+"/tglMulai/"+Valid.SetTgl(DTPCari1.getSelectedItem()+"")+"/tglAkhir/"+Valid.SetTgl(DTPCari2.getSelectedItem()+"");	
	    root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.GET, requestEntity, String.class).getBody());
            nameNode = root.path("metaData");
            if(nameNode.path("code").asText().equals("200")){
                Valid.tabelKosong(tabModeHistory);
                response = mapper.readTree(api.Decrypt(root.path("response").asText(),utc)).path("histori");
                //response = root.path("response").path("histori");
                if(response.isArray()){
                    int i=1;
                    for(JsonNode list:response){
                        tabModeHistory.addRow(new Object[]{
                            i+".",list.path("diagnosa").asText(),list.path("jnsPelayanan").asText().replaceAll("1","Rawat Inap").replaceAll("2","Rawat Jalan"),
                            list.path("kelasRawat").asText(),list.path("namaPeserta").asText(),list.path("noKartu").asText(),list.path("noSep").asText(),
                            list.path("noRujukan").asText(),list.path("poli").asText(),list.path("ppkPelayanan").asText(),list.path("tglPlgSep").asText(),
                            list.path("tglSep").asText()
                        });    
                        i++;
                    }
                }        
            }  
        } catch (Exception ex) {
            System.out.println("Notifikasi Peserta : "+ex);
            catatGangguanKoneksi(ex); // dilaporkan sekali di akhir, bukan popup per-method
        }
    }
    
    private String cekStatusFinger() {
        try {
            headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("x-cons-id",koneksiDB.CONSIDAPIMOBILEJKN());
            utc=String.valueOf(api.GetUTCdatetimeAsString());
            headers.add("x-timestamp",utc);
            headers.add("x-signature",api.getHmac(utc));
            headers.add("user_key",koneksiDB.USERKEYAPIMOBILEJKN());
            requestEntity = new HttpEntity(headers);
            URL = koneksiDB.URLAPIMOBILEJKN()+"/ref/pasien/fp/identitas/noka/noidentitas/"+noPeserta;
            root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.GET, requestEntity, String.class).getBody());
            nameNode = root.path("metadata");
            System.out.println("URL : "+URL);
            System.out.println("JSON : "+nameNode);
            if(nameNode.path("code").asText().equals("1")){
                response = mapper.readTree(api.Decrypt(root.path("response").asText(),utc));
                return response.path("daftarfp").asText().equals("0") ? "Anak" : "Dewasa";
            }else{
                return "-";
            }
        } catch (Exception ex) {
            System.out.println("Notifikasi : "+ex);
            if(ex.toString().contains("UnknownHostException")){
                JOptionPane.showMessageDialog(rootPane,"Koneksi ke server BPJS terputus...!");
            }
            return "-";
        }
    }
    
    private void cekFinger(){
        try {
            headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            headers.add("X-Cons-ID", koneksiDB.CONSIDAPIBPJS());
            utc = String.valueOf(api.GetUTCdatetimeAsString());
            headers.add("X-Timestamp", utc);
            headers.add("X-Signature", api.getHmac(utc));
            headers.add("user_key", koneksiDB.USERKEYAPIBPJS());

            //URL = link + "/SEP/FingerPrint/Peserta/" + noPeserta + "/TglPelayanan/" + new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            
            URL = link + "/SEP/FingerPrint/Peserta/" + noPeserta + "/TglPelayanan/" + tglPelayananFormatted;
            
            requestEntity = new HttpEntity(headers);

            root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.GET, requestEntity, String.class).getBody());
            nameNode = root.path("metaData");
            System.out.println("code : " + nameNode.path("code").asText());

            if(nameNode.path("code").asText().equals("200")){
                response = mapper.readTree(api.Decrypt(root.path("response").asText(), utc));
                String status = response.path("status").asText();
                labelStatusFinger.setText(status);
                MagicHelper.adjustFontSize(labelStatusFinger);

                if(status.toLowerCase().contains("belum")){
                    panelStatusFinger.setWarnaAtas(new Color(255, 0, 0));
                    panelStatusFinger.setWarnaBawah(new Color(255, 0, 0));
                } else {
                    panelStatusFinger.setWarnaAtas(new Color(0, 153, 0));
                    panelStatusFinger.setWarnaBawah(new Color(0, 153, 0));
                }
            }
        } catch (Exception ex) {
            System.out.println("Notifikasi Bridging : " + ex);
            catatGangguanKoneksi(ex);
            if(!adaGangguanKoneksi){
                labelStatusFinger.setText("Pasien tidak ditemukan :(");
                MagicHelper.adjustFontSize(labelStatusFinger);
                panelStatusFinger.setWarnaAtas(new Color(0, 0, 0));
                panelStatusFinger.setWarnaBawah(new Color(0, 0, 0));
            }else{
                labelStatusFinger.setText("Jaringan terganggu");
                MagicHelper.adjustFontSize(labelStatusFinger);
                panelStatusFinger.setWarnaAtas(new Color(110, 110, 110));
                panelStatusFinger.setWarnaBawah(new Color(110, 110, 110));
            }
        }
    }

    private void suratKontrol(){
        Date hariIni = new Date();
        Calendar kalender = Calendar.getInstance();
        kalender.setTime(new Date());
        kalender.add(Calendar.DAY_OF_MONTH, 30); // tambah 30 hari
        
        DTPCari3.setDate(hariIni);
        DTPCari4.setDate(kalender.getTime());
        
        Valid.tabelKosong(tabModeSuratKontrol);
        try {
            ps=koneksi.prepareStatement(
                "select bridging_sep.no_rawat,bridging_sep.no_sep,bridging_sep.no_kartu,bridging_sep.nomr,bridging_sep.nama_pasien,bridging_sep.tanggal_lahir,"+
                "bridging_sep.jkel,bridging_sep.diagawal,bridging_sep.nmdiagnosaawal,bridging_surat_kontrol_bpjs.tgl_surat,bridging_surat_kontrol_bpjs.no_surat,"+
                "bridging_surat_kontrol_bpjs.tgl_rencana,bridging_surat_kontrol_bpjs.kd_dokter_bpjs,bridging_surat_kontrol_bpjs.nm_dokter_bpjs,"+
                "bridging_surat_kontrol_bpjs.kd_poli_bpjs,bridging_surat_kontrol_bpjs.nm_poli_bpjs from bridging_sep inner join bridging_surat_kontrol_bpjs "+
                "on bridging_surat_kontrol_bpjs.no_sep=bridging_sep.no_sep where bridging_surat_kontrol_bpjs.tgl_rencana between ? and ? and bridging_sep.no_kartu = ?"+
                "order by bridging_surat_kontrol_bpjs.tgl_rencana");
            try {
                ps.setString(1,ValidRanap.SetTgl(DTPCari3.getSelectedItem()+""));
                ps.setString(2,ValidRanap.SetTgl(DTPCari4.getSelectedItem()+""));
                ps.setString(3,noPeserta);

                rs=ps.executeQuery();
                while(rs.next()){
                    tabModeSuratKontrol.addRow(new Object[]{
                        rs.getString("no_rawat"),rs.getString("no_sep"),rs.getString("no_kartu"),rs.getString("nomr"),rs.getString("nama_pasien"),
                        rs.getString("tanggal_lahir"),rs.getString("jkel"),rs.getString("nmdiagnosaawal"),rs.getString("tgl_surat"),rs.getString("no_surat"),
                        rs.getString("tgl_rencana"),rs.getString("kd_dokter_bpjs"),rs.getString("nm_dokter_bpjs"),rs.getString("kd_poli_bpjs"),rs.getString("nm_poli_bpjs")
                    });                    
                }
            } catch (Exception e) {
                System.out.println("Notif : "+e);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
        } catch (Exception e) {
            System.out.println("Notif : "+e);
        } 
    }
    
    private void spri(){
        Date hariIni = new Date();
        Calendar kalender = Calendar.getInstance();
        kalender.setTime(new Date());
        kalender.add(Calendar.DAY_OF_MONTH, 30); // tambah 30 hari
        
        DTPCari5.setDate(hariIni);
        DTPCari6.setDate(kalender.getTime());
        
        Valid.tabelKosong(tabModeSPRI);
        try {
            ps=koneksi.prepareStatement(
                "select bridging_surat_pri_bpjs.no_rawat,bridging_surat_pri_bpjs.no_kartu,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.tgl_lahir,"+
                "pasien.jk,bridging_surat_pri_bpjs.diagnosa,bridging_surat_pri_bpjs.tgl_surat,bridging_surat_pri_bpjs.no_surat,"+
                "bridging_surat_pri_bpjs.tgl_rencana,bridging_surat_pri_bpjs.kd_dokter_bpjs,bridging_surat_pri_bpjs.nm_dokter_bpjs,"+
                "bridging_surat_pri_bpjs.kd_poli_bpjs,bridging_surat_pri_bpjs.nm_poli_bpjs,bridging_surat_pri_bpjs.no_sep from reg_periksa inner join bridging_surat_pri_bpjs "+
                "on bridging_surat_pri_bpjs.no_rawat=reg_periksa.no_rawat inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                "where bridging_surat_pri_bpjs.tgl_rencana between ? and ? and bridging_surat_pri_bpjs.no_kartu = ?"+
                "order by bridging_surat_pri_bpjs.tgl_rencana");
            try {
                ps.setString(1,ValidRanap.SetTgl(DTPCari5.getSelectedItem()+""));
                ps.setString(2,ValidRanap.SetTgl(DTPCari6.getSelectedItem()+""));
                ps.setString(3,noPeserta);

                rs=ps.executeQuery();
                while(rs.next()){
                    tabModeSPRI.addRow(new Object[]{
                        rs.getString("no_rawat"),rs.getString("no_kartu"),rs.getString("no_rkm_medis"),rs.getString("nm_pasien"),
                        rs.getString("tgl_lahir"),rs.getString("jk"),rs.getString("diagnosa"),rs.getString("tgl_surat"),rs.getString("no_surat"),
                        rs.getString("tgl_rencana"),rs.getString("kd_dokter_bpjs"),rs.getString("nm_dokter_bpjs"),rs.getString("kd_poli_bpjs"),
                        rs.getString("nm_poli_bpjs"),rs.getString("no_sep")
                    });                    
                }
            } catch (Exception e) {
                System.out.println("Notif : "+e);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
        }catch (Exception e) {
            System.out.println("Notif : "+e);
        } 

       
    }
}
