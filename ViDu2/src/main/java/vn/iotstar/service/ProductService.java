package vn.iotstar.service;

import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.dto.ProductDTO;

import java.util.List;

public interface ProductService {
    Page<ProductDTO> findAll(String keyword, Long categoryId, int page, int size);

    List<ProductDTO> findRecent(int limit);

    ProductDTO findById(Long id);

    ProductDTO create(ProductDTO dto, MultipartFile imageFile, Long userId);

    ProductDTO update(Long id, ProductDTO dto, MultipartFile imageFile);

    void delete(Long id);

    long countProducts();

    long countByUser(Long userId);
}
