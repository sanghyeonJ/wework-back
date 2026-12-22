package com.wework.core.company.controller;

import com.wework.core.company.dto.CompanyAdminResponse;
import com.wework.core.company.dto.CompanyCreateRequest;
import com.wework.core.company.dto.CompanyUpdateRequest;
import com.wework.core.company.service.CompanyAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @Operation(
            summary = "회사 등록",
            description = "회사를 새로 등록합니다. 국가는 KR 또는 JP만 가능하고(INVALID_COUNTRY_CODE), 시간대는 Asia/Seoul 같은 지역 이름만 가능합니다(INVALID_TIME_ZONE). 이미 등록된 사업자등록번호면 409(BUSINESS_NUMBER_DUPLICATED)입니다. 켜 줄 모듈(modules)은 아직 반영되지 않습니다."
    )
    @PostMapping
    public ResponseEntity<CompanyAdminResponse> createCompany(
            @Valid @RequestBody CompanyCreateRequest request
            ) {
        CompanyAdminResponse response = companyAdminService.createCompany(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "회사 상세 조회",
            description = "회사 하나의 정보를 조회합니다. 없는 회사면 404(COMPANY_NOT_FOUND)입니다."
    )
    @GetMapping("/{id}")
    public ResponseEntity<CompanyAdminResponse> getCompany(
            @PathVariable Long id
    ) {
        CompanyAdminResponse response = companyAdminService.getCompany(id);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "회사 이름 수정",
            description = "회사 이름만 수정합니다. 사업자등록번호·국가·시간대는 바꿀 수 없고, 보내도 무시됩니다. 없는 회사면 404(COMPANY_NOT_FOUND)입니다."
    )
    @PatchMapping("/{id}")
    public ResponseEntity<CompanyAdminResponse> updateCompany(
            @PathVariable Long id,
            @Valid @RequestBody CompanyUpdateRequest request
            ) {
        CompanyAdminResponse response = companyAdminService.updateCompany(id, request.getName());
        return ResponseEntity.ok(response);
    }

}
