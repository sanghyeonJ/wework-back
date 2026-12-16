package com.wework.core.module.repository;

import com.wework.core.module.entity.CompanyModule;
import com.wework.core.module.entity.ModuleCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompanyModuleRepository extends JpaRepository<CompanyModule, Long> {

    boolean existsByCompanyIdAndModuleCode(Long companyId, ModuleCode moduleCode);

    List<CompanyModule> findAllByCompanyIdOrderByModuleCodeAsc(Long companyId);

}
