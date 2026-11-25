package freehand;

import fungsi.koneksiDB;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.mime.HttpMultipartMode;
import org.apache.http.entity.mime.MultipartEntity;
import org.apache.http.entity.mime.content.ByteArrayBody;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.util.EntityUtils;

/**
 * [juli] Kanvas coretan untuk form marking freehand (18 Nov 2026).
 *
 * Pola lama (getGraphics() dialog + koordinat layar, simpan dengan Robot ke tmpImageFreehand/)
 * gagal di Java 25: coretan hilang saat repaint FlatLaf/HiDPI, dan folder tmpImageFreehand
 * tidak ada di folder rilis. Kanvas ini menyimpan gambar dasar + coretan di BufferedImage,
 * dipasang menutupi panel gambar (layout null), dan menghasilkan PNG langsung dari memori.
 */
public class KanvasMarking extends JComponent {
    private final BufferedImage kanvas;
    private Image gambarDasar;
    private Point titikAkhir;
    private Color warna=Color.red;
    private float tebal=2f;
    // mode pintar saat mouse dilepas: garis lurus / elips otomatis, selain itu kurva halus
    private boolean haluskan=false;
    private java.util.List<Point> titikGoresan;
    private BufferedImage sebelumGoresan;
    // riwayat untuk Batal (Ctrl+Z); tiap entri = salinan kanvas ~2 MB, dibatasi
    private static final int MAKS_BATAL=15;
    private final java.util.ArrayDeque<BufferedImage> riwayat=new java.util.ArrayDeque<>();
    private Runnable saatRiwayatBerubah;

