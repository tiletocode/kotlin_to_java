package com.jwjang.member.application.query;

import com.jwjang.member.domain.model.Member;
import com.jwjang.member.domain.model.MemberGrade;

import java.time.LocalDateTime;

/** 회원 정보 뷰 (Query DTO) */
public record MemberView(
    Long id,
    String email,
    String name,
    MemberGrade grade,
    boolean isActive,
    LocalDateTime createdAt
) {
    public static MemberView from(Member member) {
        return new MemberView(
            member.getId(),
            member.getEmail(),
            member.getName(),
            member.getGrade(),
            member.isActive(),
            member.getCreatedAt()
        );
    }
}
