package com.wework.core.module.error;

import com.wework.global.error.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ModuleErrorCode implements ErrorCode {

    MODULE_DISABLED(HttpStatus.FORBIDDEN, "이 회사에서 사용하지 않는 기능입니다.");

    private final HttpStatus status;
    private final String message;

    @Override
    public String getCode() {
        return name();
    }
}