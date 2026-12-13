package vn.iotstar.image;

import java.io.IOException;
import java.io.ByteArrayInputStream;
import javax.imageio.ImageIO;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.iotstar.product.ProductService;

@Controller
public class ImageController {
    private final ImageStorage storage;
    private final ProductService products;
    public ImageController(ImageStorage storage, ProductService products) { this.storage=storage; this.products=products; }
    @PostMapping("/products/{id}/image")
    String upload(Authentication auth, @PathVariable Long id, @RequestParam MultipartFile image, RedirectAttributes flash) throws IOException {
        products.find(auth.getName(), id);
        try {
            if (image.isEmpty() || image.getSize()>5_000_000) throw new IllegalArgumentException("Ảnh phải có dung lượng tối đa 5 MB");
            byte[] bytes=image.getBytes();
            String format=detect(bytes);
            String url=storage.save(bytes,format);
            products.setImage(auth.getName(),id,url);
            flash.addFlashAttribute("success","Đã cập nhật ảnh sản phẩm.");
        } catch (IllegalArgumentException ex) { flash.addFlashAttribute("error",ex.getMessage()); }
        return "redirect:/products/"+id+"/edit";
    }
    private String detect(byte[] bytes) {
        try (var input = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IllegalArgumentException("Tệp không phải ảnh PNG hoặc JPEG hợp lệ");
            var reader = readers.next();
            try {
                reader.setInput(input);
                String format = reader.getFormatName().toLowerCase(java.util.Locale.ROOT);
                if (!format.equals("png") && !format.equals("jpeg"))
                    throw new IllegalArgumentException("Chỉ chấp nhận ảnh PNG hoặc JPEG");
                int width = reader.getWidth(0), height = reader.getHeight(0);
                if (width < 1 || height < 1 || width > 4000 || height > 4000)
                    throw new IllegalArgumentException("Kích thước ảnh phải từ 1 đến 4000 px mỗi chiều");
                reader.read(0);
                return format.equals("jpeg") ? "jpg" : "png";
            } finally { reader.dispose(); }
        } catch (IOException ex) {
            throw new IllegalArgumentException("Tệp ảnh bị lỗi hoặc không hợp lệ", ex);
        }
    }
}
