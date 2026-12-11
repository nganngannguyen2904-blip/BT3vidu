package vn.iotstar.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.iotstar.entity.Category;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    @Query("""
            select c from Category c
            where lower(c.name) like lower(concat('%', :keyword, '%'))
               or lower(coalesce(c.description, '')) like lower(concat('%', :keyword, '%'))
            """)
    Page<Category> search(@Param("keyword") String keyword, Pageable pageable);
}
