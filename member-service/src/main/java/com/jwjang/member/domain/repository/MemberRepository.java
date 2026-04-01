package com.jwjang.member.domain.repository;

import com.jwjang.member.domain.model.Member;

import java.util.Optional;

/**
 * 회원 Repository 인터페이스 (Domain Layer)
 * 인프라 구현체와 도메인을 분리하기 위한 포트(Port)
 */
public interface MemberRepository {
    Member save(Member member);
    Optional<Member> findById(Long id);
    Optional<Member> findByEmail(String email);
    boolean existsByEmail(String email);
    void delete(Member member);
}
