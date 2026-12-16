package com.wework.support;

import com.wework.core.company.entity.Company;
import com.wework.core.company.repository.CompanyRepository;
import com.wework.core.department.entity.Department;
import com.wework.core.department.repository.DepartmentRepository;
import com.wework.core.member.entity.Member;
import com.wework.core.member.repository.MemberRepository;
import com.wework.core.member.entity.MemberRole;
import com.wework.core.module.entity.CompanyModule;
import com.wework.core.module.entity.ModuleCode;
import com.wework.core.module.repository.CompanyModuleRepository;
import com.wework.core.position.entity.JobGrade;
import com.wework.core.position.repository.JobGradeRepository;
import com.wework.core.position.entity.JobTitle;
import com.wework.core.position.repository.JobTitleRepository;
import com.wework.global.jwt.JwtProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public abstract class IntegrationTestSupport {

    protected static final String TEST_PASSWORD = "password1234!";

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected CompanyRepository companyRepository;
    @Autowired
    protected MemberRepository memberRepository;
    @Autowired
    protected DepartmentRepository departmentRepository;
    @Autowired
    protected JobGradeRepository jobGradeRepository;
    @Autowired
    protected JobTitleRepository jobTitleRepository;
    @Autowired
    protected CompanyModuleRepository companyModuleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtProvider jwtProvider;

    // ===== 데이터 만들기 =====

    // 한국·서울 회사, 근태 모듈 켜짐 (대부분의 테스트가 사용)
    protected Company createCompany(String name, String businessNumber) {
        return createCompany(name, businessNumber, "KR", "Asia/Seoul");
    }

    // 국가·시간대를 정하는 회사, 근태 모듈 켜짐 (인자 순서는 Company.create와 같음)
    protected Company createCompany(String name, String businessNumber, String countryCode, String timeZone) {
        Company company = companyRepository.save(Company.create(name, businessNumber, countryCode, timeZone));
        companyModuleRepository.save(CompanyModule.create(company, ModuleCode.ATTENDANCE));
        return company;
    }

    // 한국·서울 회사, 켜진 모듈 없음 (모듈 차단 테스트용)
    protected Company createCompanyWithoutModules(String name, String businessNumber) {
        return companyRepository.save(Company.create(name, businessNumber, "KR", "Asia/Seoul"));
    }

    // ACTIVE 회원 (비밀번호는 TEST_PASSWORD)
    protected Member createMember(Company company, Department department, String email, MemberRole role) {
        Member member = Member.builder()
                .company(company)
                .department(department)
                .email(email)
                .name(email.substring(0, email.indexOf('@')))
                .role(role)
                .build();
        member.activate(passwordEncoder.encode(TEST_PASSWORD));
        return memberRepository.save(member);
    }

    protected Member createAdmin(Company company, String email) {
        return createMember(company, null, email, MemberRole.COMPANY_ADMIN);
    }

    protected Member createEmployee(Company company, Department department, String email) {
        return createMember(company, department, email, MemberRole.EMPLOYEE);
    }

    protected Department createDepartment(Company company, Department parent, String name) {
        return departmentRepository.save(Department.create(company, parent, name));
    }

    protected JobGrade createJobGrade(Company company, String name, int level) {
        return jobGradeRepository.save(JobGrade.create(company, name, level));
    }

    protected JobTitle createJobTitle(Company company, String name, int level) {
        return jobTitleRepository.save(JobTitle.create(company, name, level));
    }

    // ===== 토큰 =====

    // Authorization 헤더 값 ("Bearer " + 액세스 토큰)
    protected String bearer(Member member) {
        Long companyId = (member.getCompany() != null) ? member.getCompany().getId() : null;
        return "Bearer " + jwtProvider.createAccessToken(member.getId(), companyId, member.getRole());
    }

}