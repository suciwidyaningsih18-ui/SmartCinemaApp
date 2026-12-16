package smartcinemaapp;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class Tiket implements Serializable {
    private static final long serialVersionUID = 1L;

    private String namaPemesan;
    private String judulFilm;
    private double hargaDasar;

    // MODUL 14:
    private LocalDate tanggalTayang;
    private String jamTayang;
    private String catatan;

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

    public String getNamaPemesan() { return namaPemesan; }
    public String getJudulFilm() { return judulFilm; }
    public double getHargaDasar() { return hargaDasar; }

    // MODUL 14
    public void setNamaPemesan(String namaPemesan) { this.namaPemesan = namaPemesan; }

    public LocalDate getTanggalTayang() { return tanggalTayang; }
    public void setTanggalTayang(LocalDate tanggalTayang) { this.tanggalTayang = tanggalTayang; }

    public String getJamTayang() { return jamTayang; }
    public void setJamTayang(String jamTayang) { this.jamTayang = jamTayang; }

    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }

    public void tampilkanInfo() {
        System.out.printf("Pemesan: %-12s | Film: %-15s | Harga Dasar: Rp%.2f\n",
                namaPemesan, judulFilm, hargaDasar);
    }

    // MODUL 13/14
    public String getInfoTeks() {
        String jenis = getClass().getSimpleName().replace("Tiket", "").toUpperCase();
        String teks = String.format("[%s] %s | Film: %s | Total: Rp%,.0f",
                jenis, namaPemesan, judulFilm, hitungTotalHarga());
        if (tanggalTayang != null) {
            teks += " | Tayang: " + tanggalTayang;
            if (jamTayang != null && !jamTayang.isBlank()) {
                teks += " " + jamTayang;
            }
        }
        if (catatan != null && !catatan.isBlank()) {
            teks += " | Catatan: " + catatan;
        }
        return teks;
    }

    @Override
    public String toString() {
        return getInfoTeks();
    }

    public abstract double hitungTotalHarga();
    public abstract void cetakStrukSpesifik();
}