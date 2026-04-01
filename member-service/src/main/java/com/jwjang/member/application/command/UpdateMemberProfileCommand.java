package com.jwjang.member.application.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 회원 프로필 수정 커맨드 */
public record UpdateMemberProfileCommand(
    Long memberId,

    @NotBlank(message = "이름은 필수입니다.")
    @Size(max = 50, message = "이름은 50자 이하여야 합니다.")
    String name
) {}
