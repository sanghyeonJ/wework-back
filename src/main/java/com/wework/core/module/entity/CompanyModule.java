package com.wework.core.module.entity;

import com.wework.core.company.entity.Company;
import com.wework.global.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        name = "company_module",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_company_module_company_code",
                columnNames = {"company_id", "module_code"}
        )
)
public class CompanyModule extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Enumerated(EnumType.STRING)
    @Column(name = "module_code", nullable = false, length = 30)
    private ModuleCode moduleCode;

    private CompanyModule(Company company, ModuleCode moduleCode) {
        this.company = company;
        this.moduleCode = moduleCode;
    }

    public static CompanyModule create(Company company, ModuleCode moduleCode) {
        return new CompanyModule(company, moduleCode);
    }

}
