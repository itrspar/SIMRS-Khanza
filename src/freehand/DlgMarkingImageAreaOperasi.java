/*
  Dilarang keras menggandakan/mengcopy/menyebarkan/membajak/mendecompile 
  Software ini dalam bentuk apapun tanpa seijin pembuat software
  (Khanza.Soft Media). Bagi yang sengaja membajak softaware ini ta
  npa ijin, kami sumpahi sial 1000 turunan, miskin sampai 500 turu
  nan. Selalu mendapat kecelakaan sampai 400 turunan. Anak pertama
  nya cacat tidak punya kaki sampai 300 turunan. Susah cari jodoh
  sampai umur 50 tahun sampai 200 turunan. Ya Alloh maafkan kami 
  karena telah berdoa buruk, semua ini kami lakukan karena kami ti
  dak pernah rela karya kami dibajak tanpa ijin.
 */

package freehand;

//import custom.*;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.text.SimpleDateFormat;
import java.util.Date;
//import farmasi.DlgCariObat;
//import farmasi.DlgCariObat2;
//import farmasi.DlgCariObat3;
import java.awt.AWTException;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import org.apache.commons.io.FileUtils;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.mime.HttpMultipartMode;
import org.apache.http.entity.mime.MultipartEntity;
import org.apache.http.entity.mime.content.ByteArrayBody;
import org.apache.http.impl.client.DefaultHttpClient;

/**
 *
 * @author perpustakaan
 */
public class DlgMarkingImageAreaOperasi extends javax.swing.JDialog {
    private Connection koneksi=koneksiDB.condb();
    private sekuel Sequel=new sekuel();
    private String username="",urlImage="";
    private validasi Valid=new validasi();
    private PreparedStatement ps;
    private ResultSet rs;
    private int index = 0, selectedMode = 1;// Default Seluruh Tubuh
    private Point[] arr = new Point[100000];
    private KanvasMarking kanvasMarking; // [juli] coretan + simpan (Java 25), lihat KanvasMarking
    private BufferedImage img;
    private SimpleDateFormat tanggalNow = new SimpleDateFormat("yyyy-MM-dd");
    private SimpleDateFormat jamNow = new SimpleDateFormat("HH:mm:ss");
    
    
    /** Creates new form DlgPemberianObat
     * @param parent
     * @param modal */
    public DlgMarkingImageAreaOperasi(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        final Toolkit toolkit = Toolkit.getDefaultToolkit();
        final Dimension screenSize = toolkit.getScreenSize();
       //setSize(screenSize.width,screenSize.height);
        setSize(965, 695);
        setResizable(false);
        this.setLocation(0,0);
        // [juli] Java 25: coretan tidak lagi digambar ke layar (getGraphics + koordinat layar),
        // tapi ke KanvasMarking di atas PanelWall; simpan tanpa Robot/tmpImageFreehand.
        kanvasMarking=KanvasMarking.pasang(PanelWall);
        // [juli] mode pintar: goresan hampir lurus -> garis lurus, melingkar -> elips, selain itu dihaluskan
        kanvasMarking.setHaluskan(true);
        // [juli] tombol Batal (+ Ctrl+Z) dibuat di sini, bukan di .form
        final widget.Button BtnBatal=new widget.Button();
        BtnBatal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/undo.png")));
        BtnBatal.setText("Batal");
        BtnBatal.setToolTipText("Batalkan goresan terakhir (Ctrl+Z)");
        BtnBatal.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnBatal.setEnabled(false);
        BtnBatal.addActionListener(e->kanvasMarking.batal());
        panelGlass8.add(BtnBatal, 2);
        kanvasMarking.setSaatRiwayatBerubah(()->BtnBatal.setEnabled(kanvasMarking.bisaBatal()));
        getRootPane().registerKeyboardAction(e->kanvasMarking.batal(),
            javax.swing.KeyStroke.getKeyStroke(KeyEvent.VK_Z, java.awt.event.InputEvent.CTRL_DOWN_MASK),
            javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
//        setSize(885,674); 
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        internalFrame1 = new widget.InternalFrame();
        FormInput = new widget.PanelBiasa();
        jLabel3 = new widget.Label();
        TNoRawat = new widget.TextBox();
        panelGlass9 = new widget.panelisi();
        PanelWall = new usu.widget.glass.PanelGlass();
        panelGlass8 = new widget.panelisi();
        BtnSimpan = new widget.Button();
        BtnHapus = new widget.Button();
        BtnHapus1 = new widget.Button();
        BtnKeluar = new widget.Button();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowActivated(java.awt.event.WindowEvent evt) {
                formWindowActivated(evt);
            }
        });

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Marking Area Operasi ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Liberation Sans", 0, 13), new java.awt.Color(70, 70, 70))); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        FormInput.setName("FormInput"); // NOI18N
        FormInput.setPreferredSize(new java.awt.Dimension(865, 60));
        FormInput.setLayout(null);

