package vn.iotstar.service.impl;

import com.cloudinary.Cloudinary;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.service.CloudinaryService;
import vn.iotstar.service.CloudinaryUploadResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CloudinaryServiceImpl implements CloudinaryService {
    private static final Logger log = LoggerFactory.getLogger(CloudinaryServiceImpl.class);
    private final Cloudinary cloudinary;

    @Value("${cloudinary.cloud-name:}")
    private String cloudName;

    @Override
    public CloudinaryUploadResult upload(MultipartFile file) {
        if (file == null || file.isEmpty())
            throw new IllegalArgumentException("Chưa chọn ảnh");
        String type = file.getContentType();
        if (type == null || !type.startsWith("image/"))
            throw new IllegalArgumentException("Chỉ cho phép file hình ảnh");

        if (isPlaceholderCloudConfig()) {
            return saveLocalFallback(file);
        }

        try {
            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    Map.of("folder", "shop/products")
            );
            return new CloudinaryUploadResult(
                    String.valueOf(result.get("secure_url")),
                    String.valueOf(result.get("public_id"))
            );
        } catch (Exception e) {
            log.warn("Cloudinary upload thất bại ({}), lưu file cục bộ trong uploads/products.", e.getMessage());
            return saveLocalFallback(file);
        }
    }

    @Override
    public void delete(String publicId) {
        if (publicId == null || publicId.isBlank() || publicId.startsWith("local:") || publicId.startsWith("demo-")) {
            return;
        }
        if (isPlaceholderCloudConfig()) {
            return;
        }
        try {
            cloudinary.uploader().destroy(
                    publicId, Map.of("resource_type", "image")
            );
        } catch (Exception e) {
            log.warn("Xóa ảnh Cloudinary thất bại: {}", e.getMessage());
        }
    }

    private boolean isPlaceholderCloudConfig() {
        return cloudName == null || cloudName.isBlank()
                || cloudName.contains("your_cloud")
                || cloudName.equals("fdfdfdf");
    }

    private CloudinaryUploadResult saveLocalFallback(MultipartFile file) {
        try {
            String orig = file.getOriginalFilename() != null ? file.getOriginalFilename() : "product.png";
            String clean = orig.replaceAll("[^a-zA-Z0-9._-]", "_");
            String name = UUID.randomUUID().toString().substring(0, 8) + "_" + clean;
            Path dir = Paths.get("uploads", "products").toAbsolutePath().normalize();
            Files.createDirectories(dir);
            Path target = dir.resolve(name);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return new CloudinaryUploadResult("/uploads/products/" + name, "local:" + name);
        } catch (Exception e) {
            throw new IllegalStateException("Lưu ảnh cục bộ thất bại", e);
        }
    }
}
