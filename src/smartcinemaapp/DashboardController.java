package smartcinemaapp;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

public class DashboardController {

    private static final String MERAH = "-fx-border-color: red;";

   
    @FXML private ToggleGroup tgJenis;
    @FXML private RadioButton rbReguler;
    @FXML private RadioButton rbVip;
    @FXML private RadioButton rbImax;
    @FXML private TextField tfNama;
    @FXML private Label lblErrNama;
    @FXML private TextField tfFilm;
    @FXML private Label lblErrFilm;
    @FXML private TextField tfHarga;
    @FXML private Label lblErrHarga;
    @FXML private TextField tfDetail;
    @FXML private Label lblErrDetail;
    @FXML private DatePicker dpTanggal;
    @FXML private ComboBox<String> cbJam;
    @FXML private Label lblErrTanggal;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkSetuju;
    @FXML private Label lblErrSetuju;
    @FXML private ListView<Tiket> lvTiket;
    @FXML private TextArea taOutput;

    @FXML private TextField tfNpm;
    @FXML private Label lblErrNpm;
    @FXML private TextField tfNamaAnggota;
    @FXML private Label lblErrNamaAnggota;
    @FXML private ListView<String> lvAnggota;

    @FXML private ComboBox<String> cbMember;
    @FXML private ComboBox<Tiket> cbTiket;
    @FXML private TextArea taLog;

    @FXML private Label lblStatus;

   
    private ArrayList<Tiket> daftarTiket = new ArrayList<>();
    private HashMap<String, String> dataAnggota = new HashMap<>();
    private Runnable aksiLogout;

  
    @FXML
    public void initialize() {
        cbJam.getItems().addAll("10:00", "13:00", "16:00", "19:00", "21:30");
        cbJam.setValue("19:00");
        rbReguler.setSelected(true);
        ubahPetunjukDetail();
        
        tgJenis.selectedToggleProperty().addListener((obs, lama, baru) -> ubahPetunjukDetail());
    }

    public void setData(ArrayList<Tiket> daftarTiket, HashMap<String, String> dataAnggota) {
        this.daftarTiket = daftarTiket;
        this.dataAnggota = dataAnggota;
        refreshSemua();
        setStatus("Data dimuat: " + daftarTiket.size() + " tiket, " + dataAnggota.size() + " anggota");
    }

