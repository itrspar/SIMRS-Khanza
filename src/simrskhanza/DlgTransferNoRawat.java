package simrskhanza;

import AESsecurity.EnkripsiAES;
import com.mysql.cj.jdbc.MysqlDataSource;
import fungsi.akses;
import fungsi.koneksiDB;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 * Transfer data dari No.Rawat yang salah ke No.Rawat yang benar (No.RM harus sama).
 * Alur: pilih pasien (No.RM) -> pilih No.Rawat asal & tujuan -> Pindai (semua tabel yang punya
 * kolom no_rawat ditelusuri lewat information_schema) -> centang yang akan dipindah ->
 * Transfer Terpilih (satu transaksi, semua atau tidak sama sekali) atau Transfer Baris Ini.
 * Transfer memakai koneksi tersendiri supaya autocommit/FOREIGN_KEY_CHECKS koneksi bersama
 * aplikasi tidak terganggu. Setiap transfer dicatat di log_transfer_norawat.
 */
public final class DlgTransferNoRawat extends javax.swing.JDialog {
    private static final int C_PILIH=0,C_TABEL=1,C_GRUP=2,C_TGL=3,C_ASAL=4,C_TUJUAN=5,C_STATUS=6;
    private static final String G_RM="RM / Klinis",G_KEU="Keuangan",G_BPJS="BPJS / Bridging",G_SS="SATUSEHAT",G_RANAP="Rawat Inap";

    private final Connection koneksi=koneksiDB.condb();
    private final DefaultTableModel model=new DefaultTableModel(
            new Object[]{"Pilih","Tabel","Kelompok","Kolom Tanggal","Baris Dipindah","Baris Tujuan","Status"},0){
        @Override public Class<?> getColumnClass(int c){
            return c==C_PILIH?Boolean.class:(c==C_ASAL||c==C_TUJUAN?Integer.class:String.class);
        }
        @Override public boolean isCellEditable(int r,int c){return c==C_PILIH;}
    };
    private final JTable tabel=new JTable(model);
    private final JTextField tfRM=new widget.TextBox(10);
    private final JTextField tfNama=new widget.TextBox(28);
    private final javax.swing.JCheckBox chkRentang=new javax.swing.JCheckBox("Hanya pindahkan baris dalam rentang waktu",true);
    private final JTextField tfDari=new widget.TextBox(java.time.LocalDate.now().minusDays(1)+" 00:00:00",16);
    private final JTextField tfSampai=new widget.TextBox(java.time.LocalDate.now()+" 23:59:59",16);
    /** tabel -> {kolom tanggal, kolom jam atau null, tipe kolom tanggal} */
    private final Map<String,String[]> infoTgl=new java.util.concurrent.ConcurrentHashMap<>();
    private java.sql.Timestamp tsDari,tsSampai;
    private boolean pakaiRentang=true;
    private final JComboBox<String> cbAsal=new JComboBox<>();
    private final JComboBox<String> cbTujuan=new JComboBox<>();
    private final JLabel lbInfo=new JLabel(" ");
    private final JProgressBar bar=new JProgressBar();
    private final JButton btnPindai=new JButton("Pindai");
    private final JButton btnSemua=new JButton("Transfer Terpilih");
    private final JButton btnSatu=new JButton("Transfer Baris Ini");
    private final JButton btnKeluar=new JButton("Keluar");
    private final List<String> daftarNoRawat=new ArrayList<>();
    private boolean sibuk=false;
    private String rmAktif="";

    public DlgTransferNoRawat(java.awt.Frame parent,boolean modal){
        super(parent,modal);
        setTitle("Transfer Data No.Rawat Salah ke No.Rawat Benar");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        susunTampilan();
        buatTabelLog();
        addWindowListener(new WindowAdapter(){
            @Override public void windowClosing(WindowEvent e){dispose();}
        });
    }

