package com.wework.core.company.error;

import com.wework.global.error.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum CompanyErrorCode implements ErrorCode {

    BUSINESS_NUMBER_DUPLICATED(HttpStatus.CONFLICT, "이미 등록된 사업자등록번호입니다."),
    INVALID_COUNTRY_CODE(HttpStatus.BAD_REQUEST, "지원하지 않는 국가입니다."),
    INVALID_TIME_ZONE(HttpStatus.BAD_REQUEST, "올바르지 않은 시간대입니다."),
    COMPANY_NOT_FOUND(HttpStatus.NOT_FOUND, "회사를 찾을 수 없습니다.");

    private final HttpStatus status;
    private final String message;

    @Override
    public String getCode() { return name(); }

}
