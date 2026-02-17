package org.revplay.project.revplay.service;

import org.revplay.project.revplay.dto.UserDto;
import org.revplay.project.revplay.model.User;

public interface UserService {
    void saveUser(UserDto userDto);

    User findUserByEmail(String email);

    User findUserByUsername(String username);
}
