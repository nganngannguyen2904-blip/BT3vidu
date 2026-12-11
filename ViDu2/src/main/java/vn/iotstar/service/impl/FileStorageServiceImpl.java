package vn.iotstar.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.service.FileStorageService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    @Override
    public String store(MultipartFile file, String subFolder) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Chỉ cho phép upload file hình ảnh.");
        }
        String original = file.getOriginalFilename() != null ? file.getOriginalFilename() : "image.png";
        String cleanName = original.replaceAll("[^a-zA-Z0-9._-]", "_");
        String fileName = UUID.randomUUID().toString().substring(0, 8) + "_" + cleanName;

        try {
            Path folder = Paths.get("uploads", subFolder).toAbsolutePath().normalize();
            Files.createDirectories(folder);
            Path target = folder.resolve(fileName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + subFolder + "/" + fileName;
        } catch (IOException e) {
            throw new IllegalStateException("Lưu file thất bại.", e);
        }
    }
}
