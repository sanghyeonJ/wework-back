package com.wework.attendance;

import com.wework.attendance.repository.AttendanceRepository;
import com.wework.core.company.entity.Company;
import com.wework.core.member.entity.Member;
import com.wework.core.member.entity.MemberRole;
import com.wework.support.IntegrationTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("근태 모듈 켜기·끄기")
class AttendanceModuleAccessTest extends IntegrationTestSupport {

    @Autowired
    private AttendanceRepository attendanceRepository;

    private Member enabledAdmin;      // 근태가 켜진 회사
    private Member enabledEmployee;
    private Member disabledAdmin;     // 근태가 꺼진 회사 (company_module 행 없음)
    private Member disabledEmployee;

    @BeforeEach
    void setUp() {
        Company enabled = createCompany("근태 켜진 회사", "8810000001");
        Company disabled = createCompanyWithoutModules("근태 꺼진 회사", "8810000002");

        enabledAdmin = createAdmin(enabled, "admin@enabled.test");
        enabledEmployee = createEmployee(enabled, null, "employee@enabled.test");
        disabledAdmin = createAdmin(disabled, "admin@disabled.test");
        disabledEmployee = createEmployee(disabled, null, "employee@disabled.test");
    }

    // ===== 차단 =====

    @Test
    @DisplayName("근태가 꺼진 회사의 사원은 근태 API가 403 MODULE_DISABLED이고, 켜진 회사 사원은 200이다")
    void employeeApiBlockedWhenDisabled() throws Exception {
        as(disabledEmployee, get("/api/attendance/today"))
                .andExpect(status().isForbidden())
                .andExpect(errorCode("MODULE_DISABLED"));

        // 성공 쌍: 같은 요청이 켜진 회사에서는 통과 (전부 막혀서 초록이 되는 것 방지)
        as(enabledEmployee, get("/api/attendance/today"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("근태가 꺼진 회사의 관리자는 근태 관리 API도 403 MODULE_DISABLED이고, 켜진 회사 관리자는 200이다")
    void manageApiBlockedWhenDisabled() throws Exception {
        // 관리자용 컨트롤러(AttendanceManageController)에도 팻말이 붙어 있는지 확인
        as(disabledAdmin, get("/api/attendance/manage/schedules"))
                .andExpect(status().isForbidden())
                .andExpect(errorCode("MODULE_DISABLED"));

        as(enabledAdmin, get("/api/attendance/manage/schedules"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("근태가 꺼진 회사의 출근은 403이고 기록이 저장되지 않는다 (컨트롤러가 실행되지 않음)")
    void checkInNotSavedWhenDisabled() throws Exception {
        as(disabledEmployee, post("/api/attendance/check-in"))
                .andExpect(status().isForbidden())
                .andExpect(errorCode("MODULE_DISABLED"));
        assertEquals(0, attendanceRepository.count());   // 경비원이 컨트롤러 전에 막았으니 기록 없음

        as(enabledEmployee, post("/api/attendance/check-in"))
                .andExpect(status().isOk());
        assertEquals(1, attendanceRepository.count());   // 켜진 회사만 기록됨
    }

    // ===== 코어는 막지 않음 =====

    @Test
    @DisplayName("근태가 꺼진 회사도 코어 API(휴일·연차)는 그대로 쓸 수 있다")
    void coreApisNotBlocked() throws Exception {
        String year = String.valueOf(LocalDate.now(ZoneId.of("Asia/Seoul")).getYear());

        as(disabledEmployee, get("/api/holidays").param("year", year))
                .andExpect(status().isOk());
        as(disabledEmployee, get("/api/leave/balance").param("year", year))
                .andExpect(status().isOk());
    }

    // ===== 내 정보의 켜진 모듈 목록 =====

    @Test
    @DisplayName("내 정보의 enabledModules: 켜진 회사는 [ATTENDANCE], 꺼진 회사와 최고관리자는 빈 배열이다")
    void meEnabledModules() throws Exception {
        Member superAdmin = createMember(null, null, "super@module.test", MemberRole.SUPER_ADMIN);

        as(enabledEmployee, get("/api/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabledModules.length()").value(1))
                .andExpect(jsonPath("$.enabledModules[0]").value("ATTENDANCE"));

        // isArray: null이 아니라 "빈 배열"인지까지 확인 (null이면 프론트가 .includes에서 터짐)
        as(disabledEmployee, get("/api/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabledModules").isArray())
                .andExpect(jsonPath("$.enabledModules").isEmpty());

        as(superAdmin, get("/api/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabledModules").isArray())
                .andExpect(jsonPath("$.enabledModules").isEmpty());
    }

    // ===== 도우미 =====

    private ResultActions as(Member member, MockHttpServletRequestBuilder request) throws Exception {
        return mockMvc.perform(request.header(HttpHeaders.AUTHORIZATION, bearer(member)));
    }

    private static ResultMatcher errorCode(String code) {
        return jsonPath("$.code").value(code);
    }
}