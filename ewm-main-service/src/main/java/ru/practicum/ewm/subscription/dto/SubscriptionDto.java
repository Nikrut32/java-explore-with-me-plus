package ru.practicum.ewm.subscription.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubscriptionDto {
    private Long id;
    private Long subscriberId;
    private Long initiatorId;
    private LocalDateTime createdOn;
}