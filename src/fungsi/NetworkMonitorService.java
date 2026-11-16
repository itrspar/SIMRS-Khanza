package fungsi;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.net.InetAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class NetworkMonitorService {
    
    private static String SERVER_IP;
    private static String DB_HOST;
    private static String DB_PORT;
    private static String DNS_IP;
    
    private JLabel lblInternet;
    private JLabel lblServer;
    private Timer timer;
    private ExecutorService executorService;
    
    // Caching untuk mengurangi beban
    private boolean lastInternetStatus = false;
    private boolean lastServerStatus = false;
    // [juli] penanda pengecekan pertama: tanpa ini, kalau hasil cek PERTAMA kebetulan
    // sama dengan nilai awal (false), ikon lblInternetStatus/lblServerStatus tidak pernah
    // dipasang sama sekali karena updateInternetStatus/updateServerStatus mengira "tidak berubah"
    private boolean internetIconTerpasang = false;
    private boolean serverIconTerpasang = false;
    private long lastInternetCheck = 0;
    private long lastServerCheck = 0;
    private static final long CACHE_VALIDITY = 3000; // 3 detik cache
    
    private final Color COLOR_CONNECTED = new Color(76, 175, 80);
    private final Color COLOR_DISCONNECTED = new Color(244, 67, 54);
    
    // Path icon menggunakan resource path
    private final String ICON_INTERNET_CONNECTED = "/picture/worldwide.png";
    private final String ICON_INTERNET_DISCONNECTED = "/picture/no-internet.png";
    private final String ICON_SERVER_CONNECTED = "/picture/server.png";
    private final String ICON_SERVER_DISCONNECTED = "/picture/server-down.png";
    
    // Icon cache untuk mengurangi I/O
    private ImageIcon cachedInternetConnected;
    private ImageIcon cachedInternetDisconnected;
    private ImageIcon cachedServerConnected;
    private ImageIcon cachedServerDisconnected;
    
    // Timeout yang lebih pendek untuk responsivitas
    private static final int PING_TIMEOUT = 2000; // 2 detik
    private static final int DB_CONNECT_TIMEOUT = 2000; // 2 detik
    
    // Interval monitoring yang direkomendasikan
    public static final int RECOMMENDED_INTERVAL = 10000; // 10 detik
    
    public NetworkMonitorService(JLabel lblInternet, JLabel lblServer) {
        this.lblInternet = lblInternet;
        this.lblServer = lblServer;
        this.executorService = Executors.newFixedThreadPool(2); // Batasi thread pool
        
        setupLabel(lblInternet);
        setupLabel(lblServer);
        loadConfiguration();
        preloadIcons(); // Preload icon untuk performa
    }
    
    private void loadConfiguration() {
        try {
            SERVER_IP = koneksiDB.HOST();
            DB_HOST = SERVER_IP;
            DB_PORT = koneksiDB.PORT();
            DNS_IP = koneksiDB.IPDNS();
            
            if (SERVER_IP == null || SERVER_IP.trim().isEmpty()) {
                throw new IllegalStateException("HOST tidak ditemukan atau kosong di database.xml");
            }
            
            if (DB_PORT == null || DB_PORT.trim().isEmpty()) {
                throw new IllegalStateException("PORT tidak ditemukan atau kosong di database.xml");
            }
            
            if (DNS_IP == null || DNS_IP.trim().isEmpty()) {
                throw new IllegalStateException("IPDNS tidak ditemukan atau kosong di database.xml");
            }
            
        } catch (Exception e) {
            throw new RuntimeException("Konfigurasi database tidak valid. Periksa file database.xml", e);
        }
    }
    
    public void reloadConfiguration() {
        loadConfiguration();
        checkAllConnections();
    }
    
    private void setupLabel(JLabel lbl) {
        // Sesuaikan dengan setting label dari NetBeans
        lbl.setFont(new java.awt.Font("Tahoma", 0, 11));
        lbl.setForeground(new java.awt.Color(50, 50, 50));
        lbl.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        lbl.setOpaque(false); // Transparan, tidak ada background color
        lbl.setBorder(null); // Tanpa border
    }
    
    private void preloadIcons() {
        try {
            // Load icon dengan ukuran 23x23 sesuai preferredSize label (25x23)
            cachedInternetConnected = createResizedIcon(ICON_INTERNET_CONNECTED, 23, 23);
            cachedInternetDisconnected = createResizedIcon(ICON_INTERNET_DISCONNECTED, 23, 23);
            cachedServerConnected = createResizedIcon(ICON_SERVER_CONNECTED, 23, 23);
            cachedServerDisconnected = createResizedIcon(ICON_SERVER_DISCONNECTED, 23, 23);
        } catch (Exception e) {
            System.err.println("Warning: Tidak dapat memuat icon: " + e.getMessage());
        }
    }
    
    private ImageIcon createResizedIcon(String resourcePath, int width, int height) {
        try {
            ImageIcon originalIcon = new ImageIcon(getClass().getResource(resourcePath));
            Image img = originalIcon.getImage();
            // Gunakan SCALE_SMOOTH untuk hasil terbaik tanpa efek gray
            Image resizedImg = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(resizedImg);
        } catch (Exception e) {
            System.err.println("Error loading icon: " + resourcePath);
            return null;
        }
    }
    
    /**
     * Memulai monitoring dengan interval yang direkomendasikan (10 detik)
     * Interval ini aman dan tidak membebani jaringan
     */
    public void startMonitoring() {
        startMonitoring(RECOMMENDED_INTERVAL);
    }
    
    /**
     * Memulai monitoring dengan interval custom
     * PERINGATAN: Interval terlalu pendek (<5 detik) dapat membebani jaringan
     * 
     * @param intervalMillis Interval dalam milidetik (minimum 5000ms / 5 detik direkomendasikan)
     */
    public void startMonitoring(int intervalMillis) {
        if (intervalMillis < 5000) {
            System.err.println("WARNING: Interval terlalu pendek dapat membebani jaringan!");
            System.err.println("Menggunakan interval minimum 5 detik untuk keamanan");
            intervalMillis = 5000;
        }
        
        checkAllConnections();
        timer = new Timer(intervalMillis, e -> checkAllConnections());
        timer.setCoalesce(true); // Hindari penumpukan event
        timer.start();
    }
    
    public void stopMonitoring() {
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
    
    public void checkNow() {
        checkAllConnections();
    }
    
    private void checkAllConnections() {
        // Cek apakah executor masih aktif
        if (executorService.isShutdown()) {
            return;
        }
        
        // Submit tasks dengan timeout protection
        Future<?> internetTask = executorService.submit(() -> {
            try {
                boolean internetStatus = checkInternet();
                SwingUtilities.invokeLater(() -> updateInternetStatus(internetStatus));
            } catch (Exception e) {
                System.err.println("Error checking internet: " + e.getMessage());
            }
        });
        
        Future<?> serverTask = executorService.submit(() -> {
            try {
                boolean networkStatus = checkServer();
                boolean dbStatus = checkDatabaseService();
                boolean serverStatus = networkStatus && dbStatus;
                String statusMessage = getServerStatusMessage(networkStatus, dbStatus);
                SwingUtilities.invokeLater(() -> updateServerStatus(serverStatus, statusMessage));
            } catch (Exception e) {
                System.err.println("Error checking server: " + e.getMessage());
            }
        });
    }
    
    private String getServerStatusMessage(boolean network, boolean database) {
        if (network && database) {
            return "SERVER TERHUBUNG";
        } else if (!network && !database) {
            return "SERVER TERPUTUS";
        } else if (!network) {
            return "SERVER TERPUTUS (LAN)";
        } else {
            return "SERVER TERPUTUS (DB)";
        }
    }
    
    private void updateInternetStatus(boolean status) {
        // [juli] Update jika status berubah, ATAU ini pengecekan pertama (mengurangi repaint,
        // tapi ikon tetap dipasang sekali di awal walau hasil cek pertama = false)
        if (!internetIconTerpasang || status != lastInternetStatus) {
            // Set icon saja tanpa text
            ImageIcon icon = status ? cachedInternetConnected : cachedInternetDisconnected;
            if (icon != null) {
                lblInternet.setIcon(icon);
                // Set disabled icon sama dengan icon normal (hilangkan efek gray)
                lblInternet.setDisabledIcon(icon);
            }

            // Set tooltip untuk info detail (tidak mengganggu)
            lblInternet.setToolTipText(status ? "Internet Terhubung" : "Internet Terputus");

            lastInternetStatus = status;
            internetIconTerpasang = true;
        }
    }

    private void updateServerStatus(boolean status, String message) {
        // [juli] Update jika status berubah, ATAU ini pengecekan pertama (lihat updateInternetStatus)
        if (!serverIconTerpasang || status != lastServerStatus) {
            // Set icon saja tanpa text
            ImageIcon icon = status ? cachedServerConnected : cachedServerDisconnected;
            if (icon != null) {
                lblServer.setIcon(icon);
                // Set disabled icon sama dengan icon normal (hilangkan efek gray)
                lblServer.setDisabledIcon(icon);
            }

            // Set tooltip untuk info detail (tidak mengganggu)
            lblServer.setToolTipText(message);

            lastServerStatus = status;
            serverIconTerpasang = true;
        }
    }
    
    /**
     * [juli] Cek koneksi internet lewat sambungan TCP ke port DNS (53), BUKAN ping (ICMP).
     * Dulu pakai InetAddress.isReachable() (ping) -> banyak jaringan/router memblokir ping
     * keluar walau browsing normal (port 80/443) tetap jalan, sehingga selalu dilaporkan
     * "terputus" walau internet sebenarnya sehat. Port 53 dipilih karena DNS_IP memang
     * server DNS (mis. 8.8.8.8), yang hampir selalu melayani DNS-over-TCP di port itu.
     */
    private boolean checkInternet() {
        try {
            // Gunakan cache jika masih valid
            long now = System.currentTimeMillis();
            if (now - lastInternetCheck < CACHE_VALIDITY) {
                return lastInternetStatus;
            }

            boolean result = bisaKonekTcp(DNS_IP, 53, PING_TIMEOUT);

            lastInternetCheck = now;
            return result;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * [juli] Cek jaringan ke server lewat sambungan TCP ke DB_PORT, BUKAN ping (ICMP).
     * Alasan sama seperti checkInternet(): Windows Firewall di server SECARA DEFAULT
     * memblokir ping masuk, jadi isReachable() lama bisa melaporkan "SERVER TERPUTUS (LAN)"
     * palsu walau server & jaringan sebenarnya normal.
     * "Connection refused" (paket sampai ke server, port itu saja yang tertutup) tetap
     * dihitung terhubung -- itu justru bukti jaringan ke server baik-baik saja.
     */
    private boolean checkServer() {
        try {
            return bisaKonekTcp(SERVER_IP, Integer.parseInt(DB_PORT), PING_TIMEOUT);
        } catch (Exception e) {
            return false;
        }
    }

    /** true jika port terbuka, ATAU ditolak aktif (connection refused = jaringan ke host tetap OK). */
    private boolean bisaKonekTcp(String host, int port, int timeoutMs) {
        try (java.net.Socket s = new java.net.Socket()) {
            s.connect(new java.net.InetSocketAddress(host, port), timeoutMs);
            return true;
        } catch (java.net.ConnectException ce) {
            return true; // ditolak aktif -> jalur jaringan ke host tetap tersambung
        } catch (Exception e) {
            return false; // timeout / tidak ada rute -> jaringan benar-benar terputus
        }
    }
    
    /**
     * Cek database service dengan TCP connection
     * Lebih akurat tapi sedikit lebih berat dari ping
     */
    private boolean checkDatabaseService() {
        java.net.Socket socket = null;
        try {
            // Gunakan cache jika masih valid
            long now = System.currentTimeMillis();
            if (now - lastServerCheck < CACHE_VALIDITY) {
                return lastServerStatus;
            }
            
            socket = new java.net.Socket();
            socket.connect(
                new java.net.InetSocketAddress(DB_HOST, Integer.parseInt(DB_PORT)), 
                DB_CONNECT_TIMEOUT
            );
            
            lastServerCheck = now;
            return true;
        } catch (IOException | NumberFormatException e) {
            return false;
        } finally {
            if (socket != null) {
                try {
                    socket.close();
                } catch (IOException e) {
                    // Ignore
                }
            }
        }
    }
    
    // Getter methods dengan cache
    public boolean isInternetConnected() {
        return checkInternet();
    }
    
    public boolean isServerConnected() {
        return checkServer() && checkDatabaseService();
    }
    
    public boolean isDatabaseServiceActive() {
        return checkDatabaseService();
    }
    
    public boolean isMonitoring() {
        return timer != null && timer.isRunning();
    }
    
    public String getCurrentHost() {
        return SERVER_IP;
    }
    
    public String getCurrentPort() {
        return DB_PORT;
    }
    
    public String getCurrentDNS() {
        return DNS_IP;
    }
    
    /**
     * Mendapatkan interval monitoring saat ini dalam milidetik
     */
    public int getCurrentInterval() {
        return timer != null ? timer.getDelay() : 0;
    }
    
    /**
     * Mengubah interval monitoring tanpa restart
     */
    public void setMonitoringInterval(int intervalMillis) {
        if (intervalMillis < 5000) {
            System.err.println("WARNING: Interval minimum adalah 5 detik");
            intervalMillis = 5000;
        }
        
        if (timer != null && timer.isRunning()) {
            timer.stop();
            timer.setDelay(intervalMillis);
            timer.start();
        }
    }
}