        jLabel3.setText("No. Rawat");
        jLabel3.setName("jLabel3"); // NOI18N
        FormInput.add(jLabel3);
        jLabel3.setBounds(0, 10, 65, 23);

        TNoRawat.setEditable(false);
        TNoRawat.setHighlighter(null);
        TNoRawat.setName("TNoRawat"); // NOI18N
        FormInput.add(TNoRawat);
        TNoRawat.setBounds(70, 10, 470, 23);

        internalFrame1.add(FormInput, java.awt.BorderLayout.PAGE_START);
        FormInput.getAccessibleContext().setAccessibleName("");
        FormInput.getAccessibleContext().setAccessibleDescription("");

        panelGlass9.setBorder(null);
        panelGlass9.setAlignmentX(0.0F);
        panelGlass9.setAlignmentY(0.0F);
        panelGlass9.setMinimumSize(new java.awt.Dimension(0, 0));
        panelGlass9.setName("panelGlass9"); // NOI18N
        panelGlass9.setPreferredSize(new java.awt.Dimension(800, 500));
        panelGlass9.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));

        PanelWall.setBackground(new java.awt.Color(29, 29, 29));
        PanelWall.setBackgroundImageType(usu.widget.constan.BackgroundConstan.BACKGROUND_IMAGE_STRECT);
        PanelWall.setPreferredSize(new java.awt.Dimension(878, 556));
        PanelWall.setRound(false);
        PanelWall.setWarna(new java.awt.Color(110, 110, 110));
        PanelWall.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent evt) {
                PanelWallMouseDragged(evt);
            }
        });
        PanelWall.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                PanelWallMouseReleased(evt);
            }
        });
        PanelWall.setLayout(null);
        panelGlass9.add(PanelWall);

        internalFrame1.add(panelGlass9, java.awt.BorderLayout.CENTER);

        panelGlass8.setName("panelGlass8"); // NOI18N
        panelGlass8.setPreferredSize(new java.awt.Dimension(100, 56));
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

        BtnHapus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/stop_f2.png"))); // NOI18N
        BtnHapus.setMnemonic('H');
        BtnHapus.setText("Hapus Marking");
        BtnHapus.setToolTipText("Alt+H");
        BtnHapus.setName("BtnHapus"); // NOI18N
        BtnHapus.setPreferredSize(new java.awt.Dimension(150, 30));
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

        BtnHapus1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/42a.png"))); // NOI18N
        BtnHapus1.setMnemonic('H');
        BtnHapus1.setText("Gambar Baru");
        BtnHapus1.setToolTipText("Alt+H");
        BtnHapus1.setName("BtnHapus1"); // NOI18N
        BtnHapus1.setPreferredSize(new java.awt.Dimension(150, 30));
        BtnHapus1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnHapus1ActionPerformed(evt);
            }
        });
        BtnHapus1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnHapus1KeyPressed(evt);
            }
        });
        panelGlass8.add(BtnHapus1);

        BtnKeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/cross.png"))); // NOI18N
        BtnKeluar.setMnemonic('T');
        BtnKeluar.setText("Keluar");
        BtnKeluar.setToolTipText("Alt+T");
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

        internalFrame1.add(panelGlass8, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents
     

    private void BtnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSimpanActionPerformed
        // [juli] simpan PNG langsung dari kanvas (dulu Robot memotret layar ke tmpImageFreehand/,
        // gagal di Java 25/HiDPI dan bila folder itu tidak ada di folder rilis). Gagal unggah -> DB tidak ditulis.
        if(!kanvasMarking.unggah(this,"PenandaanOperasi"+TNoRawat.getText().replaceAll("/", "")+".png","PenandaanOperasi/imagemarking")){
            return;
        }
        
        if(Sequel.cariInteger("select count(no_rawat) as jumlah from penandaan_area_operasi_image_marking where no_rawat='"+TNoRawat.getText()+"'")>0){
            if(Sequel.mengedittf("penandaan_area_operasi_image_marking","no_rawat=?","tanggal=?,jam=?,url_image=?",4,new String[]{
                   tanggalNow.format(new Date()),jamNow.format(new Date()),"PenandaanOperasi/imagemarking/PenandaanOperasi"+TNoRawat.getText().replaceAll("/", "")+".png",TNoRawat.getText()
                     })==true){
                
            }
        }else{
         if(Sequel.menyimpantf("penandaan_area_operasi_image_marking","?,?,?,?","No.Rawat",4,new String[]{
                    TNoRawat.getText(),tanggalNow.format(new Date()),jamNow.format(new Date()),"PenandaanOperasi/imagemarking/PenandaanOperasi"+TNoRawat.getText().replaceAll("/", "")+".png"
                })==true){
            }
        }
        dispose();
}//GEN-LAST:event_BtnSimpanActionPerformed

    private void BtnSimpanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSimpanKeyPressed
       
}//GEN-LAST:event_BtnSimpanKeyPressed

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluarActionPerformed
        dispose();
}//GEN-LAST:event_BtnKeluarActionPerformed

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnKeluarKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            dispose();
        }
}//GEN-LAST:event_BtnKeluarKeyPressed

    private void formWindowActivated(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowActivated
       
    }//GEN-LAST:event_formWindowActivated

    private void PanelWallMouseDragged(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_PanelWallMouseDragged
        if(true) return; // [juli] digantikan KanvasMarking
        arr[index] = new Point(evt.getXOnScreen(), evt.getYOnScreen());
        index++;

        Graphics g = getGraphics();
        Graphics2D g2d = (Graphics2D) g;

        g2d.setColor(Color.red);
        g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Gambar garis lurus dulu untuk responsif
        if (index > 1) {
            g2d.drawLine(arr[index - 2].x, arr[index - 2].y, arr[index - 1].x, arr[index - 1].y);
        }
    }//GEN-LAST:event_PanelWallMouseDragged

    private void PanelWallMouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_PanelWallMouseReleased
        if(true) return; // [juli] digantikan KanvasMarking
        if (index > 2) {
            // Setelah mouse release, halus-kan garis dengan interpolasi
            smoothLine();
        }
        arr = new Point[100000];
        index = 0;
    }//GEN-LAST:event_PanelWallMouseReleased

    // Fungsi untuk menghaluskan garis
    private void smoothLine() {
        Graphics g = getGraphics();
        Graphics2D g2d = (Graphics2D) g;

        g2d.setColor(Color.red);
        g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Path2D path = new Path2D.Double();
        path.moveTo(arr[0].x, arr[0].y);

        for (int i = 1; i < index - 2; i++) {
            double x0 = arr[i - 1].x, y0 = arr[i - 1].y;
            double x1 = arr[i].x, y1 = arr[i].y;
            double x2 = arr[i + 1].x, y2 = arr[i + 1].y;
            double x3 = arr[i + 2].x, y3 = arr[i + 2].y;

            // Catmull-Rom interpolation
            for (double t = 0; t <= 1; t += 0.01) {
                double t2 = t * t;
                double t3 = t2 * t;

                double x = 0.5 * (2 * x1 + (-x0 + x2) * t + (2 * x0 - 5 * x1 + 4 * x2 - x3) * t2 + (-x0 + 3 * x1 - 3 * x2 + x3) * t3);
                double y = 0.5 * (2 * y1 + (-y0 + y2) * t + (2 * y0 - 5 * y1 + 4 * y2 - y3) * t2 + (-y0 + 3 * y1 - 3 * y2 + y3) * t3);

                if (i == 1 && t == 0) {
                    path.moveTo(x, y);
                } else {
                    path.lineTo(x, y);
                }
            }
        }
        path.lineTo(arr[index - 1].x, arr[index - 1].y);
        g2d.draw(path);
    }
    
    private void BtnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapusActionPerformed

