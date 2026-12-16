package com.wework.core.module.web;

import com.wework.core.module.entity.ModuleCode;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)  // 어디에 붙일 수 있나 : 클래스
@Retention(RetentionPolicy.RUNTIME)  // 언제까지 남겨두나 : 서버가 돌아가는 동안
public @interface RequireModule {  // @interface : 어노테이션을 만든다
    ModuleCode value();  // 팻말에 적을 값
}
