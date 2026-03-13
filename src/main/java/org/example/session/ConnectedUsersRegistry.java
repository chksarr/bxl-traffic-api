package org.example.session;

import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ConnectedUsersRegistry {

    private final Set<String> connectedUsers = ConcurrentHashMap.newKeySet();

    public void userLoggedIn(String username) {
        connectedUsers.add(username);
    }

    public void userLoggedOut(String username) {
        connectedUsers.remove(username);
    }

    public Set<String> getConnectedUsers() {
        return Collections.unmodifiableSet(connectedUsers);
    }
}
