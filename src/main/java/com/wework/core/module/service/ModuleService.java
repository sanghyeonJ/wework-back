package com.wework.core.module.service;

import com.wework.core.company.entity.Company;
import com.wework.core.module.entity.CompanyModule;
import com.wework.core.module.entity.ModuleCode;
import com.wework.core.module.error.ModuleErrorCode;
import com.wework.core.module.repository.CompanyModuleRepository;
import com.wework.global.error.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ModuleService {

    private final CompanyModuleRepository companyModuleRepository;

    public List<ModuleCode> getEnabledModules(Long companyId) {
        return companyModuleRepository
                .findAllByCompanyIdOrderByModuleCodeAsc(companyId)
                .stream()
                .map(CompanyModule::getModuleCode)
                .toList();
    }

    public void checkEnabled(Long companyId, ModuleCode moduleCode) {
        if (companyId == null || !companyModuleRepository.existsByCompanyIdAndModuleCode(companyId, moduleCode)) {
            throw new BusinessException(ModuleErrorCode.MODULE_DISABLED);
        }
    }

    // 회사의 켜진 모듈을 요청한 목록과 똑같이 맞춤 (모자란 건 켜고 남는 건 끔, 모듈 데이터는 그대로 둠)
    @Transactional
    public void updateEnabledModules(Company company, Collection<ModuleCode> modules) {
        Set<ModuleCode> requested = Set.copyOf(modules);
        List<CompanyModule> companyModules = companyModuleRepository.findAllByCompanyIdOrderByModuleCodeAsc(company.getId());

        // 요청에 없는 모듈은 끔 (행만 지움)
        List<CompanyModule> toDelete = companyModules.stream().filter(row -> !requested.contains(row.getModuleCode())).toList();
        companyModuleRepository.deleteAll(toDelete);

        // 아직 안 켜진 모듈은 켬
        Set<ModuleCode> current = companyModules.stream().map(CompanyModule::getModuleCode).collect(Collectors.toSet());
        List<CompanyModule> toAdd = requested.stream()
                .filter(code -> !current.contains(code))
                .map(code -> CompanyModule.create(company, code))
                .toList();
        companyModuleRepository.saveAll(toAdd);
    }

}
