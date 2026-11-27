package com.stu.edu.vn.Backend.domain.service;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.model.User;
import com.stu.edu.vn.Backend.domain.repository.UserRepository;

public class UserDomainService {

    private final UserRepository userRepository;

    public UserDomainService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void validateForCreation(User user) {
        checkUsernameUniqueness(user.getUsername());
        checkEmailUniqueness(user.getEmail());
    }

    public void validateForUpdate(User existing, User updated) {
        if (!existing.getUsername().equalsIgnoreCase(updated.getUsername())) {
            checkUsernameUniqueness(updated.getUsername());
        }
        if (!existing.getEmail().equalsIgnoreCase(updated.getEmail())) {
            checkEmailUniqueness(updated.getEmail());
        }
    }

    private void checkUsernameUniqueness(String username) {
        if (userRepository.existsByUsername(username)) {
            throw new BusinessException(ErrorCode.USERNAME_DUPLICATED);
        }
    }

    private void checkEmailUniqueness(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException(ErrorCode.EMAIL_DUPLICATED);
        }
    }
}
