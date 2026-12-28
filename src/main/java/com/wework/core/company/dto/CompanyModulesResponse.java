package com.wework.core.company.dto;

import com.wework.core.module.entity.ModuleCode;
import lombok.Getter;

import java.util.List;

@Getter
public class CompanyModulesResponse {

    // 지금 켜져 있는 모듈 (없으면 빈 목록)
    private final List<ModuleCode> modules;

    private CompanyModulesResponse(List<ModuleCode> modules) {
        this.modules = modules;
    }

    public static CompanyModulesResponse of(List<ModuleCode> modules) {
        return new CompanyModulesResponse(modules);
    }

}
