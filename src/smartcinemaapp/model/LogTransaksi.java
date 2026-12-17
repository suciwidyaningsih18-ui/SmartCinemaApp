package smartcinemaapp.model;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;


public final class LogTransaksi {

    public static final String DEFAULT_FILE_LOG = "log_transaksi.txt";

    private LogTransaksi() {
    }

    
    public static void catat(String teks) throws IOException {
        catat(DEFAULT_FILE_LOG, teks);
    }

   
    public static void catat(String pathLog, String teks) throws IOException {
        try (FileWriter penulis = new FileWriter(pathLog, true)) {
            penulis.write(teks + "\n");
        }
    }

   
    public static String baca() throws IOException {
        return baca(DEFAULT_FILE_LOG);
    }

    
    public static String baca(String pathLog) throws IOException {
        File berkas = new File(pathLog);
        if (!berkas.exists()) {
            return "";
        }
        StringBuilder isi = new StringBuilder();
        try (BufferedReader pembaca = new BufferedReader(new FileReader(berkas))) {
            String baris;
            while ((baris = pembaca.readLine()) != null) {
                isi.append(baris).append("\n");
            }
        }
        return isi.toString();
    }
}