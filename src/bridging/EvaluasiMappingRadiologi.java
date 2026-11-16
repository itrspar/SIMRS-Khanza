/*
  by Mas Elkhanza
 */

package bridging;

import fungsi.akses;
import fungsi.koneksiDB;
import fungsi.validasi;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ItemEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Calendar;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JTable;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

/**
 * Dashboard evaluasi kelengkapan &amp; efektivitas mapping SatuSehat untuk
 * Radiologi (termasuk USG Kandungan dan USG Gynecologi), berdasarkan modul
 * {@link SatuSehatKirimServiceRequestRadiologi}.
 *
 * Menampilkan rekap per jenis pemeriksaan x periode (Harian/Mingguan/
 * Bulanan/Tahunan) dengan rentang tanggal yang bisa digeser bebas, untuk
 * mengetahui jenis pemeriksaan mana yang mapping-nya belum ada atau yang
 * sudah termapping namun belum terkirim ke SatuSehat.
 *
 * @author dosen
 */
public final class EvaluasiMappingRadiologi extends javax.swing.JDialog {

    private final DefaultTableModel tabMode;
    private final java.awt.Frame parentFrame;
    private final Connection koneksi = koneksiDB.condb();
    private final validasi Valid = new validasi();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i = 0;
    private boolean suppressDateEvents = false;

    private widget.InternalFrame internalFrame1;
    private widget.ScrollPane Scroll;
    private widget.Table tbEvaluasi;
    private widget.panelisi panelFilter;
    private widget.panelisi panelAksi;
    private widget.Label lblPeriode, lblTgl, lblSd, lblRecord;
    private widget.ComboBox CmbPeriode;
    private widget.Tanggal DTPCari1, DTPCari2;
    private widget.CekBox ChkHanyaBermasalah;
    private widget.Button BtnTampilkan, BtnCetak, BtnPerbaikiMapping, BtnKeluar;
    private widget.Label LCount;

    private static final String KATEGORI_BELUM_MAPPING = "Belum Dimapping";
    private static final String KATEGORI_MAPPING_TIDAK_TERKIRIM = "Mapping Ada, 0% Terkirim";
    private static final String KATEGORI_TERKIRIM_SEBAGIAN = "Terkirim Sebagian";
    private static final String KATEGORI_TERKIRIM_SEMUA = "Terkirim Semua";

    public EvaluasiMappingRadiologi(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        this.parentFrame = parent;
        initComponents();

        this.setLocation(10, 2);
        setSize(1080, 620);

        tabMode = new DefaultTableModel(null, new String[]{
            "Periode", "Kategori", "Jenis Layanan", "Kode Jenis", "Nama Pemeriksaan",
            "Status Mapping", "Kode Mapping", "Total Order", "Sudah Terkirim",
            "Belum Terkirim", "% Terkirim"
        }) {
            @Override
            public boolean isCellEditable(int rowIndex, int colIndex) {
                return false;
            }
        };
        tbEvaluasi.setModel(tabMode);
        tbEvaluasi.setPreferredScrollableViewportSize(new Dimension(1000, 480));
        tbEvaluasi.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        int[] lebar = {90, 170, 110, 90, 220, 100, 140, 90, 100, 100, 90};
        for (i = 0; i < lebar.length; i++) {
            TableColumn column = tbEvaluasi.getColumnModel().getColumn(i);
            column.setPreferredWidth(lebar[i]);
        }
        tbEvaluasi.setDefaultRenderer(Object.class, new RendererEvaluasi());

        Scroll.setViewportView(tbEvaluasi);
    }