    private void susunTampilan(){
        JPanel atas=new JPanel(new GridBagLayout());
        atas.setBorder(BorderFactory.createEmptyBorder(8,8,4,8));
        GridBagConstraints g=new GridBagConstraints();
        g.insets=new Insets(2,3,2,3);
        g.anchor=GridBagConstraints.WEST;

        JButton btnCariPasien=new JButton("Cari Pasien");
        JButton btnMuat=new JButton("Muat Kunjungan");
        tfNama.setEditable(false);
        g.gridx=0;g.gridy=0;atas.add(new JLabel("No.RM"),g);
        g.gridx=1;atas.add(tfRM,g);
        g.gridx=2;atas.add(btnCariPasien,g);
        g.gridx=3;atas.add(tfNama,g);
        g.gridx=4;atas.add(btnMuat,g);

        g.gridx=0;g.gridy=1;atas.add(new JLabel("No.Rawat SALAH (asal)"),g);
        g.gridx=1;g.gridwidth=4;g.fill=GridBagConstraints.HORIZONTAL;g.weightx=1;atas.add(cbAsal,g);
        g.gridwidth=1;g.fill=GridBagConstraints.NONE;g.weightx=0;
        g.gridx=0;g.gridy=2;atas.add(new JLabel("No.Rawat BENAR (tujuan)"),g);
        g.gridx=1;g.gridwidth=4;g.fill=GridBagConstraints.HORIZONTAL;g.weightx=1;atas.add(cbTujuan,g);

        g.gridwidth=1;g.fill=GridBagConstraints.NONE;g.weightx=0;
        JPanel rentang=new JPanel(new FlowLayout(FlowLayout.LEFT,6,0));
        rentang.add(chkRentang);
        rentang.add(new JLabel("Dari"));rentang.add(tfDari);
        rentang.add(new JLabel("Sampai"));rentang.add(tfSampai);
        rentang.add(new JLabel("(yyyy-MM-dd HH:mm:ss)"));
        g.gridx=0;g.gridy=3;g.gridwidth=5;atas.add(rentang,g);
        chkRentang.addActionListener(e->bersihkanHasil());

        tabel.setRowHeight(22);
        tabel.setAutoCreateRowSorter(true);
        tabel.getColumnModel().getColumn(C_PILIH).setMaxWidth(50);
        tabel.getColumnModel().getColumn(C_TABEL).setPreferredWidth(260);
        tabel.getColumnModel().getColumn(C_GRUP).setPreferredWidth(110);
        tabel.getColumnModel().getColumn(C_TGL).setPreferredWidth(150);
        tabel.getColumnModel().getColumn(C_ASAL).setPreferredWidth(80);
        tabel.getColumnModel().getColumn(C_TUJUAN).setPreferredWidth(80);
        tabel.getColumnModel().getColumn(C_STATUS).setPreferredWidth(330);

        JPanel bawah=new JPanel(new BorderLayout());
        JPanel tombol=new JPanel(new FlowLayout(FlowLayout.LEFT,6,4));
        JButton btnSemuaCentang=new JButton("Centang Semua");
        JButton btnKosong=new JButton("Kosongkan");
        JButton btnRM=new JButton("Centang RM/Klinis Saja");
        tombol.add(btnPindai);tombol.add(btnSemuaCentang);tombol.add(btnRM);tombol.add(btnKosong);
        tombol.add(btnSemua);tombol.add(btnSatu);tombol.add(btnKeluar);
        lbInfo.setFont(lbInfo.getFont().deriveFont(Font.PLAIN,11f));
        lbInfo.setBorder(BorderFactory.createEmptyBorder(0,8,2,8));
        bar.setStringPainted(true);
        bar.setVisible(false);
        JPanel info=new JPanel(new BorderLayout());
        info.add(lbInfo,BorderLayout.CENTER);
        info.add(bar,BorderLayout.EAST);
        bawah.add(tombol,BorderLayout.NORTH);
        bawah.add(info,BorderLayout.SOUTH);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(atas,BorderLayout.NORTH);
        getContentPane().add(new JScrollPane(tabel),BorderLayout.CENTER);
        getContentPane().add(bawah,BorderLayout.SOUTH);
        setPreferredSize(new Dimension(980,620));
        pack();

        btnSemua.setEnabled(false);
        btnSatu.setEnabled(false);
        btnCariPasien.addActionListener(e->cariPasien());
        btnMuat.addActionListener(e->muatKunjungan());
        tfRM.addActionListener(e->muatKunjungan());
        btnPindai.addActionListener(e->pindai());
        btnSemuaCentang.addActionListener(e->centang(true,false));
        btnRM.addActionListener(e->centang(true,true));
        btnKosong.addActionListener(e->centang(false,false));
        btnSemua.addActionListener(e->transfer(false));
        btnSatu.addActionListener(e->transfer(true));
        btnKeluar.addActionListener(e->dispose());
        cbAsal.addActionListener(e->bersihkanHasil());
        cbTujuan.addActionListener(e->bersihkanHasil());
    }

