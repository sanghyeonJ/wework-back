package com.wework.core.module.web;

import com.wework.core.module.service.ModuleService;
import com.wework.global.security.LoginMember;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class ModuleAccessInterceptor implements HandlerInterceptor {

    private final ModuleService moduleService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 1. 컨트롤러로 가는 요청이 아니면 통과 (스웨거 화면 같은 파일 요청)
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        // 2. 컨트롤러 클래스에 붙은 팻말 읽기
        RequireModule requireModule = handlerMethod.getBeanType().getAnnotation(RequireModule.class);
        if (requireModule == null) {
            return true;
        }

        // 3. 명단 확인 (꺼져 있으면 여기서 MODULE_DISABLED가 던져짐)
        moduleService.checkEnabled(currentCompanyId(), requireModule.value());
        return true;
    }

    // 로그인한 사람의 회사 id (로그인 정보가 없으면 null)
    private Long currentCompanyId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginMember loginMember)) {
            return null;
        }
        return loginMember.getCompanyId();
    }

}
