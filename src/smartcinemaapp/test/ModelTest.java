package smartcinemaapp.test;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import smartcinemaapp.model.Bioskop;
import smartcinemaapp.model.LogTransaksi;
import smartcinemaapp.model.Tiket;
import smartcinemaapp.model.TiketReguler;
import smartcinemaapp.model.TiketTidakDitemukanException;
import smartcinemaapp.model.TiketVIP;



public class ModelTest {

    private static final String FILE_UJI_DATA = "test_data_cinema.dat";
    private static final String FILE_UJI_LOG = "test_log.txt";
    private static int lulus = 0;
    private static int gagal = 0;

    private static void lapor(boolean lolos, String kode, String pesan) {
        if (lolos) {
            lulus++;
            System.out.println("[PASS] " + kode + ": " + pesan);
        } else {
            gagal++;
            System.out.println("[FAIL] " + kode + ": " + pesan);
        }
    }

    public static void main(String[] args) {
        boolean asersiAktif = false;
        assert asersiAktif = true;
        if (!asersiAktif) {
            System.out.println("[PERINGATAN] Assertion nonaktif. Tambahkan VM Options: -ea");
        }
        System.out.println("=== MENJALANKAN UNIT & INTEGRATION TEST SMARTCINEMA ===");

        tc01TiketValid();
        tc02HargaDiLuarRentang();
        tc03NamaBerisiAngka();
        tc04TanggalLampau();
        tc05DaftarReadOnly();
        tc06TiketDuplikat();
        tc07Anggota();
        tc08CariTiket();
        tc09SimpanDanMuat();
        tc10LogTransaksi();

        System.out.println("=== HASIL: " + lulus + " PASS, " + gagal + " FAIL ===");
        new File(FILE_UJI_DATA).delete();
        new File(FILE_UJI_LOG).delete();
    }

   
    private static void tc01TiketValid() {
        try {
            Tiket t = new TiketVIP("Eko", "Barbie", 65000, "Soda");
            assert "Eko".equals(t.getNamaPemesan()) : "Nama pemesan tidak sesuai";
            assert t.hitungTotalHarga() > 0 : "Total harga harus positif";
            lapor(true, "TC-01", "Pembuatan TiketVIP valid.");
        } catch (Throwable e) {
            lapor(false, "TC-01", String.valueOf(e.getMessage()));
        }
    }

 
    private static void tc02HargaDiLuarRentang() {
        try {
            new TiketReguler("Eko", "Barbie", 5000, "A1");
            lapor(false, "TC-02", "Seharusnya melempar IllegalArgumentException.");
        } catch (IllegalArgumentException e) {
            lapor(true, "TC-02", "Harga di luar rentang ditolak -> " + e.getMessage());
        } catch (Exception e) {
            lapor(false, "TC-02", "Jenis exception salah: " + e);
        }
    }

   
    private static void tc03NamaBerisiAngka() {
        try {
            new TiketReguler("Eko123", "Barbie", 65000, "A1");
            lapor(false, "TC-03", "Seharusnya menolak nama berisi angka.");
        } catch (IllegalArgumentException e) {
            lapor(true, "TC-03", "Nama berisi angka ditolak -> " + e.getMessage());
        } catch (Exception e) {
            lapor(false, "TC-03", "Jenis exception salah: " + e);
        }
    }


    private static void tc04TanggalLampau() {
        try {
            Tiket t = new TiketReguler("Eko", "Barbie", 65000, "A1");
            t.setTanggalTayang(LocalDate.now().minusDays(1));
            lapor(false, "TC-04", "Seharusnya menolak tanggal lampau.");
        } catch (IllegalArgumentException e) {
            lapor(true, "TC-04", "Tanggal lampau ditolak -> " + e.getMessage());
        } catch (Exception e) {
            lapor(false, "TC-04", "Jenis exception salah: " + e);
        }
    }


