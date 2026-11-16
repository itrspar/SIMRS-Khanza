package rekammedis;

import fungsi.WarnaTable;
import fungsi.akses;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Calendar;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;
import kepegawaian.DlgCariDokter;

/**
 * Skoring VBAC Flamm-Geiger (Flamm BL, Geiger AM. Obstet Gynecol 1997;90:907-10).
 * Skor 0-10 untuk memperkirakan keberhasilan persalinan pervaginam setelah seksio sesarea
 * (satu bekas SC) pada saat masuk dalam keadaan inpartu. Diisi oleh dokter.
 * Tata letak mengikuti form Khanza lain (mis. RMSkriningTOLAC).
 */
public final class RMSkoringVBACFlammGeiger extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private final Connection koneksi=koneksiDB.condb();
    private final sekuel Sequel=new sekuel();
    private final validasi Valid=new validasi();
    private PreparedStatement ps;
    private ResultSet rs;
    private DlgCariDokter dokter;
    private Timer jamTimer;

    private final widget.InternalFrame internalFrame1=new widget.InternalFrame();
    private final widget.ScrollPane Scroll=new widget.ScrollPane();
    private final widget.Table tbObat=new widget.Table();
    private final javax.swing.JPanel jPanel3=new javax.swing.JPanel();
    private final widget.panelisi panelGlass8=new widget.panelisi();
    private final widget.panelisi panelGlass9=new widget.panelisi();
    private final javax.swing.JPanel PanelInput=new javax.swing.JPanel();
    private final widget.CekBox ChkInput=new widget.CekBox();
    private final widget.ScrollPane scrollInput=new widget.ScrollPane();
    private final widget.PanelBiasa FormInput=new widget.PanelBiasa();

    private final widget.Button BtnSimpan=new widget.Button();
    private final widget.Button BtnBatal=new widget.Button();
    private final widget.Button BtnHapus=new widget.Button();
    private final widget.Button BtnEdit=new widget.Button();
    private final widget.Button BtnPrint=new widget.Button();
    private final javax.swing.JPopupMenu jPopupMenu1=new javax.swing.JPopupMenu();
    private final javax.swing.JMenuItem MnFormulir=new javax.swing.JMenuItem();
    private final widget.Button BtnKeluar=new widget.Button();
    private final widget.Button BtnCari=new widget.Button();
    private final widget.Button BtnAll=new widget.Button();
    private final widget.Button BtnPengisi=new widget.Button();
    private final widget.Label LCount=new widget.Label();
    private final widget.Tanggal DTPCari1=new widget.Tanggal();
    private final widget.Tanggal DTPCari2=new widget.Tanggal();
    private final widget.TextBox TCari=new widget.TextBox();

    private final widget.TextBox TNoRw=new widget.TextBox();
    private final widget.TextBox TNoRM=new widget.TextBox();
    private final widget.TextBox TPasien=new widget.TextBox();
    private final widget.TextBox TglLahir=new widget.TextBox();
    private final widget.Tanggal Tanggal=new widget.Tanggal();
    private final widget.ComboBox Jam=new widget.ComboBox();
    private final widget.ComboBox Menit=new widget.ComboBox();
    private final widget.ComboBox Detik=new widget.ComboBox();
    private final widget.CekBox ChkKejadian=new widget.CekBox();
    private final widget.TextBox KdPengisi=new widget.TextBox();
    private final widget.TextBox NmPengisi=new widget.TextBox();
    private final widget.ComboBox Usia=new widget.ComboBox();
    private final widget.ComboBox Riwayat=new widget.ComboBox();
    private final widget.ComboBox AlasanSC=new widget.ComboBox();
    private final widget.ComboBox Pendataran=new widget.ComboBox();
    private final widget.ComboBox Dilatasi=new widget.ComboBox();
    private final widget.Label SkorUsia=new widget.Label();
    private final widget.Label SkorRiwayat=new widget.Label();
    private final widget.Label SkorAlasan=new widget.Label();
    private final widget.Label SkorPendataran=new widget.Label();
    private final widget.Label SkorDilatasi=new widget.Label();
    private final widget.Label TotalSkor=new widget.Label();
    private final widget.Label Interpretasi=new widget.Label();
    private final widget.ComboBox Evaluasi=new widget.ComboBox();
    private final widget.TextBox Catatan=new widget.TextBox();

    public RMSkoringVBACFlammGeiger(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        setUndecorated(true);
        setResizable(false);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setLocation(8,1);
        setSize(900,700);

        tabMode=new DefaultTableModel(null,new Object[]{
            "No.Rawat","No.RM","Nama Pasien","Tgl.Lahir","Tanggal","Kode Dokter","Nama Dokter","Usia <40",
            "Riwayat Pervaginam","Alasan SC Bukan CPD","Pendataran","Dilatasi >=4cm","Total Skor","Perkiraan Berhasil","Evaluasi","Catatan"
        }){
            @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbObat.setModel(tabMode);
        tbObat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] lebar={105,70,150,80,125,80,150,60,130,120,80,90,65,100,80,200};
        for(int i=0;i<lebar.length;i++){
            tbObat.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        tbObat.setDefaultRenderer(Object.class,new WarnaTable());
        tbObat.setToolTipText("Silahkan klik untuk memilih data yang mau diedit ataupun dihapus");
        MnFormulir.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png")));
        MnFormulir.setText("Formulir Skoring VBAC Flamm-Geiger");
        MnFormulir.setFont(new Font("Tahoma",0,11));
        MnFormulir.setForeground(new Color(50,50,50));
        MnFormulir.addActionListener(e -> cetakFormulir());
        jPopupMenu1.add(MnFormulir);
        tbObat.setComponentPopupMenu(jPopupMenu1);
        tbObat.addMouseListener(new java.awt.event.MouseAdapter(){
            @Override public void mouseClicked(java.awt.event.MouseEvent evt){getData();}
        });
        tbObat.addKeyListener(new java.awt.event.KeyAdapter(){
            @Override public void keyReleased(KeyEvent evt){
                if(evt.getKeyCode()==KeyEvent.VK_UP||evt.getKeyCode()==KeyEvent.VK_DOWN){
                    getData();
                }
            }
        });

        susunLayar();
        pasangAksi();
        ChkInput.setSelected(false);
        isForm();
        internalFrame1.addComponentListener(new java.awt.event.ComponentAdapter(){
            @Override public void componentResized(java.awt.event.ComponentEvent e){isForm();}
        });
        hitung();
        jam();
        emptTeks();
    }

    private widget.Label label(String teks,int x,int y,int w){
        widget.Label l=new widget.Label();
        l.setText(teks);
        FormInput.add(l);
        l.setBounds(x,y,w,23);
        return l;
    }

    private void taruh(java.awt.Component c,int x,int y,int w){
        FormInput.add(c);
        c.setBounds(x,y,w,23);
    }

    private void garis(int y){
        javax.swing.JSeparator s=new javax.swing.JSeparator();
        s.setBackground(new Color(239,244,234));
        s.setForeground(new Color(239,244,234));
        s.setBorder(javax.swing.BorderFactory.createLineBorder(new Color(239,244,234)));
        FormInput.add(s);
        s.setBounds(0,y,807,1);
    }

    private void tombol(widget.Button b,String ikon,char mnemonic,String teks){
        b.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/"+ikon)));
        b.setMnemonic(mnemonic);
        b.setText(teks);
        b.setToolTipText("Alt+"+Character.toUpperCase(mnemonic));
        b.setPreferredSize(new Dimension(100,30));
        panelGlass8.add(b);
    }

    private void susunLayar(){
        String[] angka60=new String[60];
        for(int i=0;i<60;i++){angka60[i]=(i<10?"0":"")+i;}
        String[] angka24=java.util.Arrays.copyOf(angka60,24);
        Jam.setModel(new javax.swing.DefaultComboBoxModel(angka24));
        Menit.setModel(new javax.swing.DefaultComboBoxModel(angka60));
        Detik.setModel(new javax.swing.DefaultComboBoxModel(angka60));
        Usia.setModel(new javax.swing.DefaultComboBoxModel(new String[]{"Ya","Tidak"}));
        Riwayat.setModel(new javax.swing.DefaultComboBoxModel(new String[]{"Tidak Pernah","Sebelum SC Pertama","Sesudah SC Pertama","Sebelum & Sesudah SC"}));
        AlasanSC.setModel(new javax.swing.DefaultComboBoxModel(new String[]{"Tidak","Ya"}));
        Pendataran.setModel(new javax.swing.DefaultComboBoxModel(new String[]{"<25%","25-75%",">75%"}));
        Dilatasi.setModel(new javax.swing.DefaultComboBoxModel(new String[]{"Tidak","Ya"}));
        Evaluasi.setModel(new javax.swing.DefaultComboBoxModel(new String[]{"-","Baik","Tidak Baik"}));

        TNoRw.setEditable(false);TNoRM.setEditable(false);TPasien.setEditable(false);TglLahir.setEditable(false);
        KdPengisi.setEditable(false);NmPengisi.setEditable(false);
        TNoRw.setHighlighter(null);TNoRM.setHighlighter(null);TPasien.setHighlighter(null);
        Tanggal.setForeground(new Color(50,70,50));
        Tanggal.setDisplayFormat("dd-MM-yyyy");
        DTPCari1.setForeground(new Color(50,70,50));
        DTPCari1.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setForeground(new Color(50,70,50));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        ChkKejadian.setBorder(null);
        ChkKejadian.setSelected(true);
        ChkKejadian.setFont(new Font("Tahoma",1,11));
        ChkKejadian.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        ChkKejadian.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        BtnPengisi.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png")));
        BtnPengisi.setMnemonic('2');
        BtnPengisi.setToolTipText("Alt+2");

        // ---- bingkai utama
        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new Color(240,245,235)),
            "::[ Data Skoring VBAC Flamm-Geiger ]::",javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,javax.swing.border.TitledBorder.DEFAULT_POSITION,
            new Font("Tahoma",0,11),new Color(50,50,50)));
        internalFrame1.setFont(new Font("Tahoma",2,12));
        internalFrame1.setPreferredSize(new Dimension(462,1300));
        internalFrame1.setLayout(new java.awt.BorderLayout(1,1));

        Scroll.setOpaque(true);
        Scroll.setPreferredSize(new Dimension(452,200));
        Scroll.setViewportView(tbObat);
        internalFrame1.add(Scroll,java.awt.BorderLayout.CENTER);

        // ---- tombol bawah
        jPanel3.setOpaque(false);
        jPanel3.setPreferredSize(new Dimension(44,100));
        jPanel3.setLayout(new java.awt.BorderLayout(1,1));
        panelGlass8.setPreferredSize(new Dimension(44,44));
        panelGlass8.setLayout(new FlowLayout(FlowLayout.LEFT,5,9));
        tombol(BtnSimpan,"save-16x16.png",'S',"Simpan");
        tombol(BtnBatal,"Cancel-2-16x16.png",'B',"Baru");
        tombol(BtnHapus,"stop_f2.png",'H',"Hapus");
        tombol(BtnEdit,"inventaris.png",'G',"Ganti");
        tombol(BtnPrint,"b_print.png",'T',"Cetak");
        widget.Label jLabel7=new widget.Label();
        jLabel7.setText("Record :");
        jLabel7.setPreferredSize(new Dimension(80,23));
        panelGlass8.add(jLabel7);
        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0");
        LCount.setPreferredSize(new Dimension(70,23));
        panelGlass8.add(LCount);
        tombol(BtnKeluar,"exit.png",'K',"Keluar");
        jPanel3.add(panelGlass8,java.awt.BorderLayout.CENTER);

        panelGlass9.setPreferredSize(new Dimension(44,44));
        panelGlass9.setLayout(new FlowLayout(FlowLayout.LEFT,5,9));
        widget.Label jLabel19=new widget.Label();jLabel19.setText("Tanggal :");jLabel19.setPreferredSize(new Dimension(60,23));
        panelGlass9.add(jLabel19);
        DTPCari1.setPreferredSize(new Dimension(95,23));panelGlass9.add(DTPCari1);
        widget.Label jLabel21=new widget.Label();jLabel21.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel21.setText("s.d.");jLabel21.setPreferredSize(new Dimension(23,23));panelGlass9.add(jLabel21);
        DTPCari2.setPreferredSize(new Dimension(95,23));panelGlass9.add(DTPCari2);
        widget.Label jLabel6=new widget.Label();jLabel6.setText("Key Word :");jLabel6.setPreferredSize(new Dimension(90,23));
        panelGlass9.add(jLabel6);
        TCari.setPreferredSize(new Dimension(310,23));panelGlass9.add(TCari);
        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png")));
        BtnCari.setMnemonic('6');BtnCari.setToolTipText("Alt+6");BtnCari.setPreferredSize(new Dimension(28,23));
        panelGlass9.add(BtnCari);
        BtnAll.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png")));
        BtnAll.setMnemonic('M');BtnAll.setToolTipText("Alt+M");BtnAll.setPreferredSize(new Dimension(28,23));
        panelGlass9.add(BtnAll);
        jPanel3.add(panelGlass9,java.awt.BorderLayout.PAGE_START);
        internalFrame1.add(jPanel3,java.awt.BorderLayout.PAGE_END);

        // ---- panel input (bisa dilipat)
        PanelInput.setOpaque(false);
        PanelInput.setLayout(new java.awt.BorderLayout(1,1));
        ChkInput.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/143.png")));
        ChkInput.setMnemonic('I');
        ChkInput.setText(".: Input Data");
        ChkInput.setToolTipText("Alt+I");
        ChkInput.setBorderPainted(true);
        ChkInput.setBorderPaintedFlat(true);
        ChkInput.setFocusable(false);
        ChkInput.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ChkInput.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ChkInput.setPreferredSize(new Dimension(192,20));
        ChkInput.setRolloverIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/143.png")));
        ChkInput.setRolloverSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/145.png")));
        ChkInput.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/145.png")));
        PanelInput.add(ChkInput,java.awt.BorderLayout.PAGE_END);

        FormInput.setBackground(new Color(250,255,245));
        FormInput.setBorder(null);
        FormInput.setPreferredSize(new Dimension(800,430));
        FormInput.setLayout(null);

        label("No.Rawat :",0,10,75);
        taruh(TNoRw,79,10,141);taruh(TNoRM,222,10,112);taruh(TPasien,336,10,285);
        label("Tgl.Lahir :",625,10,60);taruh(TglLahir,689,10,100);

        label("Tanggal :",0,40,75);
        taruh(Tanggal,79,40,90);taruh(Jam,173,40,62);taruh(Menit,238,40,62);taruh(Detik,303,40,62);taruh(ChkKejadian,368,40,23);
        label("Dokter :",400,40,70);taruh(KdPengisi,474,40,94);taruh(NmPengisi,570,40,187);taruh(BtnPengisi,761,40,28);


        garis(100);
        widget.Label judul=label("PENGKAJIAN SKORING VBAC (Flamm & Geiger) - pertimbangan keberhasilan persalinan pervaginam setelah operasi caesar",10,100,780);
        judul.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        Font tebal=new Font("Tahoma",Font.BOLD,11);
        widget.Label h1=label("FAKTOR",10,128,520);h1.setFont(tebal);h1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        widget.Label h2=label("PILIHAN",540,128,150);h2.setFont(tebal);h2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        widget.Label h3=label("SKOR",700,128,85);h3.setFont(tebal);h3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        faktor("1. Usia < 40 tahun  (Ya = 2)",156,Usia,SkorUsia);
        faktor("2. Riwayat persalinan pervaginam  (sebelum & sesudah SC = 4, sesudah SC 1 = 2, sebelum SC 1 = 1)",186,Riwayat,SkorRiwayat);
        faktor("3. Alasan SC yang lalu selain CPD / kemajuan persalinan terhenti  (Ya = 1)",216,AlasanSC,SkorAlasan);
        faktor("4. Pendataran (penipisan) serviks saat tiba di RS inpartu  (>75% = 2, 25-75% = 1)",246,Pendataran,SkorPendataran);
        faktor("5. Dilatasi serviks / pembukaan saat masuk >= 4 cm  (Ya = 1)",276,Dilatasi,SkorDilatasi);

        garis(309);
        widget.Label tot=label("TOTAL SKOR :",10,315,90);tot.setFont(tebal);tot.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        TotalSkor.setFont(new Font("Tahoma",Font.BOLD,16));
        TotalSkor.setForeground(new Color(46,111,160));
        TotalSkor.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        FormInput.add(TotalSkor);TotalSkor.setBounds(105,315,50,23);
        Interpretasi.setFont(tebal);
        Interpretasi.setForeground(new Color(46,111,160));
        Interpretasi.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        FormInput.add(Interpretasi);Interpretasi.setBounds(165,315,620,23);

        label("Evaluasi :",0,345,75);
        taruh(Evaluasi,79,345,110);
        label("Catatan :",200,345,60);
        taruh(Catatan,264,345,525);
        widget.Label info=label("Evaluasi (isi setelah persalinan): bagaimana angka keberhasilan pervaginam pada bekas SC?",79,372,700);
        info.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        info.setFont(new Font("Tahoma",Font.ITALIC,11));
        widget.Label ket=label("Skor 0-2: 42-49% | 3: 59-60% | 4: 64-67% | 5: 77-79% | 6: 88-89% | 7: 93% | 8-10: 95-99%   (Flamm & Geiger 1997)",79,395,710);
        ket.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ket.setFont(new Font("Tahoma",Font.ITALIC,11));

        scrollInput.setPreferredSize(new Dimension(102,430));
        scrollInput.setViewportView(FormInput);
        PanelInput.add(scrollInput,java.awt.BorderLayout.CENTER);
        internalFrame1.add(PanelInput,java.awt.BorderLayout.PAGE_START);

        getContentPane().add(internalFrame1,java.awt.BorderLayout.CENTER);
    }

    private void faktor(String teks,int y,widget.ComboBox cmb,widget.Label skor){
        widget.Label l=label(teks,10,y,525);
        l.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        taruh(cmb,540,y,150);
        skor.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        skor.setFont(new Font("Tahoma",Font.BOLD,12));
        FormInput.add(skor);
        skor.setBounds(700,y,85,23);
    }

    private void isForm(){
        if(ChkInput.isSelected()){
            // sisakan ruang untuk tabel data (tombol+filter 100px, minimal 150px untuk tabel)
            int tinggi=Math.min(450,internalFrame1.getHeight()-100-150-30);
            PanelInput.setPreferredSize(new Dimension(WIDTH,Math.max(120,tinggi)));
            FormInput.setVisible(true);
        }else{
            PanelInput.setPreferredSize(new Dimension(WIDTH,20));
            FormInput.setVisible(false);
        }
        internalFrame1.revalidate();
        internalFrame1.repaint();
    }

    private void pasangAksi(){
        java.awt.event.ActionListener hit=e -> hitung();
        Usia.addActionListener(hit);Riwayat.addActionListener(hit);AlasanSC.addActionListener(hit);
        Pendataran.addActionListener(hit);Dilatasi.addActionListener(hit);
        ChkInput.addActionListener(e -> isForm());
        BtnPengisi.addActionListener(e -> pilihPengisi());
        BtnSimpan.addActionListener(e -> {
            if(cekIsian()){
                simpan();
            }
        });
        BtnBatal.addActionListener(e -> {tbObat.clearSelection();emptTeks();});
        BtnPrint.addActionListener(e -> cetakDaftar());
        BtnEdit.addActionListener(e -> {
            if(tbObat.getSelectedRow()==-1){
                JOptionPane.showMessageDialog(rootPane,"Silahkan anda pilih data terlebih dahulu..!!");
            }else if(cekIsian()){
                ganti();
            }
        });
        BtnHapus.addActionListener(e -> {
            if(tbObat.getSelectedRow()==-1){
                JOptionPane.showMessageDialog(rootPane,"Silahkan anda pilih data terlebih dahulu..!!");
            }else{
                hapus();
            }
        });
        BtnCari.addActionListener(e -> tampil());
        BtnAll.addActionListener(e -> {TCari.setText("");tampil();});
        TCari.addKeyListener(new java.awt.event.KeyAdapter(){
            @Override public void keyPressed(KeyEvent evt){
                if(evt.getKeyCode()==KeyEvent.VK_ENTER){tampil();}
            }
        });
        BtnKeluar.addActionListener(e -> dispose());
    }

    private boolean cekIsian(){
        if(TNoRw.getText().trim().equals("")||TPasien.getText().trim().equals("")){
            JOptionPane.showMessageDialog(rootPane,"Pasien belum dipilih (buka form ini dari menu pasien IGD/rawat jalan)..!!");
            return false;
        }
        if(KdPengisi.getText().trim().equals("")||NmPengisi.getText().trim().equals("")){
            JOptionPane.showMessageDialog(rootPane,"Nama pengisi (dokter) belum dipilih..!!");
            BtnPengisi.requestFocus();
            return false;
        }
        return true;
    }

    private int skorUsia(){return Usia.getSelectedItem().equals("Ya")?2:0;}
    private int skorRiwayat(){
        switch(Riwayat.getSelectedItem().toString()){
            case "Sebelum & Sesudah SC": return 4;
            case "Sesudah SC Pertama": return 2;
            case "Sebelum SC Pertama": return 1;
            default: return 0;
        }
    }
    private int skorAlasan(){return AlasanSC.getSelectedItem().equals("Ya")?1:0;}
    private int skorPendataran(){
        switch(Pendataran.getSelectedItem().toString()){
            case ">75%": return 2;
            case "25-75%": return 1;
            default: return 0;
        }
    }
    private int skorDilatasi(){return Dilatasi.getSelectedItem().equals("Ya")?1:0;}

    /** Tabel interpretasi Flamm & Geiger 1997. */
    private String perkiraan(int skor){
        if(skor<=2) return "42-49%";
        switch(skor){
            case 3: return "59-60%";
            case 4: return "64-67%";
            case 5: return "77-79%";
            case 6: return "88-89%";
            case 7: return "93%";
            default: return "95-99%";
        }
    }

    private void hitung(){
        SkorUsia.setText(""+skorUsia());
        SkorRiwayat.setText(""+skorRiwayat());
        SkorAlasan.setText(""+skorAlasan());
        SkorPendataran.setText(""+skorPendataran());
        SkorDilatasi.setText(""+skorDilatasi());
        int total=skorUsia()+skorRiwayat()+skorAlasan()+skorPendataran()+skorDilatasi();
        TotalSkor.setText(""+total);
        Interpretasi.setText("perkiraan keberhasilan persalinan pervaginam (VBAC) : "+perkiraan(total));
    }

    private String waktu(){
        return Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem();
    }

    private void jam(){
        jamTimer=new Timer(1000,e -> {
            if(ChkKejadian.isSelected()){
                Calendar now=Calendar.getInstance();
                Jam.setSelectedIndex(now.get(Calendar.HOUR_OF_DAY));
                Menit.setSelectedIndex(now.get(Calendar.MINUTE));
                Detik.setSelectedIndex(now.get(Calendar.SECOND));
            }
        });
        jamTimer.start();
    }

    private void simpan(){
        if(Sequel.menyimpantf("skoring_vbac_flamm_geiger","?,?,?,?,?,?,?,?,?,?,?,?","Data",12,new String[]{
            TNoRw.getText(),waktu(),KdPengisi.getText(),
            Usia.getSelectedItem().toString(),Riwayat.getSelectedItem().toString(),AlasanSC.getSelectedItem().toString(),
            Pendataran.getSelectedItem().toString(),Dilatasi.getSelectedItem().toString(),TotalSkor.getText(),
            perkiraan(Integer.parseInt(TotalSkor.getText())),Evaluasi.getSelectedItem().toString(),Catatan.getText()
        })){
            tampil();
            emptTeks();
        }
    }

    private void ganti(){
        if(Sequel.mengedittf("skoring_vbac_flamm_geiger","no_rawat=?",
            "tanggal=?,kd_dokter=?,usia_kurang_40=?,riwayat_pervaginam=?,alasan_sc_bukan_cpd=?,pendataran_serviks=?,dilatasi_4cm=?,"+
            "total_skor=?,perkiraan_keberhasilan=?,evaluasi=?,catatan=?",12,new String[]{
            waktu(),KdPengisi.getText(),
            Usia.getSelectedItem().toString(),Riwayat.getSelectedItem().toString(),AlasanSC.getSelectedItem().toString(),
            Pendataran.getSelectedItem().toString(),Dilatasi.getSelectedItem().toString(),TotalSkor.getText(),
            perkiraan(Integer.parseInt(TotalSkor.getText())),Evaluasi.getSelectedItem().toString(),Catatan.getText(),
            tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()
        })){
            tampil();
            emptTeks();
        }
    }

    private void hapus(){
        if(JOptionPane.showConfirmDialog(rootPane,"Hapus skoring VBAC pasien ini?","Konfirmasi",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION){
            return;
        }
        if(Sequel.queryu2tf("delete from skoring_vbac_flamm_geiger where no_rawat=?",1,new String[]{
            tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()
        })){
            tampil();
            emptTeks();
        }else{
            JOptionPane.showMessageDialog(null,"Gagal menghapus..!!");
        }
    }

    public void tampil(){
        Valid.tabelKosong(tabMode);
        try{
            boolean cari=!TCari.getText().trim().equals("");
            ps=koneksi.prepareStatement(
                "select s.no_rawat,p.no_rkm_medis,p.nm_pasien,p.tgl_lahir,s.tanggal,s.kd_dokter,d.nm_dokter,"+
                "s.usia_kurang_40,s.riwayat_pervaginam,s.alasan_sc_bukan_cpd,s.pendataran_serviks,s.dilatasi_4cm,"+
                "s.total_skor,s.perkiraan_keberhasilan,s.evaluasi,s.catatan "+
                "from skoring_vbac_flamm_geiger s inner join reg_periksa r on s.no_rawat=r.no_rawat "+
                "inner join pasien p on r.no_rkm_medis=p.no_rkm_medis "+
                "left join dokter d on s.kd_dokter=d.kd_dokter "+
                "where s.tanggal between ? and ? "+
                (cari?"and (s.no_rawat like ? or p.no_rkm_medis like ? or p.nm_pasien like ? or d.nm_dokter like ?) ":"")+
                "order by s.tanggal desc");
            try{
                int k=1;
                ps.setString(k++,Valid.SetTgl(DTPCari1.getSelectedItem()+"")+" 00:00:00");
                ps.setString(k++,Valid.SetTgl(DTPCari2.getSelectedItem()+"")+" 23:59:59");
                if(cari){
                    for(int j=0;j<4;j++){
                        ps.setString(k++,"%"+TCari.getText().trim()+"%");
                    }
                }
                rs=ps.executeQuery();
                while(rs.next()){
                    tabMode.addRow(new Object[]{
                        rs.getString("no_rawat"),rs.getString("no_rkm_medis"),rs.getString("nm_pasien"),rs.getString("tgl_lahir"),rs.getString("tanggal"),
                        rs.getString("kd_dokter"),rs.getString("nm_dokter"),
                        rs.getString("usia_kurang_40"),rs.getString("riwayat_pervaginam"),rs.getString("alasan_sc_bukan_cpd"),
                        rs.getString("pendataran_serviks"),rs.getString("dilatasi_4cm"),rs.getString("total_skor"),
                        rs.getString("perkiraan_keberhasilan"),rs.getString("evaluasi"),rs.getString("catatan")
                    });
                }
            }catch(Exception e){
                System.out.println("Notif : "+e);
            }finally{
                if(rs!=null){rs.close();}
                if(ps!=null){ps.close();}
            }
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        LCount.setText(""+tabMode.getRowCount());
    }

    private String sel(int r,int c){
        Object o=tbObat.getValueAt(r,c);
        return o==null?"":o.toString();
    }

    private void getData(){
        int r=tbObat.getSelectedRow();
        if(r==-1){
            return;
        }
        ChkKejadian.setSelected(false);
        TNoRw.setText(sel(r,0));
        TNoRM.setText(sel(r,1));
        TPasien.setText(sel(r,2));
        TglLahir.setText(sel(r,3));
        String t=sel(r,4);
        Valid.SetTgl(Tanggal,t);
        if(t.length()>=19){
            Jam.setSelectedItem(t.substring(11,13));
            Menit.setSelectedItem(t.substring(14,16));
            Detik.setSelectedItem(t.substring(17,19));
        }
        KdPengisi.setText(sel(r,5));
        NmPengisi.setText(sel(r,6));
        Usia.setSelectedItem(sel(r,7));
        Riwayat.setSelectedItem(sel(r,8));
        AlasanSC.setSelectedItem(sel(r,9));
        Pendataran.setSelectedItem(sel(r,10));
        Dilatasi.setSelectedItem(sel(r,11));
        Evaluasi.setSelectedItem(sel(r,14));
        Catatan.setText(sel(r,15));
        hitung();
    }

    public void emptTeks(){
        Riwayat.setSelectedIndex(0);
        AlasanSC.setSelectedIndex(0);
        Pendataran.setSelectedIndex(0);
        Dilatasi.setSelectedIndex(0);
        Evaluasi.setSelectedIndex(0);
        Catatan.setText("");
        Tanggal.setDate(new Date());
        ChkKejadian.setSelected(true);
        isiUsiaOtomatis();
        hitung();
        Riwayat.requestFocus();
    }

    /** Usia < 40 tahun diisi otomatis dari tanggal lahir; tetap bisa diubah petugas. */
    private void isiUsiaOtomatis(){
        if(TglLahir.getText().trim().equals("")){
            return;
        }
        try{
            Calendar lahir=Calendar.getInstance();
            lahir.setTime(java.sql.Date.valueOf(TglLahir.getText().trim()));
            Calendar now=Calendar.getInstance();
            int umur=now.get(Calendar.YEAR)-lahir.get(Calendar.YEAR);
            if(now.get(Calendar.DAY_OF_YEAR)<lahir.get(Calendar.DAY_OF_YEAR)){
                umur--;
            }
            Usia.setSelectedItem(umur<40?"Ya":"Tidak");
        }catch(Exception e){
            System.out.println("Notif : "+e);
        }
    }

    public void setNoRm(String norwt,Date tgl2){
        ChkInput.setSelected(true);
        isForm();
        TNoRw.setText(norwt);
        TCari.setText(norwt);
        DTPCari2.setDate(tgl2);
        try{
            ps=koneksi.prepareStatement(
                "select r.no_rkm_medis,p.nm_pasien,p.tgl_lahir,r.tgl_registrasi,r.umurdaftar,r.sttsumur from reg_periksa r inner join pasien p on r.no_rkm_medis=p.no_rkm_medis where r.no_rawat=?");
            try{
                ps.setString(1,norwt);
                rs=ps.executeQuery();
                if(rs.next()){
                    TNoRM.setText(rs.getString("no_rkm_medis"));
                    TPasien.setText(rs.getString("nm_pasien")+" ("+rs.getString("umurdaftar")+" "+rs.getString("sttsumur")+")");
                    TglLahir.setText(rs.getString("tgl_lahir"));
                    DTPCari1.setDate(rs.getDate("tgl_registrasi"));
                }
            }catch(Exception e){
                System.out.println("Notif : "+e);
            }finally{
                if(rs!=null){rs.close();}
                if(ps!=null){ps.close();}
            }
        }catch(Exception e){
            System.out.println("Notif : "+e);
        }
        isiUsiaOtomatis();
        hitung();
        tampil();
    }

    public void isCek(){
        boolean hak=akses.getskrining_tolac();
        BtnSimpan.setEnabled(hak);
        BtnEdit.setEnabled(hak);
        BtnHapus.setEnabled(hak);
        BtnPrint.setEnabled(hak);
        MnFormulir.setEnabled(hak);
        if(akses.getjml2()>=1){
            String nama=Sequel.CariDokter(akses.getkode());
            if(!nama.equals("")){
                KdPengisi.setText(akses.getkode());
                NmPengisi.setText(nama);
            }
        }
        tampil();
    }

    private void pilihPengisi(){
        {
            if(dokter==null||!dokter.isDisplayable()){
                dokter=new DlgCariDokter(null,false);
                dokter.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
                dokter.addWindowListener(new WindowAdapter(){
                    @Override public void windowClosed(WindowEvent e){
                        if(dokter.getTable().getSelectedRow()!=-1){
                            KdPengisi.setText(dokter.getTable().getValueAt(dokter.getTable().getSelectedRow(),0).toString());
                            NmPengisi.setText(dokter.getTable().getValueAt(dokter.getTable().getSelectedRow(),1).toString());
                        }
                        BtnPengisi.requestFocus();
                        dokter=null;
                    }
                });
                dokter.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
                dokter.setLocationRelativeTo(internalFrame1);
            }
            dokter.isCek();
            dokter.emptTeks();
            dokter.setVisible(true);
        }
    }

    private String h(String s){
        return s==null?"":s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }

    /** Cetak daftar data yang tampil di tabel (HTML, seperti form Khanza lain). */
    private void cetakDaftar(){
        if(tabMode.getRowCount()==0){
            JOptionPane.showMessageDialog(null,"Maaf, data sudah habis. Tidak ada data yang bisa anda print...!!!!");
            BtnBatal.requestFocus();
            return;
        }
        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        try{
            StringBuilder sb=new StringBuilder("<html><head><style>td{font:11px tahoma;border:1px solid #cccccc;}th{font:bold 11px tahoma;background:#fffafa;border:1px solid #cccccc;}</style></head><body>");
            sb.append("<table width='100%' border='0' cellpadding='3' cellspacing='0'><tr><td align='center' style='border:none'>")
              .append("<font size='4' face='Tahoma'>").append(h(akses.getnamars())).append("</font><br>")
              .append(h(akses.getalamatrs())).append(", ").append(h(akses.getkabupatenrs())).append(", ").append(h(akses.getpropinsirs())).append("<br>")
              .append(h(akses.getkontakrs())).append(", E-mail : ").append(h(akses.getemailrs())).append("<br><br>")
              .append("<font size='2' face='Tahoma'>DATA SKORING VBAC FLAMM-GEIGER<br><br></font></td></tr></table>");
            sb.append("<table width='100%' border='0' cellpadding='3' cellspacing='0' style='border-collapse:collapse'><tr>");
            for(int c=0;c<tabMode.getColumnCount();c++){
                sb.append("<th>").append(h(tabMode.getColumnName(c))).append("</th>");
            }
            sb.append("</tr>");
            for(int r=0;r<tabMode.getRowCount();r++){
                sb.append("<tr>");
                for(int c=0;c<tabMode.getColumnCount();c++){
                    sb.append("<td valign='top'>").append(h(sel(r,c))).append("</td>");
                }
                sb.append("</tr>");
            }
            sb.append("</table></body></html>");
            java.io.File f=new java.io.File("DataSkoringVBACFlammGeiger.html");
            java.io.BufferedWriter bw=new java.io.BufferedWriter(new java.io.FileWriter(f));
            bw.write(sb.toString());
            bw.close();
            java.awt.Desktop.getDesktop().browse(f.toURI());
        }catch(Exception e){
            System.out.println("Notif : "+e);
            JOptionPane.showMessageDialog(rootPane,"Gagal membuat file cetak : "+e.getMessage());
        }
        this.setCursor(java.awt.Cursor.getDefaultCursor());
    }

    /** Cetak formulir skoring pasien terpilih (report/rptFormulirSkoringVBAC.jasper). */
    private void cetakFormulir(){
        if(tbObat.getSelectedRow()==-1){
            JOptionPane.showMessageDialog(rootPane,"Silahkan anda pilih data terlebih dahulu..!!");
            return;
        }
        String norawat=tbObat.getValueAt(tbObat.getSelectedRow(),0).toString();
        java.util.Map<String,Object> param=new java.util.HashMap<>();
        param.put("namars",akses.getnamars());
        param.put("alamatrs",akses.getalamatrs());
        param.put("kotars",akses.getkabupatenrs());
        param.put("propinsirs",akses.getpropinsirs());
        param.put("kontakrs",akses.getkontakrs());
        param.put("emailrs",akses.getemailrs());
        param.put("namapt",Sequel.cariIsi("select setting.nama_pt from setting"));
        param.put("logo",Sequel.cariGambar("select setting.logo from setting"));
        String kdDokter=tbObat.getValueAt(tbObat.getSelectedRow(),5).toString();
        String finger=Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?",kdDokter);
        param.put("finger","Dikeluarkan di "+akses.getnamars()+", Kabupaten/Kota "+akses.getkabupatenrs()+"\nDitandatangani secara elektronik oleh "+
            tbObat.getValueAt(tbObat.getSelectedRow(),6).toString()+"\nID "+(finger.equals("")?kdDokter:finger)+"\n"+tbObat.getValueAt(tbObat.getSelectedRow(),4).toString());
        Valid.MyReportqry("rptFormulirSkoringVBAC.jasper","report","::[ Formulir Skoring VBAC Flamm-Geiger ]::",
            "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.tgl_lahir,pasien.tmp_lahir,pasien.jk,s.kd_dokter,dokter.nm_dokter,dokter.no_ijn_praktek,s.tanggal,"+
            "s.usia_kurang_40,s.riwayat_pervaginam,s.alasan_sc_bukan_cpd,s.pendataran_serviks,s.dilatasi_4cm,s.total_skor,s.perkiraan_keberhasilan,s.evaluasi,s.catatan "+
            "from skoring_vbac_flamm_geiger s inner join reg_periksa on s.no_rawat=reg_periksa.no_rawat inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
            "inner join dokter on s.kd_dokter=dokter.kd_dokter where reg_periksa.no_rawat='"+norawat+"'",param);
    }

    @Override
    public void dispose(){
        if(jamTimer!=null){
            jamTimer.stop();
        }
        super.dispose();
    }
}
