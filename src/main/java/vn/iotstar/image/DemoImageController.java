package vn.iotstar.image;

import java.io.IOException;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@Profile("!full")
public class DemoImageController {
    private final DemoImageStorage storage;
    public DemoImageController(DemoImageStorage storage) { this.storage=storage; }
    @GetMapping("/uploads/{filename}")
    ResponseEntity<byte[]> image(@PathVariable String filename) throws IOException {
        return ResponseEntity.ok().contentType(filename.endsWith(".png")?MediaType.IMAGE_PNG:MediaType.IMAGE_JPEG).body(storage.read(filename));
    }
}
