package ru.practicum.ewm.subscription.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.practicum.ewm.subscription.model.Subscription;

import java.util.List;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    boolean existsBySubscriberIdAndInitiatorId(Long subscriberId, Long initiatorId);

    void deleteBySubscriberIdAndInitiatorId(Long subscriberId, Long initiatorId);

    List<Subscription> findAllBySubscriberId(Long subscriberId);
}