//        System.out.println(index);
        kanvasMarking.hapusCoretan(); // [juli] buang coretan, kembali ke gambar yang dimuat (bisa Batal)
        repaint();
    }//GEN-LAST:event_BtnHapusActionPerformed

    private void BtnHapusKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnHapusKeyPressed

    }//GEN-LAST:event_BtnHapusKeyPressed

    private void BtnHapus1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapus1ActionPerformed
        // Tentukan gambar default sesuai mode yang dipilih
        String gambarDefault = "";
        if(selectedMode == 1) {
            gambarDefault = "area_operasi.png";
        } else if(selectedMode == 2) {
            gambarDefault = "MANDIBLE.png";
        }

        // Reset ke gambar default sesuai mode
        imageAssesment("http://" + koneksiDB.HOSTHYBRIDWEB() + ":" + koneksiDB.PORTWEB() + "/" + koneksiDB.HYBRIDWEB() + "/imagefreehand/masterimage/" + gambarDefault + "");
    }//GEN-LAST:event_BtnHapus1ActionPerformed

    private void BtnHapus1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnHapus1KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnHapus1KeyPressed

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            DlgMarkingImageAreaOperasi dialog = new DlgMarkingImageAreaOperasi(new javax.swing.JFrame(), true);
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
    private widget.Button BtnHapus;
    private widget.Button BtnHapus1;
    private widget.Button BtnKeluar;
    private widget.Button BtnSimpan;
    private widget.PanelBiasa FormInput;
    private usu.widget.glass.PanelGlass PanelWall;
    private widget.TextBox TNoRawat;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel3;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    // End of variables declaration//GEN-END:variables
    

    private void isPsien() {
//        Sequel.cariIsi("select nm_pasien from pasien where no_rkm_medis=? ",TPasien,TNoRM.getText());
    }

    // Method setter untuk mode
    public void setMode(int mode) {
        this.selectedMode = mode;
    }

    // Modifikasi setNoRw untuk menggunakan mode yang dipilih
    public void setNoRw(String norw) {
        TNoRawat.setText(norw); 
        urlImage = Sequel.cariIsi("select url_image from penandaan_area_operasi_image_marking where no_rawat='" + norw + "' ");

        // Tentukan gambar sesuai mode yang dipilih
        String gambarDefault = "";
        if(selectedMode == 1) {
            gambarDefault = "area_operasi.png";
        } else if(selectedMode == 2) {
            gambarDefault = "MANDIBLE.png";
        } else if(selectedMode == 3) {
            gambarDefault = "Genital.png";
        } else if(selectedMode == 4) {
            gambarDefault = "LokalisMata.png";
        }

        if(urlImage == null || urlImage.toString().equals("")){
            // Tampilkan gambar default sesuai mode
            imageAssesment("http://" + koneksiDB.HOSTHYBRIDWEB() + ":" + koneksiDB.PORTWEB() + "/" + koneksiDB.HYBRIDWEB() + "/imagefreehand/masterimage/" + gambarDefault + "");
        } else {
            // Tampilkan gambar yang sudah tersimpan
            imageAssesment("http://" + koneksiDB.HOSTHYBRIDWEB() + ":" + koneksiDB.PORTWEB() + "/" + koneksiDB.HYBRIDWEB() + "/imagefreehand/" + urlImage.trim() + "");
        }    
    }
    
    
    public void isCek(){
        BtnSimpan.setEnabled(true);

       
        
    }
