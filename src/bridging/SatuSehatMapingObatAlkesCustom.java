/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package bridging;
import fungsi.WarnaTable;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import fungsi.akses;
import inventory.DlgBarang;
import inventory.DlgCariKfaCustom;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import javax.swing.JTable;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

/**
 *
 * @author dosen
 */
public final class SatuSehatMapingObatAlkesCustom extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private Connection koneksi=koneksiDB.condb();
    private PreparedStatement ps;
    private ResultSet rs;    
    private int i=0;
    private DlgBarang barang=new DlgBarang(null,false);
    private DlgCariKfaCustom kfa=new DlgCariKfaCustom(null,false);
    // Set kode_brng yang sudah punya ID Medication Satu Sehat (untuk pewarnaan baris)
    private final java.util.Set<String> medicationKodeBrng = new java.util.HashSet<>();
    // Checkbox filter untuk menampilkan hanya obat yang belum terkirim ke Satu Sehat
    private widget.CekBox ChkBelumTerkirim;

    /** Creates new form DlgJnsPerawatanRalan
     * @param parent
     * @param modal */
    public SatuSehatMapingObatAlkesCustom(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        this.setLocation(8,1);
        setSize(628,674);

        tabMode=new DefaultTableModel(null,new Object[]{
                "KFA Code","KFA System","Kode Barang","Nama Obat/Alkes/BHP","KFA Display","Form Code",
                "Form System","Form Display","Numerator Code","Numerator System","Denominator Code",
                "Denominator System","Route Code","Route System","Route Display"
            }){
             @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbJnsPerawatan.setModel(tabMode);

        tbJnsPerawatan.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbJnsPerawatan.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 15; i++) {
            TableColumn column = tbJnsPerawatan.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(80);
            }else if(i==1){
                column.setPreferredWidth(200);
            }else if(i==2){
                column.setPreferredWidth(85);
            }else if(i==3){
                column.setPreferredWidth(200);
            }else if(i==4){
                column.setPreferredWidth(200);
            }else if(i==5){
                column.setPreferredWidth(80);
            }else if(i==6){
                column.setPreferredWidth(200);
            }else if(i==7){
                column.setPreferredWidth(170);
            }else if(i==8){
                column.setPreferredWidth(90);
            }else if(i==9){
                column.setPreferredWidth(200);
            }else if(i==10){
                column.setPreferredWidth(100);
            }else if(i==11){
                column.setPreferredWidth(200);
            }else if(i==12){
                column.setPreferredWidth(90);
            }else if(i==13){
                column.setPreferredWidth(170);
            }else if(i==14){
                column.setPreferredWidth(170);
            }
        }
        // Renderer: baris yang BELUM punya ID Medication Satu Sehat diberi warna kuning
        tbJnsPerawatan.setDefaultRenderer(Object.class, new WarnaTable() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                java.awt.Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
                Object kb = table.getValueAt(row, 2); // kolom 2 = Kode Barang
                boolean belumMedication = kb == null || !medicationKodeBrng.contains(kb.toString());
                if (belumMedication) {
                    c.setBackground(isSelected ? new java.awt.Color(238, 220, 90)
                                               : new java.awt.Color(255, 246, 150));
                }
                return c;
            }
        });
        loadMedicationKodeBrng();

        // Legenda warna baris
        javax.swing.JLabel lblLegenda = new javax.swing.JLabel(
            "<html><span style='background-color:#FFF696;'>&nbsp;&nbsp;&nbsp;</span> = belum punya ID Medication Satu Sehat</html>");
        lblLegenda.setPreferredSize(new java.awt.Dimension(330, 23));
        panelGlass9.add(lblLegenda);

        // Checkbox filter: tampilkan hanya data yang belum terkirim (belum punya ID Medication) ke Satu Sehat
        ChkBelumTerkirim = new widget.CekBox();
        ChkBelumTerkirim.setText("Belum Terkirim Saja");
        ChkBelumTerkirim.setMnemonic('F');
        ChkBelumTerkirim.setToolTipText("Tampilkan hanya obat/alkes yang belum punya ID Medication Satu Sehat (Alt+F)");
        ChkBelumTerkirim.setPreferredSize(new java.awt.Dimension(170, 23));
        ChkBelumTerkirim.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tampil();
            }
        });
        panelGlass9.add(ChkBelumTerkirim);
        panelGlass9.revalidate();

        KodeBarang.setDocument(new batasInput((byte)15).getKata(KodeBarang));
        KFACode.setDocument(new batasInput((byte)15).getKata(KFACode)); 
        KFASystem.setDocument(new batasInput((byte)100).getKata(KFASystem)); 
        KFADisplay.setDocument(new batasInput((byte)80).getKata(KFADisplay)); 
        FormCode.setDocument(new batasInput((byte)30).getKata(FormCode)); 
        FormSystem.setDocument(new batasInput((byte)100).getKata(FormSystem)); 
        FormDisplay.setDocument(new batasInput((byte)80).getKata(FormDisplay)); 
        NumoratorCode.setDocument(new batasInput((byte)15).getKata(NumoratorCode)); 
        NemeratorSystem.setDocument(new batasInput((byte)80).getKata(NemeratorSystem)); 
        DenominatorCode.setDocument(new batasInput((byte)15).getKata(DenominatorCode)); 
        DenominatorSystem.setDocument(new batasInput((byte)80).getKata(DenominatorSystem)); 
        RouteCode.setDocument(new batasInput((byte)30).getKata(RouteCode)); 
        RouteSystem.setDocument(new batasInput((byte)100).getKata(RouteSystem)); 
        RouteDisplay.setDocument(new batasInput((byte)80).getKata(RouteDisplay)); 
        TCari.setDocument(new batasInput((byte)100).getKata(TCari));                  
        
        if(koneksiDB.CARICEPAT().equals("aktif")){
            TCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                @Override
                public void insertUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        tampil();
                    }
                }
                @Override
                public void removeUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        tampil();
                    }
                }
                @Override
                public void changedUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        tampil();
                    }
                }
            });
        }  
        
        barang.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}
            @Override
            public void windowClosing(WindowEvent e) {}
            @Override
            public void windowClosed(WindowEvent e) {
                if(barang.getTable().getSelectedRow()!= -1){                    
                    KodeBarang.setText(barang.getTable().getValueAt(barang.getTable().getSelectedRow(),1).toString());
                    NamaBarang.setText(barang.getTable().getValueAt(barang.getTable().getSelectedRow(),2).toString());
                    DenominatorCode.setText(barang.getTable().getValueAt(barang.getTable().getSelectedRow(),6).toString());
                }
                btnBarang.requestFocus();
            }
            @Override
            public void windowIconified(WindowEvent e) {}
            @Override
            public void windowDeiconified(WindowEvent e) {}
            @Override
            public void windowActivated(WindowEvent e) {}
            @Override
            public void windowDeactivated(WindowEvent e) {}
        }); 
        
        barang.getTable().addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {}
            @Override
            public void keyPressed(KeyEvent e) {
                if(e.getKeyCode()==KeyEvent.VK_SPACE){
                    barang.dispose();
                }  
            }
            @Override
            public void keyReleased(KeyEvent e) {}
        });
        
        kfa.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}
            @Override
            public void windowClosing(WindowEvent e) {}
            @Override
            public void windowClosed(WindowEvent e) {
                if(kfa.getTable().getSelectedRow()!= -1){
                    int row = kfa.getTable().getSelectedRow();
                    String kfaCodeVal = safeCell(kfa.getTable().getValueAt(row,0));
                    KFACode.setText(kfaCodeVal);
                    KFADisplay.setText(safeCell(kfa.getTable().getValueAt(row,1)));
                    String formCodeVal = safeCell(kfa.getTable().getValueAt(row,2));
                    String formDisplayVal = safeCell(kfa.getTable().getValueAt(row,3));
                    FormCode.setText(formCodeVal);
                    FormDisplay.setText(formDisplayVal);

                    String numCode = safeCell(kfa.getTable().getValueAt(row,4));
                    if (numCode.isEmpty()) {
                        numCode = lookupNumeratorByKfa(kfaCodeVal);
                    }
                    NumoratorCode.setText(numCode);

                    String denCodeVal = deriveDenominator(formCodeVal, formDisplayVal);
                    DenominatorCode.setText(denCodeVal);

                    String[] route = deriveRoute(formCodeVal, formDisplayVal);
                    RouteCode.setText(route[0]);
                    RouteDisplay.setText(route[1]);

                    KFASystem.setText("http://sys-ids.kemkes.go.id/kfa");
                    FormSystem.setText("http://terminology.kemkes.go.id/CodeSystem/medication-form");
                    NemeratorSystem.setText("http://unitsofmeasure.org");
                    DenominatorSystem.setText(denominatorSystemFor(denCodeVal));
                    RouteSystem.setText("http://www.whocc.no/atc");
                }
                kfa.requestFocus();
            }
            @Override
            public void windowIconified(WindowEvent e) {}
            @Override
            public void windowDeiconified(WindowEvent e) {}
            @Override
            public void windowActivated(WindowEvent e) {}
            @Override
            public void windowDeactivated(WindowEvent e) {}
        }); 
        
        kfa.getTable().addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {}
            @Override
            public void keyPressed(KeyEvent e) {
                if(e.getKeyCode()==KeyEvent.VK_SPACE){
                    kfa.dispose();
                }  
            }
            @Override
            public void keyReleased(KeyEvent e) {}
        });
        
        
        
        BtnAutoMapping = new widget.Button();
        java.net.URL iconAuto = getClass().getResource("/picture/swap.png");
        if (iconAuto != null) BtnAutoMapping.setIcon(new javax.swing.ImageIcon(iconAuto));
        BtnAutoMapping.setMnemonic('A');
        BtnAutoMapping.setText("Auto Map");
        BtnAutoMapping.setToolTipText("Otomatis mapping seluruh databarang ke KFA (Alt+A)");
        BtnAutoMapping.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnAutoMapping.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                int konfirm = JOptionPane.showConfirmDialog(null,
                    "Proses auto mapping akan memindai seluruh databarang dan\n" +
                    "mencocokkan dengan data KFA terbaru. Lanjutkan?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);
                if (konfirm != JOptionPane.YES_OPTION) return;
                BtnAutoMapping.setEnabled(false);
                BtnAutoMapping.setText("Memproses...");
                setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                new javax.swing.SwingWorker<java.util.List<String[]>, Void>() {
                    @Override
                    protected java.util.List<String[]> doInBackground() {
                        return autoMapping();
                    }
                    @Override
                    protected void done() {
                        BtnAutoMapping.setEnabled(true);
                        BtnAutoMapping.setText("Auto Map");
                        setCursor(Cursor.getDefaultCursor());
                        try {
                            java.util.List<String[]> hasil = get();
                            if (hasil.isEmpty()) {
                                JOptionPane.showMessageDialog(null,
                                    "Tidak ada obat yang bisa dimapping dari data KFA lokal.\n" +
                                    "(Semua sudah termapping atau data KFA lokal kosong.)",
                                    "Informasi", JOptionPane.INFORMATION_MESSAGE);
                            } else {
                                showPreviewAutoMapping(hasil);
                            }
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(null,
                                "Error: " + ex.getMessage(),
                                "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }.execute();
            }
        });
        panelGlass8.add(BtnAutoMapping, panelGlass8.getComponentCount() - 1);
        panelGlass8.revalidate();

        BtnMappingOnline = new widget.Button();
        java.net.URL iconOnline = getClass().getResource("/picture/network.png");
        if (iconOnline == null) iconOnline = getClass().getResource("/picture/swap.png");
        if (iconOnline != null) BtnMappingOnline.setIcon(new javax.swing.ImageIcon(iconOnline));
        BtnMappingOnline.setMnemonic('O');
        BtnMappingOnline.setText("Map Online");
        BtnMappingOnline.setToolTipText("Auto mapping ke KFA via REST API SATUSEHAT (Alt+O)");
        BtnMappingOnline.setPreferredSize(new java.awt.Dimension(110, 30));
        BtnMappingOnline.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                int konfirm = JOptionPane.showConfirmDialog(null,
                    "Proses Mapping Online akan mencari data obat ke SATUSEHAT KFA API.\n" +
                    "Hanya obat yang belum termapping yang akan diproses.\n" +
                    "Membutuhkan koneksi internet. Lanjutkan?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);
                if (konfirm != JOptionPane.YES_OPTION) return;
                BtnMappingOnline.setEnabled(false);
                BtnMappingOnline.setText("Memproses...");
                setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                new javax.swing.SwingWorker<java.util.List<String[]>, Void>() {
                    @Override
                    protected java.util.List<String[]> doInBackground() {
                        return autoMappingOnline();
                    }
                    @Override
                    protected void done() {
                        BtnMappingOnline.setEnabled(true);
                        BtnMappingOnline.setText("Map Online");
                        setCursor(Cursor.getDefaultCursor());
                        try {
                            java.util.List<String[]> hasil = get();
                            if (hasil.isEmpty()) {
                                JOptionPane.showMessageDialog(null,
                                    "Tidak ada obat yang bisa dimapping via API.\n" +
                                    "(Semua sudah termapping, tidak ada koneksi, atau token gagal.)",
                                    "Informasi", JOptionPane.INFORMATION_MESSAGE);
                            } else {
                                showPreviewOnline(hasil);
                            }
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(null,
                                "Error: " + ex.getMessage(),
                                "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }.execute();
            }
        });
        panelGlass8.add(BtnMappingOnline, panelGlass8.getComponentCount() - 1);
        panelGlass8.revalidate();

        BtnUpdateOnline = new widget.Button();
        java.net.URL iconUpdate = getClass().getResource("/picture/network.png");
        if (iconUpdate == null) iconUpdate = getClass().getResource("/picture/inventaris.png");
        if (iconUpdate != null) BtnUpdateOnline.setIcon(new javax.swing.ImageIcon(iconUpdate));
        BtnUpdateOnline.setMnemonic('U');
        BtnUpdateOnline.setText("Update");
        BtnUpdateOnline.setToolTipText("Update mapping data terpilih via KFA API (Alt+U)");
        BtnUpdateOnline.setPreferredSize(new java.awt.Dimension(90, 30));
        BtnUpdateOnline.setEnabled(false);
        BtnUpdateOnline.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                int selRow = tbJnsPerawatan.getSelectedRow();
                if (selRow < 0) {
                    JOptionPane.showMessageDialog(null, "Pilih salah satu data terlebih dahulu.",
                        "Informasi", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                String kodeBarang = tabMode.getValueAt(selRow, 2).toString();
                String namaBarang = tabMode.getValueAt(selRow, 3).toString();
                int konfirm = JOptionPane.showConfirmDialog(null,
                    "Update mapping untuk:\n" + kodeBarang + " - " + namaBarang + "\n\nCari via KFA API SATUSEHAT?",
                    "Konfirmasi Update Online", JOptionPane.YES_NO_OPTION);
                if (konfirm != JOptionPane.YES_OPTION) return;
                BtnUpdateOnline.setEnabled(false);
                BtnUpdateOnline.setText("Mencari...");
                setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                new javax.swing.SwingWorker<java.util.List<String[]>, Void>() {
                    @Override
                    protected java.util.List<String[]> doInBackground() {
                        return cariUpdateOnline(kodeBarang, namaBarang);
                    }
                    @Override
                    protected void done() {
                        BtnUpdateOnline.setEnabled(true);
                        BtnUpdateOnline.setText("Update");
                        setCursor(Cursor.getDefaultCursor());
                        try {
                            java.util.List<String[]> hasil = get();
                            if (hasil == null || hasil.isEmpty()) {
                                JOptionPane.showMessageDialog(null,
                                    "Data tidak ditemukan di KFA API untuk obat:\n" + namaBarang,
                                    "Tidak Ditemukan", JOptionPane.WARNING_MESSAGE);
                            } else {
                                showPreviewUpdateOnline(kodeBarang, namaBarang, hasil, selRow);
                            }
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage(),
                                "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }.execute();
            }
        });
        panelGlass8.add(BtnUpdateOnline, panelGlass8.getComponentCount() - 1);
        panelGlass8.revalidate();

        BtnKirimMed = new widget.Button();
        java.net.URL iconKirim = getClass().getResource("/picture/save-16x16.png");
        if (iconKirim != null) BtnKirimMed.setIcon(new javax.swing.ImageIcon(iconKirim));
        BtnKirimMed.setMnemonic('M');
        BtnKirimMed.setText("Kirim");
        BtnKirimMed.setToolTipText("Kirim/Update data Medication terpilih ke Satu Sehat (Alt+M)");
        BtnKirimMed.setPreferredSize(new java.awt.Dimension(90, 30));
        BtnKirimMed.setEnabled(false);
        BtnKirimMed.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                final int selRow = tbJnsPerawatan.getSelectedRow();
                if (selRow < 0) {
                    JOptionPane.showMessageDialog(null, "Pilih salah satu data terlebih dahulu.",
                        "Informasi", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                String kodeBarang = tabMode.getValueAt(selRow, 2).toString();
                String namaBarang = tabMode.getValueAt(selRow, 3).toString();
                boolean sudahAda  = medicationKodeBrng.contains(kodeBarang);
                int konfirm = JOptionPane.showConfirmDialog(null,
                    (sudahAda ? "UPDATE" : "KIRIM BARU") + " Medication ke Satu Sehat untuk:\n"
                        + kodeBarang + " - " + namaBarang + "\n\nLanjutkan?",
                    "Konfirmasi Kirim Medication", JOptionPane.YES_NO_OPTION);
                if (konfirm != JOptionPane.YES_OPTION) return;
                BtnKirimMed.setEnabled(false);
                BtnKirimMed.setText("Mengirim...");
                setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                new javax.swing.SwingWorker<String, Void>() {
                    @Override protected String doInBackground() { return kirimMedication(selRow); }
                    @Override protected void done() {
                        BtnKirimMed.setText("Kirim");
                        BtnKirimMed.setEnabled(tbJnsPerawatan.getSelectedRow() >= 0);
                        setCursor(Cursor.getDefaultCursor());
                        String hasil;
                        try { hasil = get(); } catch (Exception ex) { hasil = "ERROR: " + ex.getMessage(); }
                        if (hasil.startsWith("CREATE_OK")) {
                            JOptionPane.showMessageDialog(null,
                                "Medication BARU berhasil dikirim.\nID: " + hasil.substring(10),
                                "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                            tbJnsPerawatan.repaint();
                        } else if (hasil.startsWith("UPDATE_OK")) {
                            JOptionPane.showMessageDialog(null,
                                "Medication berhasil diperbarui.\nID: " + hasil.substring(10),
                                "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(null,
                                "Gagal kirim Medication.\n" + hasil,
                                "Gagal", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }.execute();
            }
        });
        panelGlass8.add(BtnKirimMed, panelGlass8.getComponentCount() - 1);
        panelGlass8.revalidate();

        // 4 tombol baru dibuat lebih ramping (teks & lebar diperkecil) sehingga semua 11 tombol
        // (termasuk "Keluar") kini muat dalam 1 baris. panelGlass8 cukup diberi tinggi 1 baris
        // saja (jangan berlebih, supaya tidak ada ruang kosong di bawah tombol). panelGlass9
        // diberi sedikit tambahan tinggi untuk baris legenda warna + checkbox filter.
        panelGlass9.setPreferredSize(new java.awt.Dimension(628, 60));
        panelGlass8.setPreferredSize(new java.awt.Dimension(628, 46));
        jPanel3.setPreferredSize(new java.awt.Dimension(628, 106));
        panelGlass9.revalidate();
        panelGlass8.revalidate();
        jPanel3.revalidate();
        setSize(628, 680);

        ChkInput.setSelected(false);
        isForm();
    }

    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        NamaBarang = new widget.TextBox();
        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbJnsPerawatan = new widget.Table();
        jPanel3 = new javax.swing.JPanel();
        panelGlass8 = new widget.panelisi();
        BtnSimpan = new widget.Button();
        BtnBatal = new widget.Button();
        BtnHapus = new widget.Button();
        BtnEdit = new widget.Button();
        BtnPrint = new widget.Button();
        BtnAll = new widget.Button();
        BtnKeluar = new widget.Button();
        panelGlass9 = new widget.panelisi();
        jLabel6 = new widget.Label();
        TCari = new widget.TextBox();
        BtnCari = new widget.Button();
        jLabel7 = new widget.Label();
        LCount = new widget.Label();
        PanelInput = new javax.swing.JPanel();
        ChkInput = new widget.CekBox();
        FormInput = new widget.PanelBiasa();
        jLabel4 = new widget.Label();
        KodeBarang = new widget.TextBox();
        btnBarang = new widget.Button();
        jLabel5 = new widget.Label();
        FormCode = new widget.TextBox();
        jLabel8 = new widget.Label();
        NumoratorCode = new widget.TextBox();
        KFACode = new widget.TextBox();
        jLabel9 = new widget.Label();
        jLabel10 = new widget.Label();
        KFADisplay = new widget.TextBox();
        jLabel11 = new widget.Label();
        FormSystem = new widget.TextBox();
        FormDisplay = new widget.TextBox();
        jLabel12 = new widget.Label();
        jLabel13 = new widget.Label();
        jLabel14 = new widget.Label();
        NemeratorSystem = new widget.TextBox();
        DenominatorCode = new widget.TextBox();
        KFASystem = new widget.TextBox();
        jLabel15 = new widget.Label();
        DenominatorSystem = new widget.TextBox();
        jLabel16 = new widget.Label();
        RouteCode = new widget.TextBox();
        jLabel17 = new widget.Label();
        RouteSystem = new widget.TextBox();
        jLabel18 = new widget.Label();
        RouteDisplay = new widget.TextBox();
        btnKfa = new widget.Button();

        NamaBarang.setEditable(false);
        NamaBarang.setHighlighter(null);
        NamaBarang.setName("NamaBarang"); // NOI18N

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Data Mapping Obat/Alkes/BHP Satu Sehat ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);

        tbJnsPerawatan.setToolTipText("Silahkan klik untuk memilih data yang mau diedit ataupun dihapus");
        tbJnsPerawatan.setName("tbJnsPerawatan"); // NOI18N
        tbJnsPerawatan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbJnsPerawatanMouseClicked(evt);
            }
        });
        tbJnsPerawatan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tbJnsPerawatanKeyReleased(evt);
            }
        });
        Scroll.setViewportView(tbJnsPerawatan);

        internalFrame1.add(Scroll, java.awt.BorderLayout.CENTER);

        jPanel3.setName("jPanel3"); // NOI18N
        jPanel3.setOpaque(false);
        jPanel3.setPreferredSize(new java.awt.Dimension(44, 100));
        jPanel3.setLayout(new java.awt.BorderLayout(1, 1));

        panelGlass8.setName("panelGlass8"); // NOI18N
        panelGlass8.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass8.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        BtnSimpan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/save-16x16.png"))); // NOI18N
        BtnSimpan.setMnemonic('S');
        BtnSimpan.setText("Simpan");
        BtnSimpan.setToolTipText("Alt+S");
        BtnSimpan.setName("BtnSimpan"); // NOI18N
        BtnSimpan.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnSimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnSimpanActionPerformed(evt);
            }
        });
        BtnSimpan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnSimpanKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnSimpan);

        BtnBatal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Cancel-2-16x16.png"))); // NOI18N
        BtnBatal.setMnemonic('B');
        BtnBatal.setText("Baru");
        BtnBatal.setToolTipText("Alt+B");
        BtnBatal.setName("BtnBatal"); // NOI18N
        BtnBatal.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnBatal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnBatalActionPerformed(evt);
            }
        });
        BtnBatal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnBatalKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnBatal);

        BtnHapus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/stop_f2.png"))); // NOI18N
        BtnHapus.setMnemonic('H');
        BtnHapus.setText("Hapus");
        BtnHapus.setToolTipText("Alt+H");
        BtnHapus.setName("BtnHapus"); // NOI18N
        BtnHapus.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnHapusActionPerformed(evt);
            }
        });
        BtnHapus.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnHapusKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnHapus);

        BtnEdit.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/inventaris.png"))); // NOI18N
        BtnEdit.setMnemonic('G');
        BtnEdit.setText("Ganti");
        BtnEdit.setToolTipText("Alt+G");
        BtnEdit.setName("BtnEdit"); // NOI18N
        BtnEdit.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnEditActionPerformed(evt);
            }
        });
        BtnEdit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnEditKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnEdit);

        BtnPrint.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/b_print.png"))); // NOI18N
        BtnPrint.setMnemonic('T');
        BtnPrint.setText("Cetak");
        BtnPrint.setToolTipText("Alt+T");
        BtnPrint.setName("BtnPrint"); // NOI18N
        BtnPrint.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnPrint.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPrintActionPerformed(evt);
            }
        });
        BtnPrint.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnPrintKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnPrint);

        BtnAll.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png"))); // NOI18N
        BtnAll.setMnemonic('M');
        BtnAll.setText("Semua");
        BtnAll.setToolTipText("Alt+M");
        BtnAll.setName("BtnAll"); // NOI18N
        BtnAll.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnAll.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnAllActionPerformed(evt);
            }
        });
        BtnAll.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnAllKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnAll);

        BtnKeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnKeluar.setMnemonic('K');
        BtnKeluar.setText("Keluar");
        BtnKeluar.setToolTipText("Alt+K");
        BtnKeluar.setName("BtnKeluar"); // NOI18N
        BtnKeluar.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnKeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnKeluarActionPerformed(evt);
            }
        });
        BtnKeluar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnKeluarKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnKeluar);

        jPanel3.add(panelGlass8, java.awt.BorderLayout.CENTER);

        panelGlass9.setName("panelGlass9"); // NOI18N
        panelGlass9.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass9.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel6.setText("Key Word :");
        jLabel6.setName("jLabel6"); // NOI18N
        jLabel6.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass9.add(jLabel6);

        TCari.setName("TCari"); // NOI18N
        TCari.setPreferredSize(new java.awt.Dimension(450, 23));
        TCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TCariKeyPressed(evt);
            }
        });
        panelGlass9.add(TCari);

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
        jLabel7.setPreferredSize(new java.awt.Dimension(75, 23));
        panelGlass9.add(jLabel7);

        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0");
        LCount.setName("LCount"); // NOI18N
        LCount.setPreferredSize(new java.awt.Dimension(80, 23));
        panelGlass9.add(LCount);

        jPanel3.add(panelGlass9, java.awt.BorderLayout.PAGE_START);

        internalFrame1.add(jPanel3, java.awt.BorderLayout.PAGE_END);

        PanelInput.setName("PanelInput"); // NOI18N
        PanelInput.setOpaque(false);
        PanelInput.setPreferredSize(new java.awt.Dimension(660, 245));
        PanelInput.setLayout(new java.awt.BorderLayout(1, 1));

        ChkInput.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/143.png"))); // NOI18N
        ChkInput.setMnemonic('I');
        ChkInput.setText(".: Input Data");
        ChkInput.setToolTipText("Alt+I");
        ChkInput.setBorderPainted(true);
        ChkInput.setBorderPaintedFlat(true);
        ChkInput.setFocusable(false);
        ChkInput.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ChkInput.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ChkInput.setName("ChkInput"); // NOI18N
        ChkInput.setPreferredSize(new java.awt.Dimension(192, 20));
        ChkInput.setRolloverIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/143.png"))); // NOI18N
        ChkInput.setRolloverSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/145.png"))); // NOI18N
        ChkInput.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/145.png"))); // NOI18N
        ChkInput.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ChkInputActionPerformed(evt);
            }
        });
        PanelInput.add(ChkInput, java.awt.BorderLayout.PAGE_END);

        FormInput.setName("FormInput"); // NOI18N
        FormInput.setPreferredSize(new java.awt.Dimension(100, 104));
        FormInput.setLayout(null);

        jLabel4.setText("KFA System :");
        jLabel4.setName("jLabel4"); // NOI18N
        FormInput.add(jLabel4);
        jLabel4.setBounds(345, 10, 80, 23);

        KodeBarang.setEditable(false);
        KodeBarang.setHighlighter(null);
        KodeBarang.setName("KodeBarang"); // NOI18N
        FormInput.add(KodeBarang);
        KodeBarang.setBounds(240, 10, 90, 23);

        btnBarang.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnBarang.setMnemonic('1');
        btnBarang.setToolTipText("Alt+1");
        btnBarang.setName("btnBarang"); // NOI18N
        btnBarang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBarangActionPerformed(evt);
            }
        });
        btnBarang.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnBarangKeyPressed(evt);
            }
        });
        FormInput.add(btnBarang);
        btnBarang.setBounds(330, 10, 28, 23);

        jLabel5.setText("Form Code :");
        jLabel5.setName("jLabel5"); // NOI18N
        FormInput.add(jLabel5);
        jLabel5.setBounds(0, 70, 105, 23);

        FormCode.setHighlighter(null);
        FormCode.setName("FormCode"); // NOI18N
        FormCode.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                FormCodeKeyPressed(evt);
            }
        });
        FormInput.add(FormCode);
        FormCode.setBounds(109, 70, 80, 23);

        jLabel8.setText("Numerator Code :");
        jLabel8.setName("jLabel8"); // NOI18N
        FormInput.add(jLabel8);
        jLabel8.setBounds(0, 130, 105, 23);

        NumoratorCode.setHighlighter(null);
        NumoratorCode.setName("NumoratorCode"); // NOI18N
        NumoratorCode.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NumoratorCodeKeyPressed(evt);
            }
        });
        FormInput.add(NumoratorCode);
        NumoratorCode.setBounds(109, 130, 70, 23);

        KFACode.setHighlighter(null);
        KFACode.setName("KFACode"); // NOI18N
        KFACode.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KFACodeKeyPressed(evt);
            }
        });
        FormInput.add(KFACode);
        KFACode.setBounds(109, 10, 100, 23);

        jLabel9.setText("KFA Code :");
        jLabel9.setName("jLabel9"); // NOI18N
        FormInput.add(jLabel9);
        jLabel9.setBounds(0, 10, 105, 23);

        jLabel10.setText("KFA Display :");
        jLabel10.setName("jLabel10"); // NOI18N
        FormInput.add(jLabel10);
        jLabel10.setBounds(0, 40, 105, 23);

        KFADisplay.setHighlighter(null);
        KFADisplay.setName("KFADisplay"); // NOI18N
        KFADisplay.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KFADisplayKeyPressed(evt);
            }
        });
        FormInput.add(KFADisplay);
        KFADisplay.setBounds(109, 40, 615, 23);

        jLabel11.setText("Form System :");
        jLabel11.setName("jLabel11"); // NOI18N
        FormInput.add(jLabel11);
        jLabel11.setBounds(192, 70, 90, 23);

        FormSystem.setHighlighter(null);
        FormSystem.setName("FormSystem"); // NOI18N
        FormSystem.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                FormSystemKeyPressed(evt);
            }
        });
        FormInput.add(FormSystem);
        FormSystem.setBounds(286, 70, 438, 23);

        FormDisplay.setHighlighter(null);
        FormDisplay.setName("FormDisplay"); // NOI18N
        FormDisplay.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                FormDisplayKeyPressed(evt);
            }
        });
        FormInput.add(FormDisplay);
        FormDisplay.setBounds(109, 100, 615, 23);

        jLabel12.setText("Form Display :");
        jLabel12.setName("jLabel12"); // NOI18N
        FormInput.add(jLabel12);
        jLabel12.setBounds(0, 100, 105, 23);

        jLabel13.setText("Denomina Code :");
        jLabel13.setName("jLabel13"); // NOI18N
        FormInput.add(jLabel13);
        jLabel13.setBounds(0, 160, 105, 23);

        jLabel14.setText("Numerator System :");
        jLabel14.setName("jLabel14"); // NOI18N
        FormInput.add(jLabel14);
        jLabel14.setBounds(180, 130, 130, 23);

        NemeratorSystem.setHighlighter(null);
        NemeratorSystem.setName("NemeratorSystem"); // NOI18N
        NemeratorSystem.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NemeratorSystemKeyPressed(evt);
            }
        });
        FormInput.add(NemeratorSystem);
        NemeratorSystem.setBounds(314, 130, 410, 23);

        DenominatorCode.setHighlighter(null);
        DenominatorCode.setName("DenominatorCode"); // NOI18N
        DenominatorCode.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DenominatorCodeKeyPressed(evt);
            }
        });
        FormInput.add(DenominatorCode);
        DenominatorCode.setBounds(109, 160, 70, 23);

        KFASystem.setHighlighter(null);
        KFASystem.setName("KFASystem"); // NOI18N
        KFASystem.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KFASystemKeyPressed(evt);
            }
        });
        FormInput.add(KFASystem);
        KFASystem.setBounds(429, 10, 295, 23);

        jLabel15.setText("Denominator System :");
        jLabel15.setName("jLabel15"); // NOI18N
        FormInput.add(jLabel15);
        jLabel15.setBounds(180, 160, 130, 23);

        DenominatorSystem.setHighlighter(null);
        DenominatorSystem.setName("DenominatorSystem"); // NOI18N
        DenominatorSystem.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DenominatorSystemKeyPressed(evt);
            }
        });
        FormInput.add(DenominatorSystem);
        DenominatorSystem.setBounds(314, 160, 410, 23);

        jLabel16.setText("Route Code :");
        jLabel16.setName("jLabel16"); // NOI18N
        FormInput.add(jLabel16);
        jLabel16.setBounds(0, 190, 105, 23);

        RouteCode.setHighlighter(null);
        RouteCode.setName("RouteCode"); // NOI18N
        RouteCode.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                RouteCodeKeyPressed(evt);
            }
        });
        FormInput.add(RouteCode);
        RouteCode.setBounds(109, 190, 70, 23);

        jLabel17.setText("Route System :");
        jLabel17.setName("jLabel17"); // NOI18N
        FormInput.add(jLabel17);
        jLabel17.setBounds(185, 190, 90, 23);

        RouteSystem.setHighlighter(null);
        RouteSystem.setName("RouteSystem"); // NOI18N
        RouteSystem.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                RouteSystemKeyPressed(evt);
            }
        });
        FormInput.add(RouteSystem);
        RouteSystem.setBounds(279, 190, 187, 23);

        jLabel18.setText("Route Display :");
        jLabel18.setName("jLabel18"); // NOI18N
        FormInput.add(jLabel18);
        jLabel18.setBounds(469, 190, 91, 23);

        RouteDisplay.setHighlighter(null);
        RouteDisplay.setName("RouteDisplay"); // NOI18N
        RouteDisplay.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                RouteDisplayKeyPressed(evt);
            }
        });
        FormInput.add(RouteDisplay);
        RouteDisplay.setBounds(564, 190, 160, 23);

        btnKfa.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnKfa.setMnemonic('1');
        btnKfa.setToolTipText("Alt+1");
        btnKfa.setName("btnKfa"); // NOI18N
        btnKfa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnKfaActionPerformed(evt);
            }
        });
        btnKfa.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnKfaKeyPressed(evt);
            }
        });
        FormInput.add(btnKfa);
        btnKfa.setBounds(210, 10, 28, 23);

        PanelInput.add(FormInput, java.awt.BorderLayout.CENTER);

        internalFrame1.add(PanelInput, java.awt.BorderLayout.PAGE_START);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBarangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBarangActionPerformed
        barang.isCek();
        barang.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
        barang.setLocationRelativeTo(internalFrame1);
        barang.setVisible(true);
}//GEN-LAST:event_btnBarangActionPerformed

    private void btnBarangKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnBarangKeyPressed
        Valid.pindah(evt, KFASystem, KFADisplay);
}//GEN-LAST:event_btnBarangKeyPressed

    private void BtnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSimpanActionPerformed
        if(KFACode.getText().trim().equals("")){
            Valid.textKosong(KFACode,"KFA Code");
        }else if(KFASystem.getText().trim().equals("")){
            Valid.textKosong(KFASystem,"KFA System");
        }else if(NamaBarang.getText().trim().equals("")){
            Valid.textKosong(NamaBarang,"Obat/Alkes/BHP");
        }else if(KFADisplay.getText().trim().equals("")){
            Valid.textKosong(KFADisplay,"KFA Display");
        }else if(FormCode.getText().trim().equals("")){
            Valid.textKosong(FormCode,"Form Code");
        }else if(FormSystem.getText().trim().equals("")){
            Valid.textKosong(FormSystem,"Form System");
        }else if(FormDisplay.getText().trim().equals("")){
            Valid.textKosong(FormDisplay,"Form Display");
        }else if(NumoratorCode.getText().trim().equals("")){
            Valid.textKosong(NumoratorCode,"Numorator Code");
        }else if(NemeratorSystem.getText().trim().equals("")){
            Valid.textKosong(NemeratorSystem,"Nemerator System");
        }else if(DenominatorCode.getText().trim().equals("")){
            Valid.textKosong(DenominatorCode,"Denominator Code");
        }else if(DenominatorSystem.getText().trim().equals("")){
            Valid.textKosong(DenominatorSystem,"Denominator System");
        }else if(RouteCode.getText().trim().equals("")){
            Valid.textKosong(RouteCode,"Route Code");
        }else if(RouteSystem.getText().trim().equals("")){
            Valid.textKosong(RouteSystem,"Route System");
        }else if(RouteDisplay.getText().trim().equals("")){
            Valid.textKosong(RouteDisplay,"Route Display");
        }else{
            if(Sequel.menyimpantf("satu_sehat_mapping_obat","?,?,?,?,?,?,?,?,?,?,?,?,?,?","Mapping KFA",14,new String[]{
                KodeBarang.getText(),KFACode.getText(),KFASystem.getText(),KFADisplay.getText(),FormCode.getText(),
                FormSystem.getText(),FormDisplay.getText(),NumoratorCode.getText(),NemeratorSystem.getText(),DenominatorCode.getText(),
                DenominatorSystem.getText(),RouteCode.getText(),RouteSystem.getText(),RouteDisplay.getText()
            })==true){
                tabMode.addRow(new String[]{
                    KFACode.getText(),KFASystem.getText(),KodeBarang.getText(),NamaBarang.getText(),KFADisplay.getText(),FormCode.getText(),
                    FormSystem.getText(),FormDisplay.getText(),NumoratorCode.getText(),NemeratorSystem.getText(),DenominatorCode.getText(),
                    DenominatorSystem.getText(),RouteCode.getText(),RouteSystem.getText(),RouteDisplay.getText()
                });
                emptTeks();
                LCount.setText(""+tabMode.getRowCount());
            }                
        }
}//GEN-LAST:event_BtnSimpanActionPerformed

    private void BtnSimpanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSimpanKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnSimpanActionPerformed(null);
        }else{Valid.pindah(evt,RouteDisplay, BtnBatal);}
}//GEN-LAST:event_BtnSimpanKeyPressed

    private void BtnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnBatalActionPerformed
        emptTeks();
}//GEN-LAST:event_BtnBatalActionPerformed

    private void BtnBatalKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnBatalKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            emptTeks();
        }else{Valid.pindah(evt, BtnSimpan, BtnHapus);}
}//GEN-LAST:event_BtnBatalKeyPressed

    private void BtnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapusActionPerformed
        if(Valid.hapusTabletf(tabMode,KodeBarang,"satu_sehat_mapping_obat","kode_brng")==true){
            tabMode.removeRow(tbJnsPerawatan.getSelectedRow());
            emptTeks();
            LCount.setText(""+tabMode.getRowCount());
        }
}//GEN-LAST:event_BtnHapusActionPerformed

    private void BtnHapusKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnHapusKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnHapusActionPerformed(null);
        }else{
            Valid.pindah(evt, BtnBatal, BtnEdit);
        }
}//GEN-LAST:event_BtnHapusKeyPressed

    private void BtnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnEditActionPerformed
        if(KFACode.getText().trim().equals("")){
            Valid.textKosong(KFACode,"KFA Code");
        }else if(KFASystem.getText().trim().equals("")){
            Valid.textKosong(KFASystem,"KFA System");
        }else if(KodeBarang.getText().trim().equals("")){
            Valid.textKosong(KodeBarang,"Obat/Alkes/BHP");
        }else if(KFADisplay.getText().trim().equals("")){
            Valid.textKosong(KFADisplay,"KFA Display");
        }else if(FormCode.getText().trim().equals("")){
            Valid.textKosong(FormCode,"Form Code");
        }else if(FormSystem.getText().trim().equals("")){
            Valid.textKosong(FormSystem,"Form System");
        }else if(FormDisplay.getText().trim().equals("")){
            Valid.textKosong(FormDisplay,"Form Display");
        }else if(NumoratorCode.getText().trim().equals("")){
            Valid.textKosong(NumoratorCode,"Numorator Code");
        }else if(NemeratorSystem.getText().trim().equals("")){
            Valid.textKosong(NemeratorSystem,"Nemerator System");
        }else if(DenominatorCode.getText().trim().equals("")){
            Valid.textKosong(DenominatorCode,"Denominator Code");
        }else if(DenominatorSystem.getText().trim().equals("")){
            Valid.textKosong(DenominatorSystem,"Denominator System");
        }else if(RouteCode.getText().trim().equals("")){
            Valid.textKosong(RouteCode,"Route Code");
        }else if(RouteSystem.getText().trim().equals("")){
            Valid.textKosong(RouteSystem,"Route System");
        }else if(RouteDisplay.getText().trim().equals("")){
            Valid.textKosong(RouteDisplay,"Route Display");
        }else{
            if(tbJnsPerawatan.getSelectedRow()>-1){
                if(Sequel.mengedittf("satu_sehat_mapping_obat","kode_brng=?","kode_brng=?,obat_code=?,obat_system=?,obat_display=?,"+
                        "form_code=?,form_system=?,form_display=?,numerator_code=?,numerator_system=?,denominator_code=?,denominator_system=?,"+
                        "route_code=?,route_system=?,route_display=?",15,new String[]{
                        KodeBarang.getText(),KFACode.getText(),KFASystem.getText(),KFADisplay.getText(),FormCode.getText(),
                        FormSystem.getText(),FormDisplay.getText(),NumoratorCode.getText(),NemeratorSystem.getText(),DenominatorCode.getText(),
                        DenominatorSystem.getText(),RouteCode.getText(),RouteSystem.getText(),RouteDisplay.getText(),
                        tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),2).toString()
                    })==true){
                    tabMode.setValueAt(KFACode.getText(),tbJnsPerawatan.getSelectedRow(),0);
                    tabMode.setValueAt(KFASystem.getText(),tbJnsPerawatan.getSelectedRow(),1);
                    tabMode.setValueAt(KodeBarang.getText(),tbJnsPerawatan.getSelectedRow(),2);
                    tabMode.setValueAt(NamaBarang.getText(),tbJnsPerawatan.getSelectedRow(),3);
                    tabMode.setValueAt(KFADisplay.getText(),tbJnsPerawatan.getSelectedRow(),4);
                    tabMode.setValueAt(FormCode.getText(),tbJnsPerawatan.getSelectedRow(),5);
                    tabMode.setValueAt(FormSystem.getText(),tbJnsPerawatan.getSelectedRow(),6);
                    tabMode.setValueAt(FormDisplay.getText(),tbJnsPerawatan.getSelectedRow(),7);
                    tabMode.setValueAt(NumoratorCode.getText(),tbJnsPerawatan.getSelectedRow(),8);
                    tabMode.setValueAt(NemeratorSystem.getText(),tbJnsPerawatan.getSelectedRow(),9);
                    tabMode.setValueAt(DenominatorCode.getText(),tbJnsPerawatan.getSelectedRow(),10);
                    tabMode.setValueAt(DenominatorSystem.getText(),tbJnsPerawatan.getSelectedRow(),11);
                    tabMode.setValueAt(RouteCode.getText(),tbJnsPerawatan.getSelectedRow(),12);
                    tabMode.setValueAt(RouteSystem.getText(),tbJnsPerawatan.getSelectedRow(),13);
                    tabMode.setValueAt(RouteDisplay.getText(),tbJnsPerawatan.getSelectedRow(),14);
                    emptTeks();
                }
            }                
        }
}//GEN-LAST:event_BtnEditActionPerformed

    private void BtnEditKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnEditKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnEditActionPerformed(null);
        }else{
            Valid.pindah(evt, BtnHapus, BtnPrint);
        }
}//GEN-LAST:event_BtnEditKeyPressed

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluarActionPerformed
        dispose();
}//GEN-LAST:event_BtnKeluarActionPerformed

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnKeluarKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            dispose();
        }else{Valid.pindah(evt,BtnEdit,TCari);}
}//GEN-LAST:event_BtnKeluarKeyPressed

    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPrintActionPerformed
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        if(tabMode.getRowCount()==0){
            JOptionPane.showMessageDialog(null,"Maaf, data sudah habis. Tidak ada data yang bisa anda print...!!!!");
            BtnBatal.requestFocus();
        }else if(tabMode.getRowCount()!=0){            
                Map<String, Object> param = new HashMap<>();    
                param.put("namars",akses.getnamars());
                param.put("alamatrs",akses.getalamatrs());
                param.put("kotars",akses.getkabupatenrs());
                param.put("propinsirs",akses.getpropinsirs());
                param.put("kontakrs",akses.getkontakrs());
                param.put("emailrs",akses.getemailrs());   
                param.put("logo",Sequel.cariGambar("select setting.logo from setting")); 
                param.put("parameter","%"+TCari.getText().trim()+"%");
                Valid.MyReport("rptMapingKFASatuSehat.jasper","report","::[ Mapping Obat/Alkes/BHP Satu Sehat Kemenkes ]::",param);            
        }
        this.setCursor(Cursor.getDefaultCursor());
}//GEN-LAST:event_BtnPrintActionPerformed

    private void BtnPrintKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnPrintKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnPrintActionPerformed(null);
        }else{
            Valid.pindah(evt, BtnEdit, BtnKeluar);
        }
}//GEN-LAST:event_BtnPrintKeyPressed

    private void TCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TCariKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            BtnCariActionPerformed(null);
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            BtnCari.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            BtnKeluar.requestFocus();
        }
}//GEN-LAST:event_TCariKeyPressed

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCariActionPerformed
        tampil();
}//GEN-LAST:event_BtnCariActionPerformed

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnCariKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnCariActionPerformed(null);
        }else{
            Valid.pindah(evt, TCari, BtnAll);
        }
}//GEN-LAST:event_BtnCariKeyPressed

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAllActionPerformed
        TCari.setText("");
        tampil();
}//GEN-LAST:event_BtnAllActionPerformed

    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnAllKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            TCari.setText("");
            tampil();
        }else{
            Valid.pindah(evt, BtnPrint, BtnKeluar);
        }
}//GEN-LAST:event_BtnAllKeyPressed

    private void tbJnsPerawatanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbJnsPerawatanMouseClicked
        if(tabMode.getRowCount()!=0){
            try {
                getData();
                BtnUpdateOnline.setEnabled(tbJnsPerawatan.getSelectedRow() >= 0);
                BtnKirimMed.setEnabled(tbJnsPerawatan.getSelectedRow() >= 0);
            } catch (java.lang.NullPointerException e) {
            }
        }
}//GEN-LAST:event_tbJnsPerawatanMouseClicked

    private void tbJnsPerawatanKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tbJnsPerawatanKeyReleased
        if(tabMode.getRowCount()!=0){
            if((evt.getKeyCode()==KeyEvent.VK_ENTER)||(evt.getKeyCode()==KeyEvent.VK_UP)||(evt.getKeyCode()==KeyEvent.VK_DOWN)){
                try {
                    getData();
                    BtnUpdateOnline.setEnabled(tbJnsPerawatan.getSelectedRow() >= 0);
                    BtnKirimMed.setEnabled(tbJnsPerawatan.getSelectedRow() >= 0);
                } catch (java.lang.NullPointerException e) {
                }
            }
        }
    }//GEN-LAST:event_tbJnsPerawatanKeyReleased

    private void ChkInputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ChkInputActionPerformed
        isForm();
    }//GEN-LAST:event_ChkInputActionPerformed

    private void KFACodeKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KFACodeKeyPressed
        Valid.pindah(evt, TCari, KFASystem);
    }//GEN-LAST:event_KFACodeKeyPressed

    private void KFASystemKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KFASystemKeyPressed
        Valid.pindah(evt, btnBarang, KFADisplay);
    }//GEN-LAST:event_KFASystemKeyPressed

    private void KFADisplayKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KFADisplayKeyPressed
        Valid.pindah(evt, KFASystem, FormCode);
    }//GEN-LAST:event_KFADisplayKeyPressed

    private void FormCodeKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_FormCodeKeyPressed
        Valid.pindah(evt, KFADisplay, FormSystem);
    }//GEN-LAST:event_FormCodeKeyPressed

    private void FormSystemKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_FormSystemKeyPressed
        Valid.pindah(evt, FormCode, FormDisplay);
    }//GEN-LAST:event_FormSystemKeyPressed

    private void FormDisplayKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_FormDisplayKeyPressed
        Valid.pindah(evt, FormSystem, NumoratorCode);
    }//GEN-LAST:event_FormDisplayKeyPressed

    private void NumoratorCodeKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NumoratorCodeKeyPressed
        Valid.pindah(evt, FormDisplay, NemeratorSystem);
    }//GEN-LAST:event_NumoratorCodeKeyPressed

    private void NemeratorSystemKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NemeratorSystemKeyPressed
        Valid.pindah(evt, NumoratorCode, DenominatorCode);
    }//GEN-LAST:event_NemeratorSystemKeyPressed

    private void DenominatorCodeKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DenominatorCodeKeyPressed
        Valid.pindah(evt, NemeratorSystem, DenominatorSystem);
    }//GEN-LAST:event_DenominatorCodeKeyPressed

    private void DenominatorSystemKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DenominatorSystemKeyPressed
        Valid.pindah(evt, DenominatorCode, RouteCode);
    }//GEN-LAST:event_DenominatorSystemKeyPressed

    private void RouteCodeKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_RouteCodeKeyPressed
        Valid.pindah(evt, DenominatorSystem, RouteSystem);
    }//GEN-LAST:event_RouteCodeKeyPressed

    private void RouteSystemKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_RouteSystemKeyPressed
        Valid.pindah(evt, RouteCode, RouteDisplay);
    }//GEN-LAST:event_RouteSystemKeyPressed

    private void RouteDisplayKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_RouteDisplayKeyPressed
        Valid.pindah(evt, RouteSystem, BtnSimpan);
    }//GEN-LAST:event_RouteDisplayKeyPressed

    private void btnKfaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKfaActionPerformed
        kfa.isCek();
        kfa.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
        kfa.setLocationRelativeTo(internalFrame1);
        kfa.setVisible(true);
    }//GEN-LAST:event_btnKfaActionPerformed

    private void btnKfaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnKfaKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnKfaKeyPressed

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            SatuSehatMapingObatAlkesCustom dialog = new SatuSehatMapingObatAlkesCustom(new javax.swing.JFrame(), true);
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
    private widget.Button BtnAll;
    private widget.Button BtnBatal;
    private widget.Button BtnCari;
    private widget.Button BtnEdit;
    private widget.Button BtnHapus;
    private widget.Button BtnKeluar;
    private widget.Button BtnPrint;
    private widget.Button BtnSimpan;
    private widget.CekBox ChkInput;
    private widget.TextBox DenominatorCode;
    private widget.TextBox DenominatorSystem;
    private widget.TextBox FormCode;
    private widget.TextBox FormDisplay;
    private widget.PanelBiasa FormInput;
    private widget.TextBox FormSystem;
    private widget.TextBox KFACode;
    private widget.TextBox KFADisplay;
    private widget.TextBox KFASystem;
    private widget.TextBox KodeBarang;
    private widget.Label LCount;
    private widget.TextBox NamaBarang;
    private widget.TextBox NemeratorSystem;
    private widget.TextBox NumoratorCode;
    private javax.swing.JPanel PanelInput;
    private widget.TextBox RouteCode;
    private widget.TextBox RouteDisplay;
    private widget.TextBox RouteSystem;
    private widget.ScrollPane Scroll;
    private widget.TextBox TCari;
    private widget.Button btnBarang;
    private widget.Button btnKfa;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel10;
    private widget.Label jLabel11;
    private widget.Label jLabel12;
    private widget.Label jLabel13;
    private widget.Label jLabel14;
    private widget.Label jLabel15;
    private widget.Label jLabel16;
    private widget.Label jLabel17;
    private widget.Label jLabel18;
    private widget.Label jLabel4;
    private widget.Label jLabel5;
    private widget.Label jLabel6;
    private widget.Label jLabel7;
    private widget.Label jLabel8;
    private widget.Label jLabel9;
    private javax.swing.JPanel jPanel3;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.Table tbJnsPerawatan;
    // End of variables declaration//GEN-END:variables
    private widget.Button BtnAutoMapping;
    private widget.Button BtnMappingOnline;
    private widget.Button BtnUpdateOnline;
    private widget.Button BtnKirimMed;

    /** Ekstrak unit ukur dari kekuatan zat aktif, mis: "125 mg" → "mg", "10 mg/1 mL" → "mg" */
    private String safeCell(Object v) {
        if (v == null) return "";
        String s = v.toString().trim();
        return "null".equalsIgnoreCase(s) ? "" : s;
    }

    private String lookupNumeratorByKfa(String kfaCode) {
        if (kfaCode == null || kfaCode.isEmpty()) return "";
        PreparedStatement p = null;
        ResultSet r = null;
        try {
            p = koneksi.prepareStatement(
                "SELECT paket_obat_ucum_cs_code, active_ingredients_kekuatan " +
                "FROM satu_sehat_kfa_terbaru_detail WHERE kfa_code=?");
            p.setString(1, kfaCode);
            r = p.executeQuery();
            if (r.next()) {
                String ucum = r.getString(1);
                if (ucum != null && !ucum.trim().isEmpty()) return ucum.trim();
                String derived = extractUnit(r.getString(2));
                return "1".equals(derived) ? "" : derived;
            }
        } catch (Exception ex) {
            System.out.println("lookupNumeratorByKfa: " + ex);
        } finally {
            try { if (r != null) r.close(); } catch (Exception ignored) {}
            try { if (p != null) p.close(); } catch (Exception ignored) {}
        }
        return "";
    }

    private String extractUnit(String kekuatan) {
        if (kekuatan == null || kekuatan.isEmpty()) return "1";
        java.util.regex.Matcher m = java.util.regex.Pattern
            .compile("[\\d,\\.]+\\s*([a-zA-Z]+)").matcher(kekuatan);
        if (m.find()) {
            String unit = m.group(1).toLowerCase();
            // Normalisasi unit umum
            if (unit.equals("mcg") || unit.equals("μg") || unit.equals("ug")) return "mcg";
            if (unit.equals("mg"))  return "mg";
            if (unit.equals("ml") || unit.equals("ml")) return "mL";
            if (unit.equals("g"))   return "g";
            if (unit.equals("iu"))  return "IU";
            if (unit.equals("meq")) return "mEq";
            return m.group(1);
        }
        return "1";
    }

    /** Map kode BS (dosage form KFA) → kode HL7 v3 OrderableDrugForm */
    private static final java.util.Map<String,String> BS_TO_HL7;
    /** Map kode BS → {route_code, route_display} sesuai WHO ATC */
    private static final java.util.Map<String,String[]> BS_TO_ROUTE;
    static {
        BS_TO_HL7 = new HashMap<>();
        // Tablet & sejenisnya
        BS_TO_HL7.put("BS066","TAB");   // Tablet
        BS_TO_HL7.put("BS074","TAB");   // Tablet Cepat Larut
        BS_TO_HL7.put("BS072","TAB");   // Tablet Disintegrasi Oral
        BS_TO_HL7.put("BS073","TAB");   // Tablet Dispersibel
        BS_TO_HL7.put("BS067","TAB");   // Tablet Effervescent
        BS_TO_HL7.put("BS068","TAB");   // Tablet Hisap
        BS_TO_HL7.put("BS069","CHEWBAR");// Tablet Kunyah
        BS_TO_HL7.put("BS071","ENTAB"); // Tablet Pelepasan Lambat
        BS_TO_HL7.put("BS076","ENTAB"); // Tablet Salut Enterik
        BS_TO_HL7.put("BS075","TAB");   // Tablet Salut Gula
        BS_TO_HL7.put("BS077","TAB");   // Tablet Salut Selaput
        BS_TO_HL7.put("BS078","TAB");   // Tablet Sublingual
        BS_TO_HL7.put("BS080","TAB");   // Tablet Vaginal
        // Kaplet
        BS_TO_HL7.put("BS022","TAB");   // Kaplet
        BS_TO_HL7.put("BS028","CHEWBAR");// Kaplet Kunyah
        BS_TO_HL7.put("BS026","ENTAB"); // Kaplet Pelepasan Lambat
        BS_TO_HL7.put("BS025","TAB");   // Kaplet Salut Gula
        BS_TO_HL7.put("BS023","TAB");   // Kaplet Salut Selaput
        BS_TO_HL7.put("BS098","TAB");   // Orodispersible Film
        // Kapsul
        BS_TO_HL7.put("BS019","CAP");   // Kapsul
        BS_TO_HL7.put("BS020","CAP");   // Kapsul Lunak
        BS_TO_HL7.put("BS021","CAP");   // Kapsul Pelepasan Lambat
        // Sirup & cair oral → UCUM: mL
        BS_TO_HL7.put("BS055","mL");   // Sirup
        BS_TO_HL7.put("BS056","mL");   // Sirup Kering
        BS_TO_HL7.put("BS009","mL");   // Eliksir
        BS_TO_HL7.put("BS010","mL");   // Emulsi
        BS_TO_HL7.put("BS032","mL");   // Larutan
        BS_TO_HL7.put("BS060","mL");   // Suspensi
        BS_TO_HL7.put("BS099","mL");   // Cairan Obat Dalam
        BS_TO_HL7.put("BS087","mL");   // Tetes Oral (Oral Drops)
        BS_TO_HL7.put("BS004","mL");   // Oral Spray
        BS_TO_HL7.put("BS036","mL");   // Obat Kumur
        BS_TO_HL7.put("BS083","CHEWBAR");// Chewing Gum → v3
        // Serbuk/Granul oral → UCUM: g
        BS_TO_HL7.put("BS047","g");    // Serbuk Oral
        BS_TO_HL7.put("BS016","GRAN"); // Granula → v3
        BS_TO_HL7.put("BS054","g");    // Serbuk Effervescent
        // Injeksi/Infus cair → UCUM: mL
        BS_TO_HL7.put("BS035","mL");   // Infus
        BS_TO_HL7.put("BS034","mL");   // Larutan Injeksi
        BS_TO_HL7.put("BS061","mL");   // Suspensi Injeksi
        BS_TO_HL7.put("BS063","mL");   // Cairan Steril
        BS_TO_HL7.put("BS018","mL");   // Implant
        BS_TO_HL7.put("BS058","mL");   // Subdermal Implants
        // Serbuk Injeksi → UCUM: vial (1 vial per dosis)
        BS_TO_HL7.put("BS049","vial"); // Serbuk Injeksi
        BS_TO_HL7.put("BS050","vial"); // Serbuk Injeksi Liofilisasi
        BS_TO_HL7.put("BS051","vial"); // Serbuk Infus
        // Inhalasi
        BS_TO_HL7.put("BS002","INHL"); // Aerosol Metered Dose → v3
        BS_TO_HL7.put("BS003","INHL"); // Aerosol Spray → v3
        BS_TO_HL7.put("BS033","mL");   // Larutan Inhalasi → UCUM
        BS_TO_HL7.put("BS097","mL");   // Suspensi Inhalasi → UCUM
        BS_TO_HL7.put("BS048","INHL"); // Serbuk Inhaler → v3
        BS_TO_HL7.put("BS012","INHL"); // Gas → v3
        // Topikal semi-solid → UCUM: g
        BS_TO_HL7.put("BS042","g");    // Salep
        BS_TO_HL7.put("BS030","g");    // Krim
        BS_TO_HL7.put("BS013","g");    // Gel
        BS_TO_HL7.put("BS038","g");    // Pasta
        BS_TO_HL7.put("BS040","PATCH");// Patch → v3
        BS_TO_HL7.put("BS091","PATCH");// Tulle/Plester Obat → v3
        // Topikal cair → UCUM: mL
        BS_TO_HL7.put("BS100","mL");   // Cairan Obat Luar
        BS_TO_HL7.put("BS062","mL");   // Suspensi Cairan Obat Luar
        BS_TO_HL7.put("BS052","g");    // Serbuk Obat Luar → UCUM: g
        BS_TO_HL7.put("BS044","mL");   // Sampo
        BS_TO_HL7.put("BS007","mL");   // Topical Spray
        // Mata & Telinga → UCUM: mL atau g
        BS_TO_HL7.put("BS064","mL");   // Cairan Mata
        BS_TO_HL7.put("BS084","mL");   // Tetes Mata
        BS_TO_HL7.put("BS043","g");    // Salep Mata
        BS_TO_HL7.put("BS014","g");    // Gel Mata
        BS_TO_HL7.put("BS086","mL");   // Tetes Telinga
        BS_TO_HL7.put("BS088","mL");   // Tetes Mata Dan Telinga
        BS_TO_HL7.put("BS085","mL");   // Tetes Hidung
        BS_TO_HL7.put("BS045","mL");   // Semprot Hidung
        // Rektal/Vaginal
        BS_TO_HL7.put("BS059","SUPP"); // Supositoria → v3
        BS_TO_HL7.put("BS011","mL");   // Enema → UCUM: mL
        BS_TO_HL7.put("BS037","SUPP"); // Ovula → v3
        BS_TO_HL7.put("BS041","SUPP"); // Pessary → v3
        BS_TO_HL7.put("BS080","TAB");  // Tablet Vaginal → v3
        BS_TO_HL7.put("BS092","g");    // Vaginal Cream → UCUM: g
        BS_TO_HL7.put("BS093","g");    // Vaginal Gel → UCUM: g
        BS_TO_HL7.put("BS095","SUPP"); // Vaginal Ring → v3

        BS_TO_ROUTE = new HashMap<>();
        // Oral
        for (String c : new String[]{"BS066","BS074","BS072","BS073","BS067","BS068","BS069",
            "BS071","BS076","BS075","BS077","BS078","BS022","BS028","BS026","BS025","BS023",
            "BS098","BS019","BS020","BS021","BS055","BS056","BS009","BS010","BS032","BS060",
            "BS099","BS087","BS004","BS036","BS083","BS047","BS016","BS054"})
            BS_TO_ROUTE.put(c, new String[]{"O","Oral"});
        // Sublingual
        BS_TO_ROUTE.put("BS078", new String[]{"SL","Sublingual"});
        // Parenteral
        for (String c : new String[]{"BS035","BS034","BS061","BS049","BS050","BS051","BS063","BS018","BS058"})
            BS_TO_ROUTE.put(c, new String[]{"P","Parenteral"});
        // Inhalasi
        for (String c : new String[]{"BS002","BS003","BS033","BS097","BS048","BS012"})
            BS_TO_ROUTE.put(c, new String[]{"Inhal","Inhalasi (dihirup)"});
        // Topikal/Dermal
        for (String c : new String[]{"BS042","BS030","BS013","BS038","BS040","BS091",
            "BS100","BS062","BS052","BS044","BS007"})
            BS_TO_ROUTE.put(c, new String[]{"D","Dermal"});
        // Mata & Telinga
        for (String c : new String[]{"BS064","BS084","BS043","BS014","BS086","BS088"})
            BS_TO_ROUTE.put(c, new String[]{"T","Topikal"});
        // Nasal
        BS_TO_ROUTE.put("BS085", new String[]{"N","Nasal"});
        BS_TO_ROUTE.put("BS045", new String[]{"N","Nasal"});
        // Rektal
        BS_TO_ROUTE.put("BS059", new String[]{"R","Rektal"});
        BS_TO_ROUTE.put("BS011", new String[]{"R","Rektal"});
        // Vaginal
        for (String c : new String[]{"BS037","BS041","BS080","BS092","BS093","BS095"})
            BS_TO_ROUTE.put(c, new String[]{"V","Vaginal"});
    }

    /**
     * Ekstrak kekuatan zat aktif dari nama obat lokal.
     * Contoh: "Amoxicillin 500mg Kapsul" → "500mg"
     *         "Infus NaCl 0.9% 500mL"    → "500mL"
     * Mengembalikan string kosong jika tidak ditemukan.
     */
    private String extractStrength(String namaObat) {
        if (namaObat == null) return "";
        // Cari pola angka+satuan seperti: 500mg, 1g, 250mcg, 10mg/5ml, 0.9%, 500IU
        java.util.regex.Matcher m = java.util.regex.Pattern
            .compile("(\\d+[.,]?\\d*)\\s*(mg|mcg|g|ml|iu|meq|mmol|%)",
                     java.util.regex.Pattern.CASE_INSENSITIVE)
            .matcher(namaObat);
        if (m.find()) {
            return m.group(1).replace(",", ".") + m.group(2).toLowerCase();
        }
        return "";
    }

    /**
     * Deteksi daftar kode BS yang mungkin dari nama obat lokal.
     * Contoh: "Serbuk Injeksi" → ["BS049","BS050","BS051"]
     *         "Tablet"         → ["BS066","BS074","BS022","BS023","BS025","BS077"]
     * Mengembalikan null jika tidak terdeteksi (tidak filter form).
     */
    private String[] detectFormBsCodes(String namaObat) {
        if (namaObat == null) return null;
        String f = namaObat.toLowerCase();
        if (f.contains("serbuk injeksi") || f.contains("serbuk inj"))
            return new String[]{"BS049","BS050"};
        if (f.contains("serbuk infus"))
            return new String[]{"BS051"};
        if (f.contains("liofilisasi"))
            return new String[]{"BS050"};
        if (f.contains("larutan injeksi") || (f.contains("injeksi") && !f.contains("serbuk")))
            return new String[]{"BS034","BS061"};
        if (f.contains("infus"))
            return new String[]{"BS035","BS063"};
        if (f.contains("sirup kering"))
            return new String[]{"BS056"};
        if (f.contains("sirup"))
            return new String[]{"BS055","BS056"};
        if (f.contains("suspensi"))
            return new String[]{"BS060","BS061"};
        if (f.contains("kaplet"))
            return new String[]{"BS022","BS023","BS025","BS026","BS028"};
        if (f.contains("tablet"))
            return new String[]{"BS066","BS067","BS068","BS069","BS071","BS072","BS073","BS074","BS075","BS076","BS077","BS078"};
        if (f.contains("kapsul lunak"))
            return new String[]{"BS020"};
        if (f.contains("kapsul"))
            return new String[]{"BS019","BS020","BS021"};
        if (f.contains("salep mata"))
            return new String[]{"BS043"};
        if (f.contains("tetes mata") || f.contains("cairan mata"))
            return new String[]{"BS084","BS064"};
        if (f.contains("tetes telinga"))
            return new String[]{"BS086"};
        if (f.contains("tetes hidung"))
            return new String[]{"BS085"};
        if (f.contains("salep"))
            return new String[]{"BS042","BS043"};
        if (f.contains("krim") || f.contains("cream"))
            return new String[]{"BS030","BS092"};
        if (f.contains("gel"))
            return new String[]{"BS013","BS014","BS093"};
        if (f.contains("suppositoria") || f.contains("supositoria"))
            return new String[]{"BS059"};
        if (f.contains("ovula"))
            return new String[]{"BS037"};
        if (f.contains("patch") || f.contains("plester"))
            return new String[]{"BS040","BS091"};
        if (f.contains("inhaler") || f.contains("aerosol"))
            return new String[]{"BS002","BS003","BS048"};
        if (f.contains("larutan"))
            return new String[]{"BS032","BS033","BS034"};
        if (f.contains("serbuk"))
            return new String[]{"BS047","BS048","BS052","BS054"};
        return null; // tidak terdeteksi, jangan filter form
    }

    /**
     * Bangun IN clause SQL dari array BS codes.
     * Contoh: ["BS049","BS050"] → "('BS049','BS050')"
     */
    private String buildInClause(String[] codes) {
        StringBuilder sb = new StringBuilder("(");
        for (int i = 0; i < codes.length; i++) {
            sb.append("'").append(codes[i]).append("'");
            if (i < codes.length - 1) sb.append(",");
        }
        sb.append(")");
        return sb.toString();
    }

    /** Tentukan system URI yang benar untuk denominator code */
    private String denominatorSystemFor(String denCode) {
        if (denCode == null) return "http://unitsofmeasure.org";
        switch (denCode) {
            case "TAB": case "CAP": case "ENTAB": case "CHEWBAR":
            case "GRAN": case "SUPP": case "PATCH": case "INHL":
                return "http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm";
            default:
                return "http://unitsofmeasure.org";
        }
    }

    /** Ambil kode satuan dosis berdasarkan kode BS, fallback ke nama */
    private String deriveDenominator(String bsCode, String dosageForm) {
        if (bsCode != null && BS_TO_HL7.containsKey(bsCode)) return BS_TO_HL7.get(bsCode);
        // Fallback: derive dari nama
        if (dosageForm == null) return "1";
        String f = dosageForm.toLowerCase();
        if (f.contains("tablet") || f.contains("kaplet")) return "TAB";
        if (f.contains("kapsul")) return "CAP";
        if (f.contains("serbuk injeksi") || f.contains("serbuk infus")) return "vial"; // harus sebelum "infus"/"injeksi"
        if (f.contains("sirup") || f.contains("eliksir") || f.contains("suspensi")) return "mL";
        if (f.contains("infus") || f.contains("injeksi") || f.contains("larutan injeksi")) return "mL";
        if (f.contains("larutan") || f.contains("tetes") || f.contains("cairan")) return "mL";
        if (f.contains("salep") || f.contains("krim") || f.contains("gel") || f.contains("pasta")) return "g";
        if (f.contains("patch") || f.contains("plester")) return "PATCH";
        if (f.contains("suppositoria") || f.contains("supositoria") || f.contains("ovula")) return "SUPP";
        if (f.contains("aerosol") || f.contains("inhaler") || f.contains("inhalasi")) return "INHL";
        if (f.contains("serbuk") || f.contains("granul")) return "g";
        return "1";
    }

    /** Ambil route code & display (WHO ATC) berdasarkan kode BS */
    private String[] deriveRoute(String bsCode, String dosageForm) {
        if (bsCode != null && BS_TO_ROUTE.containsKey(bsCode)) return BS_TO_ROUTE.get(bsCode);
        // Fallback: derive dari nama
        if (dosageForm == null) return new String[]{"O","Oral"};
        String f = dosageForm.toLowerCase();
        if (f.contains("infus") || f.contains("injeksi") || f.contains("intravena")) return new String[]{"P","Parenteral"};
        if (f.contains("inhalasi") || f.contains("aerosol") || f.contains("inhaler"))  return new String[]{"Inhal","Inhalasi (dihirup)"};
        if (f.contains("suppositoria") || f.contains("supositoria") || f.contains("enema")) return new String[]{"R","Rektal"};
        if (f.contains("vaginal")) return new String[]{"V","Vaginal"};
        if (f.contains("hidung")) return new String[]{"N","Nasal"};
        if (f.contains("mata") || f.contains("telinga")) return new String[]{"T","Topikal"};
        if (f.contains("salep") || f.contains("krim") || f.contains("gel") || f.contains("patch")) return new String[]{"D","Dermal"};
        return new String[]{"O","Oral"};
    }

    // Kamus ejaan Indonesia → nama INN internasional (untuk fallback pencarian)
    private static final java.util.Map<String, String> KAMUS_INN;
    // Kamus nama brand/dagang → nama generik INN
    private static final java.util.Map<String, String> KAMUS_BRAND;
    static {
        KAMUS_INN = new java.util.HashMap<>();
        // Antibiotik
        KAMUS_INN.put("amoksisilin","amoxicillin");     KAMUS_INN.put("ampisilin","ampicillin");
        KAMUS_INN.put("seftriakson","ceftriaxone");     KAMUS_INN.put("sefuroksim","cefuroxime");
        KAMUS_INN.put("sefotaksim","cefotaxime");       KAMUS_INN.put("seftazidim","ceftazidime");
        KAMUS_INN.put("sefaleksin","cephalexin");       KAMUS_INN.put("sefadroksil","cefadroxil");
        KAMUS_INN.put("sefepim","cefepime");            KAMUS_INN.put("sefpirom","cefpirome");
        KAMUS_INN.put("siprofloksasin","ciprofloxacin"); KAMUS_INN.put("levofloksasin","levofloxacin");
        KAMUS_INN.put("moksiflokasin","moxifloxacin");  KAMUS_INN.put("ofloksasin","ofloxacin");
        KAMUS_INN.put("kloramfenikol","chloramphenicol"); KAMUS_INN.put("tetrasiklin","tetracycline");
        KAMUS_INN.put("doksisiklin","doxycycline");     KAMUS_INN.put("eritromisin","erythromycin");
        KAMUS_INN.put("azitromisin","azithromycin");    KAMUS_INN.put("klaritromisin","clarithromycin");
        KAMUS_INN.put("gentamisin","gentamicin");       KAMUS_INN.put("amikasin","amikacin");
        KAMUS_INN.put("vankomisin","vancomycin");       KAMUS_INN.put("teikoplanin","teicoplanin");
        KAMUS_INN.put("metronidazol","metronidazole");  KAMUS_INN.put("flukonazol","fluconazole");
        KAMUS_INN.put("itrakonazol","itraconazole");    KAMUS_INN.put("ketokonazol","ketoconazole");
        KAMUS_INN.put("nistatin","nystatin");           KAMUS_INN.put("kotrimoksazol","cotrimoxazole");
        KAMUS_INN.put("trimetoprim","trimethoprim");    KAMUS_INN.put("linezolid","linezolid");
        // Kortikosteroid
        KAMUS_INN.put("deksametason","dexamethasone");  KAMUS_INN.put("metilprednisolon","methylprednisolone");
        KAMUS_INN.put("prednisolon","prednisolone");    KAMUS_INN.put("prednison","prednisone");
        KAMUS_INN.put("hidrokortison","hydrocortisone"); KAMUS_INN.put("budesonid","budesonide");
        KAMUS_INN.put("beklometason","beclomethasone"); KAMUS_INN.put("triamsinolon","triamcinolone");
        // Antihipertensi / Kardio
        KAMUS_INN.put("amlodipin","amlodipine");        KAMUS_INN.put("nifedipin","nifedipine");
        KAMUS_INN.put("nikardipin","nicardipine");      KAMUS_INN.put("diltiazem","diltiazem");
        KAMUS_INN.put("verapamil","verapamil");         KAMUS_INN.put("kaptopril","captopril");
        KAMUS_INN.put("lisinopril","lisinopril");       KAMUS_INN.put("enalapril","enalapril");
        KAMUS_INN.put("ramipril","ramipril");           KAMUS_INN.put("kandesartan","candesartan");
        KAMUS_INN.put("valsartan","valsartan");         KAMUS_INN.put("losartan","losartan");
        KAMUS_INN.put("irbesartan","irbesartan");       KAMUS_INN.put("telmisartan","telmisartan");
        KAMUS_INN.put("bisoprolol","bisoprolol");       KAMUS_INN.put("metoprolol","metoprolol");
        KAMUS_INN.put("karvedilol","carvedilol");       KAMUS_INN.put("propranolol","propranolol");
        KAMUS_INN.put("atenolol","atenolol");           KAMUS_INN.put("amiodaron","amiodarone");
        KAMUS_INN.put("digoksin","digoxin");            KAMUS_INN.put("spironolakton","spironolactone");
        KAMUS_INN.put("furosemid","furosemide");        KAMUS_INN.put("hidroklorotiazid","hydrochlorothiazide");
        KAMUS_INN.put("klopidogrel","clopidogrel");     KAMUS_INN.put("warfarin","warfarin");
        KAMUS_INN.put("heparin","heparin");             KAMUS_INN.put("enoksaparin","enoxaparin");
        KAMUS_INN.put("simvastatin","simvastatin");     KAMUS_INN.put("atorvastatin","atorvastatin");
        KAMUS_INN.put("rosuvastatin","rosuvastatin");   KAMUS_INN.put("pravastatin","pravastatin");
        KAMUS_INN.put("dobutamin","dobutamine");        KAMUS_INN.put("dopamin","dopamine");
        KAMUS_INN.put("epinefrin","epinephrine");       KAMUS_INN.put("norepinefrin","norepinephrine");
        KAMUS_INN.put("adrenalin","epinephrine");       KAMUS_INN.put("noradrenalin","norepinephrine");
        // GI
        KAMUS_INN.put("omeprazol","omeprazole");        KAMUS_INN.put("pantoprazol","pantoprazole");
        KAMUS_INN.put("lansoprazol","lansoprazole");    KAMUS_INN.put("esomeprazol","esomeprazole");
        KAMUS_INN.put("rabeprazol","rabeprazole");      KAMUS_INN.put("ranitidin","ranitidine");
        KAMUS_INN.put("famotidin","famotidine");        KAMUS_INN.put("simetidin","cimetidine");
        KAMUS_INN.put("metoklopramid","metoclopramide"); KAMUS_INN.put("domperidon","domperidone");
        KAMUS_INN.put("hiosin","hyoscine");             KAMUS_INN.put("atropin","atropine");
        KAMUS_INN.put("sukralfat","sucralfate");        KAMUS_INN.put("misoprostol","misoprostol");
        KAMUS_INN.put("ondansetron","ondansetron");     KAMUS_INN.put("granisetron","granisetron");
        // Analgetik / Antiinflamasi
        KAMUS_INN.put("parasetamol","paracetamol");     KAMUS_INN.put("diklofenak","diclofenac");
        KAMUS_INN.put("natrium diklofenak","diclofenac sodium");
        KAMUS_INN.put("meloksikam","meloxicam");        KAMUS_INN.put("piroksikam","piroxicam");
        KAMUS_INN.put("ketorolak","ketorolac");         KAMUS_INN.put("indometasin","indomethacin");
        KAMUS_INN.put("asam mefenamat","mefenamic acid"); KAMUS_INN.put("tramadol","tramadol");
        KAMUS_INN.put("morfin","morphine");             KAMUS_INN.put("kodein","codeine");
        KAMUS_INN.put("petidin","pethidine");           KAMUS_INN.put("fentanil","fentanyl");
        // Neurologi / Psikiatri
        KAMUS_INN.put("fenitoin","phenytoin");          KAMUS_INN.put("fenobarbital","phenobarbital");
        KAMUS_INN.put("karbamazepin","carbamazepine");  KAMUS_INN.put("klonazepam","clonazepam");
        KAMUS_INN.put("asam valproat","valproic acid"); KAMUS_INN.put("levetirasetam","levetiracetam");
        KAMUS_INN.put("diazepam","diazepam");           KAMUS_INN.put("midazolam","midazolam");
        KAMUS_INN.put("alprazolam","alprazolam");       KAMUS_INN.put("haloperidol","haloperidol");
        KAMUS_INN.put("risperidon","risperidone");      KAMUS_INN.put("klorpromazin","chlorpromazine");
        KAMUS_INN.put("amitriptilin","amitriptyline");  KAMUS_INN.put("fluoksetin","fluoxetine");
        // Elektrolit / Nutrisi
        KAMUS_INN.put("natrium klorida","sodium chloride"); KAMUS_INN.put("kalium klorida","potassium chloride");
        KAMUS_INN.put("kalsium glukonat","calcium gluconate"); KAMUS_INN.put("magnesium sulfat","magnesium sulphate");
        KAMUS_INN.put("asam askorbat","ascorbic acid"); KAMUS_INN.put("tiamin","thiamine");
        KAMUS_INN.put("piridoksin","pyridoxine");       KAMUS_INN.put("sianokobalamin","cyanocobalamin");
        KAMUS_INN.put("asam folat","folic acid");       KAMUS_INN.put("retinol","retinol");
        KAMUS_INN.put("kolekalsiferol","cholecalciferol"); KAMUS_INN.put("tokoferol","tocopherol");
        KAMUS_INN.put("asam traneksamat","tranexamic acid");
        // Antidiabetes
        KAMUS_INN.put("glibenklamid","glibenclamide");  KAMUS_INN.put("glimepirid","glimepiride");
        KAMUS_INN.put("glipizid","glipizide");          KAMUS_INN.put("metformin","metformin");
        KAMUS_INN.put("akarbose","acarbose");           KAMUS_INN.put("sitagliptin","sitagliptin");
        // Bronkodilator / Respirasi
        KAMUS_INN.put("salbutamol","salbutamol");       KAMUS_INN.put("terbutalin","terbutaline");
        KAMUS_INN.put("aminofilin","aminophylline");    KAMUS_INN.put("teofilin","theophylline");
        KAMUS_INN.put("ipratropium","ipratropium");     KAMUS_INN.put("tiotropium","tiotropium");
        KAMUS_INN.put("budesonid","budesonide");        KAMUS_INN.put("flutikazon","fluticasone");
        KAMUS_INN.put("ambroksol","ambroxol");          KAMUS_INN.put("bromheksin","bromhexine");
        KAMUS_INN.put("asetilsistein","acetylcysteine"); KAMUS_INN.put("dekstrometorfan","dextromethorphan");
        // Antihistamin
        KAMUS_INN.put("klorfeniramin","chlorphenamine"); KAMUS_INN.put("difenhidramin","diphenhydramine");
        KAMUS_INN.put("setirizin","cetirizine");        KAMUS_INN.put("loratadin","loratadine");
        KAMUS_INN.put("feksofenadin","fexofenadine");   KAMUS_INN.put("desloratadin","desloratadine");
        // Lain-lain
        KAMUS_INN.put("skopolamin","scopolamine");      KAMUS_INN.put("neostigmin","neostigmine");
        KAMUS_INN.put("suksinilkolin","succinylcholine"); KAMUS_INN.put("rokuronium","rocuronium");
        KAMUS_INN.put("vekuronium","vecuronium");       KAMUS_INN.put("propofol","propofol");
        KAMUS_INN.put("ketamin","ketamine");            KAMUS_INN.put("tiopental","thiopental");
        KAMUS_INN.put("isofluran","isoflurane");        KAMUS_INN.put("sevofluran","sevoflurane");
        KAMUS_INN.put("oksitosin","oxytocin");          KAMUS_INN.put("ergometrin","ergometrine");
        KAMUS_INN.put("fitomenadion","phytomenadione"); KAMUS_INN.put("vitamin k","phytomenadione");
        KAMUS_INN.put("povidon iodine","povidone iodine"); KAMUS_INN.put("povidon iodin","povidone iodine");

        KAMUS_BRAND = new java.util.HashMap<>();
        // Antibiotik brand umum
        KAMUS_BRAND.put("cefspan","cefixime");          KAMUS_BRAND.put("cefat","cefadroxil");
        KAMUS_BRAND.put("lapicef","cefadroxil");        KAMUS_BRAND.put("kalmoxilin","amoxicillin");
        KAMUS_BRAND.put("amoxsan","amoxicillin");       KAMUS_BRAND.put("intermoxil","amoxicillin");
        KAMUS_BRAND.put("duomox","amoxicillin");        KAMUS_BRAND.put("ospamox","amoxicillin");
        KAMUS_BRAND.put("gracef","cefadroxil");         KAMUS_BRAND.put("longcef","cefadroxil");
        KAMUS_BRAND.put("taxegram","cefotaxime");       KAMUS_BRAND.put("claforan","cefotaxime");
        KAMUS_BRAND.put("rocephin","ceftriaxone");      KAMUS_BRAND.put("broadced","ceftriaxone");
        KAMUS_BRAND.put("ceftron","ceftriaxone");       KAMUS_BRAND.put("starcef","ceftriaxone");
        KAMUS_BRAND.put("zinnat","cefuroxime");         KAMUS_BRAND.put("ceftin","cefuroxime");
        KAMUS_BRAND.put("cipro","ciprofloxacin");       KAMUS_BRAND.put("ciproxin","ciprofloxacin");
        KAMUS_BRAND.put("nislev","levofloxacin");       KAMUS_BRAND.put("lefos","levofloxacin");
        KAMUS_BRAND.put("lequin","levofloxacin");       KAMUS_BRAND.put("flakon","levofloxacin");
        KAMUS_BRAND.put("flagyl","metronidazole");      KAMUS_BRAND.put("vagistin","metronidazole");
        KAMUS_BRAND.put("zithromax","azithromycin");    KAMUS_BRAND.put("azithrox","azithromycin");
        KAMUS_BRAND.put("azimex","azithromycin");       KAMUS_BRAND.put("erythrocin","erythromycin");
        KAMUS_BRAND.put("klaricid","clarithromycin");   KAMUS_BRAND.put("clapharma","clarithromycin");
        KAMUS_BRAND.put("garamycin","gentamicin");      KAMUS_BRAND.put("sagestam","gentamicin");
        KAMUS_BRAND.put("amikin","amikacin");           KAMUS_BRAND.put("vancocin","vancomycin");
        KAMUS_BRAND.put("diflucan","fluconazole");      KAMUS_BRAND.put("flucoral","fluconazole");
        KAMUS_BRAND.put("sporanox","itraconazole");     KAMUS_BRAND.put("mycoral","ketoconazole");
        KAMUS_BRAND.put("cotrimol","cotrimoxazole");    KAMUS_BRAND.put("bactrim","cotrimoxazole");
        // Analgetik / Antiinflamasi brand
        KAMUS_BRAND.put("sanmol","paracetamol");        KAMUS_BRAND.put("pamol","paracetamol");
        KAMUS_BRAND.put("biogesic","paracetamol");      KAMUS_BRAND.put("tempra","paracetamol");
        KAMUS_BRAND.put("panadol","paracetamol");       KAMUS_BRAND.put("bodrex","paracetamol");
        KAMUS_BRAND.put("voltaren","diclofenac");       KAMUS_BRAND.put("cataflam","diclofenac");
        KAMUS_BRAND.put("voltadex","diclofenac");       KAMUS_BRAND.put("kadiflam","diclofenac");
        KAMUS_BRAND.put("novaldo","metamizole");        KAMUS_BRAND.put("antrain","metamizole");
        KAMUS_BRAND.put("antalgin","metamizole");       KAMUS_BRAND.put("mefinter","mefenamic acid");
        KAMUS_BRAND.put("ponstan","mefenamic acid");    KAMUS_BRAND.put("ponstel","mefenamic acid");
        KAMUS_BRAND.put("xefocam","lornoxicam");        KAMUS_BRAND.put("movicox","meloxicam");
        KAMUS_BRAND.put("mobic","meloxicam");           KAMUS_BRAND.put("feldene","piroxicam");
        KAMUS_BRAND.put("toradol","ketorolac");         KAMUS_BRAND.put("dolac","ketorolac");
        KAMUS_BRAND.put("tramal","tramadol");           KAMUS_BRAND.put("contramal","tramadol");
        // GI brand
        KAMUS_BRAND.put("omeprazol","omeprazole");      KAMUS_BRAND.put("prilosec","omeprazole");
        KAMUS_BRAND.put("losec","omeprazole");          KAMUS_BRAND.put("omevell","omeprazole");
        KAMUS_BRAND.put("nexium","esomeprazole");       KAMUS_BRAND.put("esomeprazol","esomeprazole");
        KAMUS_BRAND.put("pantoprazol","pantoprazole");  KAMUS_BRAND.put("controloc","pantoprazole");
        KAMUS_BRAND.put("acran","ranitidine");          KAMUS_BRAND.put("zantac","ranitidine");
        KAMUS_BRAND.put("radin","ranitidine");          KAMUS_BRAND.put("ulceranin","ranitidine");
        KAMUS_BRAND.put("tomit","metoclopramide");      KAMUS_BRAND.put("primperan","metoclopramide");
        KAMUS_BRAND.put("ondavell","ondansetron");      KAMUS_BRAND.put("zofran","ondansetron");
        KAMUS_BRAND.put("narfoz","ondansetron");        KAMUS_BRAND.put("vomceran","ondansetron");
        KAMUS_BRAND.put("ulsafate","sucralfate");       KAMUS_BRAND.put("inpepsa","sucralfate");
        KAMUS_BRAND.put("cytotec","misoprostol");       KAMUS_BRAND.put("gastrul","misoprostol");
        // Kardio / Hipertensi brand
        KAMUS_BRAND.put("actapin","amlodipine");        KAMUS_BRAND.put("norvask","amlodipine");
        KAMUS_BRAND.put("tensivask","amlodipine");      KAMUS_BRAND.put("calinz","amlodipine");
        KAMUS_BRAND.put("adalat","nifedipine");         KAMUS_BRAND.put("farmalat","nifedipine");
        KAMUS_BRAND.put("concor","bisoprolol");         KAMUS_BRAND.put("maintate","bisoprolol");
        KAMUS_BRAND.put("capoten","captopril");         KAMUS_BRAND.put("tensicap","captopril");
        KAMUS_BRAND.put("zestril","lisinopril");        KAMUS_BRAND.put("tensiphar","lisinopril");
        KAMUS_BRAND.put("cardace","ramipril");          KAMUS_BRAND.put("tritace","ramipril");
        KAMUS_BRAND.put("cozaar","losartan");           KAMUS_BRAND.put("hyzaar","losartan");
        KAMUS_BRAND.put("diovan","valsartan");          KAMUS_BRAND.put("atacand","candesartan");
        KAMUS_BRAND.put("blopress","candesartan");      KAMUS_BRAND.put("micardis","telmisartan");
        KAMUS_BRAND.put("aprovel","irbesartan");        KAMUS_BRAND.put("plavix","clopidogrel");
        KAMUS_BRAND.put("aspilets","aspirin");          KAMUS_BRAND.put("ascardia","aspirin");
        KAMUS_BRAND.put("thrombo aspilet","aspirin");   KAMUS_BRAND.put("lasix","furosemide");
        KAMUS_BRAND.put("farsix","furosemide");         KAMUS_BRAND.put("urex","furosemide");
        KAMUS_BRAND.put("aldactone","spironolactone");  KAMUS_BRAND.put("zocor","simvastatin");
        KAMUS_BRAND.put("lipitor","atorvastatin");      KAMUS_BRAND.put("crestor","rosuvastatin");
        KAMUS_BRAND.put("kalnex","tranexamic acid");    KAMUS_BRAND.put("transamin","tranexamic acid");
        // Respirasi brand
        KAMUS_BRAND.put("ventolin","salbutamol");       KAMUS_BRAND.put("bricasma","terbutaline");
        KAMUS_BRAND.put("bricanyl","terbutaline");      KAMUS_BRAND.put("berotec","fenoterol");
        KAMUS_BRAND.put("atrovent","ipratropium");      KAMUS_BRAND.put("pulmicort","budesonide");
        KAMUS_BRAND.put("flixotide","fluticasone");     KAMUS_BRAND.put("bisolvon","bromhexine");
        KAMUS_BRAND.put("mucosolvan","ambroxol");       KAMUS_BRAND.put("fluimucil","acetylcysteine");
        // Antidiabetes brand
        KAMUS_BRAND.put("glucophage","metformin");      KAMUS_BRAND.put("glikos","glibenclamide");
        KAMUS_BRAND.put("daonil","glibenclamide");      KAMUS_BRAND.put("amaryl","glimepiride");
        KAMUS_BRAND.put("januvia","sitagliptin");       KAMUS_BRAND.put("onglyza","saxagliptin");
        // Neurologi brand
        KAMUS_BRAND.put("stesolid","diazepam");         KAMUS_BRAND.put("valisanbe","diazepam");
        KAMUS_BRAND.put("dilantin","phenytoin");        KAMUS_BRAND.put("tegretol","carbamazepine");
        KAMUS_BRAND.put("depakote","valproic acid");    KAMUS_BRAND.put("depakene","valproic acid");
        KAMUS_BRAND.put("neurobion","vitamin b");       KAMUS_BRAND.put("methylcobal","mecobalamin");
        // Antihistamin brand
        KAMUS_BRAND.put("ctm","chlorphenamine");        KAMUS_BRAND.put("benadryl","diphenhydramine");
        KAMUS_BRAND.put("zyrtec","cetirizine");         KAMUS_BRAND.put("claritin","loratadine");
        KAMUS_BRAND.put("rhinos","loratadine");         KAMUS_BRAND.put("allegra","fexofenadine");
        KAMUS_BRAND.put("telfast","fexofenadine");
        // Lain-lain brand
        KAMUS_BRAND.put("betadine","povidone iodine");  KAMUS_BRAND.put("isodine","povidone iodine");
        KAMUS_BRAND.put("cernevit","multivitamin");
    }

    /**
     * Normalisasi nama obat ke nama generik INN.
     * Cek kamus brand → generik, lalu kamus ejaan Indonesia → INN.
     * Jika tidak ditemukan, coba aturan suffix otomatis.
     * Return null jika tidak ada normalisasi.
     */
    private String normalizeToGeneric(String namaObat) {
        if (namaObat == null || namaObat.trim().isEmpty()) return null;
        String lower = namaObat.toLowerCase().trim();

        // 1. Cek brand → generik (prioritas pertama)
        for (java.util.Map.Entry<String, String> e : KAMUS_BRAND.entrySet()) {
            if (lower.contains(e.getKey())) {
                String generic = e.getValue();
                // Tambahkan sisa info (kekuatan/bentuk) dari nama asli jika ada
                String sisa = lower.replace(e.getKey(), "").replaceAll("\\s+", " ").trim();
                return sisa.isEmpty() ? generic : generic + " " + sisa;
            }
        }

        // 2. Cek ejaan Indonesia → INN
        for (java.util.Map.Entry<String, String> e : KAMUS_INN.entrySet()) {
            if (lower.contains(e.getKey())) {
                return lower.replace(e.getKey(), e.getValue());
            }
        }

        // 3. Aturan suffix otomatis (hanya untuk kata pertama bermakna)
        String firstWord = "";
        for (String t : lower.split("[\\s/,()\\-]+")) {
            String clean = t.replaceAll("[^a-z]", "");
            if (clean.length() >= 5 && !KATA_HAPUS.contains(clean)) { firstWord = clean; break; }
        }
        if (firstWord.length() >= 7) {
            // -ol → -ole  (omeprazol→omeprazole, metronidazol→metronidazole)
            if (firstWord.endsWith("ol") && !firstWord.endsWith("arol") && !firstWord.endsWith("erol"))
                return lower.replace(firstWord, firstWord + "e");
            // -id → -ide  (furosemid→furosemide, amiod→... hati-hati)
            if (firstWord.endsWith("mid") || firstWord.endsWith("emid"))
                return lower.replace(firstWord, firstWord + "e");
            // -in → -ine  (ranitidin→ranitidine) — hanya akhiran -tidin, -fedin, -lodin
            if (firstWord.endsWith("tidin") || firstWord.endsWith("fedin") || firstWord.endsWith("lodin"))
                return lower.replace(firstWord, firstWord + "e");
        }

        return null;
    }

    // Kata-kata yang dihapus saat normalisasi nama obat sebelum pencarian
    private static final java.util.Set<String> KATA_HAPUS;
    static {
        KATA_HAPUS = new java.util.HashSet<>(java.util.Arrays.asList(
            // bentuk sediaan
            "tablet","kapsul","kaplet","sirup","syrup","injeksi","injection","infus","infusion",
            "serbuk","salep","ointment","krim","cream","gel","tetes","drops","suspensi","suspension",
            "larutan","solution","emulsi","suppositoria","supositoria","ovula","patch","inhaler",
            "aerosol","spray","forte","plus","extra","retard","long","acting","release","sustained",
            "extended","modified","delayed","enteric","coated","effervescent","dispersible",
            // modifier umum
            "sr","er","xr","mr","cr","la","oc","od","pd","xl","lp","ap","cd",
            // garam/asam
            "hcl","hbr","sulfat","sulphate","hidroklorida","hydrochloride","fosfat","phosphate",
            "sitrat","citrate","maleat","maleate","fumarat","fumarate","tartrat","tartrate",
            "asetat","acetate","laktat","lactate","glukonat","gluconate","stearat","stearate",
            "palmitat","palmitate","natrium","sodium","kalium","potassium","kalsium","calcium",
            "magnesium","aluminium","aluminum","zinc","fer","ferrous","ferric","besi",
            // kata umum lain
            "obat","generik","generic","original","branded","kombinasi","combination",
            "pediatric","adult","dewasa","anak","bayi","infant","junior","senior"
        ));
    }

    /**
     * Bangun daftar kandidat keyword untuk pencarian KFA dari nama obat lokal.
     * Mengembalikan list LIKE pattern yang dicoba berurutan dari paling spesifik ke paling umum.
     */
    /**
     * Bangun daftar kandidat keyword LIKE secara progresif — dari paling spesifik ke paling umum.
     *
     * Contoh:
     *   "Levofloxacin 750mg Infus" →
     *     1. %levofloxacin%750%   (nama + kekuatan)
     *     2. %levofloxacin%       (nama saja)
     *     3. %levoflox%           (prefix 7 huruf)
     *
     *   "Natrium Klorida 0.9% 500ml" →
     *     1. %klorida%0%          (kata bermakna + angka kekuatan)
     *     2. %klorida%            (kata bermakna saja)
     *
     *   "Amoxicillin Clavulanat 625mg" →
     *     1. %amoxicillin%clavulanat%625%
     *     2. %amoxicillin%clavulanat%
     *     3. %amoxicillin%625%
     *     4. %amoxicillin%
     *     5. %amoxici%            (prefix 7)
     */
    private java.util.List<String> buildSearchCandidates(String namaObat) {
        java.util.List<String> candidates = new java.util.ArrayList<>();
        if (namaObat == null || namaObat.isEmpty()) return candidates;

        // Normalisasi: lowercase, ganti semua non-alfanumerik dengan spasi
        String normalized = namaObat.toLowerCase()
            .replaceAll("[^a-z0-9\\s]", " ")
            .replaceAll("\\s+", " ").trim();

        // Klasifikasi setiap token
        java.util.List<String> nameWords   = new java.util.ArrayList<>(); // kata nama obat
        String strengthNum = "";   // angka kekuatan saja (tanpa satuan)

        java.util.Set<String> UNITS = new java.util.HashSet<>(java.util.Arrays.asList(
            "mg","mcg","ug","g","ml","cc","iu","meq","mmol","unit","miu","ng","l"
        ));

        for (String token : normalized.split("\\s+")) {
            if (token.isEmpty()) continue;

            // Cek apakah ini token angka + satuan: "750mg", "0.9" setelah % (yang jadi "0 9")
            String numPart  = token.replaceAll("[^0-9]", "");
            String unitPart = token.replaceAll("[0-9.,]", "");
            boolean isStrengthToken = !numPart.isEmpty() && UNITS.contains(unitPart);
            boolean isPureNumber    = token.matches("\\d+");

            if (isStrengthToken || isPureNumber) {
                // Ambil angka kekuatan pertama saja
                if (strengthNum.isEmpty() && !numPart.isEmpty()) strengthNum = numPart;
            } else if (token.length() >= 3 && !KATA_HAPUS.contains(token) && !KATA_ALKES.contains(token)) {
                nameWords.add(token);
            }
        }

        if (nameWords.isEmpty()) return candidates;

        java.util.LinkedHashSet<String> seen = new java.util.LinkedHashSet<>();

        // Helper lambda untuk tambah kandidat tanpa duplikat
        // Diwakili dengan method lokal (Java 8 tidak mendukung lambda expression untuk ini)
        // Gunakan nested block saja

        // === KANDIDAT PROGRESIF (dari paling spesifik) ===

        // 1. Semua kata nama + strength  (contoh: %amoxicillin%clavulanat%625%)
        if (!strengthNum.isEmpty() && nameWords.size() >= 2) {
            StringBuilder sb = new StringBuilder("%");
            for (String w : nameWords) sb.append(w).append("%");
            sb.append(strengthNum).append("%");
            String c = sb.toString(); if (seen.add(c)) candidates.add(c);
        }

        // 2. Semua kata nama tanpa strength  (contoh: %amoxicillin%clavulanat%)
        if (nameWords.size() >= 2) {
            StringBuilder sb = new StringBuilder("%");
            for (String w : nameWords) sb.append(w).append("%");
            String c = sb.toString(); if (seen.add(c)) candidates.add(c);
        }

        // 3. Kata pertama + strength  (contoh: %levofloxacin%750%)
        if (!strengthNum.isEmpty()) {
            String c = "%" + nameWords.get(0) + "%" + strengthNum + "%";
            if (seen.add(c)) candidates.add(c);
        }

        // 4. Kata kedua + strength  (jika ada — untuk brand name di depan)
        if (!strengthNum.isEmpty() && nameWords.size() >= 2) {
            String c = "%" + nameWords.get(1) + "%" + strengthNum + "%";
            if (seen.add(c)) candidates.add(c);
        }

        // 5. Kata pertama saja  (contoh: %levofloxacin%)
        { String c = "%" + nameWords.get(0) + "%"; if (seen.add(c)) candidates.add(c); }

        // 6. Kata kedua saja  (contoh: %clavulanat%)
        if (nameWords.size() >= 2) {
            String c = "%" + nameWords.get(1) + "%";
            if (seen.add(c)) candidates.add(c);
        }

        // 7. Setiap kata >= 6 huruf secara individual
        for (int i = 2; i < nameWords.size(); i++) {
            if (nameWords.get(i).length() >= 6) {
                String c = "%" + nameWords.get(i) + "%";
                if (seen.add(c)) candidates.add(c);
            }
        }

        // 8. Prefix kata pertama (fallback terakhir — hanya jika nama cukup panjang)
        //    >= 8 huruf → prefix 7,  >= 6 huruf → prefix 5
        String first = nameWords.get(0);
        if (first.length() >= 8) {
            String c = "%" + first.substring(0, 7) + "%";
            if (seen.add(c)) candidates.add(c);
        } else if (first.length() >= 6) {
            String c = "%" + first.substring(0, 5) + "%";
            if (seen.add(c)) candidates.add(c);
        }

        return candidates;
    }

    // Kata penanda alkes — item dengan kata-kata ini tidak dicari di tabel farmasi
    private static final java.util.Set<String> KATA_ALKES = new java.util.HashSet<>(java.util.Arrays.asList(
        "spuit","syringe","sarung","glove","gloves","kasa","kapas","kateter","catheter",
        "jarum","needle","cannula","kanul","elektroda","electrode","perban","bandage",
        "dressing","plester","plaster","selang","tubing","bag","kantong","urine","urin",
        "infusion set","macro","micro","blood set","transfusi","transfusion",
        "masker","mask","nebulizer","oksigen","oxygen","thermometer","tensimeter",
        "sphygmo","stethoscope","stetoskop","pinset","gunting","scissors","forceps",
        "speculum","spekulum","tongue","depressor","wound","luka","suction",
        "NGT","OPA","LMA","ETT","folley","foley","nelaton","chest","drain"
    ));

    /** Cek apakah item ini kemungkinan alkes (bukan farmasi) */
    private boolean isAlkesItem(String namaBarang) {
        if (namaBarang == null) return false;
        String f = namaBarang.toLowerCase();
        for (String k : KATA_ALKES) {
            if (f.contains(k.toLowerCase())) return true;
        }
        return false;
    }

    /**
     * Validasi apakah hasil KFA relevan dengan nama obat lokal.
     * Minimal 1 kata bermakna (>=5 huruf) dari nama lokal harus muncul di KFA display,
     * atau sebaliknya — untuk mencegah false match seperti "Spuit" → "Vaksin Influenza".
     */
    private boolean isRelevantMatch(String namaLokal, String kfaDisplay) {
        if (namaLokal == null || kfaDisplay == null) return false;
        String local = namaLokal.toLowerCase().replaceAll("[^a-z0-9]", " ").replaceAll("\\s+", " ").trim();
        String kfa   = kfaDisplay.toLowerCase().replaceAll("[^a-z0-9]", " ").replaceAll("\\s+", " ").trim();

        // Ambil kata bermakna dari nama lokal (>=5 huruf, bukan kata hapus)
        java.util.List<String> localWords = new java.util.ArrayList<>();
        for (String w : local.split("\\s+")) {
            if (w.length() >= 5 && !KATA_HAPUS.contains(w) && !KATA_ALKES.contains(w)) localWords.add(w);
        }
        // Ambil kata bermakna dari nama KFA
        java.util.List<String> kfaWords = new java.util.ArrayList<>();
        for (String w : kfa.split("\\s+")) {
            if (w.length() >= 5 && !KATA_HAPUS.contains(w)) kfaWords.add(w);
        }

        if (localWords.isEmpty() || kfaWords.isEmpty()) return !localWords.isEmpty() || !kfaWords.isEmpty();

        // Cek irisan: kata lokal ada di KFA (exact atau prefix 5 huruf)
        for (String lw : localWords) {
            String lp = lw.substring(0, Math.min(5, lw.length()));
            for (String kw : kfaWords) {
                String kp = kw.substring(0, Math.min(5, kw.length()));
                if (lw.equals(kw) || lp.equals(kp)) return true;
            }
        }

        // Cek arah sebaliknya: kata KFA ada di nama lokal
        for (String kw : kfaWords) {
            if (local.contains(kw)) return true;
            if (kw.length() >= 5 && local.contains(kw.substring(0, 5))) return true;
        }

        return false;
    }

    /** Hasil penilaian kecocokan: skor + alasan singkat untuk ditampilkan ke user. */
    private static class MatchScore {
        final int score;
        final String reason;
        MatchScore(int score, String reason) { this.score = score; this.reason = reason; }
    }

    /** Ambil kata bermakna (>=4 huruf, bukan stopword/alkes/satuan) dari sebuah nama. */
    private java.util.List<String> kataBermakna(String nama) {
        java.util.List<String> out = new java.util.ArrayList<>();
        if (nama == null) return out;
        String s = nama.toLowerCase().replaceAll("[^a-z0-9]", " ").replaceAll("\\s+", " ").trim();
        for (String w : s.split("\\s+")) {
            if (w.matches("\\d.*")) continue; // skip token angka
            if (w.length() >= 4 && !KATA_HAPUS.contains(w) && !KATA_ALKES.contains(w)) out.add(w);
        }
        return out;
    }

    /**
     * Beri skor seberapa cocok kandidat KFA dengan nama obat lokal.
     * Skor lebih tinggi = lebih pas. Dipakai untuk memilih kandidat TERBAIK
     * (bukan sekadar "yang pertama lolos").
     *
     * Komponen skor:
     *   +4  semua kata nama lokal ditemukan persis di KFA
     *   +3  per kata nama yang cocok persis
     *   +2  per kata yang cocok prefix-7
     *   +1  per kata yang cocok prefix-5
     *   +3  kekuatan/dosis cocok persis
     *   −3  kekuatan/dosis berbeda (kemungkinan beda sediaan)
     *   +2  bentuk sediaan (form) cocok
     *   −6  tidak ada satu pun kata nama yang cocok (hampir pasti salah)
     */
    private MatchScore scoreMatch(String namaLokal, String kfaDisplay, String kfaFormDisplay) {
        if (namaLokal == null || kfaDisplay == null) return new MatchScore(-100, "data kosong");

        java.util.List<String> localWords = kataBermakna(namaLokal);
        java.util.List<String> kfaWords   = kataBermakna(kfaDisplay);
        if (localWords.isEmpty() || kfaWords.isEmpty())
            return new MatchScore(-100, "tidak ada kata bermakna");

        int score = 0, exact = 0, prefix = 0;
        for (String lw : localWords) {
            boolean cocok = false;
            for (String kw : kfaWords) {
                if (lw.equals(kw)) { score += 3; exact++; cocok = true; break; }
            }
            if (cocok) continue;
            for (String kw : kfaWords) {
                if (lw.length() >= 7 && kw.length() >= 7 && lw.substring(0,7).equals(kw.substring(0,7))) {
                    score += 2; prefix++; cocok = true; break;
                }
                if (lw.length() >= 5 && kw.length() >= 5 && lw.substring(0,5).equals(kw.substring(0,5))) {
                    score += 1; prefix++; cocok = true; break;
                }
            }
        }

        StringBuilder why = new StringBuilder();
        if (exact == localWords.size())      why.append("nama cocok penuh");
        else if (exact > 0)                  why.append(exact).append(" kata cocok");
        else if (prefix > 0)                 why.append(prefix).append(" kata mirip");
        if (exact == localWords.size()) score += 4;

        // Kekuatan / dosis
        String sLokal = extractStrength(namaLokal);
        String sKfa   = extractStrength(kfaDisplay);
        if (!sLokal.isEmpty() && !sKfa.isEmpty()) {
            if (sLokal.equalsIgnoreCase(sKfa)) { score += 3; why.append(", dosis cocok"); }
            else { score -= 3; why.append(", dosis beda (").append(sLokal).append("≠").append(sKfa).append(")"); }
        }

        // Bentuk sediaan
        if (kfaFormDisplay != null && !kfaFormDisplay.isEmpty()) {
            String[] localForm = detectFormBsCodes(namaLokal);
            String[] kfaFormBs = detectFormBsCodes(kfaFormDisplay);
            if (localForm != null && kfaFormBs != null) {
                boolean formSama = false;
                for (String a : localForm) for (String b : kfaFormBs) if (a.equals(b)) formSama = true;
                if (formSama) { score += 2; why.append(", bentuk cocok"); }
            }
        }

        if (exact == 0 && prefix == 0) { score -= 6; why.append("nama tidak cocok"); }

        return new MatchScore(score, why.length() == 0 ? "lemah" : why.toString());
    }

    /** Label mutu match berdasarkan skor — untuk warna/teks di preview. */
    private String labelSkor(int score) {
        if (score >= 9) return "TINGGI";
        if (score >= 5) return "SEDANG";
        if (score >= 1) return "RENDAH";
        return "RAGU";
    }

    /**
     * Cari 1 baris KFA terbaik berdasarkan nama LIKE, filter form (opsional), filter kekuatan (opsional),
     * dan urutkan manu lebih dulu.
     * Mengembalikan ResultSet yang sudah di-next() — caller harus close setelah pakai.
     */
    private ResultSet cariKfa(String likeNama, String likeManu,
                               String[] formBsCodes, String strength) throws Exception {
        StringBuilder sql = new StringBuilder(
            "SELECT k.kfa_code, k.name, k.manufacturer, k.registrar, " +
            "COALESCE(d.dosage_form_code,'') as form_code, " +
            "COALESCE(d.dosage_form_name,'') as form_display, " +
            "COALESCE(d.active_ingredients_kekuatan,'') as kekuatan " +
            "FROM satu_sehat_kfa_terbaru k " +
            "LEFT JOIN satu_sehat_kfa_terbaru_detail d ON k.kfa_code = d.kfa_code " +
            "WHERE k.name LIKE ?");
        if (formBsCodes != null) {
            sql.append(" AND d.dosage_form_code IN ").append(buildInClause(formBsCodes));
        }
        if (strength != null && !strength.isEmpty()) {
            sql.append(" AND d.active_ingredients_kekuatan LIKE ?");
        }
        sql.append(" ORDER BY CASE WHEN (k.manufacturer LIKE ? OR k.registrar LIKE ?) THEN 0 ELSE 1 END, k.kfa_code LIMIT 1");

        PreparedStatement ps2 = koneksi.prepareStatement(sql.toString());
        int idx = 1;
        ps2.setString(idx++, likeNama);
        if (strength != null && !strength.isEmpty()) {
            ps2.setString(idx++, "%" + strength + "%");
        }
        ps2.setString(idx++, likeManu);
        ps2.setString(idx,   likeManu);
        ResultSet rs = ps2.executeQuery();
        return rs;
    }

    /**
     * Kumpulkan hasil auto mapping 3-stage dari KFA lokal.
     * Tidak langsung simpan — kembalikan List untuk ditampilkan di preview.
     * Setiap String[12]: {kodeBarang, namaBarang, kfaCode, kfaDisplay, formCode, formDisplay,
     *   numCode, denCode, denSystem, routeCode, routeDisplay, confidence}
     */
    private java.util.List<String[]> autoMapping() {
        java.util.List<String[]> hasil = new java.util.ArrayList<>();
        try {
            PreparedStatement psBarang = koneksi.prepareStatement(
                "SELECT d.kode_brng, d.nama_brng, COALESCE(i.nama_industri,'') as manufaktur " +
                "FROM databarang d " +
                "LEFT JOIN industrifarmasi i ON d.kode_industri = i.kode_industri " +
                "WHERE d.status='1'");
            ResultSet rsBarang = psBarang.executeQuery();

            while (rsBarang.next()) {
                String kodeBarang = rsBarang.getString("kode_brng");
                String namaBarang = rsBarang.getString("nama_brng");
                String manufaktur = rsBarang.getString("manufaktur");

                java.util.List<String> candidates = buildSearchCandidates(namaBarang);
                if (candidates.isEmpty()) continue;

                String firstWordManu = manufaktur.length() > 3 ? manufaktur.split("\\s+")[0] : manufaktur;
                String likeManu  = "%" + firstWordManu + "%";
                String strength  = extractStrength(namaBarang);
                String[] formCodes = detectFormBsCodes(namaBarang);

                // Coba setiap kandidat keyword melalui 3-stage matching
                String confidence = "RENDAH";
                ResultSet rsKfa   = null;

                outer:
                for (String likeNama : candidates) {
                    // === TAHAP 1: TINGGI — keyword + kekuatan + form ===
                    if (!strength.isEmpty() && formCodes != null) {
                        rsKfa = cariKfa(likeNama, likeManu, formCodes, strength);
                        if (rsKfa.next() && isRelevantMatch(namaBarang, rsKfa.getString("name"))) { confidence = "TINGGI"; break outer; }
                        rsKfa.close(); rsKfa = null;
                    }
                    // === TAHAP 2: SEDANG — keyword + form ===
                    if (formCodes != null) {
                        rsKfa = cariKfa(likeNama, likeManu, formCodes, null);
                        if (rsKfa.next() && isRelevantMatch(namaBarang, rsKfa.getString("name"))) { confidence = "SEDANG"; break outer; }
                        rsKfa.close(); rsKfa = null;
                    }
                    // === TAHAP 2b: SEDANG — keyword + kekuatan (tanpa form) ===
                    if (!strength.isEmpty() && formCodes == null) {
                        rsKfa = cariKfa(likeNama, likeManu, null, strength);
                        if (rsKfa.next() && isRelevantMatch(namaBarang, rsKfa.getString("name"))) { confidence = "SEDANG"; break outer; }
                        rsKfa.close(); rsKfa = null;
                    }
                    // === TAHAP 3: RENDAH — keyword saja ===
                    rsKfa = cariKfa(likeNama, likeManu, null, null);
                    if (rsKfa.next() && isRelevantMatch(namaBarang, rsKfa.getString("name"))) { confidence = "RENDAH"; break outer; }
                    rsKfa.close(); rsKfa = null;
                }

                // === FALLBACK: jika semua kandidat gagal, coba nama generik ===
                if (rsKfa == null) {
                    String namaGenerik = normalizeToGeneric(namaBarang);
                    if (namaGenerik != null && !namaGenerik.equalsIgnoreCase(namaBarang)) {
                        java.util.List<String> genCandidates = buildSearchCandidates(namaGenerik);
                        String strengthGen  = extractStrength(namaGenerik);
                        String[] formGen    = detectFormBsCodes(namaGenerik);
                        fallback:
                        for (String likeNama : genCandidates) {
                            if (!strengthGen.isEmpty() && formGen != null) {
                                rsKfa = cariKfa(likeNama, likeManu, formGen, strengthGen);
                                if (rsKfa.next() && isRelevantMatch(namaGenerik, rsKfa.getString("name"))) { confidence = "RENDAH"; break fallback; }
                                rsKfa.close(); rsKfa = null;
                            }
                            if (formGen != null) {
                                rsKfa = cariKfa(likeNama, likeManu, formGen, null);
                                if (rsKfa.next() && isRelevantMatch(namaGenerik, rsKfa.getString("name"))) { confidence = "RENDAH"; break fallback; }
                                rsKfa.close(); rsKfa = null;
                            }
                            rsKfa = cariKfa(likeNama, likeManu, null, null);
                            if (rsKfa.next() && isRelevantMatch(namaGenerik, rsKfa.getString("name"))) { confidence = "RENDAH"; break fallback; }
                            rsKfa.close(); rsKfa = null;
                        }
                        if (rsKfa != null) {
                            System.out.println("[AutoMapping] Generik fallback: " + namaBarang + " → " + namaGenerik);
                        }
                    }
                }

                // Confidence RENDAH: skip jika sudah punya mapping
                if (rsKfa != null && "RENDAH".equals(confidence)) {
                    PreparedStatement psCheck = koneksi.prepareStatement(
                        "SELECT kode_brng FROM satu_sehat_mapping_obat WHERE kode_brng=? LIMIT 1");
                    psCheck.setString(1, kodeBarang);
                    ResultSet rsCheck = psCheck.executeQuery();
                    boolean sudahAda = rsCheck.next();
                    rsCheck.close(); psCheck.close();
                    if (sudahAda) { rsKfa.close(); rsKfa = null; }
                }

                if (rsKfa != null) {
                    String kfaCode     = rsKfa.getString("kfa_code");
                    String kfaDisplay  = rsKfa.getString("name");
                    String formCode    = rsKfa.getString("form_code");
                    String formDisplay = rsKfa.getString("form_display");
                    String kekuatan    = rsKfa.getString("kekuatan");
                    rsKfa.close();

                    String numCode   = extractUnit(kekuatan);
                    String denCode   = deriveDenominator(formCode, formDisplay);
                    String denSystem = denominatorSystemFor(denCode);
                    String[] route   = deriveRoute(formCode, formDisplay);
                    if (formCode.isEmpty())    formCode    = "-";
                    if (formDisplay.isEmpty()) formDisplay = "-";

                    hasil.add(new String[]{
                        kodeBarang, namaBarang, kfaCode, kfaDisplay,
                        formCode, formDisplay, numCode, denCode, denSystem,
                        route[0], route[1], confidence
                    });
                }
            }
            rsBarang.close();
            psBarang.close();
        } catch (Exception e) {
            System.out.println("autoMapping error: " + e);
        }
        return hasil;
    }

    /** Tampilkan preview hasil Auto Mapping (offline); user klik Simpan untuk commit ke DB. */
    private void showPreviewAutoMapping(java.util.List<String[]> rows) {
        int nTinggi = 0, nSedang = 0, nRendah = 0;
        for (String[] r : rows) {
            if ("TINGGI".equals(r[11]))      nTinggi++;
            else if ("SEDANG".equals(r[11])) nSedang++;
            else                             nRendah++;
        }

        // Kolom 0 = checkbox pilih, kolom terakhir = confidence
        String[] cols = {"Pilih","Kode Barang","Nama Lokal","KFA Code","KFA Display","Form","Route","Kepercayaan"};
        javax.swing.table.DefaultTableModel mdl = new javax.swing.table.DefaultTableModel(null, cols) {
            @Override public boolean isCellEditable(int r2, int c2) { return c2 == 0; }
            @Override public Class<?> getColumnClass(int c) { return c == 0 ? Boolean.class : String.class; }
        };
        for (String[] r : rows) {
            mdl.addRow(new Object[]{Boolean.TRUE, r[0], r[1], r[2], r[3], r[5], r[10], r[11]});
        }

        javax.swing.table.DefaultTableCellRenderer baseRenderer = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    javax.swing.JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (sel) {
                    setBackground(new java.awt.Color(51, 153, 255));
                    setForeground(java.awt.Color.WHITE);
                } else {
                    setBackground(row % 2 == 0 ? java.awt.Color.WHITE : new java.awt.Color(240, 245, 255));
                    setForeground(java.awt.Color.BLACK);
                }
                return this;
            }
        };

        javax.swing.table.DefaultTableCellRenderer confidenceRenderer = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    javax.swing.JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                String v = val == null ? "" : val.toString();
                if (sel) {
                    setBackground(new java.awt.Color(51, 153, 255));
                    setForeground(java.awt.Color.WHITE);
                } else if ("TINGGI".equals(v)) {
                    setBackground(new java.awt.Color(180, 230, 180)); setForeground(new java.awt.Color(0, 100, 0));
                } else if ("SEDANG".equals(v)) {
                    setBackground(new java.awt.Color(255, 240, 150)); setForeground(new java.awt.Color(100, 70, 0));
                } else {
                    setBackground(new java.awt.Color(255, 200, 200)); setForeground(new java.awt.Color(150, 0, 0));
                }
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
                return this;
            }
        };

        javax.swing.table.TableCellRenderer wrapRenderer = new javax.swing.table.TableCellRenderer() {
            @Override public java.awt.Component getTableCellRendererComponent(
                    javax.swing.JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                javax.swing.JTextArea ta = new widget.TextArea(val == null ? "" : val.toString());
                ta.setLineWrap(true); ta.setWrapStyleWord(true); ta.setOpaque(true);
                ta.setBorder(javax.swing.BorderFactory.createEmptyBorder(2,4,2,4));
                if (sel) { ta.setBackground(new java.awt.Color(51,153,255)); ta.setForeground(java.awt.Color.WHITE); }
                else { ta.setBackground(row%2==0 ? java.awt.Color.WHITE : new java.awt.Color(240,245,255)); ta.setForeground(java.awt.Color.BLACK); }
                return ta;
            }
        };

        javax.swing.JTable tbl = new javax.swing.JTable(mdl);
        tbl.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tbl.setRowHeight(36);
        tbl.getColumnModel().getColumn(0).setPreferredWidth(40);
        tbl.getColumnModel().getColumn(1).setPreferredWidth(85);
        tbl.getColumnModel().getColumn(2).setPreferredWidth(180);
        tbl.getColumnModel().getColumn(3).setPreferredWidth(80);
        tbl.getColumnModel().getColumn(4).setPreferredWidth(250);
        tbl.getColumnModel().getColumn(5).setPreferredWidth(110);
        tbl.getColumnModel().getColumn(6).setPreferredWidth(70);
        tbl.getColumnModel().getColumn(7).setPreferredWidth(85);
        for (int c = 1; c <= 6; c++) tbl.getColumnModel().getColumn(c).setCellRenderer(baseRenderer);
        tbl.getColumnModel().getColumn(4).setCellRenderer(wrapRenderer);
        tbl.getColumnModel().getColumn(7).setCellRenderer(confidenceRenderer);

        javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(tbl);
        scroll.setPreferredSize(new Dimension(920, 380));

        javax.swing.JLabel lblInfo = new javax.swing.JLabel(
            "<html>Ditemukan <b>" + rows.size() + "</b> obat dari KFA lokal. " +
            "Centang baris yang ingin disimpan, lalu klik <b>Simpan Dipilih</b>.<br>" +
            "&nbsp;&nbsp;<font color='green'><b>TINGGI</b></font> : <b>" + nTinggi + "</b>" +
            "&nbsp;&nbsp;<font color='#786000'><b>SEDANG</b></font> : <b>" + nSedang + "</b>" +
            "&nbsp;&nbsp;<font color='red'><b>RENDAH</b></font> : <b>" + nRendah + "</b></html>");
        lblInfo.setBorder(javax.swing.BorderFactory.createEmptyBorder(5,5,5,5));

        javax.swing.JPanel pnl = new javax.swing.JPanel(new java.awt.BorderLayout(5, 5));
        pnl.add(lblInfo, java.awt.BorderLayout.NORTH);
        pnl.add(scroll,  java.awt.BorderLayout.CENTER);

        javax.swing.JDialog dlg = new javax.swing.JDialog(
            (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this), true);
        dlg.setTitle("Preview Auto Mapping KFA Lokal - " + rows.size() + " hasil");

        javax.swing.JButton btnSimpan   = new javax.swing.JButton("Simpan Dipilih");
        javax.swing.JButton btnPilihSemua = new javax.swing.JButton("Pilih Semua");
        javax.swing.JButton btnBatal    = new javax.swing.JButton("Batal");

        btnPilihSemua.addActionListener(e -> {
            boolean semuaCentang = true;
            for (int i = 0; i < mdl.getRowCount(); i++) {
                if (!Boolean.TRUE.equals(mdl.getValueAt(i, 0))) { semuaCentang = false; break; }
            }
            for (int i = 0; i < mdl.getRowCount(); i++) mdl.setValueAt(!semuaCentang, i, 0);
            btnPilihSemua.setText(semuaCentang ? "Pilih Semua" : "Batal Semua");
        });

        btnSimpan.addActionListener(e -> {
            java.util.List<Integer> dipilih = new java.util.ArrayList<>();
            for (int i = 0; i < mdl.getRowCount(); i++) {
                if (Boolean.TRUE.equals(mdl.getValueAt(i, 0))) dipilih.add(i);
            }
            if (dipilih.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Tidak ada data yang dipilih.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            btnSimpan.setEnabled(false);
            btnSimpan.setText("Menyimpan...");
            String obatSystem = "http://sys-ids.kemkes.go.id/kfa";
            String formSystem = "http://terminology.kemkes.go.id/CodeSystem/medication-form";
            String numSystem  = "http://unitsofmeasure.org";
            String routeSystem = "http://www.whocc.no/atc";
            int ok = 0, lewat = 0;
            try {
                PreparedStatement psIns = koneksi.prepareStatement(
                    "INSERT INTO satu_sehat_mapping_obat " +
                    "(kode_brng,obat_code,obat_system,obat_display,form_code,form_system,form_display," +
                    "numerator_code,numerator_system,denominator_code,denominator_system," +
                    "route_code,route_system,route_display) " +
                    "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?) " +
                    "ON DUPLICATE KEY UPDATE " +
                    "obat_code=VALUES(obat_code),obat_system=VALUES(obat_system),obat_display=VALUES(obat_display)," +
                    "form_code=VALUES(form_code),form_system=VALUES(form_system),form_display=VALUES(form_display)," +
                    "numerator_code=VALUES(numerator_code),numerator_system=VALUES(numerator_system)," +
                    "denominator_code=VALUES(denominator_code),denominator_system=VALUES(denominator_system)," +
                    "route_code=VALUES(route_code),route_system=VALUES(route_system),route_display=VALUES(route_display)");
                for (int idx : dipilih) {
                    String[] r = rows.get(idx);
                    psIns.setString(1,  r[0]); psIns.setString(2,  r[2]); psIns.setString(3,  obatSystem);
                    psIns.setString(4,  r[3]); psIns.setString(5,  r[4]); psIns.setString(6,  formSystem);
                    psIns.setString(7,  r[5]); psIns.setString(8,  r[6]); psIns.setString(9,  numSystem);
                    psIns.setString(10, r[7]); psIns.setString(11, r[8]); psIns.setString(12, r[9]);
                    psIns.setString(13, routeSystem); psIns.setString(14, r[10]);
                    int n = psIns.executeUpdate();
                    if (n > 0) ok++; else lewat++;
                }
                psIns.close();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Error saat simpan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
            dlg.dispose();
            JOptionPane.showMessageDialog(null,
                "Auto Mapping selesai.\nTersimpan : " + ok + "\nDilewati  : " + lewat,
                "Selesai", JOptionPane.INFORMATION_MESSAGE);
            tampil();
        });
        btnBatal.addActionListener(e -> dlg.dispose());

        javax.swing.JPanel pnlBtn = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        pnlBtn.add(btnPilihSemua);
        pnlBtn.add(btnSimpan);
        pnlBtn.add(btnBatal);

        dlg.getContentPane().setLayout(new java.awt.BorderLayout(5, 5));
        dlg.getContentPane().add(pnl,    java.awt.BorderLayout.CENTER);
        dlg.getContentPane().add(pnlBtn, java.awt.BorderLayout.SOUTH);
        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    /**
     * Fetch hasil mapping dari REST API KFA SATUSEHAT untuk obat yang belum termapping.
     * Mengembalikan list String[10]: {kode_brng, nama_lokal, kfa_code, kfa_display,
     *   form_code, form_display, num_code, den_code, route_code, route_disp}
     * Tidak langsung INSERT — hasil ditampilkan di preview untuk dikonfirmasi user.
     */
    private java.util.List<String[]> autoMappingOnline() {
        java.util.List<String[]> hasil = new java.util.ArrayList<>();
        try {
            System.out.println("[MappingOnline] Memulai proses...");
            ApiSatuSehat api = new ApiSatuSehat();
            String token = api.TokenSatuSehat();
            if (token == null || token.isEmpty()) {
                System.out.println("[MappingOnline] GAGAL: token SATUSEHAT tidak diperoleh");
                return hasil;
            }
            System.out.println("[MappingOnline] Token OK");

            String kfaUrl = "https://api-satusehat.kemkes.go.id/kfa-v2/products/all";
            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.add("Authorization", "Bearer " + token);
            org.springframework.http.HttpEntity<String> req =
                new org.springframework.http.HttpEntity<>(headers);
            com.fasterxml.jackson.databind.ObjectMapper mapper2 =
                new com.fasterxml.jackson.databind.ObjectMapper();

            // Hanya proses obat yang belum punya mapping
            PreparedStatement psBarang = koneksi.prepareStatement(
                "SELECT d.kode_brng, d.nama_brng " +
                "FROM databarang d " +
                "WHERE d.status='1' " +
                "AND d.kode_brng NOT IN (SELECT kode_brng FROM satu_sehat_mapping_obat)");
            ResultSet rsBarang = psBarang.executeQuery();

            int no = 0, tidakCocok = 0;
            while (rsBarang.next()) {
                String kodeBarang = rsBarang.getString("kode_brng");
                String namaBarang = rsBarang.getString("nama_brng");
                no++;

                // Ambil kata pertama alfabetik minimal 3 huruf
                String[] tokens = namaBarang.trim().split("[\\s/,()\\-]+");
                String searchTerm = "";
                for (String t : tokens) {
                    String clean = t.replaceAll("[^a-zA-Z]", "");
                    if (clean.length() >= 3) { searchTerm = clean; break; }
                }
                if (searchTerm.isEmpty()) {
                    System.out.println("[MappingOnline] #" + no + " SKIP  | " + kodeBarang + " | " + namaBarang);
                    tidakCocok++;
                    continue;
                }

                try {
                    // Tentukan product_type yang sesuai: alkes dulu untuk item alkes, farmasi untuk obat
                    boolean alkesItem = isAlkesItem(namaBarang);
                    String[] productTypes = alkesItem
                        ? new String[]{"alkes", "farmasi"}
                        : new String[]{"farmasi", "alkes"};

                    // Ambil kata kunci dari buildSearchCandidates — ambil kata bermakna
                    java.util.List<String> keywords = new java.util.ArrayList<>();
                    for (String likePattern : buildSearchCandidates(namaBarang)) {
                        String kw = likePattern.replaceAll("%", "").trim();
                        if (kw.length() >= 3 && !keywords.contains(kw)) keywords.add(kw);
                    }
                    // Fallback: kata pertama minimal 3 huruf
                    if (keywords.isEmpty()) {
                        for (String t : namaBarang.trim().split("[\\s/,()\\-]+")) {
                            String clean = t.replaceAll("[^a-zA-Z]", "");
                            if (clean.length() >= 3) { keywords.add(clean); break; }
                        }
                    }
                    if (keywords.isEmpty()) {
                        System.out.println("[MappingOnline] #" + no + " SKIP  | " + kodeBarang + " | " + namaBarang);
                        tidakCocok++;
                        continue;
                    }

                    // Coba semua kombinasi product_type × keyword, lalu PILIH SKOR TERTINGGI
                    com.fasterxml.jackson.databind.JsonNode prodFound = null;
                    String kwFound = "";
                    int    bestScore  = Integer.MIN_VALUE;
                    String bestReason = "";
                    searchLoop:
                    for (String ptype : productTypes) {
                        for (String kw : keywords) {
                            String url = kfaUrl + "?page=1&size=5&product_type=" + ptype
                                + "&keyword=" + java.net.URLEncoder.encode(kw, "UTF-8");
                            String response = api.getRest().exchange(url,
                                org.springframework.http.HttpMethod.GET, req, String.class).getBody();
                            com.fasterxml.jackson.databind.JsonNode data =
                                mapper2.readTree(response).path("items").path("data");
                            if (!data.isMissingNode() && data.isArray() && data.size() > 0) {
                                for (int di = 0; di < data.size(); di++) {
                                    com.fasterxml.jackson.databind.JsonNode candidate = data.get(di);
                                    String candName = candidate.path("name").asText();
                                    String candForm = candidate.path("dosage_form").path("name").asText();
                                    MatchScore ms = scoreMatch(namaBarang, candName, candForm);
                                    if (ms.score > bestScore) {
                                        bestScore  = ms.score;
                                        prodFound  = candidate;
                                        kwFound    = kw;
                                        bestReason = ms.reason;
                                    }
                                }
                                // Sudah dapat match sangat kuat → hentikan pencarian
                                if (bestScore >= 9) break searchLoop;
                            }
                            Thread.sleep(120); // hindari rate limit API
                        }
                    }

                    // Fallback: coba nama generik jika belum ada match yang meyakinkan (skor < 5)
                    if (prodFound == null || bestScore < 5) {
                        String namaGenerik = normalizeToGeneric(namaBarang);
                        if (namaGenerik != null && !namaGenerik.equalsIgnoreCase(namaBarang)) {
                            java.util.List<String> genKw = new java.util.ArrayList<>();
                            for (String lp : buildSearchCandidates(namaGenerik)) {
                                String kw = lp.replaceAll("%", "").trim();
                                if (kw.length() >= 3 && !genKw.contains(kw)) genKw.add(kw);
                            }
                            genLoop:
                            for (String ptype : productTypes) {
                                for (String kw : genKw) {
                                    String url = kfaUrl + "?page=1&size=5&product_type=" + ptype
                                        + "&keyword=" + java.net.URLEncoder.encode(kw, "UTF-8");
                                    String resp = api.getRest().exchange(url,
                                        org.springframework.http.HttpMethod.GET, req, String.class).getBody();
                                    com.fasterxml.jackson.databind.JsonNode data2 =
                                        mapper2.readTree(resp).path("items").path("data");
                                    if (!data2.isMissingNode() && data2.isArray() && data2.size() > 0) {
                                        for (int di = 0; di < data2.size(); di++) {
                                            com.fasterxml.jackson.databind.JsonNode c2 = data2.get(di);
                                            String c2Name = c2.path("name").asText();
                                            String c2Form = c2.path("dosage_form").path("name").asText();
                                            MatchScore ms = scoreMatch(namaGenerik, c2Name, c2Form);
                                            if (ms.score > bestScore) {
                                                bestScore  = ms.score;
                                                prodFound  = c2;
                                                kwFound    = kw + "(generik)";
                                                bestReason = ms.reason;
                                            }
                                        }
                                        if (bestScore >= 9) break genLoop;
                                    }
                                    Thread.sleep(120);
                                }
                            }
                        }
                    }

                    // Tolak jika skor terlalu rendah (tidak ada kecocokan nama sama sekali)
                    if (prodFound == null || bestScore < 1) {
                        System.out.println("[MappingOnline] #" + no + " MISS  | " + kodeBarang + " | " + namaBarang
                            + " | skor terlalu rendah (" + bestScore + ")");
                        tidakCocok++;
                        continue;
                    }

                    String kfaCode     = prodFound.path("kfa_code").asText();
                    String kfaDisplay  = prodFound.path("name").asText();
                    String formCode    = prodFound.path("dosage_form").path("code").asText();
                    String formDisplay = prodFound.path("dosage_form").path("name").asText();
                    if (kfaCode.isEmpty() || "null".equals(kfaCode)) {
                        System.out.println("[MappingOnline] #" + no + " MISS  | " + kodeBarang + " | kfa_code kosong");
                        tidakCocok++;
                        continue;
                    }

                    // Numerator dari paket_obat[0].ucum_cs_code
                    String numCode = "";
                    com.fasterxml.jackson.databind.JsonNode paketObat = prodFound.path("paket_obat");
                    if (paketObat.isArray() && paketObat.size() > 0) {
                        numCode = paketObat.get(0).path("ucum_cs_code").asText();
                    }
                    if (numCode.isEmpty() || "null".equals(numCode)) numCode = "mg";

                    String denCode   = deriveDenominator(formCode, formDisplay);
                    String[] route   = deriveRoute(formCode, formDisplay);
                    if (formCode.isEmpty())    formCode    = "-";
                    if (formDisplay.isEmpty()) formDisplay = "-";

                    String label = labelSkor(bestScore);
                    System.out.println("[MappingOnline] #" + no + " OK    | " + kodeBarang
                        + " | " + namaBarang + " -> " + kfaCode + " | " + kfaDisplay
                        + " (kw=" + kwFound + ", skor=" + bestScore + " " + label + ")");

                    hasil.add(new String[]{
                        kodeBarang, namaBarang, kfaCode, kfaDisplay,
                        formCode, formDisplay, numCode, denCode,
                        route[0], route[1], label, bestReason
                    });

                } catch (Exception ex) {
                    System.out.println("[MappingOnline] #" + no + " ERROR | " + kodeBarang + " | " + ex.getMessage());
                    tidakCocok++;
                }
            }
            rsBarang.close();
            psBarang.close();
            System.out.println("[MappingOnline] Selesai. Diproses: " + no
                + " | Cocok: " + hasil.size() + " | Tidak cocok/error: " + tidakCocok);
        } catch (Exception e) {
            System.out.println("[MappingOnline] ERROR fatal: " + e);
        }
        return hasil;
    }

    /** Tampilkan preview hasil Mapping Online; user klik Simpan untuk commit ke DB. */
    private void showPreviewOnline(java.util.List<String[]> rows) {
        // Urutkan: mutu TINGGI di atas, RAGU di bawah — agar yang aman terlihat duluan
        final java.util.Map<String,Integer> rank = new java.util.HashMap<>();
        rank.put("TINGGI",0); rank.put("SEDANG",1); rank.put("RENDAH",2); rank.put("RAGU",3);
        rows.sort((a, b) -> {
            int ra = rank.getOrDefault(a.length > 10 ? a[10] : "RAGU", 3);
            int rb = rank.getOrDefault(b.length > 10 ? b[10] : "RAGU", 3);
            return Integer.compare(ra, rb);
        });

        String[] cols = {"Pilih","Kode Barang","Nama Lokal","KFA Code","KFA Display","Form","Route","Mutu","Alasan"};
        javax.swing.table.DefaultTableModel mdl = new javax.swing.table.DefaultTableModel(null, cols) {
            @Override public boolean isCellEditable(int r2, int c2) { return c2 == 0; }
            @Override public Class<?> getColumnClass(int c) { return c == 0 ? Boolean.class : String.class; }
        };
        for (String[] r : rows) {
            String mutu   = r.length > 10 ? r[10] : "RAGU";
            String alasan = r.length > 11 ? r[11] : "";
            mdl.addRow(new Object[]{Boolean.FALSE, r[0], r[1], r[2], r[3], r[5], r[9], mutu, alasan});
        }

        javax.swing.table.DefaultTableCellRenderer baseRenderer = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    javax.swing.JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (sel) {
                    setBackground(new java.awt.Color(51, 153, 255));
                    setForeground(java.awt.Color.WHITE);
                } else {
                    setBackground(row % 2 == 0 ? java.awt.Color.WHITE : new java.awt.Color(240, 245, 255));
                    setForeground(java.awt.Color.BLACK);
                }
                return this;
            }
        };

        javax.swing.table.DefaultTableCellRenderer mutuRenderer = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    javax.swing.JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                String v = val == null ? "" : val.toString();
                if (sel) {
                    setBackground(new java.awt.Color(51, 153, 255)); setForeground(java.awt.Color.WHITE);
                } else if ("TINGGI".equals(v)) {
                    setBackground(new java.awt.Color(180, 230, 180)); setForeground(new java.awt.Color(0, 100, 0));
                } else if ("SEDANG".equals(v)) {
                    setBackground(new java.awt.Color(255, 240, 150)); setForeground(new java.awt.Color(100, 70, 0));
                } else if ("RENDAH".equals(v)) {
                    setBackground(new java.awt.Color(255, 210, 170)); setForeground(new java.awt.Color(150, 70, 0));
                } else {
                    setBackground(new java.awt.Color(255, 190, 190)); setForeground(new java.awt.Color(160, 0, 0));
                }
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
                return this;
            }
        };

        javax.swing.table.TableCellRenderer wrapRendererOnline = new javax.swing.table.TableCellRenderer() {
            @Override public java.awt.Component getTableCellRendererComponent(
                    javax.swing.JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                javax.swing.JTextArea ta = new widget.TextArea(val == null ? "" : val.toString());
                ta.setLineWrap(true); ta.setWrapStyleWord(true); ta.setOpaque(true);
                ta.setBorder(javax.swing.BorderFactory.createEmptyBorder(2,4,2,4));
                if (sel) { ta.setBackground(new java.awt.Color(51,153,255)); ta.setForeground(java.awt.Color.WHITE); }
                else { ta.setBackground(row%2==0 ? java.awt.Color.WHITE : new java.awt.Color(240,245,255)); ta.setForeground(java.awt.Color.BLACK); }
                return ta;
            }
        };

        javax.swing.JTable tbl = new javax.swing.JTable(mdl);
        tbl.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tbl.setRowHeight(36);
        tbl.getColumnModel().getColumn(0).setPreferredWidth(40);
        tbl.getColumnModel().getColumn(1).setPreferredWidth(85);
        tbl.getColumnModel().getColumn(2).setPreferredWidth(170);
        tbl.getColumnModel().getColumn(3).setPreferredWidth(75);
        tbl.getColumnModel().getColumn(4).setPreferredWidth(240);
        tbl.getColumnModel().getColumn(5).setPreferredWidth(100);
        tbl.getColumnModel().getColumn(6).setPreferredWidth(60);
        tbl.getColumnModel().getColumn(7).setPreferredWidth(70);
        tbl.getColumnModel().getColumn(8).setPreferredWidth(190);
        for (int c = 1; c <= 8; c++) tbl.getColumnModel().getColumn(c).setCellRenderer(baseRenderer);
        tbl.getColumnModel().getColumn(4).setCellRenderer(wrapRendererOnline);
        tbl.getColumnModel().getColumn(7).setCellRenderer(mutuRenderer);
        tbl.getColumnModel().getColumn(8).setCellRenderer(wrapRendererOnline);

        javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(tbl);
        scroll.setPreferredSize(new Dimension(990, 400));

        javax.swing.JLabel lblInfo = new javax.swing.JLabel(
            "<html><b>Periksa hasil dengan teliti sebelum menyimpan.</b><br>" +
            "Ditemukan <b>" + rows.size() + "</b> hasil dari API KFA SATUSEHAT, diurutkan dari mutu terbaik. " +
            "Kolom <b>Mutu</b>: <font color='#006400'>TINGGI</font> = sangat cocok, " +
            "<font color='#806000'>SEDANG</font> = cukup, <font color='#a04600'>RENDAH</font> = perlu dicek, " +
            "<font color='#a00000'>RAGU</font> = kemungkinan salah.<br>" +
            "Semua <b>tidak tercentang</b> default — centang hanya baris yang sudah dipastikan sesuai " +
            "(lihat kolom <b>Alasan</b>), lalu klik <b>Simpan Dipilih</b>.</html>");
        lblInfo.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createMatteBorder(0, 4, 0, 0, new java.awt.Color(255, 160, 0)),
            javax.swing.BorderFactory.createEmptyBorder(6, 8, 6, 6)));

        javax.swing.JPanel pnl = new javax.swing.JPanel(new java.awt.BorderLayout(5, 5));
        pnl.add(lblInfo, java.awt.BorderLayout.NORTH);
        pnl.add(scroll,  java.awt.BorderLayout.CENTER);

        javax.swing.JDialog dlg = new javax.swing.JDialog(
            (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this), true);
        dlg.setTitle("Preview Mapping Online - " + rows.size() + " hasil");

        javax.swing.JButton btnSimpan     = new javax.swing.JButton("Simpan Dipilih");
        javax.swing.JButton btnPilihSemua = new javax.swing.JButton("☑ Pilih Semua");
        javax.swing.JButton btnBatal      = new javax.swing.JButton("Batal");

        // Hitung berapa yang tercentang untuk update label tombol simpan
        Runnable updateSimpanLabel = () -> {
            int terpilih = 0;
            for (int i = 0; i < mdl.getRowCount(); i++)
                if (Boolean.TRUE.equals(mdl.getValueAt(i, 0))) terpilih++;
            btnSimpan.setText(terpilih == 0 ? "Simpan Dipilih" : "Simpan Dipilih (" + terpilih + ")");
            btnSimpan.setEnabled(terpilih > 0);
        };
        btnSimpan.setEnabled(false); // nonaktif sampai ada yang dipilih
        updateSimpanLabel.run();

        mdl.addTableModelListener(ev -> updateSimpanLabel.run());

        btnPilihSemua.addActionListener(e -> {
            boolean semuaCentang = true;
            for (int i = 0; i < mdl.getRowCount(); i++) {
                if (!Boolean.TRUE.equals(mdl.getValueAt(i, 0))) { semuaCentang = false; break; }
            }
            boolean nilaiBaru = !semuaCentang;
            for (int i = 0; i < mdl.getRowCount(); i++) mdl.setValueAt(nilaiBaru, i, 0);
            btnPilihSemua.setText(nilaiBaru ? "☐ Hapus Semua" : "☑ Pilih Semua");
        });

        btnSimpan.addActionListener(e -> {
            java.util.List<Integer> dipilih = new java.util.ArrayList<>();
            for (int i = 0; i < mdl.getRowCount(); i++) {
                if (Boolean.TRUE.equals(mdl.getValueAt(i, 0))) dipilih.add(i);
            }
            if (dipilih.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Tidak ada data yang dipilih.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            btnSimpan.setEnabled(false);
            btnSimpan.setText("Menyimpan...");
            String obatSystem  = "http://sys-ids.kemkes.go.id/kfa";
            String formSystem  = "http://terminology.kemkes.go.id/CodeSystem/medication-form";
            String numSystem   = "http://unitsofmeasure.org";
            String routeSystem = "http://www.whocc.no/atc";
            int ok = 0, lewat = 0;
            try {
                PreparedStatement psIns = koneksi.prepareStatement(
                    "INSERT IGNORE INTO satu_sehat_mapping_obat " +
                    "(kode_brng,obat_code,obat_system,obat_display,form_code,form_system,form_display," +
                    "numerator_code,numerator_system,denominator_code,denominator_system," +
                    "route_code,route_system,route_display) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
                for (int idx : dipilih) {
                    String[] r = rows.get(idx);
                    String denCode   = r[7];
                    String denSystem = denominatorSystemFor(denCode);
                    psIns.setString(1,  r[0]); psIns.setString(2,  r[2]); psIns.setString(3,  obatSystem);
                    psIns.setString(4,  r[3]); psIns.setString(5,  r[4]); psIns.setString(6,  formSystem);
                    psIns.setString(7,  r[5]); psIns.setString(8,  r[6]); psIns.setString(9,  numSystem);
                    psIns.setString(10, denCode); psIns.setString(11, denSystem);
                    psIns.setString(12, r[8]); psIns.setString(13, routeSystem); psIns.setString(14, r[9]);
                    int n = psIns.executeUpdate();
                    if (n > 0) ok++; else lewat++;
                }
                psIns.close();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Error saat simpan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
            dlg.dispose();
            JOptionPane.showMessageDialog(null,
                "Mapping Online selesai.\nTersimpan : " + ok + "\nDilewati  : " + lewat,
                "Selesai", JOptionPane.INFORMATION_MESSAGE);
            tampil();
        });
        btnBatal.addActionListener(e -> dlg.dispose());

        javax.swing.JPanel pnlBtn = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        pnlBtn.add(btnPilihSemua);
        pnlBtn.add(btnSimpan);
        pnlBtn.add(btnBatal);

        dlg.getContentPane().setLayout(new java.awt.BorderLayout(5, 5));
        dlg.getContentPane().add(pnl,    java.awt.BorderLayout.CENTER);
        dlg.getContentPane().add(pnlBtn, java.awt.BorderLayout.SOUTH);
        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    /** Bangun baris hasil String[12] dari satu produk KFA (JsonNode). Null jika kfa_code kosong.
     *  {kfaCode, kfaDisplay, formCode, formDisplay, numCode, denCode, denSystem, routeCode, routeDisplay, keyword, label, alasan} */
    private String[] buildUpdateRow(com.fasterxml.jackson.databind.JsonNode prod, String keyword, String namaLokal) {
        String kfaCode     = prod.path("kfa_code").asText();
        String kfaDisplay  = prod.path("name").asText();
        String formCode    = prod.path("dosage_form").path("code").asText();
        String formDisplay = prod.path("dosage_form").path("name").asText();
        if (kfaCode.isEmpty() || "null".equals(kfaCode)) return null;

        String numCode = "mg";
        com.fasterxml.jackson.databind.JsonNode paket = prod.path("paket_obat");
        if (paket.isArray() && paket.size() > 0) {
            String u = paket.get(0).path("ucum_cs_code").asText();
            if (!u.isEmpty() && !"null".equals(u)) numCode = u;
        }
        String denCode   = deriveDenominator(formCode, formDisplay);
        String denSystem = denominatorSystemFor(denCode);
        String[] route   = deriveRoute(formCode, formDisplay);
        MatchScore ms    = scoreMatch(namaLokal, kfaDisplay, formDisplay);
        if (formCode.isEmpty())    formCode    = "-";
        if (formDisplay.isEmpty()) formDisplay = "-";

        return new String[]{kfaCode, kfaDisplay, formCode, formDisplay,
            numCode, denCode, denSystem, route[0], route[1], keyword,
            labelSkor(ms.score), ms.reason};
    }

    /**
     * Cari SEMUA kandidat produk KFA dari API untuk obat tertentu, terurut dari skor tertinggi.
     * Dipakai oleh dialog Update Online dengan tombol "Cari Berikutnya".
     * Mengembalikan list String[12] (lihat buildUpdateRow), kosong jika tidak ada.
     */
    private java.util.List<String[]> cariUpdateOnline(String kodeBarang, String namaBarang) {
        java.util.List<String[]> kandidat = new java.util.ArrayList<>();
        try {
            ApiSatuSehat api = new ApiSatuSehat();
            String token = api.TokenSatuSehat();
            if (token == null || token.isEmpty()) return kandidat;

            // Kumpulkan keyword dari nama asli + nama generik
            java.util.List<String> keywords = new java.util.ArrayList<>();
            for (String likePattern : buildSearchCandidates(namaBarang)) {
                String kw = likePattern.replaceAll("%", "").trim();
                if (kw.length() >= 3 && !keywords.contains(kw)) keywords.add(kw);
            }
            String namaGenerik = normalizeToGeneric(namaBarang);
            if (namaGenerik != null && !namaGenerik.equalsIgnoreCase(namaBarang)) {
                for (String lp : buildSearchCandidates(namaGenerik)) {
                    String kw = lp.replaceAll("%", "").trim();
                    if (kw.length() >= 3 && !keywords.contains(kw)) keywords.add(kw);
                }
            }
            if (keywords.isEmpty()) {
                for (String t : namaBarang.trim().split("[\\s/,()\\-]+")) {
                    String clean = t.replaceAll("[^a-zA-Z]", "");
                    if (clean.length() >= 3) { keywords.add(clean); break; }
                }
            }
            if (keywords.isEmpty()) return kandidat;

            boolean alkesItem = isAlkesItem(namaBarang);
            String[] productTypes = alkesItem
                ? new String[]{"alkes", "farmasi"}
                : new String[]{"farmasi", "alkes"};

            org.springframework.http.HttpHeaders hdrs = new org.springframework.http.HttpHeaders();
            hdrs.add("Authorization", "Bearer " + token);
            org.springframework.http.HttpEntity<String> req = new org.springframework.http.HttpEntity<>(hdrs);
            com.fasterxml.jackson.databind.ObjectMapper mapper3 = new com.fasterxml.jackson.databind.ObjectMapper();
            String kfaUrl2 = "https://api-satusehat.kemkes.go.id/kfa-v2/products/all";

            // Kumpulkan kandidat unik (dedupe by kfa_code) + skor
            java.util.Map<String,String[]> byKode = new java.util.LinkedHashMap<>();
            java.util.Map<String,Integer> skorByKode = new java.util.HashMap<>();

            for (String ptype : productTypes) {
                for (String kw : keywords) {
                    String url = kfaUrl2 + "?page=1&size=10&product_type=" + ptype
                        + "&keyword=" + java.net.URLEncoder.encode(kw, "UTF-8");
                    String response = api.getRest().exchange(url,
                        org.springframework.http.HttpMethod.GET, req, String.class).getBody();
                    com.fasterxml.jackson.databind.JsonNode data =
                        mapper3.readTree(response).path("items").path("data");
                    if (!data.isMissingNode() && data.isArray()) {
                        for (int di = 0; di < data.size(); di++) {
                            com.fasterxml.jackson.databind.JsonNode c = data.get(di);
                            String kode = c.path("kfa_code").asText();
                            if (kode.isEmpty() || "null".equals(kode) || byKode.containsKey(kode)) continue;
                            String[] row = buildUpdateRow(c, kw, namaBarang);
                            if (row == null) continue;
                            int skor = scoreMatch(namaBarang, c.path("name").asText(),
                                                  c.path("dosage_form").path("name").asText()).score;
                            byKode.put(kode, row);
                            skorByKode.put(kode, skor);
                        }
                    }
                    Thread.sleep(120);
                    // Cukup banyak kandidat → hentikan untuk hemat API
                    if (byKode.size() >= 20) break;
                }
                if (byKode.size() >= 20) break;
            }

            kandidat.addAll(byKode.values());
            // Urutkan dari skor tertinggi
            kandidat.sort((a, b) -> {
                int sa = skorByKode.getOrDefault(a[0], 0);
                int sb = skorByKode.getOrDefault(b[0], 0);
                return Integer.compare(sb, sa);
            });
        } catch (Exception e) {
            System.out.println("cariUpdateOnline error: " + e);
        }
        return kandidat;
    }

    /**
     * Cari kandidat KFA dengan KATA KUNCI yang ditentukan user (saat saran otomatis tidak cocok).
     * Hasil tetap di-skor terhadap nama lokal & diurutkan dari yang paling mendekati.
     */
    private java.util.List<String[]> cariUpdateOnlineByKeyword(String namaBarang, String kataKunci) {
        java.util.List<String[]> kandidat = new java.util.ArrayList<>();
        try {
            if (kataKunci == null || kataKunci.trim().isEmpty()) return kandidat;
            ApiSatuSehat api = new ApiSatuSehat();
            String token = api.TokenSatuSehat();
            if (token == null || token.isEmpty()) return kandidat;

            // Pecah kata kunci jadi beberapa keyword (pakai juga tiap kata bermakna)
            java.util.List<String> keywords = new java.util.ArrayList<>();
            keywords.add(kataKunci.trim());
            for (String w : kataKunci.trim().split("[\\s/,()\\-]+")) {
                String clean = w.replaceAll("[^a-zA-Z0-9]", "").trim();
                if (clean.length() >= 3 && !keywords.contains(clean)) keywords.add(clean);
            }

            boolean alkesItem = isAlkesItem(kataKunci) || isAlkesItem(namaBarang);
            String[] productTypes = alkesItem
                ? new String[]{"alkes", "farmasi"}
                : new String[]{"farmasi", "alkes"};

            org.springframework.http.HttpHeaders hdrs = new org.springframework.http.HttpHeaders();
            hdrs.add("Authorization", "Bearer " + token);
            org.springframework.http.HttpEntity<String> req = new org.springframework.http.HttpEntity<>(hdrs);
            com.fasterxml.jackson.databind.ObjectMapper mapper4 = new com.fasterxml.jackson.databind.ObjectMapper();
            String kfaUrl = "https://api-satusehat.kemkes.go.id/kfa-v2/products/all";

            java.util.Map<String,String[]> byKode = new java.util.LinkedHashMap<>();
            java.util.Map<String,Integer> skorByKode = new java.util.HashMap<>();

            for (String ptype : productTypes) {
                for (String kw : keywords) {
                    String url = kfaUrl + "?page=1&size=10&product_type=" + ptype
                        + "&keyword=" + java.net.URLEncoder.encode(kw, "UTF-8");
                    String response = api.getRest().exchange(url,
                        org.springframework.http.HttpMethod.GET, req, String.class).getBody();
                    com.fasterxml.jackson.databind.JsonNode data =
                        mapper4.readTree(response).path("items").path("data");
                    if (!data.isMissingNode() && data.isArray()) {
                        for (int di = 0; di < data.size(); di++) {
                            com.fasterxml.jackson.databind.JsonNode c = data.get(di);
                            String kode = c.path("kfa_code").asText();
                            if (kode.isEmpty() || "null".equals(kode) || byKode.containsKey(kode)) continue;
                            String[] row = buildUpdateRow(c, kw, namaBarang);
                            if (row == null) continue;
                            int skor = scoreMatch(namaBarang, c.path("name").asText(),
                                                  c.path("dosage_form").path("name").asText()).score;
                            byKode.put(kode, row);
                            skorByKode.put(kode, skor);
                        }
                    }
                    Thread.sleep(120);
                    if (byKode.size() >= 20) break;
                }
                if (byKode.size() >= 20) break;
            }

            kandidat.addAll(byKode.values());
            kandidat.sort((a, b) -> Integer.compare(
                skorByKode.getOrDefault(b[0], 0), skorByKode.getOrDefault(a[0], 0)));
        } catch (Exception e) {
            System.out.println("cariUpdateOnlineByKeyword error: " + e);
        }
        return kandidat;
    }

    /** Tampilkan preview update; user bisa "Cari Berikutnya" melihat kandidat lain, atau "Cari Lagi" dengan kata kunci. */
    private void showPreviewUpdateOnline(String kodeBarang, String namaBarang,
                                         java.util.List<String[]> kandidatList, int tabelRow) {
        if (kandidatList == null || kandidatList.isEmpty()) return;
        // List kerja yang bisa diganti isinya saat "Cari Lagi"
        final java.util.List<String[]> daftar = new java.util.ArrayList<>(kandidatList);
        final int[] idx = {0};

        javax.swing.JDialog dlgUpd = new javax.swing.JDialog(
            (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this), "Preview Update Online", true);

        // Panel info yang akan di-rebuild tiap pindah kandidat
        final javax.swing.JPanel pnlInfo = new javax.swing.JPanel(new java.awt.GridBagLayout());

        // Tombol-tombol
        javax.swing.JButton btnPrev    = new javax.swing.JButton("◀ Sebelumnya");
        javax.swing.JButton btnNext    = new javax.swing.JButton("Cari Berikutnya ▶");
        javax.swing.JButton btnCariLagi = new javax.swing.JButton("🔍 Cari Lagi...");
        javax.swing.JButton btnYa      = new javax.swing.JButton("Ya, Simpan");
        javax.swing.JButton btnTidak   = new javax.swing.JButton("Batal");

        final boolean[] disimpan = {false};
        // hasil yang akhirnya dipilih (diisi saat btnYa)
        final String[][] terpilih = new String[1][];

        // Builder ulang isi panel sesuai kandidat ke-idx
        Runnable render = () -> {
            String[] h = daftar.get(idx[0]);
            String kfaCode     = h[0];
            String kfaDisplay  = h[1];
            String formCode    = h[2];
            String formDisplay = h[3];
            String numCode     = h[4];
            String denCode     = h[5];
            String denSystem   = h[6];
            String routeCode   = h[7];
            String routeDisplay = h[8];
            String keyword     = h[9];
            String mutu        = h.length > 10 ? h[10] : "-";
            String alasan      = h.length > 11 ? h[11] : "";

            pnlInfo.removeAll();
            pnlInfo.setBorder(javax.swing.BorderFactory.createTitledBorder(
                "Kandidat " + (idx[0] + 1) + " dari " + daftar.size()
                + "   (keyword: " + keyword + ", mutu: " + mutu + ")"));

            javax.swing.JTextArea taKfaDisplay = new javax.swing.JTextArea(kfaDisplay);
            taKfaDisplay.setLineWrap(true); taKfaDisplay.setWrapStyleWord(true);
            taKfaDisplay.setEditable(false); taKfaDisplay.setOpaque(false); taKfaDisplay.setBorder(null);
            taKfaDisplay.setFont(taKfaDisplay.getFont().deriveFont(java.awt.Font.BOLD));
            taKfaDisplay.setBackground(new java.awt.Color(0, 0, 0, 0));

            String[][] infoRows = {
                {"KFA Code",     kfaCode},
                {"Form",         formCode + " - " + formDisplay},
                {"Numerator",    numCode},
                {"Denominator",  denCode + " (" + denSystem + ")"},
                {"Route",        routeCode + " - " + routeDisplay},
                {"Alasan match", alasan},
            };
            java.awt.GridBagConstraints gbc = new java.awt.GridBagConstraints();
            gbc.insets = new java.awt.Insets(3, 6, 3, 6);
            gbc.anchor = java.awt.GridBagConstraints.WEST;

            gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
            pnlInfo.add(new javax.swing.JLabel("Nama Lokal"), gbc);
            gbc.gridx = 1; gbc.weightx = 1; gbc.fill = java.awt.GridBagConstraints.HORIZONTAL;
            pnlInfo.add(new javax.swing.JLabel("<html><b>" + kodeBarang + " — " + namaBarang + "</b></html>"), gbc);

            gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; gbc.fill = java.awt.GridBagConstraints.NONE;
            pnlInfo.add(new javax.swing.JLabel("KFA Display"), gbc);
            gbc.gridx = 1; gbc.weightx = 1; gbc.fill = java.awt.GridBagConstraints.HORIZONTAL;
            javax.swing.JScrollPane spKfa = new javax.swing.JScrollPane(taKfaDisplay,
                javax.swing.JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            spKfa.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.LIGHT_GRAY));
            spKfa.setPreferredSize(new java.awt.Dimension(380, 60));
            pnlInfo.add(spKfa, gbc);

            for (int ri = 0; ri < infoRows.length; ri++) {
                gbc.gridx = 0; gbc.gridy = ri + 2; gbc.weightx = 0; gbc.fill = java.awt.GridBagConstraints.NONE;
                pnlInfo.add(new javax.swing.JLabel(infoRows[ri][0]), gbc);
                gbc.gridx = 1; gbc.weightx = 1; gbc.fill = java.awt.GridBagConstraints.HORIZONTAL;
                pnlInfo.add(new javax.swing.JLabel("<html>" + infoRows[ri][1] + "</html>"), gbc);
            }

            btnPrev.setEnabled(idx[0] > 0);
            btnNext.setEnabled(idx[0] < daftar.size() - 1);
            pnlInfo.revalidate();
            pnlInfo.repaint();
            dlgUpd.pack();
        };

        btnPrev.addActionListener(ev -> { if (idx[0] > 0)              { idx[0]--; render.run(); } });
        btnNext.addActionListener(ev -> { if (idx[0] < daftar.size()-1){ idx[0]++; render.run(); } });
        btnYa.addActionListener(ev -> { terpilih[0] = daftar.get(idx[0]); disimpan[0] = true; dlgUpd.dispose(); });
        btnTidak.addActionListener(ev -> dlgUpd.dispose());

        // Cari Lagi: minta kata kunci baru ke user, lalu query ulang ke KFA API
        btnCariLagi.addActionListener(ev -> {
            String saran = namaBarang.replaceAll("[0-9].*", "").trim(); // saran: nama tanpa angka dosis
            String kataKunci = (String) JOptionPane.showInputDialog(dlgUpd,
                "Tidak ada yang cocok? Masukkan kata kunci pencarian KFA yang lebih mendekati\n"
                    + "(mis. nama generik / nama dagang lain):",
                "Cari Lagi ke KFA Online", JOptionPane.QUESTION_MESSAGE, null, null, saran);
            if (kataKunci == null || kataKunci.trim().isEmpty()) return;

            btnCariLagi.setEnabled(false);
            btnCariLagi.setText("Mencari...");
            dlgUpd.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            final String kk = kataKunci.trim();
            new javax.swing.SwingWorker<java.util.List<String[]>, Void>() {
                @Override protected java.util.List<String[]> doInBackground() {
                    return cariUpdateOnlineByKeyword(namaBarang, kk);
                }
                @Override protected void done() {
                    btnCariLagi.setEnabled(true);
                    btnCariLagi.setText("🔍 Cari Lagi...");
                    dlgUpd.setCursor(Cursor.getDefaultCursor());
                    java.util.List<String[]> baru;
                    try { baru = get(); } catch (Exception ex) { baru = null; }
                    if (baru == null || baru.isEmpty()) {
                        JOptionPane.showMessageDialog(dlgUpd,
                            "Tidak ada hasil untuk kata kunci: \"" + kk + "\".",
                            "Tidak Ditemukan", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    daftar.clear();
                    daftar.addAll(baru);
                    idx[0] = 0;
                    render.run();
                }
            }.execute();
        });

        javax.swing.JLabel lblKonfirmasi = new javax.swing.JLabel(
            "<html>Jika kandidat ini tidak cocok, klik <b>Cari Berikutnya</b> untuk kandidat lain, " +
            "atau <b>Cari Lagi</b> untuk mencari ulang ke KFA dengan kata kunci sendiri.<br>" +
            "Klik <b>Ya, Simpan</b> hanya jika sudah yakin sesuai.</html>");
        lblKonfirmasi.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 6, 4, 6));

        javax.swing.JPanel pnlBtn = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        pnlBtn.add(btnPrev);
        pnlBtn.add(btnNext);
        pnlBtn.add(btnCariLagi);
        pnlBtn.add(new javax.swing.JLabel("   "));
        pnlBtn.add(btnYa);
        pnlBtn.add(btnTidak);

        dlgUpd.getContentPane().setLayout(new java.awt.BorderLayout(5, 5));
        dlgUpd.getContentPane().add(pnlInfo,       java.awt.BorderLayout.CENTER);
        dlgUpd.getContentPane().add(lblKonfirmasi, java.awt.BorderLayout.NORTH);
        dlgUpd.getContentPane().add(pnlBtn,        java.awt.BorderLayout.SOUTH);
        dlgUpd.setMinimumSize(new java.awt.Dimension(560, 360));
        render.run();
        dlgUpd.setLocationRelativeTo(this);
        dlgUpd.setVisible(true);

        if (!disimpan[0] || terpilih[0] == null) return;

        String[] hasil     = terpilih[0];
        String kfaCode     = hasil[0];
        String kfaDisplay  = hasil[1];
        String formCode    = hasil[2];
        String formDisplay = hasil[3];
        String numCode     = hasil[4];
        String denCode     = hasil[5];
        String denSystem   = hasil[6];
        String routeCode   = hasil[7];
        String routeDisplay = hasil[8];

        try {
            PreparedStatement psUpd = koneksi.prepareStatement(
                "INSERT INTO satu_sehat_mapping_obat " +
                "(kode_brng,obat_code,obat_system,obat_display,form_code,form_system,form_display," +
                "numerator_code,numerator_system,denominator_code,denominator_system," +
                "route_code,route_system,route_display) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?) " +
                "ON DUPLICATE KEY UPDATE " +
                "obat_code=VALUES(obat_code),obat_system=VALUES(obat_system),obat_display=VALUES(obat_display)," +
                "form_code=VALUES(form_code),form_system=VALUES(form_system),form_display=VALUES(form_display)," +
                "numerator_code=VALUES(numerator_code),numerator_system=VALUES(numerator_system)," +
                "denominator_code=VALUES(denominator_code),denominator_system=VALUES(denominator_system)," +
                "route_code=VALUES(route_code),route_system=VALUES(route_system),route_display=VALUES(route_display)");
            psUpd.setString(1,  kodeBarang);
            psUpd.setString(2,  kfaCode);
            psUpd.setString(3,  "http://sys-ids.kemkes.go.id/kfa");
            psUpd.setString(4,  kfaDisplay);
            psUpd.setString(5,  formCode);
            psUpd.setString(6,  "http://terminology.kemkes.go.id/CodeSystem/medication-form");
            psUpd.setString(7,  formDisplay);
            psUpd.setString(8,  numCode);
            psUpd.setString(9,  "http://unitsofmeasure.org");
            psUpd.setString(10, denCode);
            psUpd.setString(11, denSystem);
            psUpd.setString(12, routeCode);
            psUpd.setString(13, "http://www.whocc.no/atc");
            psUpd.setString(14, routeDisplay);
            psUpd.executeUpdate();
            psUpd.close();

            // Update tabel tampilan langsung tanpa reload
            tabMode.setValueAt(kfaCode,      tabelRow, 0);
            tabMode.setValueAt("http://sys-ids.kemkes.go.id/kfa", tabelRow, 1);
            tabMode.setValueAt(kfaDisplay,   tabelRow, 4);
            tabMode.setValueAt(formCode,     tabelRow, 5);
            tabMode.setValueAt("http://terminology.kemkes.go.id/CodeSystem/medication-form", tabelRow, 6);
            tabMode.setValueAt(formDisplay,  tabelRow, 7);
            tabMode.setValueAt(numCode,      tabelRow, 8);
            tabMode.setValueAt(denCode,      tabelRow, 10);
            tabMode.setValueAt(denSystem,    tabelRow, 11);
            tabMode.setValueAt(routeCode,    tabelRow, 12);
            tabMode.setValueAt(routeDisplay, tabelRow, 14);

            JOptionPane.showMessageDialog(this,
                "Data berhasil diupdate untuk " + kodeBarang + " - " + namaBarang,
                "Berhasil", JOptionPane.INFORMATION_MESSAGE);

            int konfirmKirim = JOptionPane.showConfirmDialog(this,
                "Kirim juga data Medication untuk " + kodeBarang + " - " + namaBarang + " ke Satu Sehat sekarang?",
                "Kirim Medication ke Satu Sehat", JOptionPane.YES_NO_OPTION);
            if (konfirmKirim == JOptionPane.YES_OPTION) {
                final int rowUntukKirim = tabelRow;
                setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                new javax.swing.SwingWorker<String, Void>() {
                    @Override protected String doInBackground() { return kirimMedication(rowUntukKirim); }
                    @Override protected void done() {
                        setCursor(Cursor.getDefaultCursor());
                        String hasilKirim;
                        try { hasilKirim = get(); } catch (Exception ex) { hasilKirim = "ERROR: " + ex.getMessage(); }
                        if (hasilKirim.startsWith("CREATE_OK")) {
                            JOptionPane.showMessageDialog(null,
                                "Medication BARU berhasil dikirim.\nID: " + hasilKirim.substring(10),
                                "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                            tbJnsPerawatan.repaint();
                        } else if (hasilKirim.startsWith("UPDATE_OK")) {
                            JOptionPane.showMessageDialog(null,
                                "Medication berhasil diperbarui.\nID: " + hasilKirim.substring(10),
                                "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(null,
                                "Gagal kirim Medication.\n" + hasilKirim,
                                "Gagal", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }.execute();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Helper aman ambil nilai sel tabel sebagai String. */
    private String cell(int row, int col) {
        Object v = tabMode.getValueAt(row, col);
        return v == null ? "" : v.toString();
    }

    /**
     * Kirim/Update data Medication baris terpilih ke Satu Sehat.
     * POST (create) jika belum ada id_medication, PUT (update) jika sudah ada.
     * Mengembalikan: "CREATE_OK:&lt;id&gt;", "UPDATE_OK:&lt;id&gt;", atau "ERROR/FAIL: ...".
     */
    private String kirimMedication(int selRow) {
        try {
            String kfaCode     = cell(selRow, 0);
            String kfaSystem   = cell(selRow, 1);
            String kodeBrng    = cell(selRow, 2);
            String kfaDisplay  = cell(selRow, 4);
            String formCode    = cell(selRow, 5);
            String formSystem  = cell(selRow, 6);
            String formDisplay = cell(selRow, 7);

            if (kfaCode.isEmpty() || kodeBrng.isEmpty())
                return "FAIL: data mapping belum lengkap (KFA Code / Kode Barang kosong)";

            // Status obat dari databarang (0=inactive, 1=active)
            String status = "active";
            try (PreparedStatement p = koneksi.prepareStatement(
                    "select status from databarang where kode_brng=?")) {
                p.setString(1, kodeBrng);
                try (ResultSet r = p.executeQuery()) {
                    if (r.next()) status = "0".equals(r.getString("status")) ? "inactive" : "active";
                }
            }

            // ID Medication yang sudah ada (jika ada → mode update)
            String idMed = "";
            try (PreparedStatement p = koneksi.prepareStatement(
                    "select ifnull(id_medication,'') id from satu_sehat_medication where kode_brng=?")) {
                p.setString(1, kodeBrng);
                try (ResultSet r = p.executeQuery()) { if (r.next()) idMed = r.getString("id"); }
            }
            boolean isUpdate = !idMed.isEmpty();

            String link = koneksiDB.URLFHIRSATUSEHAT();
            ApiSatuSehat api = new ApiSatuSehat();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);
            headers.add("Authorization", "Bearer " + api.TokenSatuSehat());

            String json = "{"
                + "\"resourceType\": \"Medication\","
                + (isUpdate ? "\"id\": \"" + idMed + "\"," : "")
                + "\"meta\": {\"profile\": [\"https://fhir.kemkes.go.id/r4/StructureDefinition/Medication\"]},"
                + "\"identifier\": [{"
                    + "\"system\" : \"http://sys-ids.kemkes.go.id/medication/" + koneksiDB.IDSATUSEHAT() + "\","
                    + "\"use\": \"official\",\"value\" : \"" + kodeBrng + "\"}],"
                + "\"code\": {\"coding\": [{"
                    + "\"system\": \"" + kfaSystem + "\",\"code\": \"" + kfaCode + "\",\"display\": \"" + kfaDisplay + "\"}]},"
                + "\"status\": \"" + status + "\","
                + "\"form\": {\"coding\": [{"
                    + "\"system\": \"" + formSystem + "\",\"code\": \"" + formCode + "\",\"display\": \"" + formDisplay + "\"}]},"
                + "\"extension\": [{"
                    + "\"url\": \"https://fhir.kemkes.go.id/r4/StructureDefinition/MedicationType\","
                    + "\"valueCodeableConcept\": {\"coding\": [{"
                        + "\"system\": \"http://terminology.kemkes.go.id/CodeSystem/medication-type\","
                        + "\"code\": \"NC\",\"display\": \"Non-compound\"}]}}]"
                + "}";

            HttpEntity requestEntity = new HttpEntity(json, headers);

            if (isUpdate) {
                System.out.println("PUT URL : " + link + "/Medication/" + idMed);
                String resp = api.getRest().exchange(link + "/Medication/" + idMed,
                    HttpMethod.PUT, requestEntity, String.class).getBody();
                System.out.println("PUT result : " + resp);
                return "UPDATE_OK:" + idMed;
            } else {
                System.out.println("POST URL : " + link + "/Medication");
                String resp = api.getRest().exchange(link + "/Medication",
                    HttpMethod.POST, requestEntity, String.class).getBody();
                System.out.println("POST result : " + resp);
                com.fasterxml.jackson.databind.JsonNode root =
                    new com.fasterxml.jackson.databind.ObjectMapper().readTree(resp);
                String newId = root.path("id").asText();
                if (newId != null && !newId.isEmpty() && !"null".equals(newId)) {
                    Sequel.menyimpantf2("satu_sehat_medication", "?,?", "Obat/Alkes", 2,
                        new String[]{kodeBrng, newId});
                    medicationKodeBrng.add(kodeBrng);
                    return "CREATE_OK:" + newId;
                }
                return "FAIL: respon API tanpa id";
            }
        } catch (Exception e) {
            System.out.println("kirimMedication error: " + e);
            return "ERROR: " + e.getMessage();
        }
    }

    /** Muat daftar kode_brng yang sudah punya ID Medication Satu Sehat (untuk pewarnaan baris). */
    private void loadMedicationKodeBrng() {
        medicationKodeBrng.clear();
        try (PreparedStatement p = koneksi.prepareStatement(
                "select kode_brng from satu_sehat_medication where ifnull(id_medication,'')<>''")) {
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    String kb = r.getString("kode_brng");
                    if (kb != null) medicationKodeBrng.add(kb);
                }
            }
        } catch (Exception e) {
            System.out.println("loadMedicationKodeBrng: " + e);
        }
    }

    private void tampil() {
        loadMedicationKodeBrng();
        Valid.tabelKosong(tabMode);
        try{
           ps=koneksi.prepareStatement(
                   "select satu_sehat_mapping_obat.kode_brng,databarang.nama_brng,satu_sehat_mapping_obat.obat_code,satu_sehat_mapping_obat.obat_system,"+
                   "satu_sehat_mapping_obat.obat_display,satu_sehat_mapping_obat.form_code,satu_sehat_mapping_obat.form_system,"+
                   "satu_sehat_mapping_obat.form_display,satu_sehat_mapping_obat.numerator_code,satu_sehat_mapping_obat.numerator_system,"+
                   "satu_sehat_mapping_obat.denominator_code,satu_sehat_mapping_obat.denominator_system,satu_sehat_mapping_obat.route_code,"+
                   "satu_sehat_mapping_obat.route_system,satu_sehat_mapping_obat.route_display from satu_sehat_mapping_obat inner join databarang "+
                   "on satu_sehat_mapping_obat.kode_brng=databarang.kode_brng "+
                   (TCari.getText().equals("")?"":"where satu_sehat_mapping_obat.kode_brng like ? or databarang.nama_brng like ? or "+
                   "satu_sehat_mapping_obat.obat_code like ? or satu_sehat_mapping_obat.obat_display like ? or satu_sehat_mapping_obat.form_display like ? ")+
                   " order by satu_sehat_mapping_obat.obat_code");
            try {
                if(!TCari.getText().equals("")){
                    ps.setString(1,"%"+TCari.getText()+"%");
                    ps.setString(2,"%"+TCari.getText()+"%");
                    ps.setString(3,"%"+TCari.getText()+"%");
                    ps.setString(4,"%"+TCari.getText()+"%");
                    ps.setString(5,"%"+TCari.getText()+"%");
                }
                boolean hanyaBelumTerkirim = ChkBelumTerkirim != null && ChkBelumTerkirim.isSelected();
                rs=ps.executeQuery();
                while(rs.next()){
                    String kodeBrngRow = rs.getString("kode_brng");
                    if (hanyaBelumTerkirim && medicationKodeBrng.contains(kodeBrngRow)) {
                        continue;
                    }
                    tabMode.addRow(new Object[]{
                        rs.getString("obat_code"),rs.getString("obat_system"),rs.getString("kode_brng"),rs.getString("nama_brng"),rs.getString("obat_display"),
                        rs.getString("form_code"),rs.getString("form_system"),rs.getString("form_display"),rs.getString("numerator_code"),rs.getString("numerator_system"),
                        rs.getString("denominator_code"),rs.getString("denominator_system"),rs.getString("route_code"),rs.getString("route_system"),rs.getString("route_display")
                    });
                }
            } catch (Exception e) {
                System.out.println("Notif Ketersediaan : "+e);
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
        LCount.setText(""+tabMode.getRowCount());
    }

    public void emptTeks() {
        KFACode.setText("");
      //  KFASystem.setText("");
        KodeBarang.setText("");
        NamaBarang.setText("");
        KFADisplay.setText("");
        FormCode.setText("");
       // FormSystem.setText("");
        FormDisplay.setText("");
        NumoratorCode.setText("");
       // NemeratorSystem.setText("");
        DenominatorCode.setText("");
      //  DenominatorSystem.setText("");
        RouteCode.setText("");
      //  RouteSystem.setText("");
        RouteDisplay.setText("");
        ChkInput.setSelected(true);
        isForm();
        KFACode.requestFocus();
    }

    private void getData() {
       if(tbJnsPerawatan.getSelectedRow()!= -1){
           KFACode.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),0).toString());
           KFASystem.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),1).toString());
           KodeBarang.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),2).toString());
           NamaBarang.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),3).toString());
           KFADisplay.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),4).toString());
           FormCode.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),5).toString());
           FormSystem.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),6).toString());
           FormDisplay.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),7).toString());
           NumoratorCode.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),8).toString());
           NemeratorSystem.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),9).toString());
           DenominatorCode.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),10).toString());
           DenominatorSystem.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),11).toString());
           RouteCode.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),12).toString());
           RouteSystem.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),13).toString());
           RouteDisplay.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),14).toString());
        }
    }
    
    public void isCek(){
        BtnSimpan.setEnabled(akses.getsatu_sehat_mapping_obat());
        BtnHapus.setEnabled(akses.getsatu_sehat_mapping_obat());
        BtnEdit.setEnabled(akses.getsatu_sehat_mapping_obat());
        BtnPrint.setEnabled(akses.getsatu_sehat_mapping_obat());
    }
    
    public JTable getTable(){
        return tbJnsPerawatan;
    }  
    
    private void isForm() {
        if (ChkInput.isSelected() == true) {
            ChkInput.setVisible(false);
            PanelInput.setPreferredSize(new Dimension(WIDTH, 245));
            FormInput.setVisible(true);
            ChkInput.setVisible(true);
        } else if (ChkInput.isSelected() == false) {
            ChkInput.setVisible(false);
            PanelInput.setPreferredSize(new Dimension(WIDTH, 20));
            FormInput.setVisible(false);
            ChkInput.setVisible(true);
        }
    }
}