    public void isCek(){
        if(!akses.getadmin()){
            JOptionPane.showMessageDialog(null,"Maaf, menu ini hanya untuk administrator...!");
            dispose();
        }
    }

    // ---------------------------------------------------------------- pilih pasien / kunjungan

    private void cariPasien(){
        final DlgPasien pasien=new DlgPasien(null,false);
        pasien.addWindowListener(new WindowAdapter(){
            @Override public void windowClosed(WindowEvent e){
                JTable[] ts={pasien.getTable(),pasien.getTable2(),pasien.getTable3()};
                for(JTable t:ts){
                    if(t.getSelectedRow()!=-1){
                        tfRM.setText(t.getValueAt(t.getSelectedRow(),0).toString());
                        muatKunjungan();
                        return;
                    }
                }
            }
        });
        pasien.emptTeks();
        pasien.isCek();
        pasien.setSize(getWidth()-20,getHeight()-20);
        pasien.setLocationRelativeTo(this);
        pasien.setVisible(true);
    }

    private void muatKunjungan(){
        String rm=tfRM.getText().trim();
        if(rm.isEmpty()){return;}
        daftarNoRawat.clear();
        cbAsal.removeAllItems();
        cbTujuan.removeAllItems();
        tfNama.setText("");
        bersihkanHasil();
        try(PreparedStatement ps=koneksi.prepareStatement("select nm_pasien from pasien where no_rkm_medis=?")){
            ps.setString(1,rm);
            try(ResultSet rs=ps.executeQuery()){
                if(!rs.next()){
                    JOptionPane.showMessageDialog(this,"No.RM "+rm+" tidak ditemukan...!");
                    return;
                }
                tfNama.setText(rs.getString(1));
            }
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this,"Gagal membaca pasien : "+ex.getMessage());
            return;
        }
        rmAktif=rm;
        String sql="select r.no_rawat,r.tgl_registrasi,r.jam_reg,r.status_lanjut,r.stts,p.nm_poli,d.nm_dokter, "+
                "(select count(*) from kamar_inap k where k.no_rawat=r.no_rawat) as ki "+
                "from reg_periksa r left join poliklinik p on p.kd_poli=r.kd_poli "+
                "left join dokter d on d.kd_dokter=r.kd_dokter "+
                "where r.no_rkm_medis=? order by r.tgl_registrasi desc,r.jam_reg desc limit 200";
        try(PreparedStatement ps=koneksi.prepareStatement(sql)){
            ps.setString(1,rm);
            try(ResultSet rs=ps.executeQuery()){
                while(rs.next()){
                    daftarNoRawat.add(rs.getString("no_rawat"));
                    String s=rs.getString("no_rawat")+"  |  "+rs.getString("tgl_registrasi")+" "+rs.getString("jam_reg")+
                            "  |  "+rs.getString("status_lanjut")+(rs.getInt("ki")>0?" (kamar inap "+rs.getInt("ki")+"x)":"")+
                            "  |  "+nz(rs.getString("nm_poli"))+"  |  "+nz(rs.getString("nm_dokter"))+"  |  "+nz(rs.getString("stts"));
                    cbAsal.addItem(s);
                    cbTujuan.addItem(s);
                }
            }
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this,"Gagal memuat kunjungan : "+ex.getMessage());
        }
        if(daftarNoRawat.size()<2){
            lbInfo.setText("Pasien ini hanya punya "+daftarNoRawat.size()+" kunjungan; transfer butuh dua No.Rawat berbeda.");
        }else{
            cbTujuan.setSelectedIndex(1);
            lbInfo.setText("Pilih No.Rawat asal (salah) dan tujuan (benar), lalu klik Pindai.");
        }
    }

    private String asal(){return cbAsal.getSelectedIndex()<0?"":daftarNoRawat.get(cbAsal.getSelectedIndex());}
    private String tujuan(){return cbTujuan.getSelectedIndex()<0?"":daftarNoRawat.get(cbTujuan.getSelectedIndex());}
    private static String nz(String s){return s==null?"":s;}

    private void bersihkanHasil(){
        if(sibuk){return;}
        model.setRowCount(0);
        btnSemua.setEnabled(false);
        btnSatu.setEnabled(false);
    }

    private void centang(boolean nilai,boolean hanyaRM){
        for(int i=0;i<model.getRowCount();i++){
            boolean boleh=!hanyaRM||G_RM.equals(model.getValueAt(i,C_GRUP))||G_RANAP.equals(model.getValueAt(i,C_GRUP));
            String st=String.valueOf(model.getValueAt(i,C_STATUS));
            if(nilai&&(!boleh||st.startsWith("Bentrok")||st.startsWith("Selesai"))){continue;}
            model.setValueAt(nilai,i,C_PILIH);
        }
    }

    // ---------------------------------------------------------------- pindai

    private String grup(String t){
        String n=t.toLowerCase();
        if(n.equals("kamar_inap")){return G_RANAP;}
        if(n.startsWith("satu_sehat")||n.startsWith("satusehat")){return G_SS;}
        if(n.startsWith("bridging_")||n.startsWith("inacbg")||n.startsWith("referensi_mobilejkn")||n.startsWith("bpjs")||n.startsWith("pcare")){return G_BPJS;}
        if(n.equals("billing")||n.startsWith("nota_")||n.startsWith("detail_nota")||n.startsWith("tagihan")||n.startsWith("piutang")
                ||n.startsWith("detail_piutang")||n.startsWith("bayar_piutang")||n.startsWith("tambahan_biaya")||n.startsWith("pengurangan_biaya")
                ||n.startsWith("deposit")||n.startsWith("akun_piutang")){return G_KEU;}
        return G_RM;
    }

    private boolean validasiPasangan(){
        if(asal().isEmpty()||tujuan().isEmpty()){
            JOptionPane.showMessageDialog(this,"Pilih pasien dan kedua No.Rawat dulu...!");
            return false;
        }
        if(asal().equals(tujuan())){
            JOptionPane.showMessageDialog(this,"No.Rawat asal dan tujuan tidak boleh sama...!");
            return false;
        }
        try(PreparedStatement ps=koneksi.prepareStatement("select count(distinct no_rkm_medis) from reg_periksa where no_rawat in (?,?)")){
            ps.setString(1,asal());
            ps.setString(2,tujuan());
            try(ResultSet rs=ps.executeQuery()){
                if(rs.next()&&rs.getInt(1)!=1){
                    JOptionPane.showMessageDialog(this,"No.RM kedua No.Rawat berbeda atau tidak ditemukan. Transfer hanya boleh untuk pasien yang sama...!");
                    return false;
                }
            }
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this,"Gagal validasi : "+ex.getMessage());
            return false;
        }
        return true;
    }

    private void aturSibuk(boolean b,String teks){
        sibuk=b;
        btnPindai.setEnabled(!b);
        btnKeluar.setEnabled(!b);
        cbAsal.setEnabled(!b);
        cbTujuan.setEnabled(!b);
        bar.setVisible(b);
        if(b){
            btnSemua.setEnabled(false);
            btnSatu.setEnabled(false);
        }
        lbInfo.setText(teks);
    }

    private void pindai(){
        if(sibuk||!validasiPasangan()){return;}
        final String a=asal(),t=tujuan();
        if(!bacaRentang()){return;}
        model.setRowCount(0);
        aturSibuk(true,"Memindai tabel...");
        SwingWorker<Void,Object[]> w=new SwingWorker<Void,Object[]>(){
            @Override protected Void doInBackground() throws Exception{
                List<String[]> tabelList=new ArrayList<>();
                try(PreparedStatement ps=koneksi.prepareStatement(
                        "select c.table_name,t.engine from information_schema.columns c "+
                        "join information_schema.tables t on t.table_schema=c.table_schema and t.table_name=c.table_name "+
                        "where c.table_schema=database() and c.column_name='no_rawat' and t.table_type='BASE TABLE' "+
                        "and c.table_name<>'reg_periksa' and c.table_name<>'log_transfer_norawat' order by c.table_name");
                    ResultSet rs=ps.executeQuery()){
                    while(rs.next()){tabelList.add(new String[]{rs.getString(1),nz(rs.getString(2))});}
                }
                Map<String,List<String>> pk=ambilPrimaryKey();
                muatInfoTanggal();
                int i=0;
                for(String[] tb:tabelList){
                    i++;
                    setProgress(i*100/tabelList.size());
                    int jmlA=hitung(tb[0],a);
                    if(jmlA==0){continue;}
                    boolean filter=berfilter(tb[0]);
                    if(filter){
                        jmlA=hitungFilter(tb[0],a);
                        if(jmlA==0){continue;}
                    }
                    int jmlT=hitung(tb[0],t);
                    String status="Siap";
                    int bentrok=0;
                    List<String> kunci=pk.get(tb[0]);
                    if(kunci!=null&&kunci.contains("no_rawat")){
                        bentrok=hitungBentrok(tb[0],kunci,a,t);
                        if(bentrok>0){status="Bentrok "+bentrok+" baris sama di No.Rawat tujuan (tidak bisa dipindah)";}
                    }
                    boolean tanpaTgl=pakaiRentang&&!filter;
                    if(tanpaTgl){status="Tanpa kolom tanggal: SEMUA baris No.Rawat asal ikut pindah";}
                    if(!"InnoDB".equalsIgnoreCase(tb[1])){status+=" [engine "+tb[1]+": tidak bisa di-rollback]";}
                    String g=grup(tb[0]);
                    String kol=!filter?"-":(infoTgl.get(tb[0])[2].equals("ranap")?"status='Ranap'":
                            infoTgl.get(tb[0])[0]+(infoTgl.get(tb[0])[1]!=null?" + "+infoTgl.get(tb[0])[1]:""));
                    publish(new Object[]{bentrok==0&&!tanpaTgl&&(G_RM.equals(g)||G_RANAP.equals(g)),tb[0],g,kol,jmlA,jmlT,status});
                }
                return null;
            }
            @Override protected void process(List<Object[]> chunks){
                for(Object[] r:chunks){model.addRow(r);}
            }
            @Override protected void done(){
                try{get();}catch(Exception ex){
                    JOptionPane.showMessageDialog(DlgTransferNoRawat.this,"Pindai gagal : "+ex.getCause());
                }
                aturSibuk(false,"");
                int total=0;
                for(int i=0;i<model.getRowCount();i++){total+=(Integer)model.getValueAt(i,C_ASAL);}
                lbInfo.setText(model.getRowCount()+" tabel berisi data pada "+a+" ("+total+" baris). "+
                        "Yang dicentang otomatis: RM/Klinis & Rawat Inap tanpa bentrok. Keuangan/BPJS/SATUSEHAT harus dicentang manual.");
                boolean ada=model.getRowCount()>0;
                btnSemua.setEnabled(ada);
                btnSatu.setEnabled(ada);
                bar.setVisible(false);
            }
        };
        bar.setValue(0);
        w.addPropertyChangeListener(e->{if("progress".equals(e.getPropertyName())){bar.setValue((Integer)e.getNewValue());}});
        w.execute();
    }

    private boolean bacaRentang(){
        pakaiRentang=chkRentang.isSelected();
        if(!pakaiRentang){
            tsDari=null;tsSampai=null;
            return JOptionPane.showConfirmDialog(this,"Rentang waktu dimatikan: SEMUA baris No.Rawat asal akan dipindah.\nLanjutkan?",
                    "Tanpa rentang",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)==JOptionPane.YES_OPTION;
        }
        try{
            tsDari=java.sql.Timestamp.valueOf(tfDari.getText().trim());
            tsSampai=java.sql.Timestamp.valueOf(tfSampai.getText().trim());
        }catch(IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this,"Format rentang harus yyyy-MM-dd HH:mm:ss ...!");
            return false;
        }
        if(tsDari.after(tsSampai)){
            JOptionPane.showMessageDialog(this,"Waktu 'Dari' harus sebelum 'Sampai'...!");
            return false;
        }
        return true;
    }

    /** Pilih kolom tanggal (kolom bertipe date/datetime/timestamp pertama) + kolom jam sesudahnya bila ada. */
    private void muatInfoTanggal() throws SQLException{
        infoTgl.clear();
        if(!pakaiRentang){return;}
        Map<String,String[]> m=new HashMap<>();
        try(PreparedStatement ps=koneksi.prepareStatement(
                "select table_name,column_name,data_type from information_schema.columns "+
                "where table_schema=database() and data_type in ('date','datetime','timestamp','time') order by table_name,ordinal_position");
            ResultSet rs=ps.executeQuery()){
            while(rs.next()){
                String tb=rs.getString(1),kol=rs.getString(2),tipe=rs.getString(3).toLowerCase();
                String[] cur=m.get(tb);
                if(cur==null){
                    if(!tipe.equals("time")){m.put(tb,new String[]{kol,null,tipe});}
                }else if(cur[1]==null&&cur[2].equals("date")&&tipe.equals("time")){
                    cur[1]=kol;
                }
            }
        }
        // tabel tanpa kolom tanggal tapi punya status enum('Ralan','Ranap') (diagnosa_pasien, prosedur_pasien, ...): pindah hanya yang 'Ranap'
        try(PreparedStatement ps=koneksi.prepareStatement(
                "select table_name from information_schema.columns where table_schema=database() and column_name='status' "+
                "and column_type=\"enum('Ralan','Ranap')\"");
            ResultSet rs=ps.executeQuery()){
            while(rs.next()){
                if(!m.containsKey(rs.getString(1))){m.put(rs.getString(1),new String[]{"status",null,"ranap"});}
            }
        }
        infoTgl.putAll(m);
    }

    private boolean pakaiTimestamp(String tb){
        return berfilter(tb)&&!infoTgl.get(tb)[2].equals("ranap");
    }

    private void ikatRentang(PreparedStatement ps,String tb,int idx) throws SQLException{
        if(pakaiTimestamp(tb)){
            ps.setTimestamp(idx,tsDari);
            ps.setTimestamp(idx+1,tsSampai);
        }
    }

    private boolean berfilter(String tb){return pakaiRentang&&infoTgl.containsKey(tb);}

    /** Ekspresi tanggal(-jam) tabel, dengan alias bila ada. */
    private String ekspresiWaktu(String tb,String alias){
        String[] i=infoTgl.get(tb);
        String p=alias==null?"":alias+".";
        if(i[1]!=null){return "timestamp("+p+"`"+i[0]+"`,"+p+"`"+i[1]+"`)";}
        return p+"`"+i[0]+"`";
    }

    /** Syarat rentang (2 parameter ?), atau "1=1" bila tabel tidak difilter. */
    private String syaratRentang(String tb,String alias){
        if(!berfilter(tb)){return "1=1";}
        String[] i=infoTgl.get(tb);
        if(i[2].equals("ranap")){return (alias==null?"":alias+".")+"`status`='Ranap'";}
        if(i[2].equals("date")&&i[1]==null){
            return ekspresiWaktu(tb,alias)+" between date(?) and date(?)";
        }
        return ekspresiWaktu(tb,alias)+" between ? and ?";
    }

    private int hitungFilter(String tb,String nr) throws SQLException{
        try(PreparedStatement ps=koneksi.prepareStatement("select count(*) from `"+tb+"` where no_rawat=? and "+syaratRentang(tb,null))){
            ps.setString(1,nr);
            ikatRentang(ps,tb,2);
            try(ResultSet rs=ps.executeQuery()){return rs.next()?rs.getInt(1):0;}
        }
    }

    private int hitung(String tb,String nr) throws SQLException{
        try(PreparedStatement ps=koneksi.prepareStatement("select count(*) from `"+tb+"` where no_rawat=?")){
            ps.setString(1,nr);
            try(ResultSet rs=ps.executeQuery()){return rs.next()?rs.getInt(1):0;}
        }
    }

    private Map<String,List<String>> ambilPrimaryKey() throws SQLException{
        Map<String,List<String>> m=new HashMap<>();
        try(PreparedStatement ps=koneksi.prepareStatement(
                "select table_name,column_name from information_schema.statistics "+
                "where table_schema=database() and index_name='PRIMARY' order by table_name,seq_in_index");
            ResultSet rs=ps.executeQuery()){
            while(rs.next()){m.computeIfAbsent(rs.getString(1),k->new ArrayList<>()).add(rs.getString(2));}
        }
        return m;
    }

    private int hitungBentrok(String tb,List<String> kunci,String a,String t) throws SQLException{
        StringBuilder on=new StringBuilder();
        for(String k:kunci){
            if(k.equals("no_rawat")){continue;}
            on.append(" and b.`").append(k).append("`<=>a.`").append(k).append("`");
        }
        String sql="select count(*) from `"+tb+"` a where a.no_rawat=? and exists(select 1 from `"+tb+"` b where b.no_rawat=?"+on+") and "+syaratRentang(tb,"a");
        try(PreparedStatement ps=koneksi.prepareStatement(sql)){
            ps.setString(1,a);
            ps.setString(2,t);
            ikatRentang(ps,tb,3);
            try(ResultSet rs=ps.executeQuery()){return rs.next()?rs.getInt(1):0;}
        }
    }

    // ---------------------------------------------------------------- transfer

    private void transfer(boolean satuBaris){
        if(sibuk||!validasiPasangan()){return;}
        final String a=asal(),t=tujuan();
        final List<Integer> baris=new ArrayList<>();
        if(satuBaris){
            int r=tabel.getSelectedRow();
            if(r<0){
                JOptionPane.showMessageDialog(this,"Klik dulu baris tabel yang akan dipindah...!");
                return;
            }
            baris.add(tabel.convertRowIndexToModel(r));
        }else{
            for(int i=0;i<model.getRowCount();i++){
                if(Boolean.TRUE.equals(model.getValueAt(i,C_PILIH))){baris.add(i);}
            }
        }
        if(baris.isEmpty()){
            JOptionPane.showMessageDialog(this,"Tidak ada tabel yang dicentang...!");
            return;
        }
        final List<String> namaTabel=new ArrayList<>();
        final List<Integer> jumlah=new ArrayList<>();
        boolean nonRM=false,adaKamarInap=false;
        StringBuilder ringkas=new StringBuilder();
        for(int i:baris){
            String tb=model.getValueAt(i,C_TABEL).toString();
            String st=String.valueOf(model.getValueAt(i,C_STATUS));
            if(st.startsWith("Bentrok")){
                JOptionPane.showMessageDialog(this,"Tabel "+tb+" bentrok dengan data No.Rawat tujuan. Hapus centangnya dulu...!");
                return;
            }
            if(st.startsWith("Selesai")){
                JOptionPane.showMessageDialog(this,"Tabel "+tb+" sudah ditransfer...!");
                return;
            }
            namaTabel.add(tb);
            jumlah.add((Integer)model.getValueAt(i,C_ASAL));
            String g=String.valueOf(model.getValueAt(i,C_GRUP));
            if(!G_RM.equals(g)&&!G_RANAP.equals(g)){nonRM=true;}
            if(tb.equals("kamar_inap")){adaKamarInap=true;}
            if(namaTabel.size()<=15){ringkas.append("\n  - ").append(tb).append(" (").append(model.getValueAt(i,C_ASAL)).append(" baris)");}
        }
        if(namaTabel.size()>15){ringkas.append("\n  ... dan ").append(namaTabel.size()-15).append(" tabel lain");}
        String pesan="Pindahkan data\n  dari  "+a+"\n  ke    "+t+"\n  "+(pakaiRentang?"hanya baris bertanggal "+tsDari+" s/d "+tsSampai:"SEMUA baris")+
                "\n\n"+namaTabel.size()+" tabel:"+ringkas+"\n\n"+
                (adaKamarInap?"Status 'Ranap' akan dipasang di tujuan, dan di asal dikembalikan ke 'Ralan' bila kamar inapnya habis.\n":"")+
                (nonRM?"\nPERINGATAN: ada tabel Keuangan/BPJS/SATUSEHAT. Data yang sudah terkirim ke BPJS/SATUSEHAT TIDAK ikut berubah di server.\n":"")+
                "\nLanjutkan? Semua tabel dipindah dalam satu transaksi (batal semua bila ada yang gagal).";
        if(JOptionPane.showConfirmDialog(this,pesan,"Konfirmasi Transfer",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)!=JOptionPane.YES_OPTION){return;}

        aturSibuk(true,"Mentransfer...");
        final boolean fKamar=adaKamarInap;
        new SwingWorker<String,Void>(){
            @Override protected String doInBackground(){
                try(Connection c=bukaKoneksiBaru()){
                    c.setAutoCommit(false);
                    try(Statement st=c.createStatement()){st.execute("SET FOREIGN_KEY_CHECKS=0");}
                    String gagal=null;
                    List<Integer> hasil=new ArrayList<>();
                    try{
                        for(int k=0;k<namaTabel.size();k++){
                            gagal=namaTabel.get(k);
                            String tb=namaTabel.get(k);
                            try(PreparedStatement ps=c.prepareStatement("update `"+tb+"` set no_rawat=? where no_rawat=? and "+syaratRentang(tb,null))){
                                ps.setString(1,t);
                                ps.setString(2,a);
                                ikatRentang(ps,tb,3);
                                hasil.add(ps.executeUpdate());
                            }
                        }
                        gagal=null;
                        if(fKamar){
                            try(PreparedStatement ps=c.prepareStatement("update reg_periksa set status_lanjut='Ranap' where no_rawat=?")){
                                ps.setString(1,t);ps.executeUpdate();
                            }
                            try(PreparedStatement ps=c.prepareStatement(
                                    "update reg_periksa set status_lanjut='Ralan' where no_rawat=? and not exists(select 1 from kamar_inap where no_rawat=?)")){
                                ps.setString(1,a);ps.setString(2,a);ps.executeUpdate();
                            }
                        }
                        for(int k=0;k<namaTabel.size();k++){
                            catatLog(c,a,t,namaTabel.get(k),hasil.get(k),"SUKSES",pakaiRentang?tsDari+" s/d "+tsSampai:"semua baris");
                        }
                        c.commit();
                        try(Statement st=c.createStatement()){st.execute("SET FOREIGN_KEY_CHECKS=1");}
                        return "OK";
                    }catch(SQLException ex){
                        try{c.rollback();}catch(SQLException ignore){}
                        try(Statement st=c.createStatement()){st.execute("SET FOREIGN_KEY_CHECKS=1");}catch(SQLException ignore){}
                        c.setAutoCommit(true);
                        try{catatLog(c,a,t,gagal==null?"-":gagal,0,"GAGAL",ex.getMessage());}catch(SQLException ignore){}
                        return "GAGAL|"+gagal+"|"+ex.getMessage();
                    }
                }catch(Exception ex){
                    return "GAGAL|-|"+ex.getMessage();
                }
            }
            @Override protected void done(){
                String hasil;
                try{hasil=get();}catch(Exception ex){hasil="GAGAL|-|"+ex;}
                aturSibuk(false,"");
                if(hasil.equals("OK")){
                    JOptionPane.showMessageDialog(DlgTransferNoRawat.this,"Transfer berhasil: "+namaTabel.size()+" tabel dipindah ke "+t+".");
                }else{
                    String[] p=hasil.split("\\|",3);
                    JOptionPane.showMessageDialog(DlgTransferNoRawat.this,"Transfer DIBATALKAN (tidak ada data berubah).\nTabel : "+p[1]+"\nSebab : "+p[2],
                            "Gagal",JOptionPane.ERROR_MESSAGE);
                }
                pindai();
            }
        }.execute();
    }

    private static Connection bukaKoneksiBaru() throws Exception{
        Properties prop=new Properties();
        prop.putAll(fungsi.koneksiDB.setting());
        MysqlDataSource ds=new MysqlDataSource();
        ds.setURL("jdbc:mysql://"+EnkripsiAES.decrypt(prop.getProperty("HOST"))+":"+EnkripsiAES.decrypt(prop.getProperty("PORT"))+"/"+
                EnkripsiAES.decrypt(prop.getProperty("DATABASE"))+"?zeroDateTimeBehavior=convertToNull&characterEncoding=Cp1252&tcpKeepAlive=true&connectTimeout=100000&socketTimeout=600000&autoReconnect=true");
        ds.setUser(EnkripsiAES.decrypt(prop.getProperty("USER")));
        ds.setPassword(EnkripsiAES.decrypt(prop.getProperty("PAS")));
        return fungsi.KompatDriver.bungkus(ds.getConnection());
    }

    private void catatLog(Connection c,String a,String t,String tb,int jml,String status,String ket) throws SQLException{
        try(PreparedStatement ps=c.prepareStatement(
                "insert into log_transfer_norawat(waktu,petugas,no_rkm_medis,no_rawat_asal,no_rawat_tujuan,tabel,jumlah_baris,status,keterangan) "+
                "values(now(),?,?,?,?,?,?,?,?)")){
            ps.setString(1,akses.getkode());
            ps.setString(2,rmAktif);
            ps.setString(3,a);
            ps.setString(4,t);
            ps.setString(5,tb);
            ps.setInt(6,jml);
            ps.setString(7,status);
            ps.setString(8,ket==null?"":(ket.length()>250?ket.substring(0,250):ket));
            ps.executeUpdate();
        }
    }

    private void buatTabelLog(){
        try(Statement st=koneksi.createStatement()){
            st.execute("CREATE TABLE IF NOT EXISTS log_transfer_norawat ("+
                    "id INT AUTO_INCREMENT PRIMARY KEY,waktu DATETIME NOT NULL,petugas VARCHAR(30),no_rkm_medis VARCHAR(15),"+
                    "no_rawat_asal VARCHAR(17),no_rawat_tujuan VARCHAR(17),tabel VARCHAR(100),jumlah_baris INT,status VARCHAR(10),"+
                    "keterangan VARCHAR(255),KEY(no_rawat_asal),KEY(no_rawat_tujuan)) ENGINE=InnoDB DEFAULT CHARSET=latin1");
        }catch(SQLException ex){
            System.out.println("log_transfer_norawat : "+ex);
        }
    }
}
