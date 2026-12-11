package vn.iotstar.service;

import org.springframework.data.domain.Page;
import vn.iotstar.dto.CategoryDTO;

import java.util.List;

public interface CategoryService {
    List<CategoryDTO> findAllList();

    Page<CategoryDTO> findAll(String keyword, int page, int size);

    CategoryDTO findById(Long id);

    CategoryDTO create(CategoryDTO dto);

    CategoryDTO update(Long id, CategoryDTO dto);

    void delete(Long id);

    long countCategories();
}
