package simrskhanza;

import AESsecurity.EnkripsiAES;
import com.mysql.cj.jdbc.MysqlDataSource;
import fungsi.akses;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 * Ganti NIP pegawai (pegawai.nik) sekaligus akun login-nya (user.id_user = AES_ENCRYPT(nik,'nur')).
 * Tabel yang punya foreign key ON UPDATE CASCADE ke pegawai (langsung maupun berantai lewat
 * dokter/petugas dst) ikut berubah otomatis oleh MySQL. Tabel tanpa foreign key tidak ikut berubah,
 * jadi user.id_user diubah eksplisit, dan kolom bernama mirip NIP di tabel tanpa foreign key
 * ditampilkan sebagai kandidat (tidak dicentang otomatis). Semua dalam satu transaksi.
 */
public final class DlgGantiNIP extends javax.swing.JDialog {
    private static final int C_PILIH=0,C_TABEL=1,C_KOLOM=2,C_JENIS=3,C_JML=4,C_STATUS=5;
    private static final String J_FK="FK otomatis",J_USER="Akun login",J_MANUAL="Tanpa FK (manual)";
    /** nama kolom yang lazim menyimpan NIP tanpa foreign key */
    private static final String[] KOLOM_KANDIDAT={"nip","nik","kd_dokter","kd_petugas","kd_pegawai","kd_perawat","kd_bidan",
        "nip_petugas","nip_dokter","petugas","operator","id_pegawai"};

    private final DefaultTableModel model=new DefaultTableModel(
            new Object[]{"Ikut","Tabel","Kolom","Jenis","Baris","Status"},0){
        @Override public Class<?> getColumnClass(int c){
            return c==C_PILIH?Boolean.class:(c==C_JML?Integer.class:String.class);
        }
        @Override public boolean isCellEditable(int r,int c){
            return c==C_PILIH&&J_MANUAL.equals(getValueAt(r,C_JENIS));
        }
    };
    private final JTable tabel=new JTable(model);
    private final JTextField tfLama=new widget.TextBox(14);
    private final JTextField tfBaru=new widget.TextBox(14);
    private final JLabel lbNama=new JLabel(" ");
    private final JLabel lbInfo=new JLabel(" ");
    private final JButton btnCariPegawai=new JButton("...");
    private final JButton btnPindai=new JButton("Pindai Dampak");
    private final JButton btnGanti=new JButton("Ganti NIP");
    private final JButton btnKeluar=new JButton("Keluar");
    private boolean sibuk=false,siap=false,adaBlokir=false;
    private String nipLama="",nipBaru="",namaPegawai="";

