package smartcinemaapp.view;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;


public final class KeluaranKonsol {

    private KeluaranKonsol() {
    }

    
    public static String tangkap(Runnable aksi) {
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