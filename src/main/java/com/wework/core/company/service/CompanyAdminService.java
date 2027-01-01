package com.wework.core.company.service;

import com.wework.core.company.dto.CompanyAdminResponse;
import com.wework.core.company.dto.CompanyCreateRequest;
import com.wework.core.company.dto.CompanyListResponse;
import com.wework.core.company.dto.CompanyModulesResponse;
import com.wework.core.company.entity.Company;
import com.wework.core.company.error.CompanyErrorCode;
import com.wework.core.company.repository.CompanyRepository;
import com.wework.core.member.service.MemberService;
import com.wework.core.module.entity.ModuleCode;
import com.wework.core.module.service.ModuleService;
import com.wework.global.error.BusinessException;
import com.wework.global.util.PageUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CompanyAdminService {

    private static final Set<String> SUPPORTED_COUNTRIES = Set.of("KR", "JP");

    private final CompanyRepository companyRepository;
    private final ModuleService moduleService;
    private final MemberService memberService;

    // 회사 목록 (검색어가 비어 있으면 전체, 회사별 활성 회원 수 포함)
    public Page<CompanyListResponse> getCompanies(String keyword, Pageable pageable) {
        // 검색어를 like에 쓸 모양("%소문자%")으로 만듦, 비어 있으면 null
        String pattern = (keyword == null || keyword.isBlank())
                ? null
                : "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";

        // sort는 버리고 size 상한을 거는 새 Pageable
        Pageable safePageable = PageUtils.limit(pageable);
        Page<Company> companies = companyRepository.search(pattern, safePageable);

        // 이번 페이지에 보이는 회사들의 번호만 모음 (전체 회사가 아니라 이 페이지 분만 센다)
        List<Company> listCompanies = companies.getContent();
        List<Long> companyIds = listCompanies.stream()
                .map(Company::getId)
                .toList();

        // 회사별 활성 회원 수를 질의 한 번으로 가져옴 (회원이 없는 회사는 0)
        Map<Long, Long> counts = memberService.getActiveMemberCounts(companyIds);

        // 각 회사에 회원 수를 붙여 목록 응답으로 바꿈
        return companies.map(company -> CompanyListResponse.of(company, counts.get(company.getId())));
    }

    // 회사 등록 (요청에 켜 줄 모듈이 있으면 같이 켬)
    @Transactional
    public CompanyAdminResponse createCompany(CompanyCreateRequest request) {
        // 국가 코드를 정리하고 지원하는 국가인지 확인
        String countryCode = request.getCountryCode().trim().toUpperCase(Locale.ROOT);
        if (!SUPPORTED_COUNTRIES.contains(countryCode)) {
            throw new BusinessException(CompanyErrorCode.INVALID_COUNTRY_CODE);
        }

        // 존재하는 시간대인지 확인 (Asia/Seoul 같은 지역 이름만 허용)
        String timeZone = request.getTimeZone().trim();
        if (!ZoneId.getAvailableZoneIds().contains(timeZone)) {
            throw new BusinessException(CompanyErrorCode.INVALID_TIME_ZONE);
        }

        // 사업자등록번호 중복 확인 (저장되는 값과 같게 trim한 값으로 검사)
        String businessNumber = request.getBusinessNumber().trim();
        if (companyRepository.existsByBusinessNumber(businessNumber)) {
            throw new BusinessException(CompanyErrorCode.BUSINESS_NUMBER_DUPLICATED);
        }

        Company company = Company.create(request.getName().trim(), businessNumber, countryCode, timeZone);
        Company saved = companyRepository.save(company);

        // 안 보냈으면(null) 켜 줄 모듈 없음으로 처리
        List<ModuleCode> modules = request.getModules() == null ? List.of() : request.getModules();
        // 저장된 회사에 요청한 모듈을 켬
        moduleService.updateEnabledModules(saved, modules);

        return CompanyAdminResponse.of(saved);
    }

    // 회사 상세
    public CompanyAdminResponse getCompany(Long id) {
        Company company = findCompany(id);
        return CompanyAdminResponse.of(company);
    }

    // 회사 이름 수정 (바뀐 값은 트랜잭션이 끝날 때 자동으로 저장됨)
    @Transactional
    public CompanyAdminResponse updateCompany(Long id, String name) {
        Company company = findCompany(id);
        company.updateName(name.trim());

        return CompanyAdminResponse.of(company);
    }

    // 회사에 지금 켜진 모듈 (없는 회사면 404)
    public CompanyModulesResponse getCompanyModules(Long id) {
        Company company = findCompany(id);

        List<ModuleCode> modules = moduleService.getEnabledModules(company.getId());
        return CompanyModulesResponse.of(modules);
    }

    // 회사의 켜진 모듈을 요청한 목록과 똑같이 맞춤 (없는 회사면 404)
    @Transactional
    public CompanyModulesResponse updateCompanyModules(Long id, List<ModuleCode> modules) {
        Company company = findCompany(id);

        moduleService.updateEnabledModules(company, modules);
        List<ModuleCode> enabledModules = moduleService.getEnabledModules(id);

        return CompanyModulesResponse.of(enabledModules);
    }

    // 회사를 찾고, 없으면 404
    private Company findCompany(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new BusinessException(CompanyErrorCode.COMPANY_NOT_FOUND));
    }

}
