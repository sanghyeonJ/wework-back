package com.wework.core.company.dto;

import com.wework.core.company.entity.Company;
import com.wework.core.company.entity.CompanyStatus;
import lombok.Getter;

import java.time.Instant;

@Getter
public class CompanyListResponse {

    private final Long id;
    private final String name;
    private final String businessNumber;
    private final CompanyStatus status;
    private final long memberCount;
    private final Instant createdAt;

    private CompanyListResponse(Company company, long memberCount) {
        this.id = company.getId();
        this.name = company.getName();
        this.businessNumber = company.getBusinessNumber();
        this.status = company.getStatus();
        this.memberCount = memberCount;
        this.createdAt = company.getCreatedAt();
    }

    public static CompanyListResponse of(Company company, long memberCount) {
        return new CompanyListResponse(company, memberCount);
    }

}
