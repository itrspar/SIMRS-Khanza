// Ikon service SATUSEHAT dari simbol resmi di src/picture/satusehat-rekam-medis.png (tombol juknis SSRME).
// Pakai: java BuatIkonSatuSehatLogo <logo.png> <keluaran.ico> <awalan_pratinjau>
import java.awt.*; import java.awt.geom.*; import java.awt.image.*; import java.io.*; import java.nio.*; import java.nio.file.*; import javax.imageio.*;
public class BuatIkonSatuSehatLogo {
  // potong simbol (x=104..231, y=56..183 di gambar 752x240) jadi gambar transparan
  static BufferedImage simbol(BufferedImage src) {
    int x0 = 101, y0 = 53, n = 134; BufferedImage o = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
    for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) {
      int p = src.getRGB(x0 + x, y0 + y); int r = p >> 16 & 255, g = p >> 8 & 255, b = p & 255;
      int sat = Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b));
      double t = Math.max(0, Math.min(1, (sat - 20) / 70.0)); if (t == 0) continue;
      // un-blend tepi dari latar terang (~#F4F8EE) supaya tak ada pinggiran pucat
      int[] bg = {0xF4, 0xF8, 0xEE}; int[] c = {r, g, b};
      for (int i = 0; i < 3; i++) c[i] = (int) Math.max(0, Math.min(255, Math.round((c[i] - bg[i] * (1 - t)) / t)));
      o.setRGB(x, y, ((int) Math.round(t * 255) << 24) | (c[0] << 16) | (c[1] << 8) | c[2]);
    }
    return o;
  }
  static BufferedImage gambar(BufferedImage sim, int s) {
    BufferedImage im = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB); Graphics2D g = im.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    double k = s / 256.0; g.scale(k, k);
    RoundRectangle2D latar = new RoundRectangle2D.Double(8, 10, 236, 236, 56, 56);
    g.setPaint(new GradientPaint(0, 10, Color.WHITE, 0, 246, new Color(0xE6F5F3))); g.fill(latar);
    g.setColor(new Color(0x14A89B)); g.setStroke(new BasicStroke(7f)); g.draw(new RoundRectangle2D.Double(11.5, 13.5, 229, 229, 50, 50));
    g.drawImage(sim, 34, 54, 172, 172, null);   // simbol resmi, tanpa diubah bentuk/warnanya
    g.setColor(Color.WHITE); g.fill(new Ellipse2D.Double(162, 6, 92, 92));
    g.setColor(new Color(0xF7931E)); g.fill(new Ellipse2D.Double(170, 14, 76, 76));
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
