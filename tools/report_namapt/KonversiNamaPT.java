import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.*;

/** Ganti staticText "PT KALIMANTAN MEDIKA NUSANTARA" -> textField $P{namapt}, tambah deklarasi parameter.
 *  Pemakaian: java KonversiNamaPT <dir_sumber> <dir_tujuan> <daftar.txt>
 *  Byte dipertahankan (ISO-8859-1 round trip), EOL mengikuti file. */
public class KonversiNamaPT {
    static final String PT = "<text><![CDATA[PT KALIMANTAN MEDIKA NUSANTARA]]></text>";
    static final String[] AKHIR_PARAM = {"<queryString","<field ","<sortField","<variable ","<filterExpression",
        "<group ","<background","<title","<pageHeader","<columnHeader","<detail","<columnFooter",
        "<pageFooter","<lastPageFooter","<summary","<noData"};

    public static void main(String[] a) throws Exception {
        Path src = Paths.get(a[0]), dst = Paths.get(a[1]);
        Files.createDirectories(dst);
        int ok = 0, gagal = 0;
        for (String f : Files.readAllLines(Paths.get(a[2]))) {
            f = f.trim(); if (f.isEmpty()) continue;
            String s = new String(Files.readAllBytes(src.resolve(f)), StandardCharsets.ISO_8859_1);
            String eol = s.contains("\r\n") ? "\r\n" : "\n";
            int n = 0; StringBuilder sb = new StringBuilder(); int pos = 0; String err = null;
            while (true) {
                int i = s.indexOf(PT, pos);
                if (i < 0) break;
                int buka = s.lastIndexOf("<staticText", i);
                int tutup = s.indexOf("</staticText>", i);
                if (buka < 0 || tutup < 0 || buka < pos || s.substring(buka, i).contains("</staticText>")) { err = "struktur staticText tak terduga"; break; }
                int gt = s.indexOf('>', buka);
                String tagBuka = s.substring(buka, gt + 1);
                if (!tagBuka.equals("<staticText>")) { err = "staticText beratribut: " + tagBuka; break; }
                String isi = s.substring(gt + 1, i);
                String antara = s.substring(i + PT.length(), tutup);
                if (!antara.trim().isEmpty()) { err = "ada isi setelah <text>"; break; }
                sb.append(s, pos, buka)
                  .append("<textField isStretchWithOverflow=\"true\" isBlankWhenNull=\"true\">")
                  .append(isi)
                  .append("<textFieldExpression><![CDATA[$P{namapt}]]></textFieldExpression>")
                  .append(antara).append("</textField>");
                pos = tutup + "</staticText>".length();
                n++;
            }
            if (err == null && n == 0) err = "teks PT tidak ditemukan";
            if (err != null) { System.out.println("GAGAL " + f + " : " + err); gagal++; continue; }
            sb.append(s.substring(pos));
            String r = sb.toString();
            if (!Pattern.compile("<parameter\\s+name=\"namapt\"").matcher(r).find()) {
                int anchor = Math.max(r.lastIndexOf("</subDataset>"), r.indexOf("<jasperReport"));
                int ins = -1;
                for (String t : AKHIR_PARAM) { int k = r.indexOf(t, anchor); if (k >= 0 && (ins < 0 || k < ins)) ins = k; }
                if (ins < 0) { System.out.println("GAGAL " + f + " : titik sisip parameter tidak ada"); gagal++; continue; }
                int awalBaris = r.lastIndexOf('\n', ins) + 1;
                String indent = r.substring(awalBaris, ins);
                if (!indent.trim().isEmpty()) indent = "\t";
                r = r.substring(0, awalBaris) + indent + "<parameter name=\"namapt\" class=\"java.lang.String\"/>" + eol + r.substring(awalBaris);
            }
            Files.write(dst.resolve(f), r.getBytes(StandardCharsets.ISO_8859_1));
            System.out.println("OK " + f + " (" + n + " elemen)");
            ok++;
        }
        System.out.println("Selesai: OK=" + ok + " GAGAL=" + gagal);
    }
}
