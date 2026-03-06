package org.example.session;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Component
@SessionScope
public class UserSession implements Serializable {

    private boolean loggedIn;
    private String username;
    private final List<String> searchHistory = new ArrayList<>();

    public void addSearch(String city) {
        searchHistory.remove(city);
        searchHistory.addFirst(city);
    }

    public List<String> getSearchHistory() {
        return List.copyOf(searchHistory);
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }

    public String getUsername() {
        return username;
    }

    public void login(String username) {
        this.loggedIn = true;
        this.username = username;
    }

    public void logout() {
        this.loggedIn = false;
        this.username = null;
    }
}
