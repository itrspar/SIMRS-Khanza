package laporan;

import fungsi.WarnaTable;
import fungsi.koneksiDB;
import fungsi.validasi;
import grafikanalisa.grafiksql2;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartFrame;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

/**
 * Laporan kunjungan pasien berdasarkan alamat (kelurahan/desa, kecamatan,
 * atau kabupaten) beserta grafiknya (plot, batang, pie).
 */
public class DlgKunjunganPerAlamat extends javax.swing.JDialog {
    private final Connection koneksi=koneksiDB.condb();
    private final validasi Valid=new validasi();
    private final DefaultTableModel tabMode;

    private widget.InternalFrame internalFrame1;
    private widget.panelisi panelGlass5;
    private widget.Tanggal Tanggal1,Tanggal2;
    private widget.ComboBox CmbWilayah,CmbJenis,CmbTop;
    private widget.Button BtnCari,BtnPlot,BtnBatang,BtnPie,BtnKeluar;
    private widget.ScrollPane Scroll;
    private widget.Table tbData;

    public DlgKunjunganPerAlamat(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        tabMode=new DefaultTableModel(null,new Object[]{"Wilayah","Jumlah Kunjungan","Jumlah Pasien","Persentase Kunjungan"}){
            @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbData.setModel(tabMode);
        tbData.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbData.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] lebar={300,150,130,150};
        for(int i=0;i<lebar.length;i++){
            TableColumn column=tbData.getColumnModel().getColumn(i);
            column.setPreferredWidth(lebar[i]);
        }
        tbData.setDefaultRenderer(Object.class,new WarnaTable());
    }

