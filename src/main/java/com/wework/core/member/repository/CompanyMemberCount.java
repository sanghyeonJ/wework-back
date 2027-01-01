package com.wework.core.member.repository;

// 회사별 활성 회원 수 조회 결과 (회원이 없는 회사는 결과에 없음)
public interface CompanyMemberCount {

    // 회사 번호
    Long getCompanyId();

    // 활성 회원 수
    Long getMemberCount();

}
