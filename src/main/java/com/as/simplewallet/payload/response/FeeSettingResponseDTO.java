package com.as.simplewallet.payload.response;

import com.as.simplewallet.enums.FeeTypeEnums;
import com.as.simplewallet.enums.TransactionTypeEnums;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeeSettingResponseDTO {

    private TransactionTypeEnums type;
    private FeeTypeEnums feeType;
    private BigDecimal feeValue;
    private boolean active;
}