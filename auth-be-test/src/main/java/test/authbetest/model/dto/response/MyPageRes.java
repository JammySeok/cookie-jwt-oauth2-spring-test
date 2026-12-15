package test.authbetest.model.dto.response;

import java.time.LocalDateTime;

public record MyPageRes(
        String email,
        String nickname,
        LocalDateTime joinDate
) {}
