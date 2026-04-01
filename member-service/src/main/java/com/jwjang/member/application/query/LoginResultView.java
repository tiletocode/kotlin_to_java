package com.jwjang.member.application.query;

import com.jwjang.member.domain.model.MemberGrade;

/** 로그인 응답 뷰 */
public record LoginResultView(
    String accessToken,
    String tokenType,
    Long memberId,
    String email,
    String name,
    MemberGrade grade
) {
    public LoginResultView(String accessToken, Long memberId, String email, String name, MemberGrade grade) {
        this(accessToken, "Bearer", memberId, email, name, grade);
    }
}
