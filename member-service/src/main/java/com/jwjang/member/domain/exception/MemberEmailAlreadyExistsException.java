package com.jwjang.member.domain.exception;

public class MemberEmailAlreadyExistsException extends RuntimeException {
    public MemberEmailAlreadyExistsException(String email) {
        super("이미 사용 중인 이메일입니다. email=" + email);
    }
}
