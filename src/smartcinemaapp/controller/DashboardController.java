package smartcinemaapp.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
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
import smartcinemaapp.model.Bioskop;
import smartcinemaapp.model.DapatCashback;
import smartcinemaapp.model.DapatDiskon;
import smartcinemaapp.model.LogTransaksi;
import smartcinemaapp.model.Tiket;
import smartcinemaapp.model.TiketIMAX;
import smartcinemaapp.model.TiketReguler;
import smartcinemaapp.model.TiketTidakDitemukanException;
import smartcinemaapp.model.TiketVIP;
import smartcinemaapp.model.Validasi;
import smartcinemaapp.view.DialogHelper;
import smartcinemaapp.view.FormHelper;
import smartcinemaapp.view.KeluaranKonsol;



public class DashboardController {

    private static final String JENIS_REGULER = "Reguler";
    private static final String JENIS_VIP = "VIP";
    private static final String JENIS_IMAX = "IMAX";
    private static final String JAM_DEFAULT = "19:00";
    private static final List<String> DAFTAR_JAM = List.of("10:00", "13:00", "16:00", "19:00", "21:30");
    private static final List<Integer> PILIHAN_DISKON = List.of(5, 10, 20, 30);
    private static final int DISKON_DEFAULT = 10;
    private static final String SEPARATOR_ANGGOTA = " - ";
    private static final String POLA_ANGKA = "\\d*";
    private static final String PESAN_HARGA_BUKAN_ANGKA =
            "Harga harus berupa angka (tanpa Rp, titik, atau koma).";

  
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

  
    private Bioskop model;
    private Runnable aksiLogout;

   
    @FXML
    public void initialize() {
        cbJam.getItems().addAll(DAFTAR_JAM);
        cbJam.setValue(JAM_DEFAULT);
        rbReguler.setSelected(true);
        ubahPetunjukDetail();
        tgJenis.selectedToggleProperty().addListener((obs, lama, baru) -> ubahPetunjukDetail());
    }

