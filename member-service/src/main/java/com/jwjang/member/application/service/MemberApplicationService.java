package com.jwjang.member.application.service;

import com.jwjang.member.application.command.*;
import com.jwjang.member.application.query.LoginResultView;
import com.jwjang.member.application.query.MemberView;
import com.jwjang.member.domain.exception.*;
import com.jwjang.member.domain.model.Member;
import com.jwjang.member.domain.repository.MemberRepository;
import com.jwjang.member.infrastructure.jwt.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 회원 애플리케이션 서비스
 * Use Case를 조율하며 도메인 로직은 도메인 모델에 위임
 */
@Service
@Transactional
public class MemberApplicationService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public MemberApplicationService(MemberRepository memberRepository,
                                    PasswordEncoder passwordEncoder,
                                    JwtTokenProvider jwtTokenProvider) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    /** 회원 가입 */
    public MemberView register(RegisterMemberCommand command) {
        if (memberRepository.existsByEmail(command.email())) {
            throw new MemberEmailAlreadyExistsException(command.email());
        }
        Member member = new Member(
            command.email(),
            passwordEncoder.encode(command.password()),
            command.name()
        );
        return MemberView.from(memberRepository.save(member));
    }

    /** 로그인 (JWT 발급) */
    public LoginResultView login(LoginCommand command) {
        Member member = memberRepository.findByEmail(command.email())
            .orElseThrow(InvalidCredentialsException::new);

        if (!member.isActive()) throw new MemberWithdrawnException();

        if (!passwordEncoder.matches(command.password(), member.getPassword())) {
            throw new InvalidCredentialsException();
        }

        String token = jwtTokenProvider.generateToken(member.getId(), member.getEmail(), member.getGrade().name());

        return new LoginResultView(token, member.getId(), member.getEmail(), member.getName(), member.getGrade());
    }

    /** 회원 프로필 조회 */
    @Transactional(readOnly = true)
    public MemberView getMember(Long memberId) {
        Member member = memberRepository.findById(memberId)
            .orElseThrow(() -> new MemberNotFoundException(memberId));
        return MemberView.from(member);
    }

    /** 회원 프로필 수정 */
    public MemberView updateProfile(UpdateMemberProfileCommand command) {
        Member member = memberRepository.findById(command.memberId())
            .orElseThrow(() -> new MemberNotFoundException(command.memberId()));
        member.updateProfile(command.name());
        return MemberView.from(memberRepository.save(member));
    }

    /** 비밀번호 변경 */
    public void changePassword(ChangeMemberPasswordCommand command) {
        Member member = memberRepository.findById(command.memberId())
            .orElseThrow(() -> new MemberNotFoundException(command.memberId()));

        if (!passwordEncoder.matches(command.currentPassword(), member.getPassword())) {
            throw new InvalidCredentialsException();
        }

        member.changePassword(passwordEncoder.encode(command.newPassword()));
        memberRepository.save(member);
    }

    /** 회원 탈퇴 (Soft Delete) */
    public void withdraw(Long memberId) {
        Member member = memberRepository.findById(memberId)
            .orElseThrow(() -> new MemberNotFoundException(memberId));
        member.withdraw();
        memberRepository.save(member);
    }
}
