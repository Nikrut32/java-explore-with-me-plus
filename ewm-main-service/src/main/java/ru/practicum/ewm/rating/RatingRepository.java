package ru.practicum.ewm.rating;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.practicum.ewm.rating.model.Rating;
import ru.practicum.ewm.rating.model.RatingType;

import java.util.List;
import java.util.Optional;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {

    Optional<Rating> findByEventIdAndUserId(Long eventId, Long userId);

    Long deleteByEventIdAndUserId(Long eventId, Long userId);

    Long countByEventIdAndRatingType(Long eventId, RatingType ratingType);

    @Query("""
            select r.event.id as eventId, count(r.event.id) as cnt
            from Rating as r
            where r.event.id in ?1 and r.ratingType = ?2
            group by r.event.id
            """)
    List<RatingCountProjection> getRatingsByRatingType(List<Long> eventIds, RatingType ratingType);

    interface RatingCountProjection {
        Long getEventId();

        Long getCnt();
    }
}
