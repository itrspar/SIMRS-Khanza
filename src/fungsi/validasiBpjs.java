/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fungsi;

import javax.swing.JOptionPane;

/**
 *
 * @author it_rs
 */
public final class validasiBpjs {
    private sekuel sek=new sekuel();

    public String cekDokter(String kodeDokter){
        String kodeDpjp = sek.cariIsi("select kd_dokter_bpjs from maping_dokter_dpjpvclaim where kd_dokter='"+kodeDokter+"'");
        if(kodeDpjp.equals("")){
            JOptionPane.showMessageDialog(null,"Dokter yang dipilih belum termaping, silahkan maping terlebih dahulu!");
        }
        
        return kodeDpjp;
    }
    
    public String cekPoli(String kodePoli){
        String kodePoliBpjs = sek.cariIsi("select kd_poli_bpjs from maping_poli_bpjs where kd_poli_rs='"+kodePoli+"'");
        if(kodePoliBpjs.equals("")){
            JOptionPane.showMessageDialog(null,"Poli yang dipilih belum termaping, silahkan maping terlebih dahulu!");
        }
        
        return kodePoliBpjs;
    }
    
    public String cekTujuanKunjungan(Integer kodeKunjungan){
        String kunjungan = "";
        switch(kodeKunjungan){
            case 0:
                kunjungan = "Normal";
                break;
            case 1:
                kunjungan = "Prosedur";
                break;
            case 2:
                kunjungan = "Konsul Dokter";
                break;
            default:
                break;
        }
        return kunjungan;
    }
    
    public String cekJenisKunjungan(Integer kodeKunjungan){
        String kunjungan = "";
        switch(kodeKunjungan){
            case 1:
                kunjungan = "Ralan";
                break;
            case 2:
                kunjungan = "Ranap";
                break;
            default:
                break;
        }
        return kunjungan;
    }
    
    public String cekJenisKunjungan2(Integer kodeKunjungan){
        String kunjungan = "";
        switch(kodeKunjungan){
            case 1:
                kunjungan = "Rujukan FKTP";
                break;
            case 2:
                kunjungan = "Rujukan Internal";
                break;
            case 3:
                kunjungan = "Kontrol";
                break;
            case 4:
                kunjungan = "Rujukan Antar RS";
                break;
            default:
                break;
        }
        return kodeKunjungan.toString()+". "+kunjungan;
    }
    
}
