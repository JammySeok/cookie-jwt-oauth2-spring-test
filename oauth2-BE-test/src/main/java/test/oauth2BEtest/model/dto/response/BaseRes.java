package test.oauth2BEtest.model.dto.response;

public record BaseRes<T> (
        String code,
        String message,
        T data
) {}
