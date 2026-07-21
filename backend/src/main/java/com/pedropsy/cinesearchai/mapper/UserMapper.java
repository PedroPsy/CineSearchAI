package com.pedropsy.cinesearchai.mapper;

import com.pedropsy.cinesearchai.dto.UserResponse;
import com.pedropsy.cinesearchai.entity.UserEntity;
import org.springframework.stereotype.Component;

/**
 * Converts user entities to public DTOs.
 */
@Component
public class UserMapper {

    public UserResponse toResponse(UserEntity user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail());
    }
}