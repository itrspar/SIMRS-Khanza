// Ikon service Aplicare BPJS (ketersediaan kamar) dari simbol BPJS Kesehatan di src/picture/bpjs-amiz.png
// + lencana oranye bergambar tempat tidur (oranye = versi Java 25 "_baru", sama dgn ikon SATUSEHAT).
// Pakai: javac -d out tools/BuatIkonSatuSehat.java tools/BuatIkonAplicare.java
//        java -cp out BuatIkonAplicare src/picture/bpjs-amiz.png AplikasiServiceAplicare_baru.ico <awalan_pratinjau>
import java.awt.*; import java.awt.geom.*; import java.awt.image.*; import java.io.*; import java.nio.*; import java.nio.file.*; import javax.imageio.*;
public class BuatIkonAplicare {
  static final Color HIJAU = new Color(0x0A9A3E), NAVY = new Color(0x241A6E), ORANYE = new Color(0xF7931E);

  // simbol di gambar 600x149: x=22..120, y=25..123 (latar sudah transparan)
  static BufferedImage simbol(BufferedImage src) {
    return src.getSubimage(20, 23, 103, 103);
  }

  static Shape kasur() { // tempat tidur, koordinat dalam kotak 100x100
    Path2D p = new Path2D.Double();
    p.append(new RoundRectangle2D.Double(10, 22, 9, 62, 6, 6), false);   // tiang kepala
    p.append(new RoundRectangle2D.Double(10, 56, 80, 12, 6, 6), false);  // rangka
    p.append(new RoundRectangle2D.Double(81, 56, 9, 28, 6, 6), false);   // tiang kaki
    p.append(new Ellipse2D.Double(23, 36, 18, 16), false);               // bantal/kepala
    p.append(new RoundRectangle2D.Double(44, 38, 46, 16, 12, 12), false);// selimut
    return p;
  }

  static BufferedImage gambar(BufferedImage sim, int s) {
    BufferedImage im = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB); Graphics2D g = im.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    double k = s / 256.0; g.scale(k, k);
    RoundRectangle2D latar = new RoundRectangle2D.Double(8, 10, 236, 236, 56, 56);
    g.setPaint(new GradientPaint(0, 10, Color.WHITE, 0, 246, new Color(0xE3F4E8))); g.fill(latar);
    g.setColor(HIJAU); g.setStroke(new BasicStroke(7f)); g.draw(new RoundRectangle2D.Double(11.5, 13.5, 229, 229, 50, 50));
    g.drawImage(sim, 24, 26, 168, 168, null);   // simbol BPJS, bentuk/warna tidak diubah
    // lencana tempat tidur kanan-bawah
    g.setColor(Color.WHITE); g.fill(new Ellipse2D.Double(140, 140, 114, 114));
    g.setColor(ORANYE); g.fill(new Ellipse2D.Double(149, 149, 96, 96));
    AffineTransform t = g.getTransform();
    g.translate(160, 162); g.scale(0.74, 0.74);
    g.setColor(Color.WHITE); g.fill(kasur());
    g.setTransform(t);
    g.dispose(); return im;
  }

  public static void main(String[] a) throws Exception {
    BufferedImage sim = simbol(ImageIO.read(new File(a[0])));
    BufferedImage besar = gambar(sim, 1024);
    int[] uk = {16, 24, 32, 48, 64, 128, 256}; byte[][] data = new byte[uk.length][];
    for (int i = 0; i < uk.length; i++) {
      BufferedImage im = BuatIkonSatuSehat.ukuran(besar, uk[i]);
      if (uk[i] == 256) { ByteArrayOutputStream o = new ByteArrayOutputStream(); ImageIO.write(im, "png", o); data[i] = o.toByteArray(); }
      else data[i] = BuatIkonSatuSehat.bmp(im);
      ImageIO.write(im, "png", new File(a[2] + "_" + uk[i] + ".png"));
    }
    ByteBuffer h = ByteBuffer.allocate(6 + 16 * uk.length).order(ByteOrder.LITTLE_ENDIAN);
    h.putShort((short) 0).putShort((short) 1).putShort((short) uk.length); int off = 6 + 16 * uk.length;
    for (int i = 0; i < uk.length; i++) { byte w = (byte) (uk[i] == 256 ? 0 : uk[i]);
      h.put(w).put(w).put((byte) 0).put((byte) 0).putShort((short) 1).putShort((short) 32).putInt(data[i].length).putInt(off); off += data[i].length; }
    ByteArrayOutputStream out = new ByteArrayOutputStream(); out.write(h.array()); for (byte[] d : data) out.write(d);
    Files.write(Paths.get(a[1]), out.toByteArray()); System.out.println("ditulis " + a[1] + " (" + out.size() + " B)");
  }
}
