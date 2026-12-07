package ru.practicum.ewm.categories.service;

import org.springframework.data.domain.Limit;
import ru.practicum.ewm.categories.dto.CategoryDto;

import java.util.List;

public interface CategoryService {
    List<CategoryDto> getCategories(int lastId, Limit limit);

    CategoryDto getCategoryById(long id);
}