    private static void tc05DaftarReadOnly() {
        try {
            Bioskop model = new Bioskop(FILE_UJI_DATA);
            model.tambahTiket(new TiketReguler("Eko", "Barbie", 65000, "A1"));
            assert model.getJumlahTiket() == 1 : "Jumlah tiket seharusnya 1";
            List<Tiket> readOnly = model.getDaftarTiket();
            readOnly.clear();
            lapor(false, "TC-05", "Seharusnya melempar UnsupportedOperationException.");
        } catch (UnsupportedOperationException e) {
            lapor(true, "TC-05", "getDaftarTiket() read-only (unmodifiableList).");
        } catch (Throwable e) {
            lapor(false, "TC-05", String.valueOf(e));
        }
    }

   
    private static void tc06TiketDuplikat() {
        try {
            Bioskop model = new Bioskop(FILE_UJI_DATA);
            LocalDate besok = LocalDate.now().plusDays(1);
            Tiket pertama = new TiketReguler("Eko", "Barbie", 65000, "A1");
            pertama.setTanggalTayang(besok);
            model.tambahTiket(pertama);
            Tiket kedua = new TiketReguler("eko", "BARBIE", 65000, "A2");
            kedua.setTanggalTayang(besok);
            model.tambahTiket(kedua);
            lapor(false, "TC-06", "Seharusnya menolak tiket duplikat.");
        } catch (IllegalArgumentException e) {
            lapor(true, "TC-06", "Tiket duplikat ditolak -> " + e.getMessage());
        } catch (Exception e) {
            lapor(false, "TC-06", "Jenis exception salah: " + e);
        }
    }

   
    private static void tc07Anggota() {
        Bioskop model = new Bioskop(FILE_UJI_DATA);
        try {
            model.tambahAnggota("2517053007", "Suci");
            assert model.getJumlahAnggota() == 1 : "Jumlah anggota seharusnya 1";
        } catch (Throwable e) {
            lapor(false, "TC-07a", String.valueOf(e));
            return;
        }
        lapor(true, "TC-07a", "Anggota valid berhasil ditambahkan.");
        try {
            model.tambahAnggota("123", "Budi");
            lapor(false, "TC-07b", "Seharusnya menolak NPM bukan 10 digit.");
        } catch (IllegalArgumentException e) {
            lapor(true, "TC-07b", "NPM tidak valid ditolak -> " + e.getMessage());
        }
        try {
            model.tambahAnggota("2517053007", "Budi");
            lapor(false, "TC-07c", "Seharusnya menolak NPM duplikat.");
        } catch (IllegalArgumentException e) {
            lapor(true, "TC-07c", "NPM duplikat ditolak -> " + e.getMessage());
        }
    }

  
    private static void tc08CariTiket() {
        try {
            Bioskop model = new Bioskop(FILE_UJI_DATA);
            model.tambahTiket(new TiketReguler("Andi", "Dune", 50000, "A1"));
            assert model.cariTiket("dun").size() == 1 : "Pencarian 'dun' seharusnya 1 hasil";
            model.cariTiket("zzz");
            lapor(false, "TC-08", "Seharusnya melempar TiketTidakDitemukanException.");
        } catch (TiketTidakDitemukanException e) {
            lapor(true, "TC-08", "Pencarian tanpa hasil melempar exception -> " + e.getMessage());
        } catch (Throwable e) {
            lapor(false, "TC-08", String.valueOf(e));
        }
    }

  
    private static void tc09SimpanDanMuat() {
        try {
            new File(FILE_UJI_DATA).delete();
            Bioskop asal = new Bioskop(FILE_UJI_DATA);
            asal.tambahTiket(new TiketVIP("Budi", "Oppenheimer", 60000, "Popcorn"));
            asal.tambahAnggota("2517053007", "Suci");
            asal.simpanKeFile();

            Bioskop salinan = new Bioskop(FILE_UJI_DATA);
            boolean dimuat = salinan.muatDariFile();
            assert dimuat : "Berkas seharusnya terbaca";
            assert salinan.getJumlahTiket() == 1 : "Jumlah tiket hasil muat seharusnya 1";
            assert "Budi".equals(salinan.getDaftarTiket().get(0).getNamaPemesan()) : "Nama tidak cocok";
            assert salinan.getDataAnggota().containsKey("2517053007") : "Anggota tidak termuat";
            lapor(true, "TC-09", "Serialization simpan dan muat konsisten.");

            new File(FILE_UJI_DATA).delete();
            assert !new Bioskop(FILE_UJI_DATA).muatDariFile() : "Berkas tidak ada harus false";
            lapor(true, "TC-09b", "Memuat berkas yang belum ada mengembalikan false.");
        } catch (Throwable e) {
            lapor(false, "TC-09", String.valueOf(e));
        }
    }

    
    private static void tc10LogTransaksi() {
        try {
            new File(FILE_UJI_LOG).delete();
            LogTransaksi.catat(FILE_UJI_LOG, "Transaksi uji 1");
            LogTransaksi.catat(FILE_UJI_LOG, "Transaksi uji 2");
            String isi = LogTransaksi.baca(FILE_UJI_LOG);
            assert isi.contains("Transaksi uji 1") && isi.contains("Transaksi uji 2") : "Isi log tidak lengkap";
            lapor(true, "TC-10", "Log ditulis (append) dan dibaca kembali.");
        } catch (IOException | AssertionError e) {
            lapor(false, "TC-10", String.valueOf(e));
        }
    }
}