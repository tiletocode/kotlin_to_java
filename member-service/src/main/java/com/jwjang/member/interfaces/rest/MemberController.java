package com.jwjang.member.interfaces.rest;

import com.jwjang.member.application.command.*;
import com.jwjang.member.application.query.LoginResultView;
import com.jwjang.member.application.query.MemberView;
import com.jwjang.member.application.service.MemberApplicationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 회원 REST 컨트롤러 (Interfaces Layer)
 */
@RestController
@RequestMapping("/api/v1/members")
@Tag(name = "Members", description = "회원 인증과 프로필 관리 API")
public class MemberController {

    private final MemberApplicationService memberApplicationService;

    public MemberController(MemberApplicationService memberApplicationService) {
        this.memberApplicationService = memberApplicationService;
    }

    /** 회원 가입 */
    @PostMapping("/register")
    public ResponseEntity<MemberView> register(@Valid @RequestBody RegisterRequest request) {
        RegisterMemberCommand command = new RegisterMemberCommand(request.email(), request.password(), request.name());
        return ResponseEntity.status(HttpStatus.CREATED).body(memberApplicationService.register(command));
    }

    /** 로그인 */
    @PostMapping("/login")
    public ResponseEntity<LoginResultView> login(@Valid @RequestBody LoginRequest request) {
        LoginCommand command = new LoginCommand(request.email(), request.password());
        return ResponseEntity.ok(memberApplicationService.login(command));
    }

    /** 특정 회원 조회 (내부 서비스 호출용) */
    @GetMapping("/{memberId}")
    public ResponseEntity<MemberView> getMember(@PathVariable Long memberId) {
        return ResponseEntity.ok(memberApplicationService.getMember(memberId));
    }

    /** 프로필 수정 */
    @PutMapping("/{memberId}/profile")
    public ResponseEntity<MemberView> updateProfile(@PathVariable Long memberId,
                                                    @Valid @RequestBody UpdateProfileRequest request) {
        UpdateMemberProfileCommand command = new UpdateMemberProfileCommand(memberId, request.name());
        return ResponseEntity.ok(memberApplicationService.updateProfile(command));
    }

    /** 비밀번호 변경 */
    @PutMapping("/{memberId}/password")
    public ResponseEntity<Void> changePassword(@PathVariable Long memberId,
                                               @Valid @RequestBody ChangePasswordRequest request) {
        ChangeMemberPasswordCommand command = new ChangeMemberPasswordCommand(memberId, request.currentPassword(), request.newPassword());
        memberApplicationService.changePassword(command);
        return ResponseEntity.noContent().build();
    }

    /** 회원 탈퇴 */
    @DeleteMapping("/{memberId}")
    public ResponseEntity<Void> withdraw(@PathVariable Long memberId) {
        memberApplicationService.withdraw(memberId);
        return ResponseEntity.noContent().build();
    }

    // --- Request DTOs ---
    record RegisterRequest(String email, String password, String name) {}
    record LoginRequest(String email, String password) {}
    record UpdateProfileRequest(String name) {}
    record ChangePasswordRequest(String currentPassword, String newPassword) {}
}
