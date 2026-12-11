package vn.iotstar.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.dto.CategoryDTO;
import vn.iotstar.entity.Category;
import vn.iotstar.mapper.CategoryMapper;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.service.CategoryService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDTO> findAllList() {
        return categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(c -> {
                    CategoryDTO dto = categoryMapper.toDto(c);
                    dto.setProductCount(productRepository.countByCategoryId(c.getId()));
                    return dto;
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CategoryDTO> findAll(String keyword, int page, int size) {
        String kw = keyword == null ? "" : keyword.trim();
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1), Sort.by(Sort.Direction.DESC, "id"));
        Page<Category> result = kw.isEmpty()
                ? categoryRepository.findAll(pageable)
                : categoryRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(kw, kw, pageable);
        return result.map(c -> {
            CategoryDTO dto = categoryMapper.toDto(c);
            dto.setProductCount(productRepository.countByCategoryId(c.getId()));
            return dto;
        });
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryDTO findById(Long id) {
        Category c = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Danh mục không tồn tại."));
        CategoryDTO dto = categoryMapper.toDto(c);
        dto.setProductCount(productRepository.countByCategoryId(id));
        return dto;
    }

    @Override
    @Transactional
    public CategoryDTO create(CategoryDTO dto) {
        if (categoryRepository.existsByNameIgnoreCase(dto.getName().trim())) {
            throw new IllegalArgumentException("Tên danh mục đã tồn tại.");
        }
        Category entity = categoryMapper.toEntity(dto);
        entity.setName(dto.getName().trim());
        return categoryMapper.toDto(categoryRepository.save(entity));
    }

    @Override
    @Transactional
    public CategoryDTO update(Long id, CategoryDTO dto) {
        Category entity = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Danh mục không tồn tại."));
        if (!entity.getName().equalsIgnoreCase(dto.getName().trim())
                && categoryRepository.existsByNameIgnoreCase(dto.getName().trim())) {
            throw new IllegalArgumentException("Tên danh mục đã tồn tại.");
        }
        entity.setName(dto.getName().trim());
        entity.setDescription(dto.getDescription());
        return categoryMapper.toDto(categoryRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (productRepository.countByCategoryId(id) > 0) {
            throw new IllegalArgumentException("Không thể xóa danh mục đang có sản phẩm.");
        }
        categoryRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long countCategories() {
        return categoryRepository.count();
    }
}