    public void initData(Bioskop model, Runnable aksiLogout) {
        this.model = model;
        this.aksiLogout = aksiLogout;
        refreshSemua();
        setStatus("Data dimuat: " + model.getJumlahTiket() + " tiket, "
                + model.getJumlahAnggota() + " anggota");
        catatLog("Petugas login ke dashboard GUI");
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
        if (!tfNpm.getText().matches(POLA_ANGKA)) {
            FormHelper.tandai(tfNpm, lblErrNpm, "NPM hanya boleh berisi angka.");
        } else {
            FormHelper.bersihkan(tfNpm, lblErrNpm);
        }
        if (event.getCode() == KeyCode.ENTER) {
            tfNamaAnggota.requestFocus();
        }
    }

    
    @FXML
    private void handleKlikDaftar(MouseEvent event) {
        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            Tiket t = lvTiket.getSelectionModel().getSelectedItem();
            if (t != null) {
                DialogHelper.info("Detail Tiket", susunDetailTiket(t));
            }
        }
    }

    @FXML
    private void handleLogout() {
        if (aksiLogout != null) {
            aksiLogout.run();
        }
    }

   
    private void prosesTambahTiket() {
        resetErrorTiket();
        if (!validasiFormTiket()) {
            setStatus("Validasi gagal, periksa kolom yang ditandai merah.");
            DialogHelper.peringatan("Validasi Gagal", "Periksa kembali isian yang ditandai merah.");
            return;
        }
        simpanTiketBaru();
    }

    /** Menjalankan semua aturan Model pada isian form; kolom salah ditandai merah. */
    private boolean validasiFormTiket() {
        boolean valid = FormHelper.periksa(tfNama, lblErrNama,
                () -> Validasi.validasiNama(tfNama.getText()));
        valid &= FormHelper.periksa(tfFilm, lblErrFilm,
                () -> Validasi.validasiJudul(tfFilm.getText()));
        valid &= FormHelper.periksa(tfDetail, lblErrDetail,
                () -> Validasi.wajibIsi(tfDetail.getText(), "Detail tiket"));
        valid &= FormHelper.periksa(tfHarga, lblErrHarga,
                () -> Validasi.validasiHarga(parseHarga(tfHarga.getText())));
        valid &= FormHelper.periksa(dpTanggal, lblErrTanggal, () -> {
            Validasi.validasiTanggalTayang(dpTanggal.getValue());
            Validasi.wajibIsi(cbJam.getValue(), "Jam tayang");
        });
        if (!chkSetuju.isSelected()) {
            lblErrSetuju.setText("Anda harus menyetujui syarat dan ketentuan.");
            valid = false;
        }
        if (valid) {
            valid = FormHelper.periksa(tfNama, lblErrNama, () -> model.pastikanTiketBelumAda(
                    tfNama.getText().trim(), tfFilm.getText().trim(), dpTanggal.getValue()));
        }
        return valid;
    }

    /**
     * Mengubah teks harga menjadi angka.
     *
     * @throws IllegalArgumentException jika kosong atau bukan angka (NumberFormatException ditangkap)
     */
    private double parseHarga(String teks) {
        Validasi.wajibIsi(teks, "Harga");
        try {
            return Double.parseDouble(teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(PESAN_HARGA_BUKAN_ANGKA, e);
        }
    }

    private void simpanTiketBaru() {
        String jenis = jenisTerpilih();
        String nama = tfNama.getText().trim();
        try {
            Tiket baru = buatTiket(jenis, nama, tfFilm.getText().trim(),
                    parseHarga(tfHarga.getText()), tfDetail.getText().trim());
            baru.setTanggalTayang(dpTanggal.getValue());
            baru.setJamTayang(cbJam.getValue());
            baru.setCatatan(taCatatan.getText().trim());
            model.tambahTiket(baru);
        } catch (IllegalArgumentException e) {
            setStatus("Gagal menambah tiket: " + e.getMessage());
            DialogHelper.peringatan("Validasi Gagal", e.getMessage());
            return;
        } catch (Exception e) {
            DialogHelper.error("Gagal Membuat Tiket", String.valueOf(e.getMessage()));
            return;
        }
        catatLog("Pesan Tiket " + jenis + " (GUI) - " + nama + " - " + tfFilm.getText().trim());
        refreshSemua();
        resetForm();
        setStatus("Tiket " + jenis + " atas nama " + nama + " berhasil ditambahkan.");
        DialogHelper.info("Berhasil", "Tiket " + jenis + " atas nama " + nama + " berhasil ditambahkan.");
    }

    private Tiket buatTiket(String jenis, String nama, String film, double harga, String detail)
            throws Exception {
        switch (jenis) {
            case JENIS_VIP:
                return new TiketVIP(nama, film, harga, detail);
            case JENIS_IMAX:
                return new TiketIMAX(nama, film, harga, detail);
            default:
                return new TiketReguler(nama, film, harga, detail);
        }
    }

    
    @FXML
    private void handleTampilkanSemua() {
        List<Tiket> semua = model.getDaftarTiket();
        taOutput.setText(KeluaranKonsol.tangkap(() -> {
            if (semua.isEmpty()) {
                System.out.println("Belum ada tiket.");
            }
            for (Tiket t : semua) {
                t.tampilkanInfo();
                terapkanDiskonJikaBisa(t, DISKON_DEFAULT);
                klaimCashbackJikaBisa(t);
            }
            System.out.println("Total Tiket Terbuat (Static): " + Tiket.totalTiketDibuat);
        }));
        setStatus("Menampilkan " + semua.size() + " tiket.");
    }

    @FXML
    private void handleCariTiket() {
        Optional<String> masukan = DialogHelper.input("Cari Tiket",
                "Pencarian berdasarkan nama pemesan atau judul film", "Kata kunci:", "");
        if (!masukan.isPresent()) {
            return;
        }
        try {
            List<Tiket> cocok = model.cariTiket(masukan.get());
            taOutput.setText(KeluaranKonsol.tangkap(() -> cocok.forEach(Tiket::tampilkanInfo)));
            setStatus("Ditemukan " + cocok.size() + " tiket untuk '" + masukan.get().trim() + "'.");
        } catch (TiketTidakDitemukanException e) {
            taOutput.setText("[GAGAL] " + e.getMessage());
            setStatus("Pencarian tidak menemukan hasil.");
            DialogHelper.peringatan("Tiket Tidak Ditemukan", e.getMessage());
        } catch (IllegalArgumentException e) {
            DialogHelper.peringatan("Input Kosong", e.getMessage());
        }
    }

    @FXML
    private void handleSimulasiCetak() {
        List<Tiket> semua = model.getDaftarTiket();
        taOutput.setText(KeluaranKonsol.tangkap(() -> {
            if (semua.isEmpty()) {
                System.out.println("Belum ada tiket untuk dicetak.");
            }
            for (Tiket t : semua) {   // upcasting + polimorfisme
                System.out.println("--- Cetak tiket " + t.getNamaPemesan() + " ---");
                t.cetakStrukSpesifik();
            }
        }));
        setStatus("Simulasi cetak selesai.");
    }

    @FXML
    private void handlePromoDiskon() {
        Tiket t = ambilTiketTerpilih();
        if (t == null) {
            return;
        }
        Optional<Integer> persen = DialogHelper.pilih("Promo Diskon", "Pilih besar diskon",
                "Diskon (%):", DISKON_DEFAULT, PILIHAN_DISKON);
        if (!persen.isPresent()) {
            return;
        }
        taOutput.setText(KeluaranKonsol.tangkap(() -> {
            t.tampilkanInfo();
            if (!terapkanDiskonJikaBisa(t, persen.get())) {
                System.out.println("Tiket jenis ini tidak mendukung diskon.");
            }
            klaimCashbackJikaBisa(t);
        }));
        setStatus("Promo diskon " + persen.get() + "% diterapkan.");
    }

    @FXML
    private void handleUbahNama() {
        Tiket t = ambilTiketTerpilih();
        if (t == null) {
            return;
        }
        Optional<String> baru = DialogHelper.input("Ubah Nama Pemesan",
                "Pembaruan nama pemesan tiket", "Nama baru:", t.getNamaPemesan());
        if (!baru.isPresent()) {
            return;
        }
        try {
            String lama = model.ubahNamaPemesan(t, baru.get());
            String sekarang = t.getNamaPemesan();
            catatLog("Ubah nama pemesan (GUI) - " + lama + " menjadi " + sekarang);
            refreshSemua();
            setStatus("Nama pemesan diubah: " + lama + " menjadi " + sekarang);
            DialogHelper.info("Berhasil", "Nama pemesan diubah menjadi " + sekarang + ".");
        } catch (IllegalArgumentException e) {
            DialogHelper.error("Nama Tidak Valid", e.getMessage());
        }
    }

    @FXML
    private void handleHapusTiket() {
        Tiket t = ambilTiketTerpilih();
        if (t == null) {
            return;
        }
        boolean setuju = DialogHelper.konfirmasi("Konfirmasi Penghapusan", "Hapus Tiket",
                "Apakah Anda yakin ingin menghapus tiket atas nama " + t.getNamaPemesan() + "?");
        if (!setuju) {
            setStatus("Penghapusan dibatalkan.");
            return;
        }
        model.hapusTiket(t);
        catatLog("Hapus tiket (GUI) - " + t.getNamaPemesan() + " - " + t.getJudulFilm());
        refreshSemua();
        setStatus("Tiket dihapus.");
        DialogHelper.info("Terhapus", "Tiket telah dihapus.");
    }


    @FXML
    private void handleTambahAnggota() {
        FormHelper.bersihkan(tfNpm, lblErrNpm);
        FormHelper.bersihkan(tfNamaAnggota, lblErrNamaAnggota);

        boolean valid = FormHelper.periksa(tfNpm, lblErrNpm, () -> {
            Validasi.validasiNpm(tfNpm.getText());
            model.pastikanNpmBelumTerdaftar(tfNpm.getText().trim());
        });
        valid &= FormHelper.periksa(tfNamaAnggota, lblErrNamaAnggota,
                () -> Validasi.validasiNama(tfNamaAnggota.getText()));
        if (!valid) {
            setStatus("Validasi anggota gagal.");
            DialogHelper.peringatan("Validasi Gagal", "Periksa kembali isian anggota.");
            return;
        }
        String npm = tfNpm.getText().trim();
        String nama = tfNamaAnggota.getText().trim();
        if (!DialogHelper.konfirmasi("Konfirmasi", "Tambah Anggota",
                "Simpan " + nama + " (" + npm + ") sebagai anggota?")) {
            return;
        }
        try {
            model.tambahAnggota(npm, nama);
        } catch (IllegalArgumentException e) {
            DialogHelper.error("Gagal Menambah Anggota", e.getMessage());
            return;
        }
        catatLog("Tambah anggota (GUI) - " + npm + " - " + nama);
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
        if (DialogHelper.konfirmasi("Konfirmasi Penghapusan", "Hapus Anggota",
                "Hapus anggota " + terpilih + "?")) {
            model.hapusAnggota(pisahAnggota(terpilih)[0]);
            catatLog("Hapus anggota (GUI) - " + terpilih);
            refreshSemua();
            setStatus("Anggota dihapus.");
        }
    }

   
    @FXML
    private void handleProsesTransaksi() {
        String member = cbMember.getValue();
        Tiket tiket = cbTiket.getValue();
        if (member == null || tiket == null) {
            DialogHelper.peringatan("Data Belum Lengkap", "Pilih member dan tiket terlebih dahulu.");
            return;
        }
        String[] bagian = pisahAnggota(member);
        taLog.appendText(KeluaranKonsol.tangkap(() -> cetakStruk(bagian, tiket)) + "\n");
        catatLog("Transaksi - " + bagian[1] + " - " + tiket.getJudulFilm());
        setStatus("Transaksi untuk " + bagian[1] + " berhasil diproses.");
        DialogHelper.info("Transaksi Berhasil",
                "Transaksi " + bagian[1] + " untuk film " + tiket.getJudulFilm() + " berhasil.");
    }

    private void cetakStruk(String[] member, Tiket tiket) {
        System.out.println("=== STRUK TRANSAKSI ===");
        System.out.println("Member : " + member[1] + " (" + member[0] + ")");
        tiket.tampilkanInfo();
        System.out.printf("Total Bayar : Rp%,.0f%n", tiket.hitungTotalHarga());
        terapkanDiskonJikaBisa(tiket, DISKON_DEFAULT);
        tiket.cetakStrukSpesifik();
        System.out.println("=======================");
    }

    @FXML
    private void handleMuatLog() {
        try {
            String isi = LogTransaksi.baca();
            taLog.setText("--- ISI LOG TRANSAKSI ---\n"
                    + (isi.isEmpty() ? "(Log masih kosong atau berkas belum ada)\n" : isi));
            setStatus("Log dimuat.");
        } catch (IOException e) {
            DialogHelper.error("Gagal Membaca Log", "Berkas log tidak dapat dibaca: " + e.getMessage());
        }
    }

    

    /** Dipakai tombol Simpan Data dan shortcut Ctrl+S. */
    public void handleSimpan() {
        try {
            model.simpanKeFile();
            catatLog("Data disimpan dari GUI");
            setStatus("Data berhasil disimpan ke " + Bioskop.DEFAULT_FILE_DATA);
            DialogHelper.info("Simpan Data", "Data berhasil disimpan ke " + Bioskop.DEFAULT_FILE_DATA);
        } catch (IOException e) {
            DialogHelper.error("Gagal Menyimpan", "Data tidak dapat ditulis ke berkas: " + e.getMessage());
        }
    }

    @FXML
    private void handleMuat() {
        if (!DialogHelper.konfirmasi("Konfirmasi Muat Data", "Muat dari file",
                "Data di layar yang belum disimpan akan diganti isi file. Lanjutkan?")) {
            return;
        }
        try {
            if (model.muatDariFile()) {
                catatLog("Data dimuat dari GUI");
                refreshSemua();
                setStatus("Data dimuat dari file (" + model.getJumlahTiket() + " tiket)");
            } else {
                DialogHelper.info("Muat Data", "Berkas data belum ada, tidak ada yang dimuat.");
            }
        } catch (IOException | ClassNotFoundException e) {
            DialogHelper.error("Gagal Memuat", "Data tidak dapat dibaca dari berkas: " + e.getMessage());
        }
    }


    private String jenisTerpilih() {
        if (rbVip.isSelected()) {
            return JENIS_VIP;
        }
        if (rbImax.isSelected()) {
            return JENIS_IMAX;
        }
        return JENIS_REGULER;
    }

    private void ubahPetunjukDetail() {
        switch (jenisTerpilih()) {
            case JENIS_VIP:
                tfDetail.setPromptText("Paket snack (contoh: Soda)");
                break;
            case JENIS_IMAX:
                tfDetail.setPromptText("Tipe studio (contoh: IMAX)");
                break;
            default:
                tfDetail.setPromptText("Nomor kursi (contoh: A1)");
        }
    }

    
    private Tiket ambilTiketTerpilih() {
        Tiket t = lvTiket.getSelectionModel().getSelectedItem();
        if (t == null) {
            DialogHelper.peringatan("Pilih Tiket", "Pilih satu tiket di daftar terlebih dahulu.");
        }
        return t;
    }

    private boolean terapkanDiskonJikaBisa(Tiket t, double persen) {
        if (t instanceof DapatDiskon) {
            ((DapatDiskon) t).terapkanDiskon(persen);
            return true;
        }
        return false;
    }

    private void klaimCashbackJikaBisa(Tiket t) {
        if (t instanceof DapatCashback) {
            ((DapatCashback) t).klaimCashback();
        }
    }

    private String susunDetailTiket(Tiket t) {
        String jenis = t.getClass().getSimpleName().replace("Tiket", "");
        String catatan = (t.getCatatan() == null || t.getCatatan().isBlank()) ? "-" : t.getCatatan();
        return "Jenis        : " + jenis
                + "\nPemesan      : " + t.getNamaPemesan()
                + "\nFilm         : " + t.getJudulFilm()
                + "\nHarga dasar  : Rp" + String.format("%,.0f", t.getHargaDasar())
                + "\nTotal        : Rp" + String.format("%,.0f", t.hitungTotalHarga())
                + "\nTayang       : " + susunTeksTayang(t)
                + "\nCatatan      : " + catatan;
    }

    private String susunTeksTayang(Tiket t) {
        LocalDate tanggal = t.getTanggalTayang();
        if (tanggal == null) {
            return "-";
        }
        String jam = t.getJamTayang() == null ? "" : " " + t.getJamTayang();
        return tanggal + jam;
    }

    
    private String[] pisahAnggota(String teks) {
        return teks.split(SEPARATOR_ANGGOTA, 2);
    }

    private void resetErrorTiket() {
        FormHelper.bersihkan(tfNama, lblErrNama);
        FormHelper.bersihkan(tfFilm, lblErrFilm);
        FormHelper.bersihkan(tfHarga, lblErrHarga);
        FormHelper.bersihkan(tfDetail, lblErrDetail);
        FormHelper.bersihkan(dpTanggal, lblErrTanggal);
        lblErrSetuju.setText("");
    }

    private void resetForm() {
        resetErrorTiket();
        tfNama.clear();
        tfFilm.clear();
        tfHarga.clear();
        tfDetail.clear();
        taCatatan.clear();
        dpTanggal.setValue(null);
        cbJam.setValue(JAM_DEFAULT);
        chkSetuju.setSelected(false);
        rbReguler.setSelected(true);
    }

    private void refreshSemua() {
        lvTiket.setItems(FXCollections.observableArrayList(model.getDaftarTiket()));
        cbTiket.setItems(FXCollections.observableArrayList(model.getDaftarTiket()));
        List<String> anggota = new ArrayList<>();
        for (Map.Entry<String, String> e : new TreeMap<>(model.getDataAnggota()).entrySet()) {
            anggota.add(e.getKey() + SEPARATOR_ANGGOTA + e.getValue());
        }
        lvAnggota.setItems(FXCollections.observableArrayList(anggota));
        cbMember.setItems(FXCollections.observableArrayList(anggota));
    }

    private void setStatus(String teks) {
        lblStatus.setText(teks);
    }

   
    private void catatLog(String teks) {
        try {
            LogTransaksi.catat(teks);
        } catch (IOException e) {
            setStatus("Peringatan: log tidak dapat ditulis (" + e.getMessage() + ")");
        }
    }
}