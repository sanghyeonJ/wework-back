package com.wework.core.company.repository;

import com.wework.core.company.entity.Company;
import com.wework.core.company.entity.CompanyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    // 사업자번호로 1개 찾기
    Optional<Company> findByBusinessNumber(String businessNumber);

    // 사업자번호 중복확인
    boolean existsByBusinessNumber(String businessNumber);

    // 국가 코드와 상태로 회사 목록 조회
    List<Company> findAllByCountryCodeAndStatus(String countryCode, CompanyStatus status);

    // 회사 목록 검색 (keyword가 null이면 전체, 이름 또는 사업자등록번호에 포함되면 검색됨)
    // keyword는 서비스에서 "%소문자%" 형태로 만들어서 넘긴다
    // 정렬은 최근 등록한 회사부터(id 내림차순)로 고정
    @Query(
            value = """
                select c from Company c
                where (:keyword is null
                    or lower(c.name) like :keyword
                    or lower(c.businessNumber) like :keyword)
                    order by c.id desc
            """,
            countQuery = """
                select count(c) from Company c
                where (:keyword is null
                    or lower(c.name) like :keyword
                    or lower(c.businessNumber) like :keyword)
            """
    )
    Page<Company> search(@Param("keyword") String keyword, Pageable pageable);

}
