package com.jwjang.member.domain.exception;

public class MemberWithdrawnException extends RuntimeException {
    public MemberWithdrawnException() {
        super("탈퇴한 회원입니다.");
    }
}
