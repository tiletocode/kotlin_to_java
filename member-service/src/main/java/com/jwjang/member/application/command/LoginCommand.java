package com.jwjang.member.application.command;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** 로그인 커맨드 */
public record LoginCommand(
    @Email @NotBlank String email,
    @NotBlank String password
) {}
