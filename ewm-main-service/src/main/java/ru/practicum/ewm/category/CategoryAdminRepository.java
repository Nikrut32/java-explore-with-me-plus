package ru.practicum.ewm.category;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.practicum.ewm.categories.model.Category;

public interface CategoryAdminRepository extends JpaRepository<Category, Long> {
    boolean existsByName(String name);
}