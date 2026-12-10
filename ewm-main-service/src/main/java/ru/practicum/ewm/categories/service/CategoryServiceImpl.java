package ru.practicum.ewm.categories.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.ewm.categories.dal.mappers.CategoryMapper;
import ru.practicum.ewm.categories.dto.CategoryDto;
import ru.practicum.ewm.categories.repository.CategoryRepository;
import ru.practicum.ewm.exception.NotFoundException;
import org.springframework.data.domain.PageRequest;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryServiceImpl implements  CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    public List<CategoryDto> getCategories(int offset, int limit) {
        return categoryRepository.findAllByOrderByIdAsc(PageRequest.of(offset / limit, limit)).stream()
                .map(categoryMapper::toDto)
                .toList();
    }

    @Override
    public CategoryDto getCategoryById(long id) {
        return categoryMapper.toDto(categoryRepository.findById(id).orElseThrow(()
                -> new NotFoundException("Category with id=" + id + " was not found")));
    }
}
