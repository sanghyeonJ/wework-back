package com.wework.core.company.dto;

import com.wework.core.module.entity.ModuleCode;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
public class CompanyModulesUpdateRequest {

    // 켜 둘 모듈 목록 (빈 목록이면 전부 끔, 안 보내면 400)
    @NotNull
    private List<@NotNull ModuleCode> modules;

}
