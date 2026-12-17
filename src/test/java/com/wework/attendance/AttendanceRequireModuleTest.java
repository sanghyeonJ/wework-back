package com.wework.attendance;

import com.wework.core.module.entity.ModuleCode;
import com.wework.core.module.web.RequireModule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

// 스프링을 띄우지 않는 단위 테스트: 근태 컨트롤러에 팻말을 빠뜨리지 않았는지만 본다
class AttendanceRequireModuleTest {

    @Test
    @DisplayName("근태 패키지의 모든 컨트롤러에 @RequireModule(ATTENDANCE)가 붙어 있다")
    void allAttendanceControllersRequireModule() throws Exception {
        // com.wework.attendance 아래에서 @RestController가 붙은 클래스를 전부 찾는다
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(RestController.class));
        Set<BeanDefinition> controllers = scanner.findCandidateComponents("com.wework.attendance");

        // 하나도 못 찾으면 아래 반복문이 안 돌아서 "검사 없이 초록"이 되므로 먼저 막는다
        assertFalse(controllers.isEmpty(), "근태 컨트롤러를 찾지 못함");

        for (BeanDefinition definition : controllers) {
            Class<?> controller = Class.forName(definition.getBeanClassName());
            RequireModule requireModule = controller.getAnnotation(RequireModule.class);

            assertNotNull(requireModule, controller.getSimpleName() + "에 @RequireModule이 없음");
            assertEquals(ModuleCode.ATTENDANCE, requireModule.value(), controller.getSimpleName());
        }
    }
}