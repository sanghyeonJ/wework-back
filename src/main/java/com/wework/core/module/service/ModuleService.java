package com.wework.core.module.service;

import com.wework.core.module.entity.CompanyModule;
import com.wework.core.module.entity.ModuleCode;
import com.wework.core.module.error.ModuleErrorCode;
import com.wework.core.module.repository.CompanyModuleRepository;
import com.wework.global.error.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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

}
