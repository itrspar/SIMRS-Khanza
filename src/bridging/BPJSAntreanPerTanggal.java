
/*
 * Kontribusi Oleh Ferry Ardiansyah - RSIAP 3326051
 *
 * Created on May 22, 2010, 11:58:21 PM
 */

package bridging;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fungsi.WarnaTable;
import fungsi.akses;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import java.awt.Desktop;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.RowSorter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableModel;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

/**
 *
 * @author dosen
 */
public final class BPJSAntreanPerTanggal extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private validasi Valid=new validasi();
    private Connection koneksi=koneksiDB.condb();
    private sekuel Sequel=new sekuel();
    private PreparedStatement ps,ps2;
    private ResultSet rs,rs2;    
    private int i=0,tot_belum=0,tot_selesai=0,jkn_capaian_angka=0,mjkn_capaian_angka=0;
    private double jkn_capaian,mjkn_capaian,jkn_belum,jkn_selesai,mjkn_belum,mjkn_selesai,umum_belum,umum_selesai,sep;
    private ApiMobileJKN api=new ApiMobileJKN();
    private String URL="",link="",utc="",requestJson="",datajam="",datajam2="",kodebooking="",data="",
              nol_jam = "",nol_menit = "",nol_detik = "",jam="",menit="",detik="",hari="",norujukan="",status="1",noresep="",jensiracikan="",
              kodepoli="",kodedokter="",kodebpjs=Sequel.cariIsi("select password_asuransi.kd_pj from password_asuransi");
    private HttpHeaders headers;
    private HttpEntity requestEntity;
    private ObjectMapper mapper = new ObjectMapper().configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
    private JsonNode root;
    private JsonNode nameNode;
    private JsonNode response;
    private  SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private  SimpleDateFormat tanggalFormat = new SimpleDateFormat("yyyy-MM-dd");
    private  Date parsedDate;
    private  Date date = new Date();  
	private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;

    /** Creates new form DlgJnsPerawatanRalan
     * @param parent
     * @param modal */
    public BPJSAntreanPerTanggal(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        this.setLocation(8,1);
        setSize(920,720);

        tabMode=new DefaultTableModel(null,new Object[]{
                "Kode Booking","Tanggal","Kode Poli","Kode Dokter","Jam Praktek","NIK","Noka","No. HP","RM","Jenis Kunjungan","No. Ref","Sumber Data","Peserta","No. Antrean","Estimasi Dilayani","Created Time","Status"
            }){
             @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbJnsPerawatan.setModel(tabMode);

        tbJnsPerawatan.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbJnsPerawatan.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 17; i++) {
            TableColumn column = tbJnsPerawatan.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(110);
            }else if(i==1){
                column.setPreferredWidth(70);
            }else if(i==2){
                column.setPreferredWidth(70);
            }else if(i==3){
                column.setPreferredWidth(83);
            }else if(i==4){
                column.setPreferredWidth(90);
            }else if(i==5){
                column.setPreferredWidth(120);
            }else if(i==6){
                column.setPreferredWidth(100);
            }else if(i==7){
                column.setPreferredWidth(100);
            }else if(i==8){
                column.setPreferredWidth(60);
            }else if(i==9){
                column.setPreferredWidth(100);
            }else if(i==10){
                column.setPreferredWidth(140);
            }else if(i==11){
                column.setPreferredWidth(100);
            }else if(i==12){
                column.setPreferredWidth(70);
            }else if(i==13){
                column.setPreferredWidth(70);
            }else if(i==14){
                column.setPreferredWidth(120);
            }else if(i==15){
                column.setPreferredWidth(120);
            }else if(i==15){
                column.setPreferredWidth(90);
            }
        }
        tbJnsPerawatan.setDefaultRenderer(Object.class, new WarnaTable());
        
        try {
            link=koneksiDB.URLAPIMOBILEJKN();
        } catch (Exception e) {
            System.out.println("E : "+e);
        }
    }

    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPopupMenu1 = new javax.swing.JPopupMenu();
        MnCekKodeBooking = new javax.swing.JMenuItem();
        MnKirimUlangMJKN = new javax.swing.JMenuItem();
        MnKirimUlangJKN = new javax.swing.JMenuItem();
        MnKirimTaskIdPilih = new javax.swing.JMenuItem();
        MnKirimTaskIdSemua = new javax.swing.JMenuItem();
        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbJnsPerawatan = new widget.Table();
        jPanel2 = new javax.swing.JPanel();
        panelGlass9 = new widget.panelisi();
        jLabel12 = new widget.Label();
        MJknBelum = new widget.Label();
        MJknCapaian = new widget.Label();
        jLabel13 = new widget.Label();
        MJknSelesai = new widget.Label();
        jLabel19 = new widget.Label();
        DTPCari1 = new widget.Tanggal();
        jLabel21 = new widget.Label();
        DTPCari2 = new widget.Tanggal();
        jLabelSD = new widget.Label();
        cmbSumberData = new javax.swing.JComboBox();
        jLabelStatus = new widget.Label();
        cmbStatus = new javax.swing.JComboBox();
        BtnCari = new widget.Button();
        jLabel7 = new widget.Label();
        LCount = new widget.Label();
        BtnPrint = new widget.Button();
        BtnBatal = new widget.Button();
        BtnKeluar1 = new widget.Button();
        panelGlass8 = new widget.panelisi();
        jLabel8 = new widget.Label();
        TotBelum = new widget.Label();
        jLabel9 = new widget.Label();
        TotSelesai = new widget.Label();
        jLabel14 = new widget.Label();
        SEPTerbit = new widget.Label();
        jLabel10 = new widget.Label();
        JknBelum = new widget.Label();
        jLabel11 = new widget.Label();
        JknSelesai = new widget.Label();
        JknCapaian = new widget.Label();
        jLabel15 = new widget.Label();
        NonJKNBelum = new widget.Label();
        jLabel16 = new widget.Label();
        NonJKNSelesai = new widget.Label();

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        MnCekKodeBooking.setBackground(new java.awt.Color(255, 255, 254));
        MnCekKodeBooking.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnCekKodeBooking.setForeground(new java.awt.Color(50, 50, 50));
        MnCekKodeBooking.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnCekKodeBooking.setText("Cek Kode Booking");
        MnCekKodeBooking.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        MnCekKodeBooking.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        MnCekKodeBooking.setName("MnCekKodeBooking"); // NOI18N
        MnCekKodeBooking.setPreferredSize(new java.awt.Dimension(160, 26));
        MnCekKodeBooking.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnCekKodeBookingActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnCekKodeBooking);

        MnKirimUlangMJKN.setBackground(new java.awt.Color(255, 255, 254));
        MnKirimUlangMJKN.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnKirimUlangMJKN.setForeground(new java.awt.Color(50, 50, 50));
        MnKirimUlangMJKN.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnKirimUlangMJKN.setText("Kirim Ulang MJKN");
        MnKirimUlangMJKN.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        MnKirimUlangMJKN.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        MnKirimUlangMJKN.setName("MnKirimUlangMJKN"); // NOI18N
        MnKirimUlangMJKN.setPreferredSize(new java.awt.Dimension(160, 26));
        MnKirimUlangMJKN.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnKirimUlangMJKNActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnKirimUlangMJKN);

        MnKirimUlangJKN.setBackground(new java.awt.Color(255, 255, 254));
        MnKirimUlangJKN.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnKirimUlangJKN.setForeground(new java.awt.Color(50, 50, 50));
        MnKirimUlangJKN.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnKirimUlangJKN.setText("Kirim Ulang JKN");
        MnKirimUlangJKN.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        MnKirimUlangJKN.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        MnKirimUlangJKN.setName("MnKirimUlangJKN"); // NOI18N
        MnKirimUlangJKN.setPreferredSize(new java.awt.Dimension(160, 26));
        MnKirimUlangJKN.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnKirimUlangJKNActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnKirimUlangJKN);

        MnKirimTaskIdPilih.setBackground(new java.awt.Color(255, 255, 254));
        MnKirimTaskIdPilih.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnKirimTaskIdPilih.setForeground(new java.awt.Color(50, 50, 50));
        MnKirimTaskIdPilih.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnKirimTaskIdPilih.setText("Kirim Ulang Task ID (baris dipilih)");
        MnKirimTaskIdPilih.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        MnKirimTaskIdPilih.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        MnKirimTaskIdPilih.setName("MnKirimTaskIdPilih"); // NOI18N
        MnKirimTaskIdPilih.setPreferredSize(new java.awt.Dimension(230, 26));
        MnKirimTaskIdPilih.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnKirimTaskIdPilihActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnKirimTaskIdPilih);

        MnKirimTaskIdSemua.setBackground(new java.awt.Color(255, 255, 254));
        MnKirimTaskIdSemua.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnKirimTaskIdSemua.setForeground(new java.awt.Color(50, 50, 50));
        MnKirimTaskIdSemua.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnKirimTaskIdSemua.setText("Kirim Ulang Task ID (semua tampil)");
        MnKirimTaskIdSemua.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        MnKirimTaskIdSemua.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        MnKirimTaskIdSemua.setName("MnKirimTaskIdSemua"); // NOI18N
        MnKirimTaskIdSemua.setPreferredSize(new java.awt.Dimension(230, 26));
        MnKirimTaskIdSemua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnKirimTaskIdSemuaActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnKirimTaskIdSemua);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Antrean Per Tanggal Mobile JKN ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);

        tbJnsPerawatan.setToolTipText("Silahkan klik untuk memilih data yang mau diedit ataupun dihapus");
        tbJnsPerawatan.setComponentPopupMenu(jPopupMenu1);
        tbJnsPerawatan.setName("tbJnsPerawatan"); // NOI18N
        Scroll.setViewportView(tbJnsPerawatan);

        internalFrame1.add(Scroll, java.awt.BorderLayout.CENTER);

        jPanel2.setName("jPanel2"); // NOI18N
        jPanel2.setOpaque(false);
        jPanel2.setPreferredSize(new java.awt.Dimension(44, 140));
        jPanel2.setLayout(new java.awt.BorderLayout(1, 1));

        panelGlass9.setName("panelGlass9"); // NOI18N
        panelGlass9.setPreferredSize(new java.awt.Dimension(44, 90));
        panelGlass9.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel12.setForeground(new java.awt.Color(0, 153, 0));
        jLabel12.setText("MJKN Belum :");
        jLabel12.setName("jLabel12"); // NOI18N
        jLabel12.setPreferredSize(new java.awt.Dimension(75, 23));
        panelGlass9.add(jLabel12);

        MJknBelum.setForeground(new java.awt.Color(0, 153, 0));
        MJknBelum.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        MJknBelum.setText("0");
        MJknBelum.setName("MJknBelum"); // NOI18N
        MJknBelum.setPreferredSize(new java.awt.Dimension(35, 23));
        panelGlass9.add(MJknBelum);

        MJknCapaian.setForeground(new java.awt.Color(0, 153, 0));
        MJknCapaian.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        MJknCapaian.setText("0");
        MJknCapaian.setName("MJknCapaian"); // NOI18N
        MJknCapaian.setPreferredSize(new java.awt.Dimension(35, 23));
        panelGlass9.add(MJknCapaian);

        jLabel13.setForeground(new java.awt.Color(0, 153, 0));
        jLabel13.setText("MJKN Selesai :");
        jLabel13.setName("jLabel13"); // NOI18N
        jLabel13.setPreferredSize(new java.awt.Dimension(80, 23));
        panelGlass9.add(jLabel13);

        MJknSelesai.setForeground(new java.awt.Color(0, 153, 0));
        MJknSelesai.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        MJknSelesai.setText("0");
        MJknSelesai.setName("MJknSelesai"); // NOI18N
        MJknSelesai.setPreferredSize(new java.awt.Dimension(35, 23));
        panelGlass9.add(MJknSelesai);

        jLabel19.setText("Tanggal :");
        jLabel19.setName("jLabel19"); // NOI18N
        jLabel19.setPreferredSize(new java.awt.Dimension(55, 23));
        panelGlass9.add(jLabel19);

        DTPCari1.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "02-06-2026" }));
        DTPCari1.setDisplayFormat("dd-MM-yyyy");
        DTPCari1.setName("DTPCari1"); // NOI18N
        DTPCari1.setOpaque(false);
        DTPCari1.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass9.add(DTPCari1);

        jLabel21.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel21.setText("s.d.");
        jLabel21.setName("jLabel21"); // NOI18N
        jLabel21.setPreferredSize(new java.awt.Dimension(23, 23));
        panelGlass9.add(jLabel21);

        DTPCari2.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "02-06-2026" }));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setName("DTPCari2"); // NOI18N
        DTPCari2.setOpaque(false);
        DTPCari2.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass9.add(DTPCari2);

        jLabelSD.setText("Sumber Data :");
        jLabelSD.setName("jLabelSD"); // NOI18N
        jLabelSD.setPreferredSize(new java.awt.Dimension(80, 23));
        panelGlass9.add(jLabelSD);

        cmbSumberData.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Semua", "Mobile JKN", "Bridging Antrean" }));
        cmbSumberData.setName("cmbSumberData"); // NOI18N
        cmbSumberData.setPreferredSize(new java.awt.Dimension(140, 23));
        panelGlass9.add(cmbSumberData);

        jLabelStatus.setText("Status :");
        jLabelStatus.setName("jLabelStatus"); // NOI18N
        jLabelStatus.setPreferredSize(new java.awt.Dimension(50, 23));
        panelGlass9.add(jLabelStatus);

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Semua", "Belum dilayani", "Sedang dilayani", "Selesai dilayani", "Batal" }));
        cmbStatus.setName("cmbStatus"); // NOI18N
        cmbStatus.setPreferredSize(new java.awt.Dimension(150, 23));
        panelGlass9.add(cmbStatus);

        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png"))); // NOI18N
        BtnCari.setMnemonic('2');
        BtnCari.setToolTipText("Alt+2");
        BtnCari.setName("BtnCari"); // NOI18N
        BtnCari.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnCari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnCariActionPerformed(evt);
            }
        });
        BtnCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnCariKeyPressed(evt);
            }
        });
        panelGlass9.add(BtnCari);

        jLabel7.setText("Record :");
        jLabel7.setName("jLabel7"); // NOI18N
        jLabel7.setPreferredSize(new java.awt.Dimension(50, 23));
        panelGlass9.add(jLabel7);

        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0");
        LCount.setName("LCount"); // NOI18N
        LCount.setPreferredSize(new java.awt.Dimension(60, 23));
        panelGlass9.add(LCount);

        BtnPrint.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/b_print.png"))); // NOI18N
        BtnPrint.setMnemonic('T');
        BtnPrint.setText("Cetak");
        BtnPrint.setToolTipText("Alt+T");
        BtnPrint.setName("BtnPrint"); // NOI18N
        BtnPrint.setPreferredSize(new java.awt.Dimension(80, 30));
        BtnPrint.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPrintActionPerformed(evt);
            }
        });
        panelGlass9.add(BtnPrint);

        BtnBatal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/pasienbatal.png"))); // NOI18N
        BtnBatal.setMnemonic('H');
        BtnBatal.setText("Batal");
        BtnBatal.setToolTipText("Alt+H");
        BtnBatal.setName("BtnBatal"); // NOI18N
        BtnBatal.setPreferredSize(new java.awt.Dimension(80, 30));
        BtnBatal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnBatalActionPerformed(evt);
            }
        });
        panelGlass9.add(BtnBatal);

        BtnKeluar1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnKeluar1.setMnemonic('K');
        BtnKeluar1.setText("Keluar");
        BtnKeluar1.setToolTipText("Alt+K");
        BtnKeluar1.setName("BtnKeluar1"); // NOI18N
        BtnKeluar1.setPreferredSize(new java.awt.Dimension(80, 30));
        BtnKeluar1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnKeluar1ActionPerformed(evt);
            }
        });
        BtnKeluar1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnKeluar1KeyPressed(evt);
            }
        });
        panelGlass9.add(BtnKeluar1);

        jPanel2.add(panelGlass9, java.awt.BorderLayout.CENTER);

        panelGlass8.setName("panelGlass8"); // NOI18N
        panelGlass8.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass8.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel8.setForeground(new java.awt.Color(255, 153, 0));
        jLabel8.setText("Total Belum :");
        jLabel8.setName("jLabel8"); // NOI18N
        jLabel8.setPreferredSize(new java.awt.Dimension(72, 23));
        panelGlass8.add(jLabel8);

        TotBelum.setForeground(new java.awt.Color(255, 153, 0));
        TotBelum.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        TotBelum.setText("0");
        TotBelum.setName("TotBelum"); // NOI18N
        TotBelum.setPreferredSize(new java.awt.Dimension(35, 23));
        panelGlass8.add(TotBelum);

        jLabel9.setForeground(new java.awt.Color(102, 153, 0));
        jLabel9.setText("Total Selesai :");
        jLabel9.setName("jLabel9"); // NOI18N
        jLabel9.setPreferredSize(new java.awt.Dimension(77, 23));
        panelGlass8.add(jLabel9);

        TotSelesai.setForeground(new java.awt.Color(102, 153, 0));
        TotSelesai.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        TotSelesai.setText("0");
        TotSelesai.setName("TotSelesai"); // NOI18N
        TotSelesai.setPreferredSize(new java.awt.Dimension(35, 23));
        panelGlass8.add(TotSelesai);

        jLabel14.setForeground(new java.awt.Color(0, 153, 255));
        jLabel14.setText("SEP Terbit :");
        jLabel14.setName("jLabel14"); // NOI18N
        jLabel14.setPreferredSize(new java.awt.Dimension(65, 23));
        panelGlass8.add(jLabel14);

        SEPTerbit.setForeground(new java.awt.Color(0, 153, 255));
        SEPTerbit.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        SEPTerbit.setText("0");
        SEPTerbit.setName("SEPTerbit"); // NOI18N
        SEPTerbit.setPreferredSize(new java.awt.Dimension(35, 23));
        panelGlass8.add(SEPTerbit);

        jLabel10.setForeground(new java.awt.Color(204, 204, 0));
        jLabel10.setText("JKN Belum :");
        jLabel10.setName("jLabel10"); // NOI18N
        jLabel10.setPreferredSize(new java.awt.Dimension(65, 23));
        panelGlass8.add(jLabel10);

        JknBelum.setForeground(new java.awt.Color(204, 204, 0));
        JknBelum.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        JknBelum.setText("0");
        JknBelum.setName("JknBelum"); // NOI18N
        JknBelum.setPreferredSize(new java.awt.Dimension(35, 23));
        panelGlass8.add(JknBelum);

        jLabel11.setForeground(new java.awt.Color(204, 204, 0));
        jLabel11.setText("JKN Selesai :");
        jLabel11.setName("jLabel11"); // NOI18N
        jLabel11.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass8.add(jLabel11);

        JknSelesai.setForeground(new java.awt.Color(204, 204, 0));
        JknSelesai.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        JknSelesai.setText("0");
        JknSelesai.setName("JknSelesai"); // NOI18N
        JknSelesai.setPreferredSize(new java.awt.Dimension(35, 23));
        panelGlass8.add(JknSelesai);

        JknCapaian.setForeground(new java.awt.Color(204, 204, 0));
        JknCapaian.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        JknCapaian.setText("0 ");
        JknCapaian.setName("JknCapaian"); // NOI18N
        JknCapaian.setPreferredSize(new java.awt.Dimension(35, 23));
        panelGlass8.add(JknCapaian);

        jLabel15.setForeground(new java.awt.Color(0, 153, 153));
        jLabel15.setText("Non JKN Belum :");
        jLabel15.setName("jLabel15"); // NOI18N
        jLabel15.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass8.add(jLabel15);

        NonJKNBelum.setForeground(new java.awt.Color(0, 153, 153));
        NonJKNBelum.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        NonJKNBelum.setText("0");
        NonJKNBelum.setName("NonJKNBelum"); // NOI18N
        NonJKNBelum.setPreferredSize(new java.awt.Dimension(35, 23));
        panelGlass8.add(NonJKNBelum);

        jLabel16.setForeground(new java.awt.Color(0, 153, 153));
        jLabel16.setText("Non JKN Selesai :");
        jLabel16.setName("jLabel16"); // NOI18N
        jLabel16.setPreferredSize(new java.awt.Dimension(92, 23));
        panelGlass8.add(jLabel16);

        NonJKNSelesai.setForeground(new java.awt.Color(0, 153, 153));
        NonJKNSelesai.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        NonJKNSelesai.setText("0");
        NonJKNSelesai.setName("NonJKNSelesai"); // NOI18N
        NonJKNSelesai.setPreferredSize(new java.awt.Dimension(35, 23));
        panelGlass8.add(NonJKNSelesai);

        jPanel2.add(panelGlass8, java.awt.BorderLayout.PAGE_START);

        internalFrame1.add(jPanel2, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCariActionPerformed
        emptTeks();
        runBackground(() ->tampil());
}//GEN-LAST:event_BtnCariActionPerformed

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnCariKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnCariActionPerformed(null);
        }
}//GEN-LAST:event_BtnCariKeyPressed

    private void BtnKeluar1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluar1ActionPerformed
       dispose();
    }//GEN-LAST:event_BtnKeluar1ActionPerformed

    private void BtnKeluar1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnKeluar1KeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            dispose();
        }
    }//GEN-LAST:event_BtnKeluar1KeyPressed

    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPrintActionPerformed
        if(tabMode.getRowCount()==0){
            JOptionPane.showMessageDialog(null,"Maaf, tidak ada data yang bisa dicetak...!!!");
            return;
        }
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        BufferedWriter bw=null;
        try{
            int cols=tabMode.getColumnCount();
            int rows=tbJnsPerawatan.getRowCount();

            StringBuilder html=new StringBuilder();
            html.append("<html><head><meta charset='UTF-8'>")
                .append("<title>Antrean Per Tanggal Mobile JKN</title>")
                .append("<style>")
                .append("@page{size:A4 landscape;margin:8mm;}")
                .append("*{box-sizing:border-box;}")
                .append("body{font-family:Tahoma,Arial,sans-serif;margin:0;color:#000;}")
                .append("h3{text-align:center;margin:2px 0;font-size:14px;}")
                .append("h4{text-align:center;margin:6px 0 2px 0;font-size:11px;}")
                .append(".info{text-align:center;font-size:9px;margin-bottom:6px;}")
                .append("table{width:100%;border-collapse:collapse;table-layout:fixed;}")
                .append("th,td{border:1px solid #333;padding:2px 3px;font-size:7.5px;")
                .append("word-wrap:break-word;overflow-wrap:break-word;vertical-align:top;}")
                .append("th{background:#e6e6e6;text-align:center;}")
                .append("td.no,td.ctr{text-align:center;}")
                .append("tr:nth-child(even) td{background:#f6f6f6;}")
                .append(".no-print{text-align:right;margin:6px;}")
                .append(".no-print button{padding:6px 16px;font-size:12px;cursor:pointer;}")
                .append("@media print{.no-print{display:none;}}")
                .append("</style></head><body>");

            html.append("<div class='no-print'><button onclick='window.print()'>&#128438; Print / Simpan PDF</button></div>");
            html.append("<h3>").append(esc(akses.getnamars())).append("</h3>");
            html.append("<div class='info'>")
                .append(esc(akses.getalamatrs())).append(", ").append(esc(akses.getkabupatenrs()))
                .append(", ").append(esc(akses.getpropinsirs())).append("<br>")
                .append(esc(akses.getkontakrs())).append(" &nbsp; E-mail : ").append(esc(akses.getemailrs()))
                .append("</div>");
            html.append("<h4>DAFTAR ANTREAN PER TANGGAL MOBILE JKN<br>PERIODE ")
                .append(esc(DTPCari1.getSelectedItem()+"")).append(" S.D. ").append(esc(DTPCari2.getSelectedItem()+""))
                .append("</h4>");
            html.append("<div class='info'>Sumber Data : ").append(esc(cmbSumberData.getSelectedItem()+""))
                .append(" &nbsp;|&nbsp; Status : ").append(esc(cmbStatus.getSelectedItem()+""))
                .append(" &nbsp;|&nbsp; Jumlah Data : ").append(rows).append("</div>");

            html.append("<table><thead><tr><th style='width:22px;'>No</th>");
            for(int c=0;c<cols;c++){
                html.append("<th>").append(esc(tabMode.getColumnName(c))).append("</th>");
            }
            html.append("</tr></thead><tbody>");
            for(int r=0;r<rows;r++){
                int m=tbJnsPerawatan.convertRowIndexToModel(r);
                html.append("<tr><td class='no'>").append(r+1).append("</td>");
                for(int c=0;c<cols;c++){
                    Object v=tabMode.getValueAt(m,c);
                    html.append("<td>").append(esc(v==null?"":v.toString())).append("</td>");
                }
                html.append("</tr>");
            }
            html.append("</tbody></table></body></html>");

            File f=new File("AntreanPerTanggalMobileJKN.html");
            bw=new BufferedWriter(new OutputStreamWriter(new FileOutputStream(f),"UTF-8"));
            bw.write(html.toString());
            bw.close();
            bw=null;
            Desktop.getDesktop().browse(f.toURI());
        }catch(Exception e){
            System.out.println("Notif cetak : "+e);
            JOptionPane.showMessageDialog(null,"Gagal mencetak : "+e);
        }finally{
            if(bw!=null){
                try{ bw.close(); }catch(Exception ex){}
            }
            this.setCursor(Cursor.getDefaultCursor());
        }
    }//GEN-LAST:event_BtnPrintActionPerformed

    private String esc(String s){
        if(s==null){
            return "";
        }
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");
    }

    private void MnCekKodeBookingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnCekKodeBookingActionPerformed
        if(tbJnsPerawatan.getSelectedRow()!= -1){
            this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            BPJSCekKodeBooking detail=new BPJSCekKodeBooking(null,false);
            detail.tampil(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),0).toString());
            detail.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
            detail.setLocationRelativeTo(internalFrame1);
            detail.setVisible(true);
            this.setCursor(Cursor.getDefaultCursor());
        }else{
            JOptionPane.showMessageDialog(null,"Maaf, silahkan pilih data yang mau dicek...!!!!");
            tbJnsPerawatan.requestFocus();
        }
    }//GEN-LAST:event_MnCekKodeBookingActionPerformed
