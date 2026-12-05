package com.ecom.user.dto;

import com.ecom.user.entity.Role;

public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        Role role,
        AddressDto address) {
}
