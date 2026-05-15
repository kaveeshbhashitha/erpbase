package com.erp.erpbase.category;

import com.erp.erpbase.common.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return repository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public Category getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new BusinessException("Category not found with id: " + id));
    }

    public Category save(Category category) {
        return repository.save(category);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new BusinessException("Category not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
