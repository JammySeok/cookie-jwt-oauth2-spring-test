package test.authbetest.model.dto.response;

import java.time.LocalDate;

public record ProfileRes(
        String name,
        String gender,
        LocalDate birth,
        String phone
) {}