package com.campusdesk.service;

import com.campusdesk.core.User;
import java.util.Optional;

public interface UserDirectory {
    Optional<User> find(String id);
}
