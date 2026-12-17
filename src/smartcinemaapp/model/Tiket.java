package smartcinemaapp.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Entitas dasar tiket bioskop. Murni data dan aturan objek (tanpa JavaFX).
 * Wajib Serializable agar dapat disimpan ke data_cinema.dat.
 */
public abstract class Tiket implements Serializable {
    private static final long serialVersionUID = 1L;

    private String namaPemesan;
    private String judulFilm;
    private double hargaDasar;

    // Atribut Modul 14 (bernilai null jika data berasal dari file lama)
    private LocalDate tanggalTayang;
    private String jamTayang;
    private String catatan;

    public static int totalTiketDibuat = 0;

    /**
     * @param namaPemesan nama pemesan (3-30 huruf)
     * @param judulFilm   judul film (tidak kosong)
     * @param hargaDasar  harga dasar dalam rentang yang diizinkan
     * @throws IllegalArgumentException jika salah satu aturan validasi dilanggar
     */
    public Tiket(String namaPemesan, String judulFilm, double hargaDasar) {
        Validasi.validasiNama(namaPemesan);
        Validasi.validasiJudul(judulFilm);
        Validasi.validasiHarga(hargaDasar);
        this.namaPemesan = namaPemesan.trim();
        this.judulFilm = judulFilm.trim();
        this.hargaDasar = hargaDasar;
        totalTiketDibuat++;
    }

    public String getNamaPemesan() { return namaPemesan; }
    public String getJudulFilm() { return judulFilm; }
    public double getHargaDasar() { return hargaDasar; }

    /**
     * @param namaPemesan nama baru
     * @throws IllegalArgumentException jika nama tidak valid
     */
    public void setNamaPemesan(String namaPemesan) {
        Validasi.validasiNama(namaPemesan);
        this.namaPemesan = namaPemesan.trim();
    }

    public LocalDate getTanggalTayang() { return tanggalTayang; }

    /**
     * @param tanggalTayang tanggal tayang (tidak boleh null atau lampau)
     * @throws IllegalArgumentException jika tanggal tidak valid
     */
    public void setTanggalTayang(LocalDate tanggalTayang) {
        Validasi.validasiTanggalTayang(tanggalTayang);
        this.tanggalTayang = tanggalTayang;
    }

    public String getJamTayang() { return jamTayang; }
    public void setJamTayang(String jamTayang) { this.jamTayang = jamTayang; }

    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }

    public void tampilkanInfo() {
        System.out.printf("Pemesan: %-12s | Film: %-15s | Harga Dasar: Rp%.2f\n",
                namaPemesan, judulFilm, hargaDasar);
    }

    /**
     * @return ringkasan tiket dalam bentuk String, aman jika tanggal/jam/catatan kosong
     */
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