void uploadImage(String FileName,String docpath){
    try{
        File file =new File("tmpImageFreehand/"+FileName);
        byte[] data = new byte[(int) file.length()];
        data = FileUtils.readFileToByteArray(file);
        HttpClient httpClient = new DefaultHttpClient();
        HttpPost postRequest = new HttpPost("http://"+koneksiDB.HOSTHYBRIDWEB()+":"+koneksiDB.PORTWEB()+"/"+koneksiDB.HYBRIDWEB()+"/imagefreehand/upload.php?doc="+docpath);
        ByteArrayBody fileData = new ByteArrayBody(data, FileName);
        MultipartEntity reqEntity = new MultipartEntity(HttpMultipartMode.BROWSER_COMPATIBLE);
        reqEntity.addPart("file", fileData); 
        postRequest.setEntity(reqEntity);
        httpClient.execute(postRequest); 
//        HttpResponse response = (HttpResponse) httpClient.execute(postRequest); 
        deleteFile();
        
        }catch (Exception e){
            System.out.println("Upload error"+e);
        }
    }
void deleteFile(){
       File file = new File("tmpImageFreehand");      
        String[] myFiles;    
        if (file.isDirectory()) {
            myFiles = file.list();
            for (int i = 0; i < myFiles.length; i++) {
                File myFile = new File(file, myFiles[i]); 
                myFile.delete();
            }
        }
   }

void imageAssesment(String url){  
    try {
            BufferedImage img = ImageIO.read(new URL(url.trim()));
            if(img!=null){ // [juli] gambar dimuat ke kanvas (KanvasMarking menutupi PanelWall)
                kanvasMarking.setGambarDasar(img);
            }
        }
        catch(IOException ex) {

        }
    }

}
