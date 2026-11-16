/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package bridging;

import fungsi.WarnaTable;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.validasi;
import fungsi.akses;
import fungsi.sekuel;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.OutputStreamWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

/**
 * Form Lama Waktu Pelayanan (Mobile JKN) — pivot data Task ID 1-7 & 99 (batal) antrean BPJS
 * dari tabel referensi_mobilejkn_bpjs_taskid, lengkap dengan durasi tiap tahap.
 */
public final class BPJSLamaWaktuPelayanan extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private validasi Valid=new validasi();
    private sekuel Sequel=new sekuel();
    private Connection koneksi=koneksiDB.condb();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i=0;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;
    // hasil hitung funnel MJKN (dipakai label ringkasan & cetak)
    private int rDaftar=0,rBatal=0,rNoShow=0,rHadir=0,rRanap=0,rRalan=0,rSep=0,rTask=0;

    /** Creates new form BPJSLamaWaktuPelayanan
     * @param parent
     * @param modal */
    public BPJSLamaWaktuPelayanan(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        this.setLocation(8,1);
        setSize(628,674);

        tabMode=new DefaultTableModel(null,new Object[]{
                "No.Rawat","No.RM","Nama Pasien","No SEP","Poliklinik","Dokter","Tanggal",
                "Task 1","Task 2","Task 3","Task 4","Task 5","Task 6","Task 7","Task 99 (Batal)",
                "Tunggu Daftar (mnt)","Layan Daftar (mnt)","Tunggu Poli (mnt)","Layan Dokter (mnt)",
                "Tunggu Farmasi (mnt)","Layan Farmasi (mnt)","Total (mnt)",
                "Status MJKN","Sumber","Rawat Lanjut","SEP RJ","Task 3-6"
            }){
             @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbPelayanan.setModel(tabMode);

        tbPelayanan.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbPelayanan.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < tabMode.getColumnCount(); i++) {
            TableColumn column = tbPelayanan.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(110);
            }else if(i==1){
                column.setPreferredWidth(65);
            }else if(i==2){
                column.setPreferredWidth(160);
            }else if(i==3){
                column.setPreferredWidth(150);
            }else if(i==4){
                column.setPreferredWidth(140);
            }else if(i==5){
                column.setPreferredWidth(150);
            }else if(i==6){
                column.setPreferredWidth(90);
            }else if(i>=7 && i<=14){
                column.setPreferredWidth(60);
            }else if(i>=15 && i<=21){
                column.setPreferredWidth(110);
            }else if(i==22){
                column.setPreferredWidth(80);
            }else if(i==23){
                column.setPreferredWidth(110);
            }else if(i==24){
                column.setPreferredWidth(80);
            }else if(i==25){
                column.setPreferredWidth(150);
            }else{
                column.setPreferredWidth(60);
            }
        }
        tbPelayanan.setDefaultRenderer(Object.class, new WarnaTable());

        TCari.setDocument(new batasInput((byte)100).getKata(TCari));

        if(koneksiDB.CARICEPAT().equals("aktif")){
            TCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                @Override
                public void insertUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        runBackground(() ->tampil());
                    }
                }
                @Override
                public void removeUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        runBackground(() ->tampil());
                    }
                }
                @Override
                public void changedUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        runBackground(() ->tampil());
                    }
                }
            });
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

        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbPelayanan = new widget.Table();
        panelGlass9 = new widget.panelisi();
        jLabel19 = new widget.Label();
        DTPCari1 = new widget.Tanggal();
        jLabel21 = new widget.Label();
        DTPCari2 = new widget.Tanggal();
        jLabelSumber = new widget.Label();
        cmbSumber = new javax.swing.JComboBox();
        jLabel6 = new widget.Label();
        TCari = new widget.TextBox();
        BtnCari = new widget.Button();
        BtnAll = new widget.Button();
        jLabel7 = new widget.Label();
        LCount = new widget.Label();
        BtnPrint = new widget.Button();
        BtnCsv = new widget.Button();
        BtnKeluar = new widget.Button();
        LRingkas = new widget.Label();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Lama Waktu Pelayanan Mobile JKN ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);

        tbPelayanan.setToolTipText("Data lama waktu pelayanan antrean Mobile JKN (Task ID 1-7 & 99 Batal)");
        tbPelayanan.setName("tbPelayanan"); // NOI18N
        Scroll.setViewportView(tbPelayanan);

        internalFrame1.add(Scroll, java.awt.BorderLayout.CENTER);

        panelGlass9.setName("panelGlass9"); // NOI18N
        panelGlass9.setPreferredSize(new java.awt.Dimension(44, 100));
        panelGlass9.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 6));

        jLabel19.setText("Tanggal :");
        jLabel19.setName("jLabel19"); // NOI18N
        jLabel19.setPreferredSize(new java.awt.Dimension(55, 23));
        panelGlass9.add(jLabel19);

        DTPCari1.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "30-12-2021" }));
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
        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "30-12-2021" }));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setName("DTPCari2"); // NOI18N
        DTPCari2.setOpaque(false);
        DTPCari2.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass9.add(DTPCari2);

        jLabelSumber.setText("Sumber :");
        jLabelSumber.setName("jLabelSumber"); // NOI18N
        jLabelSumber.setPreferredSize(new java.awt.Dimension(50, 23));
        panelGlass9.add(jLabelSumber);

        cmbSumber.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Semua Sumber", "Mobile JKN - Semua", "Mobile JKN - Ralan + SEP", "Bridging Antrean" }));
        cmbSumber.setSelectedIndex(1);
        cmbSumber.setName("cmbSumber"); // NOI18N
        cmbSumber.setPreferredSize(new java.awt.Dimension(175, 23));
        cmbSumber.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbSumberActionPerformed(evt);
            }
        });
        panelGlass9.add(cmbSumber);

        jLabel6.setText("Key Word :");
        jLabel6.setName("jLabel6"); // NOI18N
        jLabel6.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass9.add(jLabel6);

        TCari.setName("TCari"); // NOI18N
        TCari.setPreferredSize(new java.awt.Dimension(200, 23));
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

        BtnAll.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png"))); // NOI18N
        BtnAll.setMnemonic('M');
        BtnAll.setToolTipText("Alt+M");
        BtnAll.setName("BtnAll"); // NOI18N
        BtnAll.setPreferredSize(new java.awt.Dimension(28, 23));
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
        panelGlass9.add(BtnAll);

        jLabel7.setText("Record :");
        jLabel7.setName("jLabel7"); // NOI18N
        jLabel7.setPreferredSize(new java.awt.Dimension(65, 23));
        panelGlass9.add(jLabel7);

        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0");
        LCount.setName("LCount"); // NOI18N
        LCount.setPreferredSize(new java.awt.Dimension(50, 23));
        panelGlass9.add(LCount);

        BtnPrint.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/b_print.png"))); // NOI18N
        BtnPrint.setMnemonic('T');
        BtnPrint.setText("Cetak");
        BtnPrint.setToolTipText("Alt+T");
        BtnPrint.setName("BtnPrint"); // NOI18N
        BtnPrint.setPreferredSize(new java.awt.Dimension(90, 23));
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
        panelGlass9.add(BtnPrint);

        BtnCsv.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/ms-excel-16x16.png"))); // NOI18N
        BtnCsv.setMnemonic('V');
        BtnCsv.setText("CSV");
        BtnCsv.setToolTipText("Alt+V");
        BtnCsv.setName("BtnCsv"); // NOI18N
        BtnCsv.setPreferredSize(new java.awt.Dimension(80, 23));
        BtnCsv.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnCsvActionPerformed(evt);
            }
        });
        BtnCsv.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnCsvKeyPressed(evt);
            }
        });
        panelGlass9.add(BtnCsv);

        BtnKeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnKeluar.setMnemonic('K');
        BtnKeluar.setToolTipText("Alt+K");
        BtnKeluar.setName("BtnKeluar"); // NOI18N
        BtnKeluar.setPreferredSize(new java.awt.Dimension(28, 23));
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
        panelGlass9.add(BtnKeluar);

        LRingkas.setText("<html>Ringkasan MJKN : tekan Cari untuk menghitung</html>");
        LRingkas.setName("LRingkas"); // NOI18N
        LRingkas.setPreferredSize(new java.awt.Dimension(600, 34));
        panelGlass9.add(LRingkas);

        internalFrame1.add(panelGlass9, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluarActionPerformed
        dispose();
}//GEN-LAST:event_BtnKeluarActionPerformed

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnKeluarKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            dispose();
        }else{Valid.pindah(evt,BtnCari,TCari);}
}//GEN-LAST:event_BtnKeluarKeyPressed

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
        runBackground(() ->tampil());
}//GEN-LAST:event_BtnCariActionPerformed

    private void cmbSumberActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbSumberActionPerformed
        runBackground(() ->tampil());
}//GEN-LAST:event_cmbSumberActionPerformed

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnCariKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnCariActionPerformed(null);
        }else{
            Valid.pindah(evt, TCari, BtnAll);
        }
}//GEN-LAST:event_BtnCariKeyPressed

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAllActionPerformed
        TCari.setText("");
        runBackground(() ->tampil());
}//GEN-LAST:event_BtnAllActionPerformed

    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnAllKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            TCari.setText("");
            runBackground(() ->tampil());
        }else{
            Valid.pindah(evt, BtnCari, BtnKeluar);
        }
}//GEN-LAST:event_BtnAllKeyPressed

    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPrintActionPerformed
        if(tabMode.getRowCount()==0){
            JOptionPane.showMessageDialog(null,"Maaf, data masih kosong. Tidak ada yang bisa dicetak...!!!");
            return;
        }
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        BufferedWriter bw=null;
        try{
            int cols=tabMode.getColumnCount();
            int rows=tbPelayanan.getRowCount();

            StringBuilder html=new StringBuilder();
            html.append("<html><head><meta charset='UTF-8'>")
                .append("<title>Lama Waktu Pelayanan Mobile JKN</title>")
                .append("<style>")
                .append("@page{size:A4 landscape;margin:8mm;}")
                .append("*{box-sizing:border-box;}")
                .append("body{font-family:Tahoma,Arial,sans-serif;margin:0;color:#000;}")
                .append("h3{text-align:center;margin:2px 0;font-size:14px;}")
                .append("h4{text-align:center;margin:6px 0 2px 0;font-size:11px;}")
                .append(".info{text-align:center;font-size:9px;margin-bottom:4px;}")
                .append(".funnel{border:1px solid #333;border-collapse:collapse;margin:4px auto 8px auto;font-size:9px;}")
                .append(".funnel td{border:1px solid #333;padding:2px 8px;text-align:center;}")
                .append(".funnel td.k{background:#e6e6e6;font-weight:bold;}")
                .append("table.data{width:100%;border-collapse:collapse;table-layout:fixed;}")
                .append("table.data th,table.data td{border:1px solid #333;padding:2px 3px;font-size:7px;")
                .append("word-wrap:break-word;overflow-wrap:break-word;vertical-align:top;}")
                .append("table.data th{background:#e6e6e6;text-align:center;}")
                .append("table.data td.no{text-align:center;}")
                .append("table.data tr:nth-child(even) td{background:#f6f6f6;}")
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
            html.append("<h4>LAMA WAKTU PELAYANAN MOBILE JKN<br>PERIODE ")
                .append(esc(DTPCari1.getSelectedItem()+"")).append(" S.D. ").append(esc(DTPCari2.getSelectedItem()+""))
                .append("</h4>");
            html.append("<div class='info'>Filter Sumber : ").append(esc(cmbSumber.getSelectedItem()+""))
                .append(TCari.getText().trim().isEmpty()?"":" &nbsp;|&nbsp; Key Word : "+esc(TCari.getText().trim()))
                .append(" &nbsp;|&nbsp; Baris : ").append(rows).append("</div>");

            html.append("<table class='funnel'><tr>")
                .append("<td class='k'>Daftar MJKN</td><td class='k'>Batal</td><td class='k'>No-Show</td>")
                .append("<td class='k'>Hadir</td><td class='k'>Jadi Ranap</td><td class='k'>Tetap Ralan</td>")
                .append("<td class='k'>Tetap Ralan +SEP RJ</td><td class='k'>Tetap Ralan Task 3-6 Lengkap</td></tr><tr>")
                .append("<td>").append(rDaftar).append("</td><td>").append(rBatal).append("</td><td>").append(rNoShow).append("</td>")
                .append("<td>").append(rHadir).append("</td><td>").append(rRanap).append("</td><td><b>").append(rRalan).append("</b></td>")
                .append("<td>").append(rSep).append("</td><td>").append(rTask).append("</td></tr></table>");

            html.append("<table class='data'><thead><tr><th style='width:20px;'>No</th>");
            for(int c=0;c<cols;c++){
                html.append("<th>").append(esc(tabMode.getColumnName(c))).append("</th>");
            }
            html.append("</tr></thead><tbody>");
            for(int r=0;r<rows;r++){
                int m=tbPelayanan.convertRowIndexToModel(r);
                html.append("<tr><td class='no'>").append(r+1).append("</td>");
                for(int c=0;c<cols;c++){
                    Object v=tabMode.getValueAt(m,c);
                    html.append("<td>").append(esc(v==null?"":v.toString())).append("</td>");
                }
                html.append("</tr>");
            }
            html.append("</tbody></table></body></html>");

            File f=new File("LamaWaktuPelayananMobileJKN.html");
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

    private void BtnPrintKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnPrintKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnPrintActionPerformed(null);
        }else{
            Valid.pindah(evt, BtnAll, BtnCsv);
        }
}//GEN-LAST:event_BtnPrintKeyPressed

    private void BtnCsvActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCsvActionPerformed
        if(tabMode.getRowCount()==0){
            JOptionPane.showMessageDialog(null,"Maaf, data masih kosong. Tidak ada yang bisa diexport...!!!");
            return;
        }
        JFileChooser fc=new JFileChooser();
        fc.setDialogTitle("Simpan CSV");
        fc.setSelectedFile(new File("LamaWaktuPelayananMobileJKN.csv"));
        if(fc.showSaveDialog(this)==JFileChooser.APPROVE_OPTION){
            File file=fc.getSelectedFile();
            if(!file.getName().toLowerCase().endsWith(".csv")){
                file=new File(file.getParentFile(),file.getName()+".csv");
            }
            try(FileWriter fw=new FileWriter(file)){
                int kolom=tabMode.getColumnCount();
                StringBuilder sb=new StringBuilder();
                for(int c=0;c<kolom;c++){
                    if(c>0) sb.append(",");
                    sb.append(csv(tabMode.getColumnName(c)));
                }
                sb.append("\r\n");
                for(int r=0;r<tabMode.getRowCount();r++){
                    for(int c=0;c<kolom;c++){
                        if(c>0) sb.append(",");
                        Object v=tabMode.getValueAt(r,c);
                        sb.append(csv(v==null?"":v.toString()));
                    }
                    sb.append("\r\n");
                }
                fw.write(sb.toString());
                fw.flush();
                JOptionPane.showMessageDialog(null,"Berhasil export "+tabMode.getRowCount()+" baris ke:\n"+file.getAbsolutePath());
            }catch(Exception e){
                JOptionPane.showMessageDialog(null,"Gagal export CSV : "+e);
            }
        }
}//GEN-LAST:event_BtnCsvActionPerformed

    private void BtnCsvKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnCsvKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnCsvActionPerformed(null);
        }else{
            Valid.pindah(evt, BtnPrint, BtnKeluar);
        }
}//GEN-LAST:event_BtnCsvKeyPressed

    private String csv(String s){
        if(s==null) s="";
        if(s.contains(",")||s.contains("\"")||s.contains("\n")||s.contains("\r")){
            s="\""+s.replace("\"","\"\"")+"\"";
        }
        return s;
    }

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            BPJSLamaWaktuPelayanan dialog = new BPJSLamaWaktuPelayanan(new javax.swing.JFrame(), true);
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
    private widget.Button BtnCari;
    private widget.Button BtnCsv;
    private widget.Button BtnKeluar;
    private widget.Button BtnPrint;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.Label LCount;
    private widget.Label LRingkas;
    private widget.ScrollPane Scroll;
    private widget.TextBox TCari;
    private javax.swing.JComboBox cmbSumber;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel19;
    private widget.Label jLabel21;
    private widget.Label jLabel6;
    private widget.Label jLabel7;
    private widget.Label jLabelSumber;
    private widget.panelisi panelGlass9;
    private widget.Table tbPelayanan;
    // End of variables declaration//GEN-END:variables

    private void tampil() {
        Valid.tabelKosong(tabMode);
        String fSumber="";   // fragmen WHERE (sebelum GROUP BY)
        String fHaving="";   // fragmen HAVING (setelah GROUP BY, boleh pakai alias)
        if(cmbSumber.getSelectedIndex()==1){          // Mobile JKN - Semua
            fSumber="AND referensi_mobilejkn_bpjs.nobooking IS NOT NULL ";
        }else if(cmbSumber.getSelectedIndex()==2){    // Mobile JKN - Ralan + SEP (RJ, ada SEP, tidak jadi ranap)
            fSumber="AND referensi_mobilejkn_bpjs.nobooking IS NOT NULL AND reg_periksa.status_lanjut='Ralan' ";
            fHaving="HAVING sep_rj IS NOT NULL ";
        }else if(cmbSumber.getSelectedIndex()==3){    // Bridging Antrean (bukan MJKN)
            fSumber="AND referensi_mobilejkn_bpjs.nobooking IS NULL ";
        }
        try{
            ps=koneksi.prepareStatement(
                "SELECT reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,poliklinik.nm_poli,dokter.nm_dokter,reg_periksa.tgl_registrasi,reg_periksa.status_lanjut AS rawat_lanjut,"+
                "MAX(referensi_mobilejkn_bpjs.status) AS status_mjkn,"+
                "CASE WHEN MAX(referensi_mobilejkn_bpjs.nobooking) IS NOT NULL THEN 'Mobile JKN' ELSE 'Bridging Antrean / Lainnya' END AS sumber,"+
                "COALESCE(MAX(CASE WHEN bridging_sep.jnspelayanan='2' THEN bridging_sep.no_sep END),MAX(CASE WHEN bsi.jnspelayanan='2' THEN bsi.no_sep END)) AS sep_rj,"+
                "COUNT(DISTINCT CASE WHEN referensi_mobilejkn_bpjs_taskid.taskid IN ('3','4','5','6') THEN referensi_mobilejkn_bpjs_taskid.taskid END) AS ntask36,"+
                "MAX(CONCAT(bridging_sep.no_sep,' (',IF(bridging_sep.jnspelayanan='1','RI','RJ'),')')) AS nosep,"+
                "DATE_FORMAT(MAX(CASE WHEN referensi_mobilejkn_bpjs_taskid.taskid='1' THEN referensi_mobilejkn_bpjs_taskid.waktu END),'%H:%i:%s') AS t1,"+
                "DATE_FORMAT(MAX(CASE WHEN referensi_mobilejkn_bpjs_taskid.taskid='2' THEN referensi_mobilejkn_bpjs_taskid.waktu END),'%H:%i:%s') AS t2,"+
                "DATE_FORMAT(MAX(CASE WHEN referensi_mobilejkn_bpjs_taskid.taskid='3' THEN referensi_mobilejkn_bpjs_taskid.waktu END),'%H:%i:%s') AS t3,"+
                "DATE_FORMAT(MAX(CASE WHEN referensi_mobilejkn_bpjs_taskid.taskid='4' THEN referensi_mobilejkn_bpjs_taskid.waktu END),'%H:%i:%s') AS t4,"+
                "DATE_FORMAT(MAX(CASE WHEN referensi_mobilejkn_bpjs_taskid.taskid='5' THEN referensi_mobilejkn_bpjs_taskid.waktu END),'%H:%i:%s') AS t5,"+
                "DATE_FORMAT(MAX(CASE WHEN referensi_mobilejkn_bpjs_taskid.taskid='6' THEN referensi_mobilejkn_bpjs_taskid.waktu END),'%H:%i:%s') AS t6,"+
                "DATE_FORMAT(MAX(CASE WHEN referensi_mobilejkn_bpjs_taskid.taskid='7' THEN referensi_mobilejkn_bpjs_taskid.waktu END),'%H:%i:%s') AS t7,"+
                "DATE_FORMAT(MAX(CASE WHEN referensi_mobilejkn_bpjs_taskid.taskid='99' THEN referensi_mobilejkn_bpjs_taskid.waktu END),'%H:%i:%s') AS t99,"+
                "TIMESTAMPDIFF(MINUTE,MAX(CASE WHEN referensi_mobilejkn_bpjs_taskid.taskid='1' THEN referensi_mobilejkn_bpjs_taskid.waktu END),MAX(CASE WHEN referensi_mobilejkn_bpjs_taskid.taskid='2' THEN referensi_mobilejkn_bpjs_taskid.waktu END)) AS d12,"+
                "TIMESTAMPDIFF(MINUTE,MAX(CASE WHEN referensi_mobilejkn_bpjs_taskid.taskid='2' THEN referensi_mobilejkn_bpjs_taskid.waktu END),MAX(CASE WHEN referensi_mobilejkn_bpjs_taskid.taskid='3' THEN referensi_mobilejkn_bpjs_taskid.waktu END)) AS d23,"+
                "TIMESTAMPDIFF(MINUTE,MAX(CASE WHEN referensi_mobilejkn_bpjs_taskid.taskid='3' THEN referensi_mobilejkn_bpjs_taskid.waktu END),MAX(CASE WHEN referensi_mobilejkn_bpjs_taskid.taskid='4' THEN referensi_mobilejkn_bpjs_taskid.waktu END)) AS d34,"+
                "TIMESTAMPDIFF(MINUTE,MAX(CASE WHEN referensi_mobilejkn_bpjs_taskid.taskid='4' THEN referensi_mobilejkn_bpjs_taskid.waktu END),MAX(CASE WHEN referensi_mobilejkn_bpjs_taskid.taskid='5' THEN referensi_mobilejkn_bpjs_taskid.waktu END)) AS d45,"+
                "TIMESTAMPDIFF(MINUTE,MAX(CASE WHEN referensi_mobilejkn_bpjs_taskid.taskid='5' THEN referensi_mobilejkn_bpjs_taskid.waktu END),MAX(CASE WHEN referensi_mobilejkn_bpjs_taskid.taskid='6' THEN referensi_mobilejkn_bpjs_taskid.waktu END)) AS d56,"+
                "TIMESTAMPDIFF(MINUTE,MAX(CASE WHEN referensi_mobilejkn_bpjs_taskid.taskid='6' THEN referensi_mobilejkn_bpjs_taskid.waktu END),MAX(CASE WHEN referensi_mobilejkn_bpjs_taskid.taskid='7' THEN referensi_mobilejkn_bpjs_taskid.waktu END)) AS d67,"+
                "TIMESTAMPDIFF(MINUTE,MAX(CASE WHEN referensi_mobilejkn_bpjs_taskid.taskid='1' THEN referensi_mobilejkn_bpjs_taskid.waktu END),MAX(CASE WHEN referensi_mobilejkn_bpjs_taskid.taskid='7' THEN referensi_mobilejkn_bpjs_taskid.waktu END)) AS dtotal "+
                "FROM referensi_mobilejkn_bpjs_taskid INNER JOIN reg_periksa ON referensi_mobilejkn_bpjs_taskid.no_rawat=reg_periksa.no_rawat "+
                "INNER JOIN pasien ON reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                "INNER JOIN poliklinik ON reg_periksa.kd_poli=poliklinik.kd_poli "+
                "INNER JOIN dokter ON reg_periksa.kd_dokter=dokter.kd_dokter "+
                "LEFT JOIN referensi_mobilejkn_bpjs ON reg_periksa.no_rawat=referensi_mobilejkn_bpjs.no_rawat "+
                "LEFT JOIN bridging_sep ON reg_periksa.no_rawat=bridging_sep.no_rawat "+
                "LEFT JOIN bridging_sep_internal bsi ON reg_periksa.no_rawat=bsi.no_rawat "+
                "WHERE reg_periksa.tgl_registrasi BETWEEN ? AND ? "+fSumber+(TCari.getText().equals("")?"":
                "and (reg_periksa.no_rawat LIKE ? OR reg_periksa.no_rkm_medis LIKE ? OR pasien.nm_pasien LIKE ? OR "+
                "poliklinik.nm_poli LIKE ? OR dokter.nm_dokter LIKE ?) ")+
                "GROUP BY referensi_mobilejkn_bpjs_taskid.no_rawat "+fHaving+
                "ORDER BY reg_periksa.tgl_registrasi, reg_periksa.no_rawat");
            try {
                ps.setString(1,Valid.SetTgl(DTPCari1.getSelectedItem()+""));
                ps.setString(2,Valid.SetTgl(DTPCari2.getSelectedItem()+""));
                if(!TCari.getText().trim().equals("")){
                    ps.setString(3,"%"+TCari.getText()+"%");
                    ps.setString(4,"%"+TCari.getText()+"%");
                    ps.setString(5,"%"+TCari.getText()+"%");
                    ps.setString(6,"%"+TCari.getText()+"%");
                    ps.setString(7,"%"+TCari.getText()+"%");
                }
                rs=ps.executeQuery();
                while(rs.next()){
                    tabMode.addRow(new Object[]{
                        rs.getString("no_rawat"),rs.getString("no_rkm_medis"),rs.getString("nm_pasien"),nz(rs.getString("nosep")),
                        rs.getString("nm_poli"),rs.getString("nm_dokter"),rs.getString("tgl_registrasi"),
                        nz(rs.getString("t1")),nz(rs.getString("t2")),nz(rs.getString("t3")),nz(rs.getString("t4")),
                        nz(rs.getString("t5")),nz(rs.getString("t6")),nz(rs.getString("t7")),nz(rs.getString("t99")),
                        nz(rs.getString("d12")),nz(rs.getString("d23")),nz(rs.getString("d34")),nz(rs.getString("d45")),
                        nz(rs.getString("d56")),nz(rs.getString("d67")),nz(rs.getString("dtotal")),
                        nz(rs.getString("status_mjkn")),nz(rs.getString("sumber")),nz(rs.getString("rawat_lanjut")),
                        nz(rs.getString("sep_rj")),rs.getInt("ntask36")+"/4"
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        final int total=tabMode.getRowCount();
        SwingUtilities.invokeLater(() -> LCount.setText(""+total));
        hitungRingkasan();
    }

    /** Hitung funnel khusus pasien daftar via Mobile JKN (read-only, tanpa ubah DB). */
    private void hitungRingkasan() {
        String d1=Valid.SetTgl(DTPCari1.getSelectedItem()+"");
        String d2=Valid.SetTgl(DTPCari2.getSelectedItem()+"");
        int daftar=0,batal=0,noshow=0,hadir=0,ranap=0,ralan=0,adasep=0,tasklengkap=0;
        PreparedStatement p=null;
        ResultSet r=null;
        try{
            p=koneksi.prepareStatement(
                "SELECT COUNT(*) AS daftar,"+
                "SUM(rmb.status='Batal') AS batal,"+
                "SUM(rmb.status IN ('Belum','Gagal')) AS noshow,"+
                "SUM(rmb.status='Checkin') AS hadir,"+
                "SUM(rmb.status='Checkin' AND rp.status_lanjut='Ranap') AS ranap,"+
                "SUM(rmb.status='Checkin' AND rp.status_lanjut='Ralan') AS ralan,"+
                "SUM(rmb.status='Checkin' AND rp.status_lanjut='Ralan' AND s.no_rawat IS NOT NULL) AS adasep,"+
                "SUM(rmb.status='Checkin' AND rp.status_lanjut='Ralan' AND t.n=4) AS tasklengkap "+
                "FROM referensi_mobilejkn_bpjs rmb "+
                "LEFT JOIN reg_periksa rp ON rp.no_rawat=rmb.no_rawat "+
                "LEFT JOIN (SELECT no_rawat FROM bridging_sep WHERE jnspelayanan='2' "+
                " UNION SELECT no_rawat FROM bridging_sep_internal WHERE jnspelayanan='2') s ON s.no_rawat=rmb.no_rawat "+
                "LEFT JOIN (SELECT no_rawat,COUNT(DISTINCT taskid) AS n FROM referensi_mobilejkn_bpjs_taskid "+
                " WHERE taskid IN ('3','4','5','6') GROUP BY no_rawat) t ON t.no_rawat=rmb.no_rawat "+
                "WHERE rmb.tanggalperiksa BETWEEN ? AND ?");
            p.setString(1,d1);
            p.setString(2,d2);
            r=p.executeQuery();
            if(r.next()){
                daftar=r.getInt("daftar");
                batal=r.getInt("batal");
                noshow=r.getInt("noshow");
                hadir=r.getInt("hadir");
                ranap=r.getInt("ranap");
                ralan=r.getInt("ralan");
                adasep=r.getInt("adasep");
                tasklengkap=r.getInt("tasklengkap");
            }
        }catch(Exception e){
            System.out.println("Notif ringkasan : "+e);
        }finally{
            try{ if(r!=null) r.close(); }catch(Exception e){}
            try{ if(p!=null) p.close(); }catch(Exception e){}
        }
        rDaftar=daftar; rBatal=batal; rNoShow=noshow; rHadir=hadir;
        rRanap=ranap; rRalan=ralan; rSep=adasep; rTask=tasklengkap;
        final String html="<html><b>Ringkasan Pasien Daftar via Mobile JKN</b> ("+DTPCari1.getSelectedItem()+" s.d. "+DTPCari2.getSelectedItem()+") &nbsp; "+
            "Daftar: <b>"+daftar+"</b> &nbsp;|&nbsp; Batal: <b>"+batal+"</b> &nbsp;|&nbsp; No-Show: <b>"+noshow+"</b> &nbsp;|&nbsp; "+
            "Hadir: <b>"+hadir+"</b> &nbsp;|&nbsp; Jadi Ranap: <b>"+ranap+"</b> &nbsp;|&nbsp; "+
            "<font color='#008000'>Tetap Ralan: <b>"+ralan+"</b></font> &nbsp;|&nbsp; +SEP RJ: <b>"+adasep+"</b> &nbsp;|&nbsp; Task 3-6 Lengkap: <b>"+tasklengkap+"</b></html>";
        SwingUtilities.invokeLater(() -> LRingkas.setText(html));
    }

    private void runBackground(Runnable task) {
        if (ceksukses) return;
        if (executor.isShutdown() || executor.isTerminated()) return;
        if (!isDisplayable()) return;

        ceksukses = true;
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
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
        } catch (RejectedExecutionException ex) {
            ceksukses = false;
        }
    }

    @Override
    public void dispose() {
        executor.shutdownNow();
        super.dispose();
    }

    private String nz(String s){
        return s==null?"":s;
    }
}
