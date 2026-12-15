package ru.practicum.ewm.event.repository;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import ru.practicum.ewm.event.model.Event;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EventSpecification {

    public static Specification<Event> getSpecification(
            String text,
            List<Long> categories,
            Boolean paid,
            LocalDateTime rangeStart,
            LocalDateTime rangeEnd,
            Boolean onlyAvailable
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (text != null && !text.isBlank()) {
                String pattern = "%" + text.toLowerCase() + "%";
                Predicate byAnnotation = cb.like(cb.lower(root.get("annotation")), pattern);
                Predicate byDescription = cb.like(cb.lower(root.get("description")), pattern);
                predicates.add(cb.or(byAnnotation, byDescription));
            }

            if (categories != null && !categories.isEmpty()) {
                predicates.add(root.get("category").get("id").in(categories));
            }

            if (paid != null) {
                predicates.add(cb.equal(root.get("paid"), paid));
            }

            if (rangeStart != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("eventDate"), rangeStart));
            }

            if (rangeEnd != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("eventDate"), rangeEnd));
            }

            if (Boolean.TRUE.equals(onlyAvailable)) {
                Predicate noLimit = cb.equal(root.get("participantLimit"), 0);
                Predicate hasSpace = cb.lessThan(
                        root.get("confirmedRequests"),
                        root.get("participantLimit")
                );
                predicates.add(cb.or(noLimit, hasSpace));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}