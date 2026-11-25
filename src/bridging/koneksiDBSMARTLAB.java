/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package bridging;

import AESsecurity.EnkripsiAES;
import com.mysql.cj.jdbc.MysqlDataSource;
import java.io.FileInputStream;
import java.sql.Connection;
import java.util.Properties;
import javax.swing.JOptionPane;

/**
 *
 * @author khanzasoft
 */
public class koneksiDBSMARTLAB {
    private static Connection connection=null;
    private static final Properties prop = new Properties();  
    private static final MysqlDataSource dataSource=new MysqlDataSource();
    
    public koneksiDBSMARTLAB(){} 
    public static Connection condb(){ 
        if(connection == null){
            try{
                prop.putAll(fungsi.koneksiDB.setting());
                dataSource.setURL("jdbc:mysql://"+EnkripsiAES.decrypt(prop.getProperty("HOSTSMARTLAB"))+":"+EnkripsiAES.decrypt(prop.getProperty("PORTSMARTLAB"))+"/"+EnkripsiAES.decrypt(prop.getProperty("DATABASESMARTLAB"))+"?zeroDateTimeBehavior=convertToNull&autoReconnect=true&useCompression=true");
                dataSource.setUser(EnkripsiAES.decrypt(prop.getProperty("USERSMARTLAB")));
                dataSource.setPassword(EnkripsiAES.decrypt(prop.getProperty("PASSMARTLAB")));
                dataSource.setCachePrepStmts(true);
                dataSource.setUseCompression(true);
                dataSource.setUseLocalSessionState(true);
                dataSource.setUseLocalTransactionState(true);
                connection=fungsi.KompatDriver.bungkus(dataSource.getConnection());       
                System.out.println("  Koneksi Berhasil. Menyambungkan ke database bridging SMARTLAB...!!!");
            }catch(Exception e){
                JOptionPane.showMessageDialog(null,"Koneksi ke server bridging SMARTLAB terputus : "+e);
            }
        }
        return connection;        
    }
    
}
