package com.as.simplewallet.payload.response;

import com.as.simplewallet.util.MessageUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalletResponse<T> {

    private boolean success;
    private String message;
    private T data;

    public static <T> WalletResponse<T> successResponse(String code, T data) {
        return WalletResponse.<T>builder()
                .success(true)
                .message(MessageUtil.getSuccessMessage(code))
                .data(data)
                .build();
    }

    public static <T> WalletResponse<T> errorResponse(String code, Object... args) {
        return WalletResponse.<T>builder()
                .success(false)
                .message(MessageUtil.getErrorMessage(code, args))
                .data(null)
                .build();
    }
}