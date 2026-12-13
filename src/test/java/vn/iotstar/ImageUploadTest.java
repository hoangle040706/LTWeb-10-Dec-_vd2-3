package vn.iotstar;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.product.ProductService;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ImageUploadTest {
    @Autowired MockMvc mvc;
    @Autowired ProductService products;
    @Test void acceptsRealPngAndRejectsTruncatedFile() throws Exception {
        var valid=products.create("user@iotstar.local","Ảnh tốt","",BigDecimal.ONE);
        byte[] png=Base64.getDecoder().decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+/lO8AAAAASUVORK5CYII=");
        mvc.perform(multipart("/products/"+valid.id()+"/image")
                .file(new MockMultipartFile("image","tiny.png","image/png",png))
                .with(user("user@iotstar.local").roles("USER")).with(csrf()))
            .andExpect(redirectedUrl("/products/"+valid.id()+"/edit"));
        assertTrue(products.find("user@iotstar.local",valid.id()).imageUrl().startsWith("/uploads/"));

        var invalid=products.create("user@iotstar.local","Ảnh lỗi","",BigDecimal.ONE);
        mvc.perform(multipart("/products/"+invalid.id()+"/image")
                .file(new MockMultipartFile("image","bad.png","image/png",new byte[]{(byte)137,80,78,71,13,10,26,10}))
                .with(user("user@iotstar.local").roles("USER")).with(csrf()))
            .andExpect(redirectedUrl("/products/"+invalid.id()+"/edit"));
        assertNull(products.find("user@iotstar.local",invalid.id()).imageUrl());
    }
}
