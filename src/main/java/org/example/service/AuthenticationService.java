package org.example.service;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthenticationService {

    private static final Map<String, String> USERS = Map.of(
            "admin", "1234",
            "user1", "1234"
    );

    public boolean authenticate(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        String expected = USERS.get(username);
        return password.equals(expected);
    }
}
