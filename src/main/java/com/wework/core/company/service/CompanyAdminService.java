package com.wework.core.company.service;

import com.wework.core.company.dto.CompanyAdminResponse;
import com.wework.core.company.entity.Company;
import com.wework.core.company.repository.CompanyRepository;
import com.wework.global.util.PageUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CompanyAdminService {

    private final CompanyRepository companyRepository;

    // 회사 목록 (검색어가 비어 있으면 전체)
    public Page<CompanyAdminResponse> getCompanies(String keyword, Pageable pageable) {
        // 검색어를 like에 쓸 모양("%소문자%")으로 만듦, 비어 있으면 null
        String pattern = (keyword == null || keyword.isBlank())
                ? null
                : "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";

        // sort는 버리고 size 상한을 거는 새 Pageable
        Pageable safePageable = PageUtils.limit(pageable);
        Page<Company> companies = companyRepository.search(pattern, safePageable);

        return companies.map(CompanyAdminResponse::of);
    }

}
