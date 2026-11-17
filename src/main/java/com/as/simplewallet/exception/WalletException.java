package com.as.simplewallet.exception;

import com.as.simplewallet.util.MessageUtil;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class WalletException extends Exception {

    private final String code;
    private final HttpStatus status;
    private final Object[] args;

    public WalletException(String code, Object... args) {
        super(MessageUtil.getErrorMessage(code, args));
        this.code = code;
        this.status = MessageUtil.getErrorStatus(code);
        this.args = args;
    }
}