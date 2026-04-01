package com.jwjang.member.infrastructure.persistence;

import com.jwjang.member.domain.model.Member;
import com.jwjang.member.domain.repository.MemberRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 도메인 MemberRepository 인터페이스의 JPA 구현체
 */
@Repository
public class MemberRepositoryImpl implements MemberRepository {

    private final MemberJpaRepository jpaRepository;

    public MemberRepositoryImpl(MemberJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Member save(Member member) { return jpaRepository.save(member); }

    @Override
    public Optional<Member> findById(Long id) { return jpaRepository.findById(id); }

    @Override
    public Optional<Member> findByEmail(String email) { return jpaRepository.findByEmail(email); }

    @Override
    public boolean existsByEmail(String email) { return jpaRepository.existsByEmail(email); }

    @Override
    public void delete(Member member) { jpaRepository.delete(member); }
}
