package test.authbetest.model.entity;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import test.authbetest.model.enums.Role;
import test.authbetest.model.enums.Status;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor
@Table(name = "users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idx;

    @Column(nullable = false, unique = true)
    private String email;

    // 소셜 로그인은 패스워드 정보 없음
    private String password;

    @Column(nullable = false, unique = true)
    private String nickname;

    @Column(nullable = false)
    private Long point;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Role role = Role.USER;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Status status = Status.ACTIVE;

    @Column(name = "last_login_date")
    private LocalDateTime lastLoginDate;

    @CreationTimestamp
    @Column(name = "join_date", nullable = false, updatable = false)
    private LocalDateTime joinDate;

    @Column(name = "withdrawal_date")
    private LocalDateTime withdrawalDate;

    @Builder
    public UserEntity(String email, String password, String nickname, Long point) {
        this.email = email;
        this.password = password;
        this.nickname = nickname;
        this.point = (point != null) ? point : 0L;
    }

    // User
    public void recordLogin() {
        this.lastLoginDate = LocalDateTime.now();
    }
    public boolean isSocialOnly() {return this.password == null;}
}
