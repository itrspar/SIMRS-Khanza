// Rancangan ikon awan (17 Nov 2026, TIDAK dipakai; diganti BuatIkonSatuSehatLogo). Fungsi ukuran()/bmp() di sini dipakai BuatIkonSatuSehatLogo.
import java.awt.*; import java.awt.geom.*; import java.awt.image.*; import java.io.*; import java.nio.*; import java.nio.file.*; import javax.imageio.*;
public class BuatIkonSatuSehat {
  static BufferedImage gambar(int s) {
    BufferedImage im = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = im.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    double k = s / 256.0; g.scale(k, k);
    // latar: kotak membulat, gradasi biru tua -> teal (seperti Aplikasi_baru: margin 10, sudut 56)
    RoundRectangle2D latar = new RoundRectangle2D.Double(8, 10, 236, 236, 56, 56);
    g.setPaint(new GradientPaint(0, 10, new Color(0x1565C0), 0, 246, new Color(0x00897B)));
    g.fill(latar);
    g.setPaint(new GradientPaint(0, 10, new Color(255,255,255,40), 0, 120, new Color(255,255,255,0)));
    g.fill(new RoundRectangle2D.Double(8, 10, 236, 118, 56, 56));
    // awan putih (+ panah) digeser naik 14 px agar tak menempel garis denyut
    g.translate(0, -14);
    Area awan = new Area(new Ellipse2D.Double(40, 110, 84, 84));
    awan.add(new Area(new Ellipse2D.Double(78, 66, 104, 104)));
    awan.add(new Area(new Ellipse2D.Double(140, 104, 76, 76)));
    awan.add(new Area(new RoundRectangle2D.Double(70, 140, 128, 54, 30, 30)));
    awan.add(new Area(new RoundRectangle2D.Double(40, 150, 176, 44, 44, 44)));
    g.setColor(new Color(0, 0, 0, 45)); g.translate(0, 5); g.fill(awan); g.translate(0, -5);
    g.setColor(Color.WHITE); g.fill(awan);
    // panah naik (kirim) di dalam awan
    g.setColor(new Color(0x0E7490));
    Path2D panah = new Path2D.Double();
    panah.moveTo(128, 92); panah.lineTo(164, 132); panah.lineTo(142, 132); panah.lineTo(142, 178);
    panah.lineTo(114, 178); panah.lineTo(114, 132); panah.lineTo(92, 132); panah.closePath();
    g.fill(panah);
    g.translate(0, 14);
    // garis denyut di bawah awan
    g.setColor(Color.WHITE); g.setStroke(new BasicStroke(11f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    Path2D denyut = new Path2D.Double();
    denyut.moveTo(36, 216); denyut.lineTo(94, 216); denyut.lineTo(108, 200); denyut.lineTo(126, 232);
    denyut.lineTo(142, 206); denyut.lineTo(154, 216); denyut.lineTo(220, 216);
    g.draw(denyut);
    // lencana oranye "Baru" kanan atas (sama dengan Aplikasi_baru)
    g.setColor(Color.WHITE); g.fill(new Ellipse2D.Double(162, 6, 92, 92));
    g.setColor(new Color(0xF7931E)); g.fill(new Ellipse2D.Double(170, 14, 76, 76));
    g.dispose(); return im;
  }
  // gambar besar lalu turunkan bertahap -> tepi halus di ukuran kecil
  static BufferedImage ukuran(BufferedImage besar, int s) {
    BufferedImage cur = besar;
    while (cur.getWidth() / 2 >= s) cur = skala(cur, cur.getWidth() / 2);
    return cur.getWidth() == s ? cur : skala(cur, s);
  }
  static BufferedImage skala(BufferedImage src, int s) {
    BufferedImage o = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB); Graphics2D g = o.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    g.drawImage(src, 0, 0, s, s, null); g.dispose(); return o;
  }
  static byte[] bmp(BufferedImage im) {
    int s = im.getWidth(); int mask = ((s + 31) / 32) * 4 * s;
    ByteBuffer b = ByteBuffer.allocate(40 + s * s * 4 + mask).order(ByteOrder.LITTLE_ENDIAN);
    b.putInt(40).putInt(s).putInt(s * 2).putShort((short)1).putShort((short)32).putInt(0).putInt(s * s * 4 + mask).putInt(0).putInt(0).putInt(0).putInt(0);
    for (int y = s - 1; y >= 0; y--) for (int x = 0; x < s; x++) b.putInt(im.getRGB(x, y)); // ARGB -> BGRA little-endian
    return b.array(); // mask AND = 0 (alpha 32-bit yang dipakai)
  }
  public static void main(String[] a) throws Exception {
    BufferedImage besar = gambar(1024);
    int[] uk = {16, 24, 32, 48, 64, 128, 256};
    byte[][] data = new byte[uk.length][];
    for (int i = 0; i < uk.length; i++) {
      BufferedImage im = ukuran(besar, uk[i]);
      if (uk[i] == 256) { ByteArrayOutputStream o = new ByteArrayOutputStream(); ImageIO.write(im, "png", o); data[i] = o.toByteArray(); }
      else data[i] = bmp(im);
      ImageIO.write(im, "png", new File(a[1] + "_" + uk[i] + ".png"));
    }
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    ByteBuffer h = ByteBuffer.allocate(6 + 16 * uk.length).order(ByteOrder.LITTLE_ENDIAN);
    h.putShort((short)0).putShort((short)1).putShort((short)uk.length);
    int off = 6 + 16 * uk.length;
    for (int i = 0; i < uk.length; i++) {
      h.put((byte)(uk[i] == 256 ? 0 : uk[i])).put((byte)(uk[i] == 256 ? 0 : uk[i])).put((byte)0).put((byte)0)
       .putShort((short)1).putShort((short)32).putInt(data[i].length).putInt(off);
      off += data[i].length;
    }
    out.write(h.array()); for (byte[] d : data) out.write(d);
    Files.write(Paths.get(a[0]), out.toByteArray());
    System.out.println("ditulis " + a[0] + " (" + out.size() + " B, " + uk.length + " ukuran)");
  }
}
