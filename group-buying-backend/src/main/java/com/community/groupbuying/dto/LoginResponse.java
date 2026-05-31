package com.community.groupbuying.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {
    private String token;
    private Map<String, Object> user;

    public static LoginResponse of(String token, Long userId, String username, String nickname, List<String> roles) {
        LoginResponse response = new LoginResponse();
        response.token = token;
        response.user = Map.of(
            "userId", userId,
            "username", username,
            "nickname", nickname != null ? nickname : username,
            "roles", roles
        );
        return response;
    }
}
