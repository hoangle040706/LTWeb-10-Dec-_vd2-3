package vn.iotstar.image;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!full")
public class DemoImageStorage implements ImageStorage {
    private final Path directory=Path.of(".data", "uploads").toAbsolutePath().normalize();
    @Override public String save(byte[] image, String format) {
        try {
            Files.createDirectories(directory);
            String filename=UUID.randomUUID()+"."+format;
            Files.write(directory.resolve(filename),image);
            return "/uploads/"+filename;
        } catch(IOException ex) { throw new IllegalStateException("Không thể lưu ảnh",ex); }
    }
    public byte[] read(String filename) throws IOException {
        if (!filename.matches("[0-9a-f-]{36}\\.(png|jpg)")) throw new IOException("Ảnh không hợp lệ");
        return Files.readAllBytes(directory.resolve(filename));
    }
}
