package com.community.groupbuying.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.community.groupbuying.dto.CategoryRequest;
import com.community.groupbuying.entity.Category;

import java.util.List;

public interface CategoryService extends IService<Category> {
    List<Category> listActive();
    Category add(CategoryRequest request);
    Category update(Long id, CategoryRequest request);
    void delete(Long id);
}
