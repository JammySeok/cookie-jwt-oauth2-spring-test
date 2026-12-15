package test.oauth2BEtest.model.entity;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import test.oauth2BEtest.model.enums.Gender;

import java.time.LocalDate;

@Entity
@Getter
@NoArgsConstructor
@Table(name = "user_profiles")
public class UserProfileEntity {

    @Id
    private Long userIdx;  // 직접 주입

    private String name;
    private LocalDate birth;
    private String phone;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Builder
    public UserProfileEntity(Long userIdx, String name, LocalDate birth, String phone, Gender gender) {
        this.userIdx = userIdx;
        this.name = name;
        this.birth = birth;
        this.phone = phone;
        this.gender = gender;
    }

    public void updateProfile(String name, Gender gender, LocalDate birth, String phone) {
        this.name = name;
        this.gender = gender;
        this.birth = birth;
        this.phone = phone;
    }
}