package com.jwjang.member.domain.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 회원 Aggregate Root
 * 우리 시스템에 가입하여 고유 ID를 발급받은 개인
 */
@Entity
@Table(
    name = "members",
    indexes = @Index(name = "idx_members_email", columnList = "email", unique = true)
)
@Getter
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 255)
    @Setter
    private String email;

    @Column(nullable = false, length = 255)
    @Setter
    private String password;

    @Column(nullable = false, length = 100)
    @Setter
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Setter
    private MemberGrade grade;

    @Column(nullable = false)
    @Setter
    private boolean isActive;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /** JPA 기본 생성자 */
    protected Member() {}

    public Member(String email, String password, String name) {
        this.email = email;
        this.password = password;
        this.name = name;
        this.grade = MemberGrade.BRONZE;
        this.isActive = true;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /** 회원 정보 수정 (도메인 규칙 적용) */
    public void updateProfile(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("이름은 공백일 수 없습니다.");
        }
        this.name = name;
        this.updatedAt = LocalDateTime.now();
    }

    /** 비밀번호 변경 */
    public void changePassword(String encodedPassword) {
        if (encodedPassword == null || encodedPassword.isBlank()) {
            throw new IllegalArgumentException("비밀번호는 공백일 수 없습니다.");
        }
        this.password = encodedPassword;
        this.updatedAt = LocalDateTime.now();
    }

    /** 회원 등급 업그레이드 */
    public void upgradeGrade(MemberGrade newGrade) {
        if (newGrade.ordinal() < this.grade.ordinal()) {
            throw new IllegalArgumentException("등급은 현재 등급(" + this.grade + ")보다 낮출 수 없습니다.");
        }
        this.grade = newGrade;
        this.updatedAt = LocalDateTime.now();
    }

    /** 회원 탈퇴 (Soft Delete) */
    public void withdraw() {
        if (!this.isActive) {
            throw new IllegalStateException("이미 탈퇴한 회원입니다.");
        }
        this.isActive = false;
        this.updatedAt = LocalDateTime.now();
    }
}
