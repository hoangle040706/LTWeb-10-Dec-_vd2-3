package vn.iotstar.image;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("full")
public class CloudinaryImageStorage implements ImageStorage {
    private final Cloudinary cloudinary;
    public CloudinaryImageStorage(@Value("${app.cloudinary.url}") String url) { this.cloudinary=new Cloudinary(url); }
    @Override public String save(byte[] image, String format) {
        try {
            var result=cloudinary.uploader().upload(image,ObjectUtils.asMap("folder","iotstar-shop/products","resource_type","image"));
            return (String) result.get("secure_url");
        } catch(IOException ex) { throw new IllegalStateException("Không thể tải ảnh lên Cloudinary",ex); }
    }
}
