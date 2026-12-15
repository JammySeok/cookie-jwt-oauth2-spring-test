package test.authbetest.oauth2;

public record SocialLoginResult(
        Long userIdx,
        boolean isNewUser
) {}
