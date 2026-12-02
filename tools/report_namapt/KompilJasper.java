import java.nio.file.*;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.design.*;
import net.sf.jasperreports.engine.xml.*;

/** Kompil jrxml -> jasper. Pemakaian: java KompilJasper <dir> <daftar.txt>. Juga cek parameter namapt dipakai. */
public class KompilJasper {
    public static void main(String[] a) throws Exception {
        net.sf.jasperreports.engine.DefaultJasperReportsContext.getInstance().setProperty("net.sf.jasperreports.compiler.java", "net.sf.jasperreports.engine.design.JRJdk13Compiler");
        Path dir = Paths.get(a[0]); int ok = 0, gagal = 0;
        for (String f : Files.readAllLines(Paths.get(a[1]))) {
            f = f.trim(); if (f.isEmpty()) continue;
            Path in = dir.resolve(f);
            Path out = dir.resolve(f.replaceAll("\\.jrxml$", ".jasper"));
            try {
                JasperDesign d = JRXmlLoader.load(in.toFile());
                if (!d.getParametersMap().containsKey("namapt")) throw new Exception("parameter namapt tidak ada");
                JasperCompileManager.compileReportToFile(d, out.toString());
                ok++;
            } catch (Throwable e) {
                System.out.println("GAGAL " + f + " : " + e);
                gagal++;
            }
        }
        System.out.println("Kompil selesai: OK=" + ok + " GAGAL=" + gagal);
    }
}