    private void initComponents() {
        internalFrame1=new widget.InternalFrame();
        panelGlass5=new widget.panelisi();
        Tanggal1=new widget.Tanggal();
        Tanggal2=new widget.Tanggal();
        CmbWilayah=new widget.ComboBox();
        CmbJenis=new widget.ComboBox();
        CmbTop=new widget.ComboBox();
        BtnCari=new widget.Button();
        BtnPlot=new widget.Button();
        BtnBatang=new widget.Button();
        BtnPie=new widget.Button();
        BtnKeluar=new widget.Button();
        Scroll=new widget.ScrollPane();
        tbData=new widget.Table();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240,245,235)),"::[ Kunjungan Pasien Berdasarkan Alamat ]::",javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,javax.swing.border.TitledBorder.DEFAULT_POSITION,new java.awt.Font("Tahoma",0,11),new java.awt.Color(50,50,50)));
        internalFrame1.setName("internalFrame1");
        internalFrame1.setLayout(new BorderLayout(1,1));

        panelGlass5.setName("panelGlass5");
        panelGlass5.setPreferredSize(new Dimension(55,95));
        panelGlass5.setLayout(new FlowLayout(FlowLayout.LEFT,5,9));

        panelGlass5.add(label("Periode :",55));
        Tanggal1.setDisplayFormat("dd-MM-yyyy");
        Tanggal1.setPreferredSize(new Dimension(90,23));
        panelGlass5.add(Tanggal1);
        panelGlass5.add(label("s.d",25));
        Tanggal2.setDisplayFormat("dd-MM-yyyy");
        Tanggal2.setPreferredSize(new Dimension(90,23));
        panelGlass5.add(Tanggal2);

        panelGlass5.add(label("Per :",35));
        CmbWilayah.setModel(new javax.swing.DefaultComboBoxModel(new String[]{"Kelurahan/Desa","Kecamatan","Kabupaten"}));
        CmbWilayah.setPreferredSize(new Dimension(120,23));
        panelGlass5.add(CmbWilayah);

        panelGlass5.add(label("Jenis :",40));
        CmbJenis.setModel(new javax.swing.DefaultComboBoxModel(new String[]{"Semua","Ralan","Ranap"}));
        CmbJenis.setPreferredSize(new Dimension(80,23));
        panelGlass5.add(CmbJenis);

        panelGlass5.add(label("Tampil :",45));
        CmbTop.setModel(new javax.swing.DefaultComboBoxModel(new String[]{"10 Teratas","20 Teratas","50 Teratas","Semua"}));
        CmbTop.setPreferredSize(new Dimension(90,23));
        panelGlass5.add(CmbTop);

        BtnCari.setIcon(new ImageIcon(getClass().getResource("/picture/accept.png")));
        BtnCari.setMnemonic('1');
        BtnCari.setToolTipText("Alt+1");
        BtnCari.setPreferredSize(new Dimension(28,23));
        BtnCari.addActionListener(e->tampil());
        panelGlass5.add(BtnCari);

        configGrafikButton(BtnPlot,"Plot");
        BtnPlot.addActionListener(e->grafikPlot());
        panelGlass5.add(BtnPlot);
        configGrafikButton(BtnBatang,"Batang");
        BtnBatang.addActionListener(e->grafikBatang());
        panelGlass5.add(BtnBatang);
        configGrafikButton(BtnPie,"Pie");
        BtnPie.addActionListener(e->grafikPie());
        panelGlass5.add(BtnPie);

        BtnKeluar.setIcon(new ImageIcon(getClass().getResource("/picture/exit.png")));
        BtnKeluar.setMnemonic('K');
        BtnKeluar.setText("Keluar");
        BtnKeluar.setToolTipText("Alt+K");
        BtnKeluar.setPreferredSize(new Dimension(100,30));
        BtnKeluar.addActionListener(e->dispose());
        panelGlass5.add(BtnKeluar);

        internalFrame1.add(panelGlass5,BorderLayout.PAGE_END);

        Scroll.setName("Scroll");
        Scroll.setOpaque(true);
        tbData.setAutoCreateRowSorter(false);
        tbData.setName("tbData");
        Scroll.setViewportView(tbData);
        internalFrame1.add(Scroll,BorderLayout.CENTER);

        getContentPane().add(internalFrame1,BorderLayout.CENTER);
        pack();
    }

    private widget.Label label(String teks,int lebar){
        widget.Label l=new widget.Label();
        l.setText(teks);
        l.setPreferredSize(new Dimension(lebar,23));
        return l;
    }

    private void configGrafikButton(widget.Button b,String teks){
        b.setIcon(new ImageIcon(getClass().getResource("/picture/Bar Chart (copy).png")));
        b.setText(teks);
        b.setPreferredSize(new Dimension(100,30));
    }

    /** kolom nama wilayah sesuai pilihan; nilai tetap (bukan input user) */
    private String kolomWilayah(){
        switch(CmbWilayah.getSelectedIndex()){
            case 1: return "kecamatan.nm_kec";
            case 2: return "kabupaten.nm_kab";
            default: return "kelurahan.nm_kel";
        }
    }

    private String tabelWilayah(){
        switch(CmbWilayah.getSelectedIndex()){
            case 1: return "left join kecamatan on kecamatan.kd_kec=pasien.kd_kec ";
            case 2: return "left join kabupaten on kabupaten.kd_kab=pasien.kd_kab ";
            default: return "left join kelurahan on kelurahan.kd_kel=pasien.kd_kel ";
        }
    }

    private String sqlJenis(){
        return CmbJenis.getSelectedIndex()==0?"":"and reg_periksa.status_lanjut='"+CmbJenis.getSelectedItem()+"' ";
    }

    private String sqlLimit(){
        switch(CmbTop.getSelectedIndex()){
            case 0: return "limit 10";
            case 1: return "limit 20";
            case 2: return "limit 50";
            default: return "";
        }
    }

    /** dua kolom: wilayah, jumlah kunjungan (dipakai grafik) */
    private String sqlGrafik(){
        return "select ifnull("+kolomWilayah()+",'(Tidak diketahui)') as wilayah,count(reg_periksa.no_rawat) as jumlah "+
               "from reg_periksa inner join pasien on pasien.no_rkm_medis=reg_periksa.no_rkm_medis "+tabelWilayah()+
               "where reg_periksa.stts<>'Batal' and reg_periksa.tgl_registrasi between '"+Valid.SetTgl(Tanggal1.getSelectedItem()+"")+"' and '"+Valid.SetTgl(Tanggal2.getSelectedItem()+"")+"' "+
               sqlJenis()+"group by wilayah order by jumlah desc "+sqlLimit();
    }

    private String judul(){
        return "Kunjungan Pasien Per "+CmbWilayah.getSelectedItem()+" ("+CmbJenis.getSelectedItem()+") "+
               Valid.SetTgl(Tanggal1.getSelectedItem()+"")+" S.D. "+Valid.SetTgl(Tanggal2.getSelectedItem()+"");
    }

    private void tampil(){
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        Valid.tabelKosong(tabMode);
        try(PreparedStatement ps=koneksi.prepareStatement(
                "select ifnull("+kolomWilayah()+",'(Tidak diketahui)') as wilayah,count(reg_periksa.no_rawat) as jumlah,"+
                "count(distinct reg_periksa.no_rkm_medis) as pasien "+
                "from reg_periksa inner join pasien on pasien.no_rkm_medis=reg_periksa.no_rkm_medis "+tabelWilayah()+
                "where reg_periksa.stts<>'Batal' and reg_periksa.tgl_registrasi between ? and ? "+sqlJenis()+
                "group by wilayah order by jumlah desc "+sqlLimit())){
            ps.setString(1,Valid.SetTgl(Tanggal1.getSelectedItem()+""));
            ps.setString(2,Valid.SetTgl(Tanggal2.getSelectedItem()+""));
            try(ResultSet rs=ps.executeQuery()){
                double total=0;
                java.util.List<Object[]> baris=new java.util.ArrayList<>();
                while(rs.next()){
                    total+=rs.getDouble(2);
                    baris.add(new Object[]{rs.getString(1),rs.getInt(2),rs.getInt(3)});
                }
                for(Object[] b:baris){
                    double persen=total==0?0:((Integer)b[1])*100.0/total;
                    tabMode.addRow(new Object[]{b[0],b[1],b[2],String.format("%.1f %%",persen)});
                }
                if(!baris.isEmpty()){
                    tabMode.addRow(new Object[]{"Jumlah : ",(int)total,"","100 %"});
                }
            }
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        setCursor(Cursor.getDefaultCursor());
    }

    private boolean adaData(){
        if(tabMode.getRowCount()==0){
            JOptionPane.showMessageDialog(null,"Tampilkan datanya dulu (tombol centang), belum ada data untuk digrafikkan...!!!!");
            return false;
        }
        return true;
    }

    private void grafikPlot(){
        if(!adaData()){return;}
        grafiksql2 kas=new grafiksql2("Grafik "+judul(),sqlGrafik(),CmbWilayah.getSelectedItem()+"");
        kas.setSize(Scroll.getWidth(),Scroll.getHeight());
        kas.setModal(true);
        kas.setAlwaysOnTop(true);
        kas.setLocationRelativeTo(Scroll);
        kas.setVisible(true);
    }

    private void grafikBatang(){
        if(!adaData()){return;}
        DefaultCategoryDataset dcd=new DefaultCategoryDataset();
        try(PreparedStatement ps=koneksi.prepareStatement(sqlGrafik());ResultSet rs=ps.executeQuery()){
            while(rs.next()){
                dcd.setValue(rs.getDouble(2),rs.getString(1)+"("+rs.getString(2)+")",rs.getString(1));
            }
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        JFreeChart chart=ChartFactory.createBarChart("Grafik "+judul(),CmbWilayah.getSelectedItem()+"","Jumlah Kunjungan",dcd,PlotOrientation.VERTICAL,true,true,true);
        tampilChart(chart);
    }

    private void grafikPie(){
        if(!adaData()){return;}
        DefaultPieDataset dpd=new DefaultPieDataset();
        try(PreparedStatement ps=koneksi.prepareStatement(sqlGrafik());ResultSet rs=ps.executeQuery()){
            while(rs.next()){
                dpd.setValue(rs.getString(1)+"("+rs.getString(2)+")",rs.getDouble(2));
            }
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        tampilChart(ChartFactory.createPieChart("Grafik "+judul(),dpd,true,true,false));
    }

    private void tampilChart(JFreeChart chart){
        ChartFrame cf=new ChartFrame("Kunjungan Pasien Berdasarkan Alamat",chart);
        cf.setSize(Scroll.getWidth(),Scroll.getHeight());
        cf.setModalExclusionType(java.awt.Dialog.ModalExclusionType.APPLICATION_EXCLUDE);
        cf.setLocationRelativeTo(Scroll);
        cf.setAlwaysOnTop(true);
        cf.setIconImage(new ImageIcon(getClass().getResource("/picture/addressbook-edit24.png")).getImage());
        cf.setVisible(true);
    }
}
