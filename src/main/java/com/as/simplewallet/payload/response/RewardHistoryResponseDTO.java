package com.as.simplewallet.payload.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RewardHistoryResponseDTO {

    private Integer historyId;
    private Integer points;
    private Integer balanceAfter;
    private String reason;
    private String referenceNo;
    private LocalDateTime createdAt;
}