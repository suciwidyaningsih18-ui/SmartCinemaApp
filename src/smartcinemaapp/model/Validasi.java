package smartcinemaapp.model;

import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Kumpulan aturan validasi domain SmartCinema (Single Source of Truth).
 * Semua method melempar {@link IllegalArgumentException} berisi pesan yang siap
 * ditampilkan ke pengguna, sehingga Controller cukup menangkap dan menampilkannya.
 */
public final class Validasi {

    public static final int NAMA_MINIMAL = 3;
    public static final int NAMA_MAKSIMAL = 30;
    public static final double HARGA_MINIMAL = 10_000;
    public static final double HARGA_MAKSIMAL = 500_000;
    public static final int PANJANG_NPM = 10;

    private static final Pattern POLA_NAMA =
            Pattern.compile("[A-Za-z ]{" + NAMA_MINIMAL + "," + NAMA_MAKSIMAL + "}");
    private static final Pattern POLA_NPM = Pattern.compile("\\d{" + PANJANG_NPM + "}");

    private Validasi() {
    }

    /**
     * Memastikan teks tidak kosong.
     *
     * @param nilai     teks yang diperiksa
     * @param namaField nama kolom untuk pesan error
     * @throws IllegalArgumentException jika teks null atau kosong
     */
    public static void wajibIsi(String nilai, String namaField) {
        if (nilai == null || nilai.isBlank()) {
            throw new IllegalArgumentException(namaField + " wajib diisi.");
        }
    }

    /**
     * Memvalidasi nama orang (pemesan atau anggota): 3-30 huruf, tanpa angka atau simbol.
     *
     * @param nama nama yang diperiksa
     * @throws IllegalArgumentException jika kosong atau formatnya salah
     */
    public static void validasiNama(String nama) {
        wajibIsi(nama, "Nama");
        if (!POLA_NAMA.matcher(nama.trim()).matches()) {
            throw new IllegalArgumentException("Nama " + NAMA_MINIMAL + "-" + NAMA_MAKSIMAL
                    + " huruf, tanpa angka atau simbol.");
        }
    }

    /**
     * @param judul judul film
     * @throws IllegalArgumentException jika kosong
     */
    public static void validasiJudul(String judul) {
        wajibIsi(judul, "Judul film");
    }

    /**
     * Memvalidasi harga dasar tiket.
     *
     * @param harga harga dasar
     * @throws IllegalArgumentException jika bukan angka valid atau di luar rentang
     */
    public static void validasiHarga(double harga) {
        if (Double.isNaN(harga) || harga < HARGA_MINIMAL || harga > HARGA_MAKSIMAL) {
            throw new IllegalArgumentException(String.format(
                    "Harga harus antara Rp%,.0f dan Rp%,.0f.", HARGA_MINIMAL, HARGA_MAKSIMAL));
        }
    }

    /**
     * Memvalidasi tanggal tayang untuk pemesanan baru.
     *
     * @param tanggal tanggal tayang
     * @throws IllegalArgumentException jika null atau sudah lewat
     */
    public static void validasiTanggalTayang(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal tayang wajib dipilih.");
        }
        if (tanggal.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Tanggal tayang tidak boleh sudah lewat.");
        }
    }

    /**
     * @param npm NPM/ID anggota
     * @throws IllegalArgumentException jika kosong atau bukan tepat 10 digit angka
     */
    public static void validasiNpm(String npm) {
        wajibIsi(npm, "NPM");
        if (!POLA_NPM.matcher(npm.trim()).matches()) {
            throw new IllegalArgumentException("NPM harus terdiri dari tepat "
                    + PANJANG_NPM + " digit angka.");
        }
    }
}