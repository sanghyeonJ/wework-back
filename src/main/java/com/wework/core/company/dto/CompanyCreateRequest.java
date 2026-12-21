package com.wework.core.company.dto;

import com.wework.core.module.entity.ModuleCode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
public class CompanyCreateRequest {

    @NotBlank
    @Size(max = 100)
    private String name;

    @NotBlank
    @Size(max = 20)
    private String businessNumber;

    // KR, JP 중 하나 (서비스에서 검사)
    @NotBlank
    private String countryCode;

    // 예: Asia/Seoul (서비스에서 검사)
    @NotBlank
    @Size(max = 50)
    private String timeZone;

    // 등록할 때 켜 줄 모듈 (안 보내면 아무것도 켜지 않음)
    private List<@NotNull ModuleCode> modules;

}