    private void initComponents() {
        internalFrame1 = new widget.InternalFrame();
        internalFrame1.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(240, 245, 235)),
                "::[ Dashboard Evaluasi Mapping Radiologi SatuSehat ]::",
                TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
                new java.awt.Font("Tahoma", 0, 11), new Color(50, 50, 50)));
        internalFrame1.setLayout(new BorderLayout(1, 1));

        Scroll = new widget.ScrollPane();
        Scroll.setOpaque(true);
        tbEvaluasi = new widget.Table();
        internalFrame1.add(Scroll, BorderLayout.CENTER);

        panelFilter = new widget.panelisi();
        panelFilter.setPreferredSize(new Dimension(44, 44));
        panelFilter.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 9));

        lblPeriode = new widget.Label();
        lblPeriode.setText("Periode :");
        lblPeriode.setPreferredSize(new Dimension(55, 23));
        panelFilter.add(lblPeriode);

        CmbPeriode = new widget.ComboBox();
        CmbPeriode.setModel(new DefaultComboBoxModel(new String[]{"Harian", "Mingguan", "Bulanan", "Tahunan", "Custom"}));
        CmbPeriode.setSelectedItem("Bulanan");
        CmbPeriode.setPreferredSize(new Dimension(100, 23));
        panelFilter.add(CmbPeriode);

        lblTgl = new widget.Label();
        lblTgl.setText("Tgl.Registrasi :");
        lblTgl.setPreferredSize(new Dimension(85, 23));
        panelFilter.add(lblTgl);

        DTPCari1 = new widget.Tanggal();
        DTPCari1.setDisplayFormat("dd-MM-yyyy");
        DTPCari1.setPreferredSize(new Dimension(95, 23));
        panelFilter.add(DTPCari1);

        lblSd = new widget.Label();
        lblSd.setText("s.d.");
        lblSd.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblSd.setPreferredSize(new Dimension(24, 23));
        panelFilter.add(lblSd);

        DTPCari2 = new widget.Tanggal();
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setPreferredSize(new Dimension(95, 23));
        panelFilter.add(DTPCari2);

        CmbPeriode.addItemListener(this::CmbPeriodeItemStateChanged);
        DTPCari1.addItemListener(this::DTPCariManualItemStateChanged);
        DTPCari2.addItemListener(this::DTPCariManualItemStateChanged);
        applyRentangPeriode("Bulanan");

        ChkHanyaBermasalah = new widget.CekBox();
        ChkHanyaBermasalah.setText(" Hanya Tampilkan Bermasalah");
        ChkHanyaBermasalah.setFont(new java.awt.Font("Tahoma", 1, 11));
        panelFilter.add(ChkHanyaBermasalah);

        BtnTampilkan = new widget.Button();
        BtnTampilkan.setIcon(new ImageIcon(getClass().getResource("/picture/accept.png")));
        BtnTampilkan.setMnemonic('T');
        BtnTampilkan.setText("Tampilkan");
        BtnTampilkan.setPreferredSize(new Dimension(110, 30));
        BtnTampilkan.addActionListener(this::BtnTampilkanActionPerformed);
        panelFilter.add(BtnTampilkan);

        internalFrame1.add(panelFilter, BorderLayout.PAGE_START);

        panelAksi = new widget.panelisi();
        panelAksi.setPreferredSize(new Dimension(44, 44));
        panelAksi.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 9));

        lblRecord = new widget.Label();
        lblRecord.setText("Record :");
        lblRecord.setPreferredSize(new Dimension(53, 23));
        panelAksi.add(lblRecord);

        LCount = new widget.Label();
        LCount.setText("0");
        LCount.setPreferredSize(new Dimension(60, 23));
        panelAksi.add(LCount);

        BtnPerbaikiMapping = new widget.Button();
        BtnPerbaikiMapping.setIcon(new ImageIcon(getClass().getResource("/picture/edit_f2.png")));
        BtnPerbaikiMapping.setMnemonic('P');
        BtnPerbaikiMapping.setText("Perbaiki Mapping");
        BtnPerbaikiMapping.setPreferredSize(new Dimension(140, 30));
        BtnPerbaikiMapping.addActionListener(this::BtnPerbaikiMappingActionPerformed);
        panelAksi.add(BtnPerbaikiMapping);

        BtnCetak = new widget.Button();
        BtnCetak.setIcon(new ImageIcon(getClass().getResource("/picture/b_print.png")));
        BtnCetak.setMnemonic('C');
        BtnCetak.setText("Cetak");
        BtnCetak.setPreferredSize(new Dimension(100, 30));
        BtnCetak.addActionListener(this::BtnCetakActionPerformed);
        panelAksi.add(BtnCetak);

        BtnKeluar = new widget.Button();
        BtnKeluar.setIcon(new ImageIcon(getClass().getResource("/picture/exit.png")));
        BtnKeluar.setMnemonic('K');
        BtnKeluar.setText("Keluar");
        BtnKeluar.setPreferredSize(new Dimension(100, 30));
        BtnKeluar.addActionListener(this::BtnKeluarActionPerformed);
        panelAksi.add(BtnKeluar);

        internalFrame1.add(panelAksi, BorderLayout.PAGE_END);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(internalFrame1, BorderLayout.CENTER);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent evt) {
                tampil();
            }
        });

        pack();
    }

    private void BtnTampilkanActionPerformed(ActionEvent evt) {
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        tampil();
        this.setCursor(Cursor.getDefaultCursor());
    }

    private void BtnKeluarActionPerformed(ActionEvent evt) {
        dispose();
    }

    private void BtnPerbaikiMappingActionPerformed(ActionEvent evt) {
        int baris = tbEvaluasi.getSelectedRow();
        if (baris < 0) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Pilih dulu baris jenis pemeriksaan yang mau diperbaiki mapping-nya.",
                    "Perbaiki Mapping", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String kdJenisPrw = tbEvaluasi.getValueAt(baris, 3).toString();

        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        SatuSehatMapingRadiologiCustom editor = new SatuSehatMapingRadiologiCustom(parentFrame, true);
        editor.isCek();
        editor.setSize(getWidth(), getHeight());
        editor.setLocationRelativeTo(this);
        editor.cariDanTampilkan(kdJenisPrw);
        this.setCursor(Cursor.getDefaultCursor());
        editor.setVisible(true);

        // Setelah editor mapping ditutup, refresh dashboard supaya status terbaru langsung terlihat.
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        tampil();
        this.setCursor(Cursor.getDefaultCursor());
    }

    private void CmbPeriodeItemStateChanged(ItemEvent evt) {
        if (evt.getStateChange() != ItemEvent.SELECTED) {
            return;
        }
        String periode = CmbPeriode.getSelectedItem() + "";
        if (!periode.equals("Custom")) {
            applyRentangPeriode(periode);
        }
        if (isDisplayable()) {
            this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            tampil();
            this.setCursor(Cursor.getDefaultCursor());
        }
    }

    private void DTPCariManualItemStateChanged(ItemEvent evt) {
        if (evt.getStateChange() != ItemEvent.SELECTED || suppressDateEvents) {
            return;
        }
        if (!"Custom".equals(CmbPeriode.getSelectedItem() + "")) {
            CmbPeriode.setSelectedItem("Custom");
        }
    }

    /**
     * Menyesuaikan DTPCari1/DTPCari2 mengikuti periode yang dipilih (Harian:
     * hari ini saja, Mingguan: Senin minggu berjalan s.d. hari ini, Bulanan:
     * tanggal 1 bulan berjalan s.d. hari ini, Tahunan: 1 Januari tahun
     * berjalan s.d. hari ini). Tidak berlaku untuk periode "Custom".
     */
    private void applyRentangPeriode(String periode) {
        Calendar calAkhir = Calendar.getInstance();
        Date akhir = calAkhir.getTime();

        Calendar calAwal = Calendar.getInstance();
        switch (periode) {
            case "Mingguan":
                calAwal.setFirstDayOfWeek(Calendar.MONDAY);
                calAwal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
                break;
            case "Bulanan":
                calAwal.set(Calendar.DAY_OF_MONTH, 1);
                break;
            case "Tahunan":
                calAwal.set(Calendar.DAY_OF_YEAR, 1);
                break;
            default:
                // Harian
                break;
        }
        Date awal = calAwal.getTime();

        suppressDateEvents = true;
        try {
            DTPCari1.setDate(awal);
            DTPCari2.setDate(akhir);
        } finally {
            suppressDateEvents = false;
        }
    }

    private String getFormatPeriode(String periode) {
        switch (periode) {
            case "Mingguan":
                return "%x-W%v";
            case "Bulanan":
                return "%Y-%m";
            case "Tahunan":
                return "%Y";
            default:
                return "%Y-%m-%d";
        }
    }

    private void tampil() {
        Valid.tabelKosong(tabMode);
        try {
            String format = getFormatPeriode(CmbPeriode.getSelectedItem() + "");
            String tgl1 = Valid.SetTgl(DTPCari1.getSelectedItem() + "");
            String tgl2 = Valid.SetTgl(DTPCari2.getSelectedItem() + "");

            String queryRadiologi =
                "SELECT DATE_FORMAT(reg_periksa.tgl_registrasi, ?) AS periode, 'Radiologi' AS jenis_layanan, " +
                "jns_perawatan_radiologi.kd_jenis_prw, jns_perawatan_radiologi.nm_perawatan, " +
                "MAX(satu_sehat_mapping_radiologi.code) AS mapping_code, " +
                "COUNT(*) AS total_order, " +
                "SUM(CASE WHEN satu_sehat_servicerequest_radiologi.id_servicerequest IS NOT NULL THEN 1 ELSE 0 END) AS sudah_terkirim " +
                "FROM permintaan_pemeriksaan_radiologi " +
                "INNER JOIN permintaan_radiologi ON permintaan_radiologi.noorder = permintaan_pemeriksaan_radiologi.noorder " +
                "INNER JOIN reg_periksa ON reg_periksa.no_rawat = permintaan_radiologi.no_rawat " +
                "INNER JOIN jns_perawatan_radiologi ON jns_perawatan_radiologi.kd_jenis_prw = permintaan_pemeriksaan_radiologi.kd_jenis_prw " +
                "LEFT JOIN satu_sehat_mapping_radiologi ON satu_sehat_mapping_radiologi.kd_jenis_prw = jns_perawatan_radiologi.kd_jenis_prw " +
                "LEFT JOIN satu_sehat_servicerequest_radiologi ON satu_sehat_servicerequest_radiologi.noorder = permintaan_pemeriksaan_radiologi.noorder " +
                "AND satu_sehat_servicerequest_radiologi.kd_jenis_prw = permintaan_pemeriksaan_radiologi.kd_jenis_prw " +
                "WHERE permintaan_radiologi.tgl_sampel != '0000-00-00' AND reg_periksa.tgl_registrasi BETWEEN ? AND ? " +
                "GROUP BY periode, jns_perawatan_radiologi.kd_jenis_prw";

            String queryUSGKandungan =
                "SELECT DATE_FORMAT(ou.tgl_permintaan, ?) AS periode, 'USG Kandungan' AS jenis_layanan, " +
                "j.kd_jenis_prw, j.nm_perawatan, MAX(smr.code) AS mapping_code, " +
                "COUNT(*) AS total_order, " +
                "SUM(CASE WHEN ssr.id_servicerequest IS NOT NULL THEN 1 ELSE 0 END) AS sudah_terkirim " +
                "FROM hasil_pemeriksaan_usg h " +
                "INNER JOIN pengiriman_orthanc_usg ou ON ou.no_rawat = h.no_rawat " +
                "INNER JOIN jns_perawatan_radiologi j ON j.kd_jenis_prw = ou.kd_jenis_prw " +
                "LEFT JOIN satu_sehat_mapping_radiologi smr ON smr.kd_jenis_prw = ou.kd_jenis_prw " +
                "LEFT JOIN satu_sehat_servicerequest_usg ssr ON ssr.noorder = ou.noorder AND ssr.kd_jenis_prw = ou.kd_jenis_prw " +
                "WHERE ou.tgl_permintaan BETWEEN ? AND ? " +
                "GROUP BY periode, j.kd_jenis_prw";

            String queryUSGGynecologi =
                "SELECT DATE_FORMAT(ou2.tgl_permintaan, ?) AS periode, 'USG Gynecologi' AS jenis_layanan, " +
                "j2.kd_jenis_prw, j2.nm_perawatan, MAX(smr2.code) AS mapping_code, " +
                "COUNT(*) AS total_order, " +
                "SUM(CASE WHEN ssr2.id_servicerequest IS NOT NULL THEN 1 ELSE 0 END) AS sudah_terkirim " +
                "FROM hasil_pemeriksaan_usg_gynecologi g " +
                "INNER JOIN pengiriman_orthanc_usg ou2 ON ou2.no_rawat = g.no_rawat " +
                "INNER JOIN jns_perawatan_radiologi j2 ON j2.kd_jenis_prw = ou2.kd_jenis_prw " +
                "LEFT JOIN satu_sehat_mapping_radiologi smr2 ON smr2.kd_jenis_prw = ou2.kd_jenis_prw " +
                "LEFT JOIN satu_sehat_servicerequest_usg ssr2 ON ssr2.noorder = ou2.noorder AND ssr2.kd_jenis_prw = ou2.kd_jenis_prw " +
                "WHERE ou2.tgl_permintaan BETWEEN ? AND ? " +
                "GROUP BY periode, j2.kd_jenis_prw";

            String finalQuery = queryRadiologi + " UNION ALL " + queryUSGKandungan + " UNION ALL " + queryUSGGynecologi +
                    " ORDER BY periode ASC, (mapping_code IS NULL) DESC, " +
                    "(sudah_terkirim = 0 AND total_order > 0) DESC, (total_order - sudah_terkirim) DESC";

            ps = koneksi.prepareStatement(finalQuery);
            int idx = 1;
            for (int b = 0; b < 3; b++) {
                ps.setString(idx++, format);
                ps.setString(idx++, tgl1);
                ps.setString(idx++, tgl2);
            }

            boolean hanyaBermasalah = ChkHanyaBermasalah.isSelected();

            rs = ps.executeQuery();
            while (rs.next()) {
                int total = rs.getInt("total_order");
                int sudah = rs.getInt("sudah_terkirim");
                int belum = total - sudah;
                String kodeMapping = rs.getString("mapping_code");
                boolean adaMapping = kodeMapping != null && !kodeMapping.equals("");
                String statusMapping = adaMapping ? "Ada" : "Tidak Ada";

                String kategori;
                if (!adaMapping) {
                    kategori = KATEGORI_BELUM_MAPPING;
                } else if (sudah == 0) {
                    kategori = KATEGORI_MAPPING_TIDAK_TERKIRIM;
                } else if (belum > 0) {
                    kategori = KATEGORI_TERKIRIM_SEBAGIAN;
                } else {
                    kategori = KATEGORI_TERKIRIM_SEMUA;
                }

                if (hanyaBermasalah && kategori.equals(KATEGORI_TERKIRIM_SEMUA)) {
                    continue;
                }

                double persen = total == 0 ? 0 : (sudah * 100.0 / total);

                tabMode.addRow(new Object[]{
                    rs.getString("periode"),
                    kategori,
                    rs.getString("jenis_layanan"),
                    rs.getString("kd_jenis_prw"),
                    rs.getString("nm_perawatan"),
                    statusMapping,
                    adaMapping ? kodeMapping : "",
                    total,
                    sudah,
                    belum,
                    String.format("%.1f%%", persen)
                });
            }
        } catch (Exception e) {
            System.out.println("Notifikasi : " + e);
        } finally {
            try {
                if (rs != null) rs.close();
            } catch (Exception e) {
                System.out.println("Notifikasi : " + e);
            }
            try {
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.out.println("Notifikasi : " + e);
            }
        }
        LCount.setText("" + tabMode.getRowCount());
    }

    private void BtnCetakActionPerformed(ActionEvent evt) {
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            StringBuilder htmlContent = new StringBuilder();
            htmlContent.append("<tr class='isi'>");
            for (int kolom = 0; kolom < tabMode.getColumnCount(); kolom++) {
                htmlContent.append("<td bgcolor='#FFFAFA' align='center'><b>")
                        .append(tabMode.getColumnName(kolom)).append("</b></td>");
            }
            htmlContent.append("</tr>");
            for (i = 0; i < tabMode.getRowCount(); i++) {
                htmlContent.append("<tr class='isi'>");
                for (int kolom = 0; kolom < tabMode.getColumnCount(); kolom++) {
                    htmlContent.append("<td valign='top'>").append(tbEvaluasi.getValueAt(i, kolom)).append("</td>");
                }
                htmlContent.append("</tr>");
            }

            File css = new File("file3.css");
            try (BufferedWriter bg = new BufferedWriter(new FileWriter(css))) {
                bg.write(".isi td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;" +
                        "border-bottom: 1px solid #e2e7dd;background: #ffffff;color:#323232;}" +
                        ".isi2 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#323232;}");
            }

            File f = new File("DataEvaluasiMappingRadiologi.html");
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(f))) {
                bw.write("<html><head><link href=\"file3.css\" rel=\"stylesheet\" type=\"text/css\" /></head><body>" +
                        "<table width='100%' border='0' align='center' cellpadding='3px' cellspacing='0'>" +
                        "<tr class='isi2'><td valign='top' align='center'>" +
                        "<font size='4' face='Tahoma'>" + akses.getnamars() + "</font><br>" +
                        akses.getalamatrs() + ", " + akses.getkabupatenrs() + ", " + akses.getpropinsirs() + "<br>" +
                        akses.getkontakrs() + ", E-mail : " + akses.getemailrs() + "<br><br>" +
                        "<font size='2' face='Tahoma'>DASHBOARD EVALUASI MAPPING RADIOLOGI SATU SEHAT<br><br></font>" +
                        "</td></tr></table>" +
                        "<table width='100%' border='0' align='center' cellpadding='1px' cellspacing='0'>" +
                        htmlContent + "</table></body></html>");
            }
            Desktop.getDesktop().browse(f.toURI());
        } catch (Exception e) {
            System.out.println("Notifikasi : " + e);
        }
        this.setCursor(Cursor.getDefaultCursor());
    }

    public void isCek() {
        BtnCetak.setEnabled(true);
    }

    public JTable getTable() {
        return tbEvaluasi;
    }

    /**
     * Pewarnaan baris berdasarkan kolom Kategori: merah = belum dimapping
     * sama sekali (order tidak akan pernah terkirim sampai mapping
     * ditambahkan), jingga = sudah dimapping tapi 0% terkirim (patut dicurigai
     * kode mapping-nya salah/ditolak SatuSehat), kuning = terkirim sebagian,
     * hijau = seluruh order pada baris tersebut sudah terkirim.
     */
    private static final class RendererEvaluasi extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                         boolean hasFocus, int row, int column) {
            Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (!isSelected) {
                Object kategori = table.getModel().getValueAt(row, 1);
                String k = kategori == null ? "" : kategori.toString();

                if (KATEGORI_BELUM_MAPPING.equals(k)) {
                    component.setBackground(new Color(255, 205, 205));
                } else if (KATEGORI_MAPPING_TIDAK_TERKIRIM.equals(k)) {
                    component.setBackground(new Color(255, 224, 178));
                } else if (KATEGORI_TERKIRIM_SEBAGIAN.equals(k)) {
                    component.setBackground(new Color(255, 244, 200));
                } else {
                    component.setBackground(new Color(220, 245, 220));
                }
            }
            return component;
        }
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            EvaluasiMappingRadiologi dialog = new EvaluasiMappingRadiologi(new javax.swing.JFrame(), true);
            dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    System.exit(0);
                }
            });
            dialog.setVisible(true);
        });
    }
}
