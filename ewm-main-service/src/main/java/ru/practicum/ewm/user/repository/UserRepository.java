package ru.practicum.ewm.user.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.practicum.ewm.user.model.User;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmail(String email);

    @Query(value = "SELECT * FROM users WHERE id IN :ids ORDER BY id OFFSET :offset LIMIT :limit", nativeQuery = true)
    List<User> findAllByIdIn(@Param("ids") List<Long> ids, @Param("offset") int offset, @Param("limit") int limit);

    @Query(value = "SELECT * FROM users ORDER BY id OFFSET :offset LIMIT :limit", nativeQuery = true)
    List<User> findAllWithOffset(@Param("offset") int offset, @Param("limit") int limit);
}