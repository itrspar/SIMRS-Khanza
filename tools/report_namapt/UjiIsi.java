import java.nio.file.*; import java.util.*;
import net.sf.jasperreports.engine.*; import net.sf.jasperreports.engine.util.*;
import net.sf.jasperreports.engine.base.*;
public class UjiIsi {
  static boolean cari(List<JRPrintElement> els, String t){
    for (JRPrintElement e: els){
      if (e instanceof JRPrintText && t.equals(((JRPrintText)e).getFullText())) return true;
      if (e instanceof JRPrintFrame && cari(((JRPrintFrame)e).getElements(), t)) return true;
    } return false; }
  public static void main(String[] a) throws Exception {
    int ok=0, tidak=0, galat=0; String T="PT UJI NAMA BARU SEJAHTERA";
    for (String f: Files.readAllLines(Paths.get(a[1]))) { f=f.trim(); if(f.isEmpty()) continue;
      String j=Paths.get(a[0], f.replace(".jrxml",".jasper")).toString();
      try { JasperReport r=(JasperReport)JRLoader.loadObjectFromFile(j);
        Map<String,Object> p=new HashMap<>(); p.put("namapt",T);
        p.put(JRParameter.REPORT_DATA_SOURCE, new JREmptyDataSource(1));
        JasperPrint jp=JasperFillManager.fillReport(r,p,new JREmptyDataSource(1));
        boolean ada=false; for (JRPrintPage pg: jp.getPages()) if (cari(pg.getElements(),T)) {ada=true;break;}
        if(ada) ok++; else { tidak++; System.out.println("TIDAK-TAMPIL "+f+" halaman="+jp.getPages().size()); }
      } catch (Throwable e) { galat++; System.out.println("GALAT "+f+" : "+e.toString().split("\n")[0]); }
    }
    System.out.println("Tampil="+ok+" TidakTampil="+tidak+" Galat="+galat);
  }
}
