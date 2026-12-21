package com.wework.core.company.dto;

import com.wework.core.company.entity.Company;
import com.wework.core.company.entity.CompanyStatus;
import lombok.Getter;

@Getter
public class CompanyAdminResponse {

    private final Long id;
    private final String name;
    private final String businessNumber;
    private final String countryCode;
    private final String timeZone;
    private final CompanyStatus status;

    private CompanyAdminResponse(Company company) {
        this.id = company.getId();
        this.name = company.getName();
        this.businessNumber = company.getBusinessNumber();
        this.countryCode = company.getCountryCode();
        this.timeZone = company.getTimeZone();
        this.status = company.getStatus();
    }

    public static CompanyAdminResponse of(Company company) {
        return new CompanyAdminResponse(company);
    }

}
