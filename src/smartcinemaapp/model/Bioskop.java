package smartcinemaapp.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;


public class Bioskop {

    public static final String DEFAULT_FILE_DATA = "data_cinema.dat";

    private final String pathData;
    private final ArrayList<Tiket> daftarTiket = new ArrayList<>();
    private final HashMap<String, String> dataAnggota = new HashMap<>();

    public Bioskop() {
        this(DEFAULT_FILE_DATA);
    }

   
    public Bioskop(String pathData) {
        Validasi.wajibIsi(pathData, "Path file data");
        this.pathData = pathData;
    }

    public List<Tiket> getDaftarTiket() {
        return Collections.unmodifiableList(daftarTiket);
    }

  
    public Map<String, String> getDataAnggota() {
        return Collections.unmodifiableMap(dataAnggota);
    }

    public int getJumlahTiket() {
        return daftarTiket.size();
    }

    public int getJumlahAnggota() {
        return dataAnggota.size();
    }

    

    
    public void pastikanTiketBelumAda(String nama, String film, LocalDate tanggal) {
        for (Tiket t : daftarTiket) {
            if (t.getNamaPemesan().equalsIgnoreCase(nama)
                    && t.getJudulFilm().equalsIgnoreCase(film)
                    && Objects.equals(t.getTanggalTayang(), tanggal)) {
                throw new IllegalArgumentException(
                        "Tiket dengan nama, film, dan tanggal yang sama sudah ada.");
            }
        }
    }

    
    public void tambahTiket(Tiket tiket) {
        if (tiket == null) {
            throw new IllegalArgumentException("Tiket tidak boleh kosong.");
        }
        pastikanTiketBelumAda(tiket.getNamaPemesan(), tiket.getJudulFilm(), tiket.getTanggalTayang());
        daftarTiket.add(tiket);
    }

    
    public boolean hapusTiket(Tiket tiket) {
        return daftarTiket.remove(tiket);
    }

    
    public String ubahNamaPemesan(Tiket tiket, String namaBaru) {
        if (tiket == null || !daftarTiket.contains(tiket)) {
            throw new IllegalArgumentException("Tiket tidak terdaftar di sistem.");
        }
        String lama = tiket.getNamaPemesan();
        tiket.setNamaPemesan(namaBaru);
        return lama;
    }

    
    public List<Tiket> cariTiket(String kataKunci) throws TiketTidakDitemukanException {
        Validasi.wajibIsi(kataKunci, "Kata kunci pencarian");
        String kata = kataKunci.trim().toLowerCase();
        List<Tiket> cocok = new ArrayList<>();
        for (Tiket t : daftarTiket) {
            if (t.getNamaPemesan().toLowerCase().contains(kata)
                    || t.getJudulFilm().toLowerCase().contains(kata)) {
                cocok.add(t);
            }
        }
        if (cocok.isEmpty()) {
            throw new TiketTidakDitemukanException(
                    "Tiket dengan kata kunci '" + kataKunci.trim() + "' tidak ditemukan!");
        }
        return Collections.unmodifiableList(cocok);
    }

    public void pastikanNpmBelumTerdaftar(String npm) {
        String pemilik = dataAnggota.get(npm);
        if (pemilik != null) {
            throw new IllegalArgumentException("NPM sudah terdaftar atas nama " + pemilik + ".");
        }
    }

   
    public void tambahAnggota(String npm, String nama) {
        Validasi.validasiNpm(npm);
        Validasi.validasiNama(nama);
        String kunci = npm.trim();
        pastikanNpmBelumTerdaftar(kunci);
        dataAnggota.put(kunci, nama.trim());
    }

   
    public boolean hapusAnggota(String npm) {
        return dataAnggota.remove(npm) != null;
    }

   
    public void simpanKeFile() throws IOException {
        try (ObjectOutputStream keluar = new ObjectOutputStream(new FileOutputStream(pathData))) {
            keluar.writeObject(daftarTiket);
            keluar.writeObject(dataAnggota);
        }
    }

   
    @SuppressWarnings("unchecked")
    public boolean muatDariFile() throws IOException, ClassNotFoundException {
        File berkas = new File(pathData);
        if (!berkas.exists()) {
            return false;
        }
        try (ObjectInputStream masuk = new ObjectInputStream(new FileInputStream(berkas))) {
            ArrayList<Tiket> tiketDimuat = (ArrayList<Tiket>) masuk.readObject();
            HashMap<String, String> anggotaDimuat = (HashMap<String, String>) masuk.readObject();
            daftarTiket.clear();
            dataAnggota.clear();
            daftarTiket.addAll(tiketDimuat);
            dataAnggota.putAll(anggotaDimuat);
            Tiket.totalTiketDibuat = daftarTiket.size();
        } catch (ClassCastException e) {
            throw new IOException("Format berkas data tidak valid.", e);
        }
        return true;
    }
}