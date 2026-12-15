package test.authbetest.model.dto.response;

public record SocialLoginRes(
    Long userIdx,
    boolean isNewUser
) {}
