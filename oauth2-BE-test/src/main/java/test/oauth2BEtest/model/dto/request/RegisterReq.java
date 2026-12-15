package test.oauth2BEtest.model.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record RegisterReq(

        @Valid
        @NotNull(message = "계정 정보를 입력하세요.")
        AccountReq account,

        @Valid
        UserReq user
) {}