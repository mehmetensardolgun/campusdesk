package com.campusdesk.persistence;

import com.campusdesk.core.Role;
import com.campusdesk.core.User;
import com.campusdesk.service.UserDirectory;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryUserDirectory implements UserDirectory {
    private final Map<String, User> users = new LinkedHashMap<>();

    public InMemoryUserDirectory(User... all) {
        for (User u : all) users.put(u.id(), u);
    }

    /** Synthetic seed users (no real personal data). */
    public static InMemoryUserDirectory seed() {
        return new InMemoryUserDirectory(
                new User("u-req-1", "Ada Student", Role.REQUESTER),
                new User("u-req-2", "Ben Staff", Role.REQUESTER),
                new User("u-agt-1", "Cem Agent", Role.AGENT),
                new User("u-agt-2", "Deniz Agent", Role.AGENT),
                new User("u-sup-1", "Elif Supervisor", Role.SUPERVISOR));
    }

    @Override
    public Optional<User> find(String id) { return Optional.ofNullable(users.get(id)); }

    public java.util.Collection<User> all() { return users.values(); }
}