    public KanvasMarking(int lebar,int tinggi){
        kanvas=new BufferedImage(lebar,tinggi,BufferedImage.TYPE_INT_RGB);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        setBounds(0,0,lebar,tinggi);
        MouseAdapter ma=new MouseAdapter(){
            @Override
            public void mousePressed(MouseEvent e){
                titikAkhir=e.getPoint();
                sebelumGoresan=salinKanvas();
                simpanRiwayat(sebelumGoresan);
                titikGoresan=new java.util.ArrayList<>();
                titikGoresan.add(titikAkhir);
                gambarGaris(titikAkhir,titikAkhir);
            }
            @Override
            public void mouseDragged(MouseEvent e){
                Point p=e.getPoint();
                if(titikAkhir==null){
                    titikAkhir=p;
                }
                gambarGaris(titikAkhir,p);
                titikAkhir=p;
                if(titikGoresan!=null&&!p.equals(titikGoresan.get(titikGoresan.size()-1))){
                    titikGoresan.add(p);
                }
            }
            @Override
            public void mouseReleased(MouseEvent e){
                titikAkhir=null;
                if(haluskan&&titikGoresan!=null&&titikGoresan.size()>2&&sebelumGoresan!=null){
                    gambarGoresanPintar(titikGoresan);
                }
                titikGoresan=null;
                sebelumGoresan=null;
            }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
        bersihkan();
    }

    /** Pasang kanvas menutupi wadah (wadah harus layout null), ukuran = preferredSize wadah. */
    public static KanvasMarking pasang(JComponent wadah){
        KanvasMarking k=new KanvasMarking(wadah.getPreferredSize().width,wadah.getPreferredSize().height);
        wadah.add(k);
        return k;
    }

    public void setWarna(Color warna){
        this.warna=warna;
    }

    public void setTebal(float tebal){
        this.tebal=tebal;
    }

    /**
     * true = mode pintar saat mouse dilepas: goresan hampir lurus -> garis lurus, goresan melingkar
     * tertutup -> elips rapi, selain itu getaran tangan diredam lalu dihaluskan (Catmull-Rom, seperti smoothLine() lama).
     */
    public void setHaluskan(boolean haluskan){
        this.haluskan=haluskan;
    }

    /** Dipanggil tiap riwayat Batal berubah (mis. untuk enable/disable tombol Batal). */
    public void setSaatRiwayatBerubah(Runnable r){
        this.saatRiwayatBerubah=r;
    }

    public boolean bisaBatal(){
        return !riwayat.isEmpty();
    }

    /** Batalkan goresan / hapus terakhir. */
    public void batal(){
        if(riwayat.isEmpty()){
            return;
        }
        Graphics2D g=kanvas.createGraphics();
        g.drawImage(riwayat.pop(),0,0,null);
        g.dispose();
        repaint();
        kabariRiwayat();
    }

    /** Hapus semua coretan (bisa dibatalkan). */
    public void hapusCoretan(){
        simpanRiwayat(salinKanvas());
        bersihkan();
    }

    private void simpanRiwayat(BufferedImage salinan){
        riwayat.push(salinan);
        while(riwayat.size()>MAKS_BATAL){
            riwayat.removeLast();
        }
        kabariRiwayat();
    }

    private void kabariRiwayat(){
        if(saatRiwayatBerubah!=null){
            saatRiwayatBerubah.run();
        }
    }

    private BufferedImage salinKanvas(){
        BufferedImage s=new BufferedImage(kanvas.getWidth(),kanvas.getHeight(),BufferedImage.TYPE_INT_RGB);
        Graphics2D g=s.createGraphics();
        g.drawImage(kanvas,0,0,null);
        g.dispose();
        return s;
    }

    /** Jenis bentuk hasil pengenalan goresan (package-private untuk uji). */
    static final int BENTUK_KURVA=0, BENTUK_GARIS=1, BENTUK_ELIPS=2;

    /** Kenali goresan: garis lurus, elips tertutup, atau kurva bebas. */
    static int kenaliBentuk(java.util.List<Point> p){
        int n=p.size();
        Point a=p.get(0), b=p.get(n-1);
        double panjang=0;
        int minX=Integer.MAX_VALUE,minY=Integer.MAX_VALUE,maxX=Integer.MIN_VALUE,maxY=Integer.MIN_VALUE;
        for(int i=0;i<n;i++){
            Point q=p.get(i);
            if(i>0){
                panjang+=q.distance(p.get(i-1));
            }
            minX=Math.min(minX,q.x); maxX=Math.max(maxX,q.x);
            minY=Math.min(minY,q.y); maxY=Math.max(maxY,q.y);
        }
        double tali=a.distance(b);
        // garis lurus: semua titik dekat dengan garis awal-akhir
        if(tali>=25){
            double maksJarak=0;
            for(Point q:p){
                double d=Math.abs((b.x-a.x)*(a.y-q.y)-(a.x-q.x)*(b.y-a.y))/tali;
                maksJarak=Math.max(maksJarak,d);
            }
            if(maksJarak<=Math.max(6,0.06*tali)&&panjang<=tali*1.15){
                return BENTUK_GARIS;
            }
        }
        // elips: ujung bertemu, cukup besar, titik-titik dekat elips kotak batasnya
        double w=maxX-minX, h=maxY-minY;
        if(panjang>=90&&w>=25&&h>=25&&tali<=Math.max(30,0.2*panjang)){
            double cx=(minX+maxX)/2.0, cy=(minY+maxY)/2.0, rx=w/2.0, ry=h/2.0, galat=0;
            for(Point q:p){
                double r=Math.hypot((q.x-cx)/rx,(q.y-cy)/ry);
                galat+=Math.abs(r-1);
            }
            if(galat/n<=0.12){
                return BENTUK_ELIPS;
            }
        }
        return BENTUK_KURVA;
    }

    /** Peredam getaran tangan: titik disampel ulang tiap ~6 px lalu dirata-rata bergeser (ujung tetap). */
    static java.util.List<java.awt.geom.Point2D.Double> redamGetaran(java.util.List<Point> p){
        java.util.List<java.awt.geom.Point2D.Double> s=new java.util.ArrayList<>();
        s.add(new java.awt.geom.Point2D.Double(p.get(0).x,p.get(0).y));
        double sisa=0, jarak=6;
        for(int i=1;i<p.size();i++){
            double x0=p.get(i-1).x, y0=p.get(i-1).y, x1=p.get(i).x, y1=p.get(i).y;
            double seg=Math.hypot(x1-x0,y1-y0), pos=jarak-sisa;
            while(pos<=seg){
                s.add(new java.awt.geom.Point2D.Double(x0+(x1-x0)*pos/seg,y0+(y1-y0)*pos/seg));
                pos+=jarak;
            }
            sisa=seg-(pos-jarak);
        }
        Point akhir=p.get(p.size()-1);
        s.add(new java.awt.geom.Point2D.Double(akhir.x,akhir.y));
        for(int putaran=0;putaran<2;putaran++){
            java.util.List<java.awt.geom.Point2D.Double> t=new java.util.ArrayList<>(s);
            for(int i=1;i<s.size()-1;i++){
                int k=Math.min(2,Math.min(i,s.size()-1-i));
                double sx=0, sy=0;
                for(int j=i-k;j<=i+k;j++){
                    sx+=s.get(j).x; sy+=s.get(j).y;
                }
                t.set(i,new java.awt.geom.Point2D.Double(sx/(2*k+1),sy/(2*k+1)));
            }
            s=t;
        }
        return s;
    }

    /**
     * Ganti goresan kasar dengan bentuk rapi: kanvas dikembalikan ke keadaan sebelum goresan,
     * lalu digambar garis lurus / elips / kurva halus (Catmull-Rom, rumus sama dengan smoothLine() lama).
     */
    private void gambarGoresanPintar(java.util.List<Point> titik){
        Graphics2D g2=kanvas.createGraphics();
        g2.drawImage(sebelumGoresan,0,0,null);
        g2.setColor(warna);
        g2.setStroke(new BasicStroke(tebal,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        int bentuk=kenaliBentuk(titik);
        if(bentuk==BENTUK_GARIS){
            Point a=titik.get(0), b=titik.get(titik.size()-1);
            g2.drawLine(a.x,a.y,b.x,b.y);
        }else if(bentuk==BENTUK_ELIPS){
            int minX=Integer.MAX_VALUE,minY=Integer.MAX_VALUE,maxX=Integer.MIN_VALUE,maxY=Integer.MIN_VALUE;
            for(Point q:titik){
                minX=Math.min(minX,q.x); maxX=Math.max(maxX,q.x);
                minY=Math.min(minY,q.y); maxY=Math.max(maxY,q.y);
            }
            g2.draw(new java.awt.geom.Ellipse2D.Double(minX,minY,maxX-minX,maxY-minY));
        }else{
            // sudut tajam (panah, centang, X) dipertahankan: goresan dipecah di sudut, tiap bagian dikenali sendiri
            for(java.util.List<Point> bagian:pisahDiSudut(titik)){
                if(bagian.size()>=2&&kenaliBentuk(bagian)==BENTUK_GARIS){
                    Point a=bagian.get(0), b=bagian.get(bagian.size()-1);
                    g2.drawLine(a.x,a.y,b.x,b.y);
                }else if(bagian.size()>=2){
                    g2.draw(kurvaHalus(bagian));
                }
            }
        }
        g2.dispose();
        repaint();
    }

    /** Pecah goresan di sudut tajam (belokan > 70 derajat diukur ~15 px ke kiri-kanan); titik sudut ikut di kedua bagian. */
    static java.util.List<java.util.List<Point>> pisahDiSudut(java.util.List<Point> p){
        int n=p.size();
        double[] jarak=new double[n];
        for(int i=1;i<n;i++){
            jarak[i]=jarak[i-1]+p.get(i).distance(p.get(i-1));
        }
        final double JANGKAU=15;
        double[] belok=new double[n];
        for(int i=1;i<n-1;i++){
            int j=i, k=i;
            while(j>0&&jarak[i]-jarak[j]<JANGKAU){ j--; }
            while(k<n-1&&jarak[k]-jarak[i]<JANGKAU){ k++; }
            if(jarak[i]-jarak[j]<JANGKAU*0.8||jarak[k]-jarak[i]<JANGKAU*0.8){
                continue; // terlalu dekat ujung goresan
            }
            double ax=p.get(i).x-p.get(j).x, ay=p.get(i).y-p.get(j).y;
            double bx=p.get(k).x-p.get(i).x, by=p.get(k).y-p.get(i).y;
            double cos=(ax*bx+ay*by)/(Math.hypot(ax,ay)*Math.hypot(bx,by));
            belok[i]=Math.toDegrees(Math.acos(Math.max(-1,Math.min(1,cos))));
        }
        java.util.List<java.util.List<Point>> hasil=new java.util.ArrayList<>();
        int awal=0;
        for(int i=1;i<n-1;i++){
            if(belok[i]<=70){
                continue;
            }
            boolean puncak=true; // ambil belokan terbesar di sekitarnya saja
            for(int m=0;m<n&&puncak;m++){
                if(m!=i&&Math.abs(jarak[m]-jarak[i])<JANGKAU&&(belok[m]>belok[i]||(belok[m]==belok[i]&&m<i))){
                    puncak=false;
                }
            }
            if(puncak){
                hasil.add(new java.util.ArrayList<>(p.subList(awal,i+1)));
                awal=i;
            }
        }
        hasil.add(new java.util.ArrayList<>(p.subList(awal,n)));
        return hasil;
    }

    /** Kurva halus: getaran diredam lalu disambung Catmull-Rom (rumus sama dengan smoothLine() lama). */
    private static java.awt.geom.Path2D kurvaHalus(java.util.List<Point> titik){
        {
            java.util.List<java.awt.geom.Point2D.Double> p=redamGetaran(titik);
            java.awt.geom.Path2D path=new java.awt.geom.Path2D.Double();
            int n=p.size();
            path.moveTo(p.get(0).x,p.get(0).y);
            if(n<4){
                for(int i=1;i<n;i++){
                    path.lineTo(p.get(i).x,p.get(i).y);
                }
            }else{
                path.lineTo(p.get(1).x,p.get(1).y);
                for(int i=1;i<n-2;i++){
                    double x0=p.get(i-1).x, y0=p.get(i-1).y;
                    double x1=p.get(i).x,   y1=p.get(i).y;
                    double x2=p.get(i+1).x, y2=p.get(i+1).y;
                    double x3=p.get(i+2).x, y3=p.get(i+2).y;
                    for(double t=0.1;t<=1.0001;t+=0.1){
                        double t2=t*t, t3=t2*t;
                        double x=0.5*(2*x1+(-x0+x2)*t+(2*x0-5*x1+4*x2-x3)*t2+(-x0+3*x1-3*x2+x3)*t3);
                        double y=0.5*(2*y1+(-y0+y2)*t+(2*y0-5*y1+4*y2-y3)*t2+(-y0+3*y1-3*y2+y3)*t3);
                        path.lineTo(x,y);
                    }
                }
                path.lineTo(p.get(n-1).x,p.get(n-1).y);
            }
            return path;
        }
    }

    /** Ganti gambar dasar (null = putih) dan buang semua coretan. */
    public void setGambarDasar(Image img){
        gambarDasar=img;
        riwayat.clear(); // gambar baru: riwayat Batal dikosongkan
        bersihkan();
        kabariRiwayat();
    }

    /** Muat gambar dasar dari URL; false bila gagal (gambar lama tetap). */
    public boolean muatGambarDasar(String url){
        try {
            BufferedImage img=ImageIO.read(new URL(url.trim()));
            if(img!=null){
                setGambarDasar(img);
                return true;
            }
            System.out.println("Gambar marking tidak terbaca : "+url);
        } catch (IOException ex) {
            System.out.println("Gagal memuat gambar marking "+url+" : "+ex);
        }
        return false;
    }

    /** Buang coretan, kembali ke gambar dasar (direntang seperti BACKGROUND_IMAGE_STRECT). */
    public final void bersihkan(){
        Graphics2D g2=kanvas.createGraphics();
        g2.setColor(Color.WHITE);
        g2.fillRect(0,0,kanvas.getWidth(),kanvas.getHeight());
        if(gambarDasar!=null){
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(gambarDasar,0,0,kanvas.getWidth(),kanvas.getHeight(),null);
        }
        g2.dispose();
        repaint();
    }

    private void gambarGaris(Point a,Point b){
        Graphics2D g2=kanvas.createGraphics();
        g2.setColor(warna);
        g2.setStroke(new BasicStroke(tebal,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g2.drawLine(a.x,a.y,b.x,b.y);
        g2.dispose();
        int r=(int)Math.ceil(tebal)+2;
        repaint(Math.min(a.x,b.x)-r,Math.min(a.y,b.y)-r,Math.abs(a.x-b.x)+2*r,Math.abs(a.y-b.y)+2*r);
    }

    @Override
    protected void paintComponent(Graphics g){
        g.drawImage(kanvas,0,0,getWidth(),getHeight(),null);
    }

    public byte[] kePNG() throws IOException {
        ByteArrayOutputStream bos=new ByteArrayOutputStream();
        ImageIO.write(kanvas,"png",bos);
        return bos.toByteArray();
    }

    /**
     * Simpan PNG kanvas ke webapps imagefreehand/upload.php?doc=docpath.
     * Menampilkan pesan dan mengembalikan false bila gagal (pemanggil jangan menulis DB).
     */
    public boolean unggah(Component induk,String namaFile,String docpath){
        try{
            byte[] data=kePNG();
            HttpClient httpClient = new DefaultHttpClient();
            HttpPost postRequest = new HttpPost("http://"+koneksiDB.HOSTHYBRIDWEB()+":"+koneksiDB.PORTWEB()+"/"+koneksiDB.HYBRIDWEB()+"/imagefreehand/upload.php?doc="+docpath);
            MultipartEntity reqEntity = new MultipartEntity(HttpMultipartMode.BROWSER_COMPATIBLE);
            reqEntity.addPart("file", new ByteArrayBody(data, namaFile));
            postRequest.setEntity(reqEntity);
            HttpResponse response=httpClient.execute(postRequest);
            int status=response.getStatusLine().getStatusCode();
            EntityUtils.consumeQuietly(response.getEntity());
            if(status!=200){
                JOptionPane.showMessageDialog(induk,"Gagal mengunggah gambar marking, HTTP "+status);
                return false;
            }
            return true;
        }catch (Exception e){
            System.out.println("Upload error "+e);
            JOptionPane.showMessageDialog(induk,"Gagal mengunggah gambar marking : "+e.getMessage());
            return false;
        }
    }
}
