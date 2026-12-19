package ru.practicum.ewm.subscription.controller;

import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.practicum.ewm.subscription.dto.SubscriptionDto;
import ru.practicum.ewm.subscription.service.SubscriptionService;

import java.util.List;

@RestController
@RequestMapping("/users/{userId}/subscriptions")
@RequiredArgsConstructor
@Validated
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubscriptionDto subscribe(
            @PathVariable @Positive Long userId,
            @RequestParam @Positive Long initiatorId) {
        return subscriptionService.subscribe(userId, initiatorId);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unsubscribe(
            @PathVariable @Positive Long userId,
            @RequestParam @Positive Long initiatorId) {
        subscriptionService.unsubscribe(userId, initiatorId);
    }

    @GetMapping
    public List<SubscriptionDto> getSubscriptions(
            @PathVariable @Positive Long userId) {
        return subscriptionService.getUserSubscriptions(userId);
    }
}