package khanzaanjunganmandiri;

import fungsi.koneksiDB;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import net.sf.jasperreports.engine.JRResultSetDataSource;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.export.JRPrintServiceExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimplePrintServiceExporterConfiguration;

/**
 * Mencetak laporan Jasper langsung ke printer (tanpa dialog), mis. printer
 * thermal 58 mm. Nama printer kosong berarti printer default Windows.
 */
public class Pencetak {

    private Pencetak() {}

    /** Parameter identitas RS yang dipakai laporan antrian dan bukti register. */
    public static Map<String, Object> paramRS() {
        Map<String, Object> param = new HashMap<>();
        try (PreparedStatement ps = koneksiDB.condb().prepareStatement(
                "select nama_instansi,alamat_instansi,kabupaten,propinsi,kontak,email from setting");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                param.put("namars", rs.getString("nama_instansi"));
                param.put("alamatrs", rs.getString("alamat_instansi"));
                param.put("kotars", rs.getString("kabupaten"));
                param.put("propinsirs", rs.getString("propinsi"));
                param.put("kontakrs", rs.getString("kontak"));
                param.put("emailrs", rs.getString("email"));
            }
        } catch (Exception e) {
            System.out.println("Pencetak.paramRS : " + e);
        }
        return param;
    }

    /**
     * @return true bila berhasil dikirim ke printer
     */
    public static boolean cetak(String laporan, String qry, Map<String, Object> param, String namaPrinter) {
        // Throwable (bukan hanya Exception): galat pustaka seperti NoClassDefFoundError tidak boleh
        // membuat pendaftaran yang sudah tersimpan terlihat gagal; pemanggil cukup menerima false.
        PrintService layanan;
        try {
            layanan = cariPrinter(namaPrinter);
        } catch (Throwable e) {
            System.out.println("Pencetak.cariPrinter : " + e);
            e.printStackTrace();
            return false;
        }
        if (layanan == null) {
            System.out.println("Pencetak : printer tidak ditemukan : " + namaPrinter);
            return false;
        }
        try (PreparedStatement ps = koneksiDB.condb().prepareStatement(qry);
             ResultSet rs = ps.executeQuery()) {
            JasperPrint jp = JasperFillManager.fillReport("./report/" + laporan, param, new JRResultSetDataSource(rs));
            JRPrintServiceExporter exp = new JRPrintServiceExporter();
            exp.setExporterInput(new SimpleExporterInput(jp));
            SimplePrintServiceExporterConfiguration cfg = new SimplePrintServiceExporterConfiguration();
            cfg.setPrintService(layanan);
            cfg.setDisplayPageDialog(false);
            cfg.setDisplayPrintDialog(false);
            exp.setConfiguration(cfg);
            exp.exportReport();
            return true;
        } catch (Throwable e) {
            boolean dibatalkan = false;
            for (Throwable c = e; c != null; c = c.getCause()) {
                if (c instanceof java.awt.print.PrinterAbortException) {
                    dibatalkan = true;
                }
            }
            if (dibatalkan) {
                // mis. printer "Microsoft Print to PDF" yang dibatalkan, atau tidak ada printer fisik
                System.out.println("Pencetak.cetak : pencetakan dibatalkan atau ditolak printer '" + namaPrinter
                        + "' (kosong = default). Atur PRINTERREG atau matikan CETAKREGISTRASI bila tidak ada printer.");
            } else {
                System.out.println("Pencetak.cetak : " + e);
                e.printStackTrace();
            }
            return false;
        }
    }

    private static PrintService cariPrinter(String nama) {
        if (nama == null || nama.isEmpty()) {
            return PrintServiceLookup.lookupDefaultPrintService();
        }
        for (PrintService s : PrintServiceLookup.lookupPrintServices(null, null)) {
            if (s.getName().equalsIgnoreCase(nama)) {
                return s;
            }
        }
        return null;
    }
}
