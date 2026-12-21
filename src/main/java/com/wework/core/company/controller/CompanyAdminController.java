package com.wework.core.company.controller;

import com.wework.core.company.dto.CompanyAdminResponse;
import com.wework.core.company.service.CompanyAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "최고관리자 - 회사")
@RestController
@RequestMapping("/api/admin/companies")
@RequiredArgsConstructor
public class CompanyAdminController {

    private final CompanyAdminService companyAdminService;

    @Operation(
            summary = "회사 목록 조회",
            description = "회사 이름 또는 사업자등록번호로 검색합니다(keyword를 안 보내면 전체). 최근 등록한 회사부터 보여 주며 sort 값은 무시됩니다. size 기본 20, 최대 100입니다."
    )
    @GetMapping
    public ResponseEntity<Page<CompanyAdminResponse>> getCompanies(
            @RequestParam(required = false) String keyword,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable
            ) {
        return ResponseEntity.ok(
                companyAdminService.getCompanies(keyword, pageable)
        );
    }

}
