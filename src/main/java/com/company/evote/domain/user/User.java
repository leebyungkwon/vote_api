package com.company.evote.domain.user;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String name;

    @Column(length = 100)
    private String nickname;

    @Column(length = 500)
    private String picture;

    @Column(length = 255)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(name = "reg_dt", nullable = false, updatable = false)
    private LocalDateTime regDt;

    // JPA 기본 생성자
    protected User() {}

    // OAuth2 로그인용 생성자
    public User(String email, String name, String picture, Role role) {
        this.email = email;
        this.name = name;
        this.picture = picture;
        this.role = role;
        this.regDt = LocalDateTime.now();
    }

    // OAuth2 로그인용 생성자 (닉네임 포함)
    public User(String email, String name, String nickname, String picture, Role role) {
        this.email = email;
        this.name = name;
        this.nickname = nickname;
        this.picture = picture;
        this.role = role;
        this.regDt = LocalDateTime.now();
    }

    // 이메일 로그인용 생성자
    public User(String email, String name, String nickname, String password, String picture, Role role) {
        this.email = email;
        this.name = name;
        this.nickname = nickname;
        this.password = password;
        this.picture = picture;
        this.role = role;
        this.regDt = LocalDateTime.now();
    }

    public User update(String name, String picture) {
        this.name = name;
        this.picture = picture;
        return this;
    }

    public Long getId() { return id; }
    public String getPassword() { return password; }
    public String getEmail() { return email; }
    public String getName() { return name; }
    public String getNickname() { return nickname != null ? nickname : name; } // 없으면 name 반환
    public String getPicture() { return picture; }
    public Role getRole() { return role; }
    public String getRoleKey() { return this.role.getKey(); }
    public LocalDateTime getRegDt() { return regDt; }
}