private void MnKirimUlangActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            final RowSorter<? extends TableModel> sorter = tbJnsPerawatan.getRowSorter();
            final TableModel model = tbJnsPerawatan.getModel();
            final int viewRowCount = tbJnsPerawatan.getRowCount();
            for (int viewRow = 0; viewRow < viewRowCount; viewRow++) {
                int modelRow = (sorter != null) ? sorter.convertRowIndexToModel(viewRow) : viewRow;
                Object nobookingObj = model.getValueAt(modelRow, 0);
                if (nobookingObj == null) continue;
                String nobooking = nobookingObj.toString();
                String kodebooking = Sequel.cariIsi("select no_rawat from referensi_mobilejkn_bpjs where nobooking=?", nobooking);
                if (kodebooking == null || kodebooking.isEmpty()) continue;
                prosesTaskIdAll(kodebooking, nobooking, "JKN", "99", viewRow+1, viewRowCount);
                prosesTaskIdAll(kodebooking, nobooking, "JKN", "3", viewRow+1, viewRowCount);
                prosesTaskIdAll(kodebooking, nobooking, "JKN", "4", viewRow+1, viewRowCount);
                prosesTaskIdAll(kodebooking, nobooking, "JKN", "5", viewRow+1, viewRowCount);
            }
        } catch (Exception e) {
            System.out.println("Error MnKirimUlang: " + e);
        }
}
                                            