    public void setAksiLogout(Runnable aksiLogout) {
        this.aksiLogout = aksiLogout;
    }

    
    @FXML
    private void handleOperasi(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnTambah".equals(sumber.getId())) {
            prosesTambahTiket();
        } else if ("btnReset".equals(sumber.getId())) {
            resetForm();
            setStatus("Form direset.");
        }
    }

    
    @FXML
    private void handleEnterHarga(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            event.consume();
            prosesTambahTiket();
        }
    }

   
    @FXML
    private void handleKetikNpm(KeyEvent event) {
        if (!tfNpm.getText().matches("\\d*")) {
            tandai(tfNpm, lblErrNpm, "NPM hanya boleh berisi angka.");
        } else {
            lblErrNpm.setText("");
            tfNpm.setStyle("");
        }
        if (event.getCode() == KeyCode.ENTER) {
            tfNamaAnggota.requestFocus();
        }
    }

   
    @FXML
    private void handleKlikDaftar(MouseEvent event) {
        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            Tiket t = lvTiket.getSelectionModel().getSelectedItem();
            if (t == null) {
                return;
            }
            String jenis = t.getClass().getSimpleName().replace("Tiket", "");
            String detail = "Jenis        : " + jenis
                    + "\nPemesan      : " + t.getNamaPemesan()
                    + "\nFilm         : " + t.getJudulFilm()
                    + "\nHarga dasar  : Rp" + String.format("%,.0f", t.getHargaDasar())
                    + "\nTotal        : Rp" + String.format("%,.0f", t.hitungTotalHarga())
                    + "\nTayang       : " + (t.getTanggalTayang() == null ? "-" : t.getTanggalTayang() + " " + t.getJamTayang())
                    + "\nCatatan      : " + (t.getCatatan() == null || t.getCatatan().isBlank() ? "-" : t.getCatatan());
            DialogHelper.info("Detail Tiket", detail);
        }
    }

    @FXML
    private void handleLogout() {
        if (aksiLogout != null) {
            aksiLogout.run();
        }
    }

    private void prosesTambahTiket() {
        resetError();
        boolean valid = true;

        String nama = tfNama.getText().trim();
        String film = tfFilm.getText().trim();
        String detail = tfDetail.getText().trim();
        String hargaTeks = tfHarga.getText().trim();

       
        if (nama.isEmpty()) {
            tandai(tfNama, lblErrNama, "Nama pemesan wajib diisi.");
            valid = false;
        } else if (!nama.matches("[A-Za-z ]{3,30}")) {
            tandai(tfNama, lblErrNama, "Nama 3-30 huruf, tanpa angka atau simbol.");
            valid = false;
        }
        if (film.isEmpty()) {
            tandai(tfFilm, lblErrFilm, "Judul film wajib diisi.");
            valid = false;
        }
        if (detail.isEmpty()) {
            tandai(tfDetail, lblErrDetail, "Kolom " + tfDetail.getPromptText().toLowerCase() + " wajib diisi.");
            valid = false;
        }

        
        double harga = 0;
        if (hargaTeks.isEmpty()) {
            tandai(tfHarga, lblErrHarga, "Harga wajib diisi.");
            valid = false;
        } else {
            try {
                harga = Double.parseDouble(hargaTeks);
                if (harga < 10000 || harga > 500000) {
                    tandai(tfHarga, lblErrHarga, "Harga harus antara Rp10.000 dan Rp500.000.");
                    valid = false;
                }
            } catch (NumberFormatException e) {
                tandai(tfHarga, lblErrHarga, "Harga harus berupa angka (tanpa Rp, titik, atau koma).");
                valid = false;
            }
        }

       
        LocalDate tanggal = dpTanggal.getValue();
        String jam = null;
        try {
            jam = cbJam.getValue().trim();
            if (tanggal.isBefore(LocalDate.now())) {
                tandai(dpTanggal, lblErrTanggal, "Tanggal tayang tidak boleh sudah lewat.");
                valid = false;
            }
        } catch (NullPointerException e) {
            tandai(dpTanggal, lblErrTanggal, "Tanggal dan jam tayang wajib dipilih.");
            valid = false;
        }

        if (!chkSetuju.isSelected()) {
            lblErrSetuju.setText("Anda harus menyetujui syarat dan ketentuan.");
            valid = false;
        }

        
        if (valid) {
            for (Tiket t : daftarTiket) {
                if (t.getNamaPemesan().equalsIgnoreCase(nama)
                        && t.getJudulFilm().equalsIgnoreCase(film)
                        && Objects.equals(t.getTanggalTayang(), tanggal)) {
                    tandai(tfNama, lblErrNama, "Tiket dengan nama, film, dan tanggal yang sama sudah ada.");
                    valid = false;
                    break;
                }
            }
        }

        if (!valid) {
            setStatus("Validasi gagal, periksa kolom yang ditandai merah.");
            DialogHelper.peringatan("Validasi Gagal", "Periksa kembali isian yang ditandai merah.");
            return;
        }

        try {
            String jenis = jenisTerpilih();
            Tiket baru;
            if (jenis.equals("VIP")) {
                baru = new TiketVIP(nama, film, harga, detail);
            } else if (jenis.equals("IMAX")) {
                baru = new TiketIMAX(nama, film, harga, detail);
            } else {
                baru = new TiketReguler(nama, film, harga, detail);
            }
            baru.setTanggalTayang(tanggal);
            baru.setJamTayang(jam);
            baru.setCatatan(taCatatan.getText().trim());
            daftarTiket.add(baru);   // upcasting ke Tiket
            MainCinema.catatLog("Pesan Tiket " + jenis + " (GUI) - " + nama + " - " + film);
            refreshSemua();
            resetForm();
            setStatus("Tiket " + jenis + " atas nama " + nama + " berhasil ditambahkan.");
            DialogHelper.info("Berhasil", "Tiket " + jenis + " atas nama " + nama + " berhasil ditambahkan.");
        } catch (Exception e) {
            DialogHelper.error("Gagal Membuat Tiket", String.valueOf(e.getMessage()));
        }
    }

    @FXML
    private void handleTampilkanSemua() {
        String hasil = tangkapOutput(() -> {
            if (daftarTiket.isEmpty()) {
                System.out.println("Belum ada tiket.");
            }
            for (Tiket t : daftarTiket) {
                t.tampilkanInfo();
                if (t instanceof DapatDiskon) {
                    ((DapatDiskon) t).terapkanDiskon(10);
                }
                if (t instanceof DapatCashback) {
                    ((DapatCashback) t).klaimCashback();
                }
            }
            System.out.println("Total Tiket Terbuat (Static): " + Tiket.totalTiketDibuat);
        });
        taOutput.setText(hasil);
        setStatus("Menampilkan " + daftarTiket.size() + " tiket.");
    }

    @FXML
    private void handleCariTiket() {
        Optional<String> masukan = DialogHelper.input("Cari Tiket",
                "Pencarian berdasarkan nama pemesan atau judul film", "Kata kunci:", "");
        if (!masukan.isPresent()) {
            return;
        }
        String kata = masukan.get().trim();
        if (kata.isEmpty()) {
            DialogHelper.peringatan("Input Kosong", "Kata kunci pencarian tidak boleh kosong.");
            return;
        }
        try {
            List<Tiket> cocok = new ArrayList<>();
            for (Tiket t : daftarTiket) {
                if (t.getNamaPemesan().toLowerCase().contains(kata.toLowerCase())
                        || t.getJudulFilm().toLowerCase().contains(kata.toLowerCase())) {
                    cocok.add(t);
                }
            }
            if (cocok.isEmpty()) {
                throw new TiketTidakDitemukanException("Tiket dengan kata kunci '" + kata + "' tidak ditemukan!");
            }
            taOutput.setText(tangkapOutput(() -> {
                for (Tiket t : cocok) {
                    t.tampilkanInfo();
                }
            }));
            setStatus("Ditemukan " + cocok.size() + " tiket untuk '" + kata + "'.");
        } catch (TiketTidakDitemukanException e) {
            taOutput.setText("[GAGAL] " + e.getMessage());
            setStatus("Pencarian tidak menemukan hasil.");
            DialogHelper.peringatan("Tiket Tidak Ditemukan", e.getMessage());
        }
    }

    @FXML
    private void handleSimulasiCetak() {
        String hasil = tangkapOutput(() -> {
            if (daftarTiket.isEmpty()) {
                System.out.println("Belum ada tiket untuk dicetak.");
            }
            for (Tiket t : daftarTiket) {   // upcasting + polimorfisme
                System.out.println("--- Cetak tiket " + t.getNamaPemesan() + " ---");
                t.cetakStrukSpesifik();
            }
        });
        taOutput.setText(hasil);
        setStatus("Simulasi cetak selesai.");
    }

    @FXML
    private void handlePromoDiskon() {
        Tiket t = lvTiket.getSelectionModel().getSelectedItem();
        if (t == null) {
            DialogHelper.peringatan("Pilih Tiket", "Pilih satu tiket di daftar terlebih dahulu.");
            return;
        }
        List<Integer> pilihan = List.of(5, 10, 20, 30);
        Optional<Integer> persen = DialogHelper.pilih("Promo Diskon", "Pilih besar diskon",
                "Diskon (%):", 10, pilihan);
        if (!persen.isPresent()) {
            return;
        }
        double p = persen.get().doubleValue();
        taOutput.setText(tangkapOutput(() -> {
            t.tampilkanInfo();
            if (t instanceof DapatDiskon) {
                ((DapatDiskon) t).terapkanDiskon(p);
            } else {
                System.out.println("Tiket jenis ini tidak mendukung diskon.");
            }
            if (t instanceof DapatCashback) {
                ((DapatCashback) t).klaimCashback();
            }
        }));
        setStatus("Promo diskon " + persen.get() + "% diterapkan.");
    }

    @FXML
    private void handleUbahNama() {
        Tiket t = lvTiket.getSelectionModel().getSelectedItem();
        if (t == null) {
            DialogHelper.peringatan("Pilih Tiket", "Pilih satu tiket di daftar terlebih dahulu.");
            return;
        }
        Optional<String> baru = DialogHelper.input("Ubah Nama Pemesan",
                "Pembaruan nama pemesan tiket", "Nama baru:", t.getNamaPemesan());
        if (!baru.isPresent()) {
            return;
        }
        String nama = baru.get().trim();
        if (!nama.matches("[A-Za-z ]{3,30}")) {
            DialogHelper.error("Nama Tidak Valid", "Nama 3-30 huruf, tanpa angka atau simbol.");
            return;
        }
        String lama = t.getNamaPemesan();
        t.setNamaPemesan(nama);
        MainCinema.catatLog("Ubah nama pemesan (GUI) - " + lama + " menjadi " + nama);
        refreshSemua();
        setStatus("Nama pemesan diubah: " + lama + " menjadi " + nama);
        DialogHelper.info("Berhasil", "Nama pemesan diubah menjadi " + nama + ".");
    }

    @FXML
    private void handleHapusTiket() {
        Tiket t = lvTiket.getSelectionModel().getSelectedItem();
        if (t == null) {
            DialogHelper.peringatan("Pilih Tiket", "Pilih satu tiket di daftar terlebih dahulu.");
            return;
        }
        boolean setuju = DialogHelper.konfirmasi("Konfirmasi Penghapusan", "Hapus Tiket",
                "Apakah Anda yakin ingin menghapus tiket atas nama " + t.getNamaPemesan() + "?");
        if (setuju) {
            daftarTiket.remove(t);
            MainCinema.catatLog("Hapus tiket (GUI) - " + t.getNamaPemesan() + " - " + t.getJudulFilm());
            refreshSemua();
            setStatus("Tiket dihapus.");
            DialogHelper.info("Terhapus", "Tiket telah dihapus.");
        } else {
            setStatus("Penghapusan dibatalkan.");
        }
    }

    
    @FXML
    private void handleTambahAnggota() {
        lblErrNpm.setText("");
        lblErrNamaAnggota.setText("");
        tfNpm.setStyle("");
        tfNamaAnggota.setStyle("");
        boolean valid = true;

        String npm = tfNpm.getText().trim();
        String nama = tfNamaAnggota.getText().trim();

        if (npm.isEmpty()) {
            tandai(tfNpm, lblErrNpm, "NPM wajib diisi.");
            valid = false;
        } else if (!npm.matches("\\d{10}")) {
            tandai(tfNpm, lblErrNpm, "NPM harus terdiri dari tepat 10 digit angka.");
            valid = false;
        } else if (dataAnggota.containsKey(npm)) {
            tandai(tfNpm, lblErrNpm, "NPM sudah terdaftar atas nama " + dataAnggota.get(npm) + ".");
            valid = false;
        }
        if (nama.isEmpty()) {
            tandai(tfNamaAnggota, lblErrNamaAnggota, "Nama wajib diisi.");
            valid = false;
        } else if (!nama.matches("[A-Za-z ]{3,30}")) {
            tandai(tfNamaAnggota, lblErrNamaAnggota, "Nama 3-30 huruf, tanpa angka atau simbol.");
            valid = false;
        }
        if (!valid) {
            setStatus("Validasi anggota gagal.");
            DialogHelper.peringatan("Validasi Gagal", "Periksa kembali isian anggota.");
            return;
        }
        if (!DialogHelper.konfirmasi("Konfirmasi", "Tambah Anggota",
                "Simpan " + nama + " (" + npm + ") sebagai anggota?")) {
            return;
        }
        dataAnggota.put(npm, nama);
        MainCinema.catatLog("Tambah anggota (GUI) - " + npm + " - " + nama);
        tfNpm.clear();
        tfNamaAnggota.clear();
        refreshSemua();
        setStatus("Anggota " + nama + " ditambahkan.");
        DialogHelper.info("Berhasil", "Anggota " + nama + " berhasil ditambahkan.");
    }

    @FXML
    private void handleHapusAnggota() {
        String terpilih = lvAnggota.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            DialogHelper.peringatan("Pilih Anggota", "Pilih satu anggota di daftar terlebih dahulu.");
            return;
        }
        String npm = terpilih.split(" - ", 2)[0];
        if (DialogHelper.konfirmasi("Konfirmasi Penghapusan", "Hapus Anggota",
                "Hapus anggota " + terpilih + "?")) {
            dataAnggota.remove(npm);
            MainCinema.catatLog("Hapus anggota (GUI) - " + terpilih);
            refreshSemua();
            setStatus("Anggota dihapus.");
        }
    }

    @FXML
    private void handleProsesTransaksi() {
        try {
            // getValue() bernilai null jika belum dipilih -> NullPointerException ditangkap di bawah
            String[] member = cbMember.getValue().split(" - ", 2);
            Tiket t = Objects.requireNonNull(cbTiket.getValue());
            String struk = tangkapOutput(() -> {
                System.out.println("=== STRUK TRANSAKSI ===");
                System.out.println("Member : " + member[1] + " (" + member[0] + ")");
                t.tampilkanInfo();
                System.out.printf("Total Bayar : Rp%,.0f%n", t.hitungTotalHarga());
                if (t instanceof DapatDiskon) {
                    ((DapatDiskon) t).terapkanDiskon(10);
                }
                t.cetakStrukSpesifik();
                System.out.println("=======================");
            });
            taLog.appendText(struk + "\n");
            MainCinema.catatLog("Transaksi - " + member[1] + " - " + t.getJudulFilm());
            setStatus("Transaksi untuk " + member[1] + " berhasil diproses.");
            DialogHelper.info("Transaksi Berhasil", "Transaksi " + member[1] + " untuk film " + t.getJudulFilm() + " berhasil.");
        } catch (NullPointerException e) {
            DialogHelper.peringatan("Data Belum Lengkap", "Pilih member dan tiket terlebih dahulu.");
        } catch (Exception e) {
            DialogHelper.error("Transaksi Gagal", String.valueOf(e.getMessage()));
        }
    }

    @FXML
    private void handleMuatLog() {
        String isi = tangkapOutput(() -> MainCinema.bacaLogTransaksi());
        taLog.setText("--- ISI LOG TRANSAKSI ---\n" + isi);
        setStatus("Log dimuat.");
    }

 
    @FXML
    private void handleSimpan() {
        MainCinema.simpanDataKeFile(daftarTiket, dataAnggota);
        MainCinema.catatLog("Data disimpan dari GUI");
        setStatus("Data berhasil disimpan ke data_cinema.dat");
        DialogHelper.info("Simpan Data", "Data berhasil disimpan ke data_cinema.dat");
    }

    @FXML
    private void handleMuat() {
        if (!DialogHelper.konfirmasi("Konfirmasi Muat Data", "Muat dari file",
                "Data di layar yang belum disimpan akan diganti isi file. Lanjutkan?")) {
            return;
        }
        MainCinema.muatDataDariFile(daftarTiket, dataAnggota);
        MainCinema.catatLog("Data dimuat dari GUI");
        refreshSemua();
        setStatus("Data dimuat dari file (" + daftarTiket.size() + " tiket)");
    }

    private String jenisTerpilih() {
        if (rbVip.isSelected()) {
            return "VIP";
        }
        if (rbImax.isSelected()) {
            return "IMAX";
        }
        return "Reguler";
    }

    private void ubahPetunjukDetail() {
        String jenis = jenisTerpilih();
        if (jenis.equals("VIP")) {
            tfDetail.setPromptText("Paket snack (contoh: Soda)");
        } else if (jenis.equals("IMAX")) {
            tfDetail.setPromptText("Tipe studio (contoh: IMAX)");
        } else {
            tfDetail.setPromptText("Nomor kursi (contoh: A1)");
        }
    }

    private void tandai(Control kontrol, Label label, String pesan) {
        label.setText(pesan);
        kontrol.setStyle(MERAH);
    }

    private void resetError() {
        lblErrNama.setText("");
        lblErrFilm.setText("");
        lblErrHarga.setText("");
        lblErrDetail.setText("");
        lblErrTanggal.setText("");
        lblErrSetuju.setText("");
        tfNama.setStyle("");
        tfFilm.setStyle("");
        tfHarga.setStyle("");
        tfDetail.setStyle("");
        dpTanggal.setStyle("");
    }

    private void resetForm() {
        resetError();
        tfNama.clear();
        tfFilm.clear();
        tfHarga.clear();
        tfDetail.clear();
        taCatatan.clear();
        dpTanggal.setValue(null);
        cbJam.setValue("19:00");
        chkSetuju.setSelected(false);
        rbReguler.setSelected(true);
    }

    private void refreshSemua() {
        lvTiket.setItems(FXCollections.observableArrayList(daftarTiket));
        cbTiket.setItems(FXCollections.observableArrayList(daftarTiket));
        List<String> anggota = new ArrayList<>();
        for (String npm : dataAnggota.keySet()) {
            anggota.add(npm + " - " + dataAnggota.get(npm));
        }
        lvAnggota.setItems(FXCollections.observableArrayList(anggota));
        cbMember.setItems(FXCollections.observableArrayList(anggota));
    }

    private void setStatus(String teks) {
        lblStatus.setText(teks);
    }

    
    private String tangkapOutput(Runnable aksi) {
        PrintStream asli = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream sementara = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        System.setOut(sementara);
        try {
            aksi.run();
        } finally {
            sementara.flush();
            System.setOut(asli);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }
}