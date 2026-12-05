package smartcinemaapp;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.InputMismatchException;
import java.util.Scanner;

public class MainCinema {

    private static RuangStudio studioUtama = new RuangStudio("Studio IMAX Deluxe", 45);

    public static void cariTiket(String nama, ArrayList<Tiket> daftarTiket) throws TiketTidakDitemukanException {
        System.out.println("Mencari Tiket atas Nama: " + nama);
        boolean ditemukan = false;

        for (int i = 0; i < daftarTiket.size(); i++) {
            if (daftarTiket.get(i).getNamaPemesan().equalsIgnoreCase(nama)) {
                daftarTiket.get(i).tampilkanInfo();
                ditemukan = true;
            }
        }

        if (!ditemukan) {
            throw new TiketTidakDitemukanException("Gagal: Tiket dengan nama '" + nama + "' tidak terdaftar di sistem.");
        }
    }

    public static void simulasiCetakTiket(Tiket item) {
        System.out.print(">> [SIMULASI PROSES] ");
        item.tampilkanInfo();
        item.cetakStrukSpesifik();
    }

    public static void prosesTransaksiAsosiasi(String namaMember, Tiket tiketPilihan) {
        System.out.println("\n===== STRUK TRANSAKSI ASOSIASI =====");
        System.out.println("Member Peminjam/Pembeli : " + namaMember);
        System.out.println("Tiket Film Terpilih     : " + tiketPilihan.getJudulFilm());
        System.out.println("Status Transaksi        : Berhasil divalidasi dan diproses.");
        tiketPilihan.cetakStrukSpesifik();
        System.out.println("=====================================");
    }

    // ===================== MODUL 11: FILE I/O =====================

    // File I/O Write (FileWriter, mode append)
    public static void catatLog(String teks) {
        try {
            FileWriter pipaTulis = new FileWriter("log_transaksi.txt", true);
            pipaTulis.write(teks + "\n");
            pipaTulis.close();
        } catch (IOException e) {
            System.out.println("Terjadi kesalahan: " + e.getMessage());
        }
    }

    // File I/O Read (File + Scanner)
    public static void bacaLogTransaksi() {
        try {
            File fileYangDibaca = new File("log_transaksi.txt");
            Scanner mesinBaca = new Scanner(fileYangDibaca);
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            System.out.println("Gagal: File log tidak ditemukan!");
        }
    }

