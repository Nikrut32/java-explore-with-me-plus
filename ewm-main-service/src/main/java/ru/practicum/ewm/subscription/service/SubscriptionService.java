package ru.practicum.ewm.subscription.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.ewm.exception.ConflictException;
import ru.practicum.ewm.exception.NotFoundException;
import ru.practicum.ewm.subscription.dto.SubscriptionDto;
import ru.practicum.ewm.subscription.model.Subscription;
import ru.practicum.ewm.subscription.repository.SubscriptionRepository;
import ru.practicum.ewm.user.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;

    @Transactional
    public SubscriptionDto subscribe(Long subscriberId, Long initiatorId) {
        if (subscriberId == null || initiatorId == null) {
            throw new ConflictException("SubscriberId and initiatorId must not be null");
        }
        if (subscriberId.equals(initiatorId)) {
            throw new ConflictException("Cannot subscribe to yourself");
        }
        userRepository.findById(subscriberId)
                .orElseThrow(() -> new NotFoundException("User with id=" + subscriberId + " was not found"));
        userRepository.findById(initiatorId)
                .orElseThrow(() -> new NotFoundException("User with id=" + initiatorId + " was not found"));
        if (subscriptionRepository.existsBySubscriberIdAndInitiatorId(subscriberId, initiatorId)) {
            throw new ConflictException("Subscription already exists");
        }
        Subscription subscription = Subscription.builder()
                .subscriberId(subscriberId)
                .initiatorId(initiatorId)
                .createdOn(LocalDateTime.now())
                .build();
        return toDto(subscriptionRepository.save(subscription));
    }

    @Transactional
    public void unsubscribe(Long subscriberId, Long initiatorId) {
        if (subscriberId == null || initiatorId == null) {
            throw new ConflictException("SubscriberId and initiatorId must not be null");
        }
        if (!subscriptionRepository.existsBySubscriberIdAndInitiatorId(subscriberId, initiatorId)) {
            throw new NotFoundException("Subscription not found");
        }
        subscriptionRepository.deleteBySubscriberIdAndInitiatorId(subscriberId, initiatorId);
    }

    public List<SubscriptionDto> getUserSubscriptions(Long subscriberId) {
        userRepository.findById(subscriberId)
                .orElseThrow(() -> new NotFoundException("User with id=" + subscriberId + " was not found"));
        return subscriptionRepository.findAllBySubscriberId(subscriberId).stream()
                .map(this::toDto)
                .toList();
    }

    private SubscriptionDto toDto(Subscription subscription) {
        return SubscriptionDto.builder()
                .id(subscription.getId())
                .subscriberId(subscription.getSubscriberId())
                .initiatorId(subscription.getInitiatorId())
                .createdOn(subscription.getCreatedOn())
                .build();
    }
}