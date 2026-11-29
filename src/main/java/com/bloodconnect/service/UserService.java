package com.bloodconnect.service;

import com.bloodconnect.dto.UserRegistrationDto;
import com.bloodconnect.entity.Role;
import com.bloodconnect.entity.User;

import java.util.List;

public interface UserService {
    User registerUser(UserRegistrationDto dto);
    User findByEmail(String email);
    User findById(Long id);
    List<User> findAllUsers();
    List<User> findByRole(Role role);
    void updateUser(User user);
    void deleteUser(Long id);
    boolean emailExists(String email);
    long countByRole(Role role);
}