private void MnKirimUlang1ActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            final RowSorter<? extends TableModel> sorter = tbJnsPerawatan.getRowSorter();
            final TableModel model = tbJnsPerawatan.getModel();
            final int viewRowCount = tbJnsPerawatan.getRowCount();
            for (int viewRow = 0; viewRow < viewRowCount; viewRow++) {
                int modelRow = (sorter != null) ? sorter.convertRowIndexToModel(viewRow) : viewRow;
                Object kodeObj = model.getValueAt(modelRow, 0);
                if (kodeObj == null) continue;
                String kodebooking = kodeObj.toString();
                if (kodebooking.isEmpty()) continue;
                prosesTaskIdAll(kodebooking, kodebooking, "MJKN", "99", viewRow+1, viewRowCount);
                prosesTaskIdAll(kodebooking, kodebooking, "MJKN", "3", viewRow+1, viewRowCount);
                prosesTaskIdAll(kodebooking, kodebooking, "MJKN", "4", viewRow+1, viewRowCount);
                prosesTaskIdAll(kodebooking, kodebooking, "MJKN", "5", viewRow+1, viewRowCount);
            }
        } catch (Exception e) {
            System.out.println("Error MnKirimUlang1: " + e);
        }
}
                                             

    private void MnKirimUlangMJKNActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnKirimUlangMJKNActionPerformed
        MnKirimUlangActionPerformed(null);
    }//GEN-LAST:event_MnKirimUlangMJKNActionPerformed

    private void MnKirimUlangJKNActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnKirimUlangJKNActionPerformed
        MnKirimUlang1ActionPerformed(null);
    }//GEN-LAST:event_MnKirimUlangJKNActionPerformed

    private void MnKirimTaskIdPilihActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnKirimTaskIdPilihActionPerformed
        int[] sel = tbJnsPerawatan.getSelectedRows();
        if (sel.length == 0) {
            JOptionPane.showMessageDialog(null, "Silahkan pilih dulu baris yang mau dikirim ulang task id-nya.");
            return;
        }
        java.util.List<Integer> rows = new java.util.ArrayList<>();
        for (int v : sel) { rows.add(tbJnsPerawatan.convertRowIndexToModel(v)); }
        jalankanKirimUlangTaskId(rows, "Baris Dipilih");
    }//GEN-LAST:event_MnKirimTaskIdPilihActionPerformed

    private void MnKirimTaskIdSemuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnKirimTaskIdSemuaActionPerformed
        int n = tbJnsPerawatan.getRowCount();
        if (n == 0) {
            JOptionPane.showMessageDialog(null, "Tidak ada data yang tampil.");
            return;
        }
        java.util.List<Integer> rows = new java.util.ArrayList<>();
        for (int v = 0; v < n; v++) { rows.add(tbJnsPerawatan.convertRowIndexToModel(v)); }
        jalankanKirimUlangTaskId(rows, "Semua Baris Tampil (" + n + ")");
    }//GEN-LAST:event_MnKirimTaskIdSemuaActionPerformed

    /** Kirim ulang task id (3-7 & 99) untuk baris terpilih, logika waktu mengikuti TaskIdMobileJKN. */
    private void jalankanKirimUlangTaskId(final java.util.List<Integer> modelRows, String judul) {
        // kumpulkan target: hanya sumber data Mobile JKN
        final java.util.List<String[]> target = new java.util.ArrayList<>(); // {nobooking, namaPasien}
        for (int m : modelRows) {
            String sumber = String.valueOf(tabMode.getValueAt(m, 11));
            if (!"Mobile JKN".equalsIgnoreCase(sumber.trim())) { continue; }
            String nobooking = String.valueOf(tabMode.getValueAt(m, 0)).trim();
            if (nobooking.isEmpty() || nobooking.equals("null")) { continue; }
            target.add(new String[]{ nobooking });
        }
        if (target.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Tidak ada baris bersumber \"Mobile JKN\" pada pilihan ini.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(null,
            "Akan mengirim ulang Task ID (3,4,5,6,7 & 99) ke Web Service BPJS untuk " + target.size() + " pasien Mobile JKN.\n"
            + "Waktu tiap taskid dihitung mengikuti setting service (MODETASKIDMOBILEJKN).\n\nLanjutkan?",
            "Konfirmasi Kirim Ulang Task ID - " + judul, JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) { return; }

        final javax.swing.JTextArea area = new javax.swing.JTextArea(24, 90);
        area.setEditable(false);
        area.setFont(new java.awt.Font("Consolas", 0, 11));
        final javax.swing.JDialog dlg = new javax.swing.JDialog(this, "Proses Kirim Ulang Task ID - " + judul, false);
        dlg.getContentPane().add(new javax.swing.JScrollPane(area));
        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);

        new Thread(() -> {
            TaskIdMobileJKN sender = new TaskIdMobileJKN();
            appendArea(area, "Mode waktu taskid : " + sender.getMode() + "\n"
                    + "Total pasien : " + target.size() + "\n"
                    + "===============================================\n");
            int idx = 0;
            for (String[] t : target) {
                idx++;
                String nobooking = t[0];
                String noRawat = Sequel.cariIsi("select no_rawat from referensi_mobilejkn_bpjs where nobooking=?", nobooking);
                appendArea(area, "[" + idx + "/" + target.size() + "] booking " + nobooking
                        + "  no_rawat " + (noRawat == null || noRawat.isEmpty() ? "-" : noRawat) + "\n");
                if (noRawat == null || noRawat.isEmpty()) {
                    appendArea(area, "  [SKIP] no_rawat tidak ketemu\n");
                    continue;
                }
                try {
                    appendArea(area, sender.kirimUlang(noRawat));
                } catch (Exception ex) {
                    appendArea(area, "  [ERROR] " + ex + "\n");
                }
            }
            appendArea(area, "===============================================\nSelesai.\n"
                    + "Silahkan tekan Cari lagi untuk melihat status terbaru dari BPJS.\n");
        }, "KirimUlangTaskId").start();
    }

    private void appendArea(final javax.swing.JTextArea area, final String s) {
        System.out.print(s);
        SwingUtilities.invokeLater(() -> {
            area.append(s);
            area.setCaretPosition(area.getDocument().getLength());
        });
    }

    private void BtnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnBatalActionPerformed
        if (tbJnsPerawatan.getSelectedRow() != -1) {
            // Konfirmasi pembatalan
            int pilihan = JOptionPane.showConfirmDialog(null,
                "Apakah Anda yakin ingin membatalkan antrean ini?",
                "Konfirmasi Pembatalan",
                JOptionPane.YES_NO_OPTION);
            if (pilihan == JOptionPane.YES_OPTION) {
                // Ambil kode booking dari tabel
                String kodebooking = tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 0).toString();
                // Updated to get sumber data from column index 13 (shifted due to new No Rawat and No SEP columns)
                String sumberData = tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 13).toString();

                // Input keterangan pembatalan
                String keterangan = JOptionPane.showInputDialog(null,
                    "Masukkan keterangan pembatalan:",
                    "Keterangan Pembatalan",
                    JOptionPane.QUESTION_MESSAGE);

                if (keterangan != null && !keterangan.trim().isEmpty()) {
                    this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                    try {
                        // Setup headers
                        headers = new HttpHeaders();
                        headers.setContentType(MediaType.APPLICATION_JSON);
                        headers.add("x-cons-id", koneksiDB.CONSIDAPIMOBILEJKN());
                        utc = String.valueOf(api.GetUTCdatetimeAsString());
                        headers.add("x-timestamp", utc);
                        headers.add("x-signature", api.getHmac(utc));
                        headers.add("user_key", koneksiDB.USERKEYAPIMOBILEJKN());

                        // Tentukan kode booking yang akan digunakan
                        String kodeBookingRequest = kodebooking;
                        // Jika sumber data adalah "Bridging Antrean" (JKN), ambil nobooking dari database
                        if (sumberData.equals("Bridging Antrean")) {
                            // Get no_rawat from column index 1
                            String noRawat = tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 1).toString();
                            if (!noRawat.isEmpty()) {
                                String nobooking = Sequel.cariIsi("select nobooking from referensi_mobilejkn_bpjs where no_rawat=?", noRawat);
                                if (!nobooking.isEmpty()) {
                                    kodeBookingRequest = nobooking;
                                } else {
                                    // Fallback: if nobooking not found, check if kodebooking can be used directly
                                    System.out.println("Warning: nobooking not found for no_rawat: " + noRawat + ", using kodebooking directly");
                                    // Keep kodeBookingRequest as kodebooking (original value)
                                }
                            } else {
                                // If no_rawat is empty, try alternative approach
                                String nobooking = Sequel.cariIsi("select nobooking from referensi_mobilejkn_bpjs where nobooking=?", kodebooking);
                                if (!nobooking.isEmpty()) {
                                    kodeBookingRequest = nobooking;
                                }
                            }
                        }

                        // Buat request JSON
                        requestJson = "{"
                            + "\"kodebooking\": \"" + kodeBookingRequest + "\","
                            + "\"keterangan\": \"" + keterangan.trim() + "\""
                            + "}";

                        requestEntity = new HttpEntity(requestJson, headers);
                        URL = link + "/antrean/batal";
                        System.out.println("URL Batal: " + URL);
                        System.out.println("Request: " + requestJson);

                        // Kirim request ke server BPJS
                        root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
                        nameNode = root.path("metadata");

                        if (nameNode.path("code").asText().equals("200")) {
                            JOptionPane.showMessageDialog(null, "Antrean berhasil dibatalkan!\n" + nameNode.path("message").asText());

                            // Update status ke database lokal jika diperlukan
                            try {
                                // Update status antrean di database lokal
                                if (sumberData.equals("Bridging Antrean")) {
                                    String noRawat = tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 1).toString();
                                    if (!noRawat.isEmpty()) {
                                        Sequel.queryu2("update referensi_mobilejkn_bpjs set status='Batal' where no_rawat='" + noRawat + "'");
                                    } else {
                                        // Fallback: try using kodebooking
                                        Sequel.queryu2("update referensi_mobilejkn_bpjs set status='Batal' where nobooking='" + kodebooking + "'");
                                    }
                                }
                                // Bisa ditambahkan update untuk tabel lain yang relevan
                            } catch (Exception e) {
                                System.out.println("Error update database lokal: " + e);
                            }

                            // Refresh tampilan
                            tampil();
                        } else {
                            JOptionPane.showMessageDialog(null,
                                "Gagal membatalkan antrean!\n"
                                + "Kode: " + nameNode.path("code").asText() + "\n"
                                + "Pesan: " + nameNode.path("message").asText(),
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                        }

                    } catch (Exception ex) {
                        System.out.println("Error membatalkan antrean: " + ex);
                        String errorMessage = "Gagal membatalkan antrean: " + ex.getMessage();
                        if (ex.toString().contains("UnknownHostException")) {
                            errorMessage = "Koneksi ke server BPJS terputus!";
                        } else if (ex.toString().contains("SocketTimeoutException")) {
                            errorMessage = "Timeout koneksi ke server BPJS!";
                        }

                        JOptionPane.showMessageDialog(null, errorMessage, "Error", JOptionPane.ERROR_MESSAGE);
                    } finally {
                        this.setCursor(Cursor.getDefaultCursor());
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Keterangan pembatalan tidak boleh kosong!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(null, "Silahkan pilih data antrean yang akan dibatalkan!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            tbJnsPerawatan.requestFocus();
        }
    }//GEN-LAST:event_BtnBatalActionPerformed

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            BPJSAntreanPerTanggal dialog = new BPJSAntreanPerTanggal(new javax.swing.JFrame(), true);
            dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    System.exit(0);
                }
            });
            dialog.setVisible(true);
        });
    }
    
    
    private void emptTeks(){
        SEPTerbit.setText("");
        TotBelum.setText("");
        TotSelesai.setText("");
        JknBelum.setText("");
        JknSelesai.setText("");
        MJknBelum.setText("");
        MJknSelesai.setText("");
        NonJKNBelum.setText("");
        NonJKNSelesai.setText("");
        JknCapaian.setText("");
        MJknCapaian.setText("");
        sep = 0;
        tot_belum = 0;
        tot_selesai = 0;
        jkn_belum = 0;
        jkn_selesai = 0;
        mjkn_belum = 0;
        mjkn_selesai = 0;
        umum_belum = 0;
        umum_selesai = 0;
        jkn_capaian = 0;
        mjkn_capaian = 0;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private widget.Button BtnBatal;
    private widget.Button BtnCari;
    private widget.Button BtnKeluar1;
    private widget.Button BtnPrint;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.Label JknBelum;
    private widget.Label JknCapaian;
    private widget.Label JknSelesai;
    private widget.Label LCount;
    private widget.Label MJknBelum;
    private widget.Label MJknCapaian;
    private widget.Label MJknSelesai;
    private javax.swing.JMenuItem MnCekKodeBooking;
    private javax.swing.JMenuItem MnKirimTaskIdPilih;
    private javax.swing.JMenuItem MnKirimTaskIdSemua;
    private javax.swing.JMenuItem MnKirimUlangJKN;
    private javax.swing.JMenuItem MnKirimUlangMJKN;
    private widget.Label NonJKNBelum;
    private widget.Label NonJKNSelesai;
    private widget.Label SEPTerbit;
    private widget.ScrollPane Scroll;
    private widget.Label TotBelum;
    private widget.Label TotSelesai;
    private javax.swing.JComboBox cmbStatus;
    private javax.swing.JComboBox cmbSumberData;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel10;
    private widget.Label jLabel11;
    private widget.Label jLabel12;
    private widget.Label jLabel13;
    private widget.Label jLabel14;
    private widget.Label jLabel15;
    private widget.Label jLabel16;
    private widget.Label jLabel19;
    private widget.Label jLabel21;
    private widget.Label jLabel7;
    private widget.Label jLabel8;
    private widget.Label jLabel9;
    private widget.Label jLabelSD;
    private widget.Label jLabelStatus;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPopupMenu jPopupMenu1;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.Table tbJnsPerawatan;
    // End of variables declaration//GEN-END:variables

    private void tampil() {
        Valid.tabelKosong(tabMode);
        try{
            ps=koneksi.prepareStatement(
                   "SELECT reg_periksa.tgl_registrasi FROM reg_periksa WHERE reg_periksa.tgl_registrasi BETWEEN ? AND ? group by reg_periksa.tgl_registrasi");
            try {
                ps.setString(1,Valid.SetTgl(DTPCari1.getSelectedItem()+""));
                ps.setString(2,Valid.SetTgl(DTPCari2.getSelectedItem()+""));
                rs=ps.executeQuery();
                while(rs.next()){
                    try {
                        headers = new HttpHeaders();
                        headers.setContentType(MediaType.APPLICATION_JSON);
                        headers.add("x-cons-id",koneksiDB.CONSIDAPIMOBILEJKN());
                        utc=String.valueOf(api.GetUTCdatetimeAsString());
                        headers.add("x-timestamp",utc);
                        headers.add("x-signature",api.getHmac(utc));
                        headers.add("user_key",koneksiDB.USERKEYAPIMOBILEJKN());
                        requestEntity = new HttpEntity(headers);
                        URL = link+"/antrean/pendaftaran/tanggal/"+rs.getString("tgl_registrasi");	
                        System.out.println("URL : "+URL);
                        root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.GET, requestEntity, String.class).getBody());
                        nameNode = root.path("metadata");
                        if(nameNode.path("code").asText().equals("200")){
                            response = mapper.readTree(api.Decrypt(root.path("response").asText(),utc));
                            if(response.isArray()){
                                for(JsonNode list:response){
                                    
                                    // Apply filters
                                    String filterSD = (cmbSumberData != null && cmbSumberData.getSelectedItem() != null) ? cmbSumberData.getSelectedItem().toString() : "Semua";
                                    String filterStatus = (cmbStatus != null && cmbStatus.getSelectedItem() != null) ? cmbStatus.getSelectedItem().toString() : "Semua";
                                    String sumberDataVal = list.path("sumberdata").asText();
                                    String statusVal = list.path("status").asText();
                                    boolean matchSD = "Semua".equals(filterSD) || sumberDataVal.equals(filterSD);
                                    boolean matchStatus = "Semua".equals(filterStatus) || statusVal.equals(filterStatus);
                                    if(!(matchSD && matchStatus)){ continue; }
    tabMode.addRow(new Object[]{
                                        list.path("kodebooking").asText(),list.path("tanggal").asText(),list.path("kodepoli").asText(),
                                        list.path("kodedokter").asText(),list.path("jampraktek").asText(),list.path("nik").asText(),list.path("nokapst").asText(),list.path("nohp").asText(),list.path("norekammedis").asText(),list.path("jeniskunjungan").asText(),list.path("nomorreferensi").asText(),list.path("sumberdata").asText(),list.path("ispeserta").asText().equals("true")?"Ya":"Tidak",list.path("noantrean").asText(),list.path("estimasidilayani").asText(),list.path("createdtime").asText(),list.path("status").asText()
                                    });
                                    if (list.path("status").asText().equals("Belum dilayani")) {
                                        tot_belum += 1;
                                    }
                                    if (list.path("status").asText().equals("Selesai dilayani")) {
                                        tot_selesai += 1;
                                    }
                                    if (list.path("status").asText().equals("Belum dilayani") && list.path("sumberdata").asText().equals("Bridging Antrean") && list.path("ispeserta").asText().equals("true")) {
                                        jkn_belum += 1;
                                    }
                                    if (list.path("status").asText().equals("Selesai dilayani") && list.path("sumberdata").asText().equals("Bridging Antrean") && list.path("ispeserta").asText().equals("true")) {
                                        jkn_selesai += 1;
                                    }
                                    if (list.path("status").asText().equals("Belum dilayani") && list.path("sumberdata").asText().equals("Mobile JKN")) {
                                        mjkn_belum += 1;
                                    }
                                    if (list.path("status").asText().equals("Selesai dilayani") && list.path("sumberdata").asText().equals("Mobile JKN")) {
                                        mjkn_selesai += 1;
                                    }
                                    if (list.path("status").asText().equals("Belum dilayani") && list.path("ispeserta").asText().equals("false")) {
                                        umum_belum += 1;
                                    }
                                    if (list.path("status").asText().equals("Selesai dilayani") && list.path("ispeserta").asText().equals("false")) {
                                        umum_selesai += 1;
                                    }
                                }
                            }
                        }else {
                            System.out.println("Notif : "+nameNode.path("message").asText());               
                        }   
                    } catch (Exception ex) {
                        System.out.println("Notifikasi : "+ex);
                        if(ex.toString().contains("UnknownHostException")){
                            JOptionPane.showMessageDialog(rootPane,"Koneksi ke server BPJS terputus...!");
                        }
                    }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        

        sep = Sequel.cariInteger("select count(bridging_sep.no_rawat) from bridging_sep where bridging_sep.tglsep between '"+Valid.SetTgl(DTPCari1.getSelectedItem()+"")+"' and '"+Valid.SetTgl(DTPCari2.getSelectedItem()+"")+"' and bridging_sep.jnspelayanan = '2' and bridging_sep.kdpolitujuan <> 'IGD'")+
                Sequel.cariInteger("select count(bridging_sep_internal.no_rawat) from bridging_sep_internal where bridging_sep_internal.tglsep between '"+Valid.SetTgl(DTPCari1.getSelectedItem()+"")+"' and '"+Valid.SetTgl(DTPCari2.getSelectedItem()+"")+"' and bridging_sep_internal.jnspelayanan = '2' and bridging_sep_internal.kdpolitujuan <> 'IGD'");
        jkn_capaian = (jkn_selesai/sep)*100;
        mjkn_capaian = (mjkn_selesai/sep)*100;
        jkn_capaian_angka = (int)jkn_capaian;
        mjkn_capaian_angka = (int)mjkn_capaian;
        LCount.setText(""+tabMode.getRowCount());
        SEPTerbit.setText(""+sep);
        TotBelum.setText(""+tot_belum);
        TotSelesai.setText(""+tot_selesai);
        JknBelum.setText(""+jkn_belum);
        JknSelesai.setText(""+jkn_selesai);
        JknCapaian.setText("("+jkn_capaian_angka+"%)");
        MJknBelum.setText(""+mjkn_belum);
        MJknSelesai.setText(""+mjkn_selesai);
        MJknCapaian.setText("("+mjkn_capaian_angka+"%)");
        NonJKNBelum.setText(""+umum_belum);
        NonJKNSelesai.setText(""+umum_selesai);
    }

    private void prosesTaskIdAll(String kodebooking, String nobooking, String mode, String taskid, int current, int total) {
        try {
            String datajam = "";
            switch (taskid) {
                case "99":
                    datajam = Sequel.cariIsi("select now() from reg_periksa where stts='Batal' and no_rawat=?", kodebooking);
                    break;
                case "3":
                    datajam = Sequel.cariIsi("select concat(tgl_perawatan,' ',jam_rawat - interval (720 + (rand() * 60 * 7)) second) from pemeriksaan_ralan where no_rawat=?", kodebooking);
                    if (datajam.equals("")) datajam = Sequel.cariIsi("select concat(tgl_peresepan,' ',jam_peresepan - interval (720 + (rand() * 60 * 7)) second) from resep_obat where status='ralan' and no_rawat=?", kodebooking);
                    if (datajam.equals("")) datajam = Sequel.cariIsi("select DATE_ADD(diterima, interval -(600 + (rand() * 60 * 3)) second) from mutasi_berkas where no_rawat=? and diterima<>'0000-00-00 00:00:00'", kodebooking);
                    if (datajam.equals("")) datajam = Sequel.cariIsi("select concat(tgl_registrasi,' ',jam_reg) from reg_periksa where no_rawat=?", kodebooking);
                    break;
                case "4":
                    datajam = Sequel.cariIsi("select concat(tgl_perawatan,' ',jam_rawat - interval (60 + (rand() * 60 * 4)) second) from pemeriksaan_ralan where no_rawat=?", kodebooking);
                    if (datajam.equals("")) datajam = Sequel.cariIsi("select concat(tgl_peresepan,' ',jam_peresepan - interval (60 + (rand() * 60 * 4)) second) from resep_obat where status='ralan' and no_rawat=?", kodebooking);
                    if (datajam.equals("")) datajam = Sequel.cariIsi("select diterima from mutasi_berkas where no_rawat=? and diterima<>'0000-00-00 00:00:00'", kodebooking);
                    if (datajam.equals("")) datajam = Sequel.cariIsi("select concat(tgl_registrasi,' ',jam_reg + interval (900 + (rand() * 60 * 5)) second) from reg_periksa where no_rawat=?", kodebooking);
                    break;
                case "5":
                    datajam = Sequel.cariIsi("select kembali from mutasi_berkas where no_rawat=? and kembali<>'0000-00-00 00:00:00'", kodebooking);
                    if (datajam.equals("")) datajam = Sequel.cariIsi("select concat(tgl_peresepan,' ',jam_peresepan) from resep_obat where status='ralan' and no_rawat=?", kodebooking);
                    if (datajam.equals("") && mode.equals("MJKN")) datajam = Sequel.cariIsi("select DATE_ADD(diterima, interval (120 + (rand() * 60 * 3)) second) from mutasi_berkas where no_rawat=? and diterima<>'0000-00-00 00:00:00'", kodebooking);
                    if (datajam.equals("")) datajam = Sequel.cariIsi("select concat(tgl_registrasi,' ',jam_reg + interval (1200 + (rand() * 60 * 5)) second) from reg_periksa where no_rawat=?", kodebooking);
                    break;
            }
            System.out.println("[PROGRESS] " + current + "/" + total + " Mode=" + mode + " | TaskID=" + taskid + " | Booking=" + ("JKN".equals(mode) ? nobooking : kodebooking));
            if (!datajam.equals("")) {
                parsedDate = dateFormat.parse(datajam);
                headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                String utc = String.valueOf(api.GetUTCdatetimeAsString());
                headers.add("x-cons-id", koneksiDB.CONSIDAPIMOBILEJKN());
                headers.add("x-timestamp", utc);
                headers.add("x-signature", api.getHmac(utc));
                headers.add("user_key", koneksiDB.USERKEYAPIMOBILEJKN());
                String requestJson = "{"
                        + "\"kodebooking\": \"" + ("JKN".equals(mode) ? nobooking : kodebooking) + "\","
                        + "\"taskid\": \"" + taskid + "\","
                        + "\"waktu\": \"" + parsedDate.getTime() + "\""
                        + "}";
                requestEntity = new HttpEntity(requestJson, headers);
                URL = link + "/antrean/updatewaktu";
                root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
                nameNode = root.path("metadata");
                System.out.println("[RESPON] Code=" + nameNode.path("code").asText() + " | Message=" + nameNode.path("message").asText());
                if (!nameNode.path("code").asText().equals("200")) {
                    Sequel.queryu2("delete from referensi_mobilejkn_bpjs_taskid where taskid='" + taskid + "' and no_rawat='" + kodebooking + "'");
                }
            } else {
                System.out.println("[SKIP] Datajam kosong untuk TaskID " + taskid);
            }
        } catch (Exception ex) {
            System.out.println("Notifikasi Bridging " + mode + " taskid " + taskid + ": " + ex);
        }
    }
	
	private void runBackground(Runnable task) {
        if (ceksukses) return;
        ceksukses = true;

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        executor.submit(() -> {
            try {
                task.run();
            } finally {
                ceksukses = false;
                SwingUtilities.invokeLater(() -> {
                    if (isDisplayable()) {
                        setCursor(Cursor.getDefaultCursor());
                    }
                });
            }
        });
    }

    @Override
    public void dispose() {
        executor.shutdownNow();
        super.dispose();
    }
}