    // Serialization
    public static void simpanDataKeFile(ArrayList<Tiket> daftarTiket, HashMap<String, String> dataAnggota) {
        try {
            FileOutputStream fileKeluar = new FileOutputStream("data_cinema.dat");
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);
            mesinPembeku.writeObject(daftarTiket);
            mesinPembeku.writeObject(dataAnggota);
            mesinPembeku.close();
            System.out.println(">> Data berhasil disimpan ke data_cinema.dat");
        } catch (IOException e) {
            System.out.println(">> Gagal menyimpan data: " + e.getMessage());
        }
    }

    // Deserialization
    @SuppressWarnings("unchecked")
    public static void muatDataDariFile(ArrayList<Tiket> daftarTiket, HashMap<String, String> dataAnggota) {
        try {
            FileInputStream fileMasuk = new FileInputStream("data_cinema.dat");
            ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk);
            ArrayList<Tiket> tiketDimuat = (ArrayList<Tiket>) mesinPembangkit.readObject();
            HashMap<String, String> anggotaDimuat = (HashMap<String, String>) mesinPembangkit.readObject();
            mesinPembangkit.close();

            daftarTiket.clear();
            dataAnggota.clear();
            daftarTiket.addAll(tiketDimuat);
            dataAnggota.putAll(anggotaDimuat);
            Tiket.totalTiketDibuat = daftarTiket.size();
            System.out.println(">> Data berhasil dimuat dari data_cinema.dat");
        } catch (FileNotFoundException e) {
            System.out.println(">> File data belum ada, mulai dengan data kosong.");
        } catch (Exception e) {
            System.out.println(">> Gagal memuat data: " + e.getMessage());
        }
    }

    // ==============================================================

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        studioUtama.infoStudio();

        ArrayList<Tiket> daftarTiket = new ArrayList<>();

        HashMap<String, String> dataAnggota = new HashMap<>();

        // Modul 11: muat data otomatis saat program dijalankan
        muatDataDariFile(daftarTiket, dataAnggota);

        boolean running = true;

        System.out.println("============================================");
        System.out.println("    SELAMAT DATANG DI SMART CINEMA SYSTEM    ");
        System.out.println("============================================");

        try {
            while (running) {
                System.out.println("\n--- MENU UTAMA ---");
                System.out.println("1. Pesan Tiket Reguler");
                System.out.println("2. Pesan Tiket VIP");
                System.out.println("3. Pesan Tiket IMAX");
                System.out.println("4. Tampilkan Semua Tiket");
                System.out.println("5. Cari Tiket ");
                System.out.println("6. Simulasi Cetak Tiket ");
                System.out.println("7. Manajemen Anggota Member");
                System.out.println("8. Proses Transaksi ");
                System.out.println("9. Simpan Data (Serialization)");
                System.out.println("10. Muat Data (Deserialization)");
                System.out.println("11. Lihat Log Transaksi");
                System.out.println("12. Keluar");
                System.out.print("Pilih menu (1-12): ");

                int pilihan = scanner.nextInt();
                scanner.nextLine();

                switch (pilihan) {
                    case 1:
                        System.out.print("Masukkan Nama Pemesan : ");
                        String namaR = scanner.nextLine();
                        System.out.print("Masukkan Judul Film   : ");
                        String filmR = scanner.nextLine();
                        System.out.print("Masukkan Harga Dasar  : ");
                        double hargaR = scanner.nextDouble();
                        scanner.nextLine();
                        System.out.print("Masukkan Nomor Kursi  : ");
                        String kursi = scanner.nextLine();

                        daftarTiket.add(new TiketReguler(namaR, filmR, hargaR, kursi));
                        System.out.println(">> Tiket Reguler Berhasil Dipesan! (Total: " + daftarTiket.size() + ")");
                        catatLog("Pesan Tiket Reguler - " + namaR + " - " + filmR);
                        break;

                    case 2:
                        System.out.print("Masukkan Nama Pemesan : ");
                        String namaV = scanner.nextLine();
                        System.out.print("Masukkan Judul Film   : ");
                        String filmV = scanner.nextLine();
                        System.out.print("Masukkan Harga Dasar  : ");
                        double hargaV = scanner.nextDouble();
                        scanner.nextLine();
                        System.out.print("Masukkan Paket Snack  : ");
                        String snack = scanner.nextLine();

                        daftarTiket.add(new TiketVIP(namaV, filmV, hargaV, snack));
                        System.out.println(">> Tiket VIP Berhasil Dipesan! (Total: " + daftarTiket.size() + ")");
                        catatLog("Pesan Tiket VIP - " + namaV + " - " + filmV);
                        break;

                    case 3:
                        System.out.print("Masukkan Nama Pemesan : ");
                        String namaI = scanner.nextLine();
                        System.out.print("Masukkan Judul Film   : ");
                        String filmI = scanner.nextLine();
                        System.out.print("Masukkan Harga Dasar  : ");
                        double hargaI = scanner.nextDouble();
                        scanner.nextLine();
                        System.out.print("Masukkan Tipe Studio  : ");
                        String kacamata = scanner.nextLine();

                        daftarTiket.add(new TiketIMAX(namaI, filmI, hargaI, kacamata));
                        System.out.println(">> Tiket IMAX Berhasil Dipesan! (Total: " + daftarTiket.size() + ")");
                        catatLog("Pesan Tiket IMAX - " + namaI + " - " + filmI);
                        break;

                    case 4:
                        System.out.println("\n--- DAFTAR TIKET DIPESAN ---");
                        if (daftarTiket.isEmpty()) {
                            System.out.println("Belum ada tiket yang dipesan.");
                        } else {
                            for (int i = 0; i < daftarTiket.size(); i++) {
                                System.out.print((i + 1) + ". ");
                                daftarTiket.get(i).tampilkanInfo();
                                daftarTiket.get(i).cetakStrukSpesifik();

                                if (daftarTiket.get(i) instanceof DapatDiskon) {
                                    ((DapatDiskon) daftarTiket.get(i)).terapkanDiskon(10);
                                }
                                if (daftarTiket.get(i) instanceof DapatCashback) {
                                    ((DapatCashback) daftarTiket.get(i)).klaimCashback();
                                }
                                System.out.println("------------------------------------------------------------------");
                            }
                            System.out.println("Total Tiket Terbuat (Static): " + Tiket.totalTiketDibuat);
                        }
                        break;

                    case 5:
                        System.out.println("\n--- FITUR CARI TIKET ---");
                        System.out.print("Masukkan Nama Pemesan yang dicari: ");
                        String cariNama = scanner.nextLine();

                        try {
                            cariTiket(cariNama, daftarTiket);
                        } catch (TiketTidakDitemukanException e) {
                            System.out.println("Peringatan: " + e.getMessage());
                        } finally {
                            System.out.println("-> Sesi pencarian tiket selesai dieksekusi.");
                        }
                        break;

                    case 6:
                        System.out.println("\n--- SIMULASI CETAK TIKET (PARAMETER UPCASTING) ---");
                        if (daftarTiket.isEmpty()) {
                            System.out.println(">> Belum ada tiket untuk disimulasikan.");
                        } else {
                            for (int i = 0; i < daftarTiket.size(); i++) {
                                simulasiCetakTiket(daftarTiket.get(i));
                            }
                        }
                        break;

                    case 7:
                        System.out.println("\n--- KELOLA ANGGOTA MEMBER (HASHMAP) ---");
                        System.out.println("1. Tambah Anggota Baru");
                        System.out.println("2. Cari Anggota via ID/NPM");
                        System.out.println("3. Tampilkan Semua Anggota");
                        System.out.print("Pilih menu member (1-3): ");
                        int menuMember = scanner.nextInt();
                        scanner.nextLine();

                        if (menuMember == 1) {
                            System.out.print("Masukkan ID/NPM Member (sebagai Key): ");
                            String idMember = scanner.nextLine();
                            System.out.print("Masukkan Nama Lengkap (sebagai Value): ");
                            String namaMember = scanner.nextLine();

                            dataAnggota.put(idMember, namaMember);
                            System.out.println(">> Berhasil menambahkan anggota member baru!");
                        } else if (menuMember == 2) {
                            System.out.print("Masukkan ID/NPM yang dicari: ");
                            String searchId = scanner.nextLine();

                            if (dataAnggota.containsKey(searchId)) {
                                System.out.println(">> Ditemukan! Nama Member: " + dataAnggota.get(searchId));
                            } else {
                                System.out.println(">> Anggota dengan ID tersebut tidak terdaftar.");
                            }
                        } else if (menuMember == 3) {
                            System.out.println("Total Anggota Terdaftar: " + dataAnggota.size());
                            for (String keyId : dataAnggota.keySet()) {
                                System.out.println("- ID/NPM: " + keyId + " | Nama: " + dataAnggota.get(keyId));
                            }
                        } else {
                            System.out.println(">> Pilihan menu member tidak valid.");
                        }
                        break;

                    case 8:
                        System.out.println("\n--- SISTEM TRANSAKSI  ---");
                        if (dataAnggota.isEmpty() || daftarTiket.isEmpty()) {
                            System.out.println(">> Pastikan sudah ada data Member dan data Tiket yang terdaftar terlebih dahulu!");
                        } else {
                            System.out.print("Masukkan ID/NPM Member yang melakukan transaksi: ");
                            String idAsosiasi = scanner.nextLine();

                            if (dataAnggota.containsKey(idAsosiasi)) {
                                String namaM = dataAnggota.get(idAsosiasi);
                                System.out.println("-> Member terdeteksi: " + namaM);

                                System.out.println("Pilih nomor tiket dari daftar berikut:");
                                for (int i = 0; i < daftarTiket.size(); i++) {
                                    System.out.print((i + 1) + ". ");
                                    daftarTiket.get(i).tampilkanInfo();
                                }
                                System.out.print("Masukkan nomor urut tiket: ");
                                int idxTiket = scanner.nextInt() - 1;
                                scanner.nextLine();

                                if (idxTiket >= 0 && idxTiket < daftarTiket.size()) {

                                    prosesTransaksiAsosiasi(namaM, daftarTiket.get(idxTiket));
                                    catatLog("Transaksi - " + namaM + " - " + daftarTiket.get(idxTiket).getJudulFilm());
                                } else {
                                    System.out.println(">> Nomor tiket tidak valid.");
                                }
                            } else {
                                System.out.println(">> ID Member tidak ditemukan di sistem.");
                            }
                        }
                        break;

                    case 9:
                        simpanDataKeFile(daftarTiket, dataAnggota);
                        catatLog("Data disimpan ke file");
                        break;

                    case 10:
                        muatDataDariFile(daftarTiket, dataAnggota);
                        catatLog("Data dimuat dari file");
                        break;

                    case 11:
                        System.out.println("\n--- ISI LOG TRANSAKSI ---");
                        bacaLogTransaksi();
                        break;

                    case 12:
                        simpanDataKeFile(daftarTiket, dataAnggota);
                        running = false;
                        System.out.println("\nTerima kasih telah menggunakan Smart Cinema System!");
                        break;

                    default:
                        System.out.println(">> Pilihan menu tidak valid, silakan coba lagi.");
                }
            }
        } catch (InputMismatchException e) {
            System.out.println("\n[FATAL ERROR] Input tidak valid! Anda harus memasukkan format angka.");
        } catch (Exception e) {
            System.out.println("\n[ERROR SISTEM] Terjadi kegagalan: " + e.getMessage());
        } finally {
            System.out.println("Blok finally: Menutup scanner dan menghentikan program.");
            scanner.close();
        }
    }
}