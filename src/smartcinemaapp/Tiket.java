package smartcinemaapp;

import java.io.Serializable;

public abstract class Tiket implements Serializable {
    private static final long serialVersionUID = 1L;

    private String namaPemesan;
    private String judulFilm;
    private double hargaDasar;

    public static int totalTiketDibuat = 0;

    public Tiket(String namaPemesan, String judulFilm, double hargaDasar) throws Exception {
        if (hargaDasar <= 0) {
            throw new Exception("Harga dasar tidak boleh nol atau negatif!");
        }
        this.namaPemesan = namaPemesan;
        this.judulFilm = judulFilm;
        this.hargaDasar = hargaDasar;
        totalTiketDibuat++; 
    }
    
    public String getNamaPemesan() {
        return namaPemesan;
    }
    
    public String getJudulFilm() {
        return judulFilm;
    }
    
    public double getHargaDasar() {
        return hargaDasar;
    }
    
    public void tampilkanInfo() {
        System.out.printf("Pemesan: %-12s | Film: %-15s | Harga Dasar: Rp%.2f\n", namaPemesan, judulFilm, hargaDasar);
    }
        //MODUL 13: 
    public String getInfoTeks() {
        String jenis = getClass().getSimpleName().replace("Tiket", "").toUpperCase();
        return String.format("[%s] %s | Film: %s | Total: Rp%,.0f",
                jenis, namaPemesan, judulFilm, hitungTotalHarga());
    }
     
    public abstract double hitungTotalHarga();
    public abstract void cetakStrukSpesifik();
}