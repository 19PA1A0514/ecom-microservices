package com.ecom.order.dto;

/** The subset of user-service's response that order-service needs. */
public record UserDto(Long id, String firstName, String lastName, String email) {

    public String fullName() {
        return firstName + " " + lastName;
    }
}