    public DlgGantiNIP(java.awt.Frame parent,boolean modal){
        super(parent,modal);
        setTitle("::[ Ganti NIP Pegawai + Akun Login ]::");
        setLayout(new BorderLayout(6,6));

        JPanel atas=new JPanel(new FlowLayout(FlowLayout.LEFT,6,4));
        atas.add(new JLabel("NIP Lama :"));
        atas.add(tfLama);
        btnCariPegawai.setToolTipText("Pilih dari data pegawai");
        atas.add(btnCariPegawai);
        atas.add(new JLabel("NIP Baru :"));
        atas.add(tfBaru);
        atas.add(btnPindai);
        atas.add(lbNama);
        JPanel utara=new JPanel(new BorderLayout());
        utara.add(atas,BorderLayout.NORTH);
        lbInfo.setBorder(BorderFactory.createEmptyBorder(2,8,4,8));
        utara.add(lbInfo,BorderLayout.SOUTH);
        add(utara,BorderLayout.NORTH);

        tabel.setAutoCreateRowSorter(true);
        tabel.getColumnModel().getColumn(C_PILIH).setMaxWidth(50);
        tabel.getColumnModel().getColumn(C_JML).setMaxWidth(80);
        tabel.getColumnModel().getColumn(C_JENIS).setPreferredWidth(120);
        tabel.getColumnModel().getColumn(C_STATUS).setPreferredWidth(300);
        add(new JScrollPane(tabel),BorderLayout.CENTER);

        JPanel bawah=new JPanel(new FlowLayout(FlowLayout.RIGHT,6,4));
        btnGanti.setEnabled(false);
        btnGanti.setFont(btnGanti.getFont().deriveFont(Font.BOLD));
        bawah.add(btnGanti);
        bawah.add(btnKeluar);
        add(bawah,BorderLayout.SOUTH);

        btnCariPegawai.addActionListener(e->cariPegawai());
        btnPindai.addActionListener(e->pindai());
        btnGanti.addActionListener(e->ganti());
        btnKeluar.addActionListener(e->dispose());
        tfLama.addActionListener(e->tfBaru.requestFocus());
        tfBaru.addActionListener(e->pindai());
        javax.swing.event.DocumentListener reset=new javax.swing.event.DocumentListener(){
            void r(){siap=false;btnGanti.setEnabled(false);}
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e){r();}
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e){r();}
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e){r();}
        };
        tfLama.getDocument().addDocumentListener(reset);
        tfBaru.getDocument().addDocumentListener(reset);

        setSize(900,560);
        setMinimumSize(new Dimension(700,400));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        lbInfo.setText("Isi NIP lama dan NIP baru, lalu klik Pindai Dampak. Disarankan di luar jam pelayanan dan setelah backup.");
    }

    public void tampil(java.awt.Component relatif){
        setLocationRelativeTo(relatif);
        setVisible(true);
    }

    private void setSibuk(boolean b){
        sibuk=b;
        btnPindai.setEnabled(!b);
        btnGanti.setEnabled(!b&&siap&&!adaBlokir);
        tfLama.setEnabled(!b);
        btnCariPegawai.setEnabled(!b);
        tfBaru.setEnabled(!b);
        setCursor(b?java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR):java.awt.Cursor.getDefaultCursor());
    }

    private void cariPegawai(){
        if(sibuk) return;
        kepegawaian.DlgCariPegawai pegawai=new kepegawaian.DlgCariPegawai(null,false);
        pegawai.addWindowListener(new java.awt.event.WindowAdapter(){
            @Override public void windowClosed(java.awt.event.WindowEvent e){
                JTable tb=pegawai.getTable();
                if(tb.getSelectedRow()!=-1){
                    tfLama.setText(tb.getValueAt(tb.getSelectedRow(),0).toString());
                    lbNama.setText("  "+tb.getValueAt(tb.getSelectedRow(),1).toString());
                    tfBaru.requestFocus();
                }else{
                    tfLama.requestFocus();
                }
            }
        });
        pegawai.emptTeks();
        pegawai.setSize(getWidth()-20,getHeight()-20);
        pegawai.setLocationRelativeTo(this);
        pegawai.setAlwaysOnTop(false);
        pegawai.setVisible(true);
    }

    private static String q(String s){return "`"+s.replace("`","``")+"`";}

    private static final class Kolom{
        final String tabel,kolom,rule;
        Kolom(String t,String k,String r){tabel=t;kolom=k;rule=r;}
    }

    private void pindai(){
        if(sibuk) return;
        nipLama=tfLama.getText().trim();
        nipBaru=tfBaru.getText().trim();
        if(nipLama.isEmpty()||nipBaru.isEmpty()){
            JOptionPane.showMessageDialog(this,"NIP lama dan NIP baru harus diisi.");
            return;
        }
        if(nipLama.equals(nipBaru)){
            JOptionPane.showMessageDialog(this,"NIP baru sama dengan NIP lama.");
            return;
        }
        if(nipBaru.length()>20){
            JOptionPane.showMessageDialog(this,"NIP baru maksimal 20 karakter (pegawai.nik varchar(20)).");
            return;
        }
        model.setRowCount(0);
        siap=false;
        adaBlokir=false;
        setSibuk(true);
        lbInfo.setText("Memindai...");
        new SwingWorker<Void,Object[]>(){
            String pesan="";
            boolean blokir=false;
            @Override protected Void doInBackground() throws Exception{
                try(Connection c=bukaKoneksiBaru()){
                    String cek=null;
                    try(PreparedStatement ps=c.prepareStatement("select nama from pegawai where nik=?")){
                        ps.setString(1,nipLama);
                        try(ResultSet rs=ps.executeQuery()){if(rs.next()) cek=rs.getString(1);}
                    }
                    if(cek==null){pesan="NIP lama tidak ditemukan di tabel pegawai.";blokir=true;namaPegawai="";return null;}
                    namaPegawai=cek;
                    try(PreparedStatement ps=c.prepareStatement("select count(*) from pegawai where nik=?")){
                        ps.setString(1,nipBaru);
                        try(ResultSet rs=ps.executeQuery()){
                            if(rs.next()&&rs.getInt(1)>0){pesan="NIP baru sudah dipakai pegawai lain.";blokir=true;return null;}
                        }
                    }
                    try(PreparedStatement ps=c.prepareStatement("select count(*) from user where id_user=AES_ENCRYPT(?,'nur')")){
                        ps.setString(1,nipBaru);
                        try(ResultSet rs=ps.executeQuery()){
                            if(rs.next()&&rs.getInt(1)>0){pesan="NIP baru sudah punya akun login di tabel user.";blokir=true;return null;}
                        }
                    }
                    int adaUser=0;
                    try(PreparedStatement ps=c.prepareStatement("select count(*) from user where id_user=AES_ENCRYPT(?,'nur')")){
                        ps.setString(1,nipLama);
                        try(ResultSet rs=ps.executeQuery()){if(rs.next()) adaUser=rs.getInt(1);}
                    }
                    publish(new Object[]{Boolean.TRUE,"user","id_user",J_USER,adaUser,
                        adaUser>0?"Akun login akan diganti":"Pegawai ini tidak punya akun login"});

                    // seluruh foreign key schema ini, lalu telusuri berantai mulai dari pegawai.nik
                    List<Object[]> fk=new ArrayList<>();
                    try(Statement st=c.createStatement();
                        ResultSet rs=st.executeQuery(
                            "select k.table_name,k.column_name,k.referenced_table_name,k.referenced_column_name,r.update_rule "+
                            "from information_schema.key_column_usage k "+
                            "join information_schema.referential_constraints r on r.constraint_schema=k.constraint_schema "+
                            "and r.constraint_name=k.constraint_name and r.table_name=k.table_name "+
                            "where k.table_schema=database() and k.referenced_table_name is not null")){
                        while(rs.next()) fk.add(new Object[]{rs.getString(1),rs.getString(2),rs.getString(3),rs.getString(4),rs.getString(5)});
                    }
                    Set<String> sudah=new HashSet<>();
                    Set<String> fkSemua=new HashSet<>();
                    for(Object[] f:fk) fkSemua.add(((String)f[0]).toLowerCase()+"."+((String)f[1]).toLowerCase());
                    ArrayDeque<String> antri=new ArrayDeque<>();
                    antri.add("pegawai.nik");
                    sudah.add("pegawai.nik");
                    List<Kolom> daftar=new ArrayList<>();
                    while(!antri.isEmpty()){
                        String ref=antri.poll();
                        for(Object[] f:fk){
                            String key=((String)f[2]).toLowerCase()+"."+((String)f[3]).toLowerCase();
                            if(!key.equals(ref)) continue;
                            String anak=((String)f[0]).toLowerCase()+"."+((String)f[1]).toLowerCase();
                            if(sudah.add(anak)){
                                daftar.add(new Kolom((String)f[0],(String)f[1],(String)f[4]));
                                antri.add(anak);
                            }
                        }
                    }
                    int terblokir=0;
                    for(Kolom k:daftar){
                        int n=hitung(c,k.tabel,k.kolom,nipLama);
                        if(n<=0) continue;
                        boolean cascade="CASCADE".equalsIgnoreCase(k.rule);
                        if(!cascade) terblokir++;
                        publish(new Object[]{Boolean.TRUE,k.tabel,k.kolom,J_FK,n,
                            cascade?"Ikut otomatis (ON UPDATE CASCADE)":"DIBLOKIR: aturan "+k.rule+" bukan CASCADE"});
                    }
                    if(terblokir>0){
                        blokir=true;
                        pesan=terblokir+" kolom FK berisi NIP ini tapi tidak CASCADE; ubah foreign key-nya dulu.";
                    }

                    // kandidat kolom tanpa foreign key
                    StringBuilder in=new StringBuilder();
                    for(String s:KOLOM_KANDIDAT) in.append(in.length()==0?"":",").append("'").append(s).append("'");
                    List<String[]> kand=new ArrayList<>();
                    try(Statement st=c.createStatement();
                        ResultSet rs=st.executeQuery(
                            "select c.table_name,c.column_name from information_schema.columns c "+
                            "join information_schema.tables t on t.table_schema=c.table_schema and t.table_name=c.table_name "+
                            "where c.table_schema=database() and t.table_type='BASE TABLE' "+
                            "and c.data_type in ('varchar','char') and lower(c.column_name) in ("+in+")")){
                        while(rs.next()) kand.add(new String[]{rs.getString(1),rs.getString(2)});
                    }
                    for(String[] k:kand){
                        String key=k[0].toLowerCase()+"."+k[1].toLowerCase();
                        if(fkSemua.contains(key)||key.equals("pegawai.nik")) continue;
                        int n=hitung(c,k[0],k[1],nipLama);
                        if(n<=0) continue;
                        publish(new Object[]{Boolean.FALSE,k[0],k[1],J_MANUAL,n,"Tidak ada FK; centang bila memang NIP pegawai ini"});
                    }
                }
                return null;
            }
            @Override protected void process(List<Object[]> chunks){
                for(Object[] r:chunks) model.addRow(r);
            }
            @Override protected void done(){
                try{
                    get();
                    lbNama.setText(namaPegawai.isEmpty()?" ":"  "+namaPegawai);
                    adaBlokir=blokir;
                    siap=!blokir;
                    lbInfo.setText(blokir?pesan:"Siap. Pegawai: "+namaPegawai+". "+model.getRowCount()+" baris dampak. Klik Ganti NIP untuk menjalankan (satu transaksi).");
                }catch(Exception ex){
                    adaBlokir=true;
                    lbInfo.setText("Gagal memindai.");
                    JOptionPane.showMessageDialog(DlgGantiNIP.this,"Gagal memindai: "+pesanError(ex),"Gagal",JOptionPane.ERROR_MESSAGE);
                }
                setSibuk(false);
            }
        }.execute();
    }

    private static int hitung(Connection c,String tb,String kol,String nilai) throws SQLException{
        try(PreparedStatement ps=c.prepareStatement("select count(*) from "+q(tb)+" where "+q(kol)+"=?")){
            ps.setString(1,nilai);
            try(ResultSet rs=ps.executeQuery()){return rs.next()?rs.getInt(1):0;}
        }
    }

    private static String pesanError(Throwable t){
        while(t.getCause()!=null&&t.getCause()!=t) t=t.getCause();
        return t.getMessage();
    }

    private void ganti(){
        if(sibuk||!siap||adaBlokir) return;
        if(nipLama.equals(akses.getkode())){
            JOptionPane.showMessageDialog(this,"NIP lama adalah akun yang sedang login sekarang.\nMasuk dengan akun admin lain untuk menggantinya.");
            return;
        }
        final List<String[]> manual=new ArrayList<>();
        for(int i=0;i<model.getRowCount();i++){
            if(J_MANUAL.equals(model.getValueAt(i,C_JENIS))&&Boolean.TRUE.equals(model.getValueAt(i,C_PILIH)))
                manual.add(new String[]{model.getValueAt(i,C_TABEL).toString(),model.getValueAt(i,C_KOLOM).toString()});
        }
        if(JOptionPane.showConfirmDialog(this,
                "Ganti NIP "+namaPegawai+"\n"+nipLama+"  ->  "+nipBaru+"\n\nAkun login ikut diganti, "+manual.size()+
                " kolom manual ikut diubah.\nPastikan sudah backup. Lanjutkan?",
                "Konfirmasi",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)!=JOptionPane.YES_OPTION) return;
        setSibuk(true);
        lbInfo.setText("Menjalankan penggantian NIP...");
        new SwingWorker<String,Void>(){
            @Override protected String doInBackground() throws Exception{
                try(Connection c=bukaKoneksiBaru()){
                    try(Statement st=c.createStatement()){
                        st.executeUpdate("create table if not exists log_ganti_nip("+
                            "waktu datetime not null,petugas varchar(30),nip_lama varchar(20),nip_baru varchar(20),"+
                            "nama varchar(100),ringkasan text,key(nip_lama),key(nip_baru)) engine=innodb");
                    }
                    c.setAutoCommit(false);
                    try{
                        StringBuilder ring=new StringBuilder();
                        int n;
                        try(PreparedStatement ps=c.prepareStatement("update pegawai set nik=? where nik=?")){
                            ps.setString(1,nipBaru);
                            ps.setString(2,nipLama);
                            n=ps.executeUpdate();
                        }
                        if(n!=1) throw new SQLException("Update pegawai mengubah "+n+" baris (seharusnya 1).");
                        ring.append("pegawai=1");
                        try(PreparedStatement ps=c.prepareStatement("update user set id_user=AES_ENCRYPT(?,'nur') where id_user=AES_ENCRYPT(?,'nur')")){
                            ps.setString(1,nipBaru);
                            ps.setString(2,nipLama);
                            n=ps.executeUpdate();
                        }
                        ring.append(", user=").append(n);
                        for(String[] m:manual){
                            try(PreparedStatement ps=c.prepareStatement("update "+q(m[0])+" set "+q(m[1])+"=? where "+q(m[1])+"=?")){
                                ps.setString(1,nipBaru);
                                ps.setString(2,nipLama);
                                n=ps.executeUpdate();
                            }
                            ring.append(", ").append(m[0]).append(".").append(m[1]).append("=").append(n);
                        }
                        // verifikasi: tidak boleh ada sisa NIP lama di pegawai, NIP baru ada tepat satu
                        if(hitung(c,"pegawai","nik",nipLama)!=0||hitung(c,"pegawai","nik",nipBaru)!=1)
                            throw new SQLException("Verifikasi gagal setelah update pegawai.");
                        try(PreparedStatement ps=c.prepareStatement(
                                "insert into log_ganti_nip(waktu,petugas,nip_lama,nip_baru,nama,ringkasan) values(now(),?,?,?,?,?)")){
                            ps.setString(1,akses.getkode());
                            ps.setString(2,nipLama);
                            ps.setString(3,nipBaru);
                            ps.setString(4,namaPegawai);
                            ps.setString(5,ring.toString());
                            ps.executeUpdate();
                        }
                        c.commit();
                        return ring.toString();
                    }catch(Exception ex){
                        try{c.rollback();}catch(SQLException ignore){}
                        throw ex;
                    }
                }
            }
            @Override protected void done(){
                try{
                    String hasil=get();
                    JOptionPane.showMessageDialog(DlgGantiNIP.this,"NIP berhasil diganti.\n"+hasil);
                    model.setRowCount(0);
                    siap=false;
                    tfLama.setText("");
                    tfBaru.setText("");
                    lbNama.setText(" ");
                    lbInfo.setText("Selesai: "+hasil);
                }catch(Exception ex){
                    lbInfo.setText("Gagal, semua perubahan dibatalkan (rollback).");
                    JOptionPane.showMessageDialog(DlgGantiNIP.this,"Gagal, tidak ada yang berubah (rollback):\n"+pesanError(ex),"Gagal",JOptionPane.ERROR_MESSAGE);
                }
                setSibuk(false);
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
}
