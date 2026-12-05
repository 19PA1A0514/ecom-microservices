package com.ecom.user.mapper;

import com.ecom.user.dto.AddressDto;
import com.ecom.user.dto.UserRequest;
import com.ecom.user.dto.UserResponse;
import com.ecom.user.entity.Address;
import com.ecom.user.entity.User;

public final class UserMapper {

    private UserMapper() {
    }

    /** Copies request data onto an entity (new or existing). */
    public static void apply(User user, UserRequest req) {
        user.setFirstName(req.firstName());
        user.setLastName(req.lastName());
        user.setEmail(req.email());
        user.setPhone(req.phone());
        if (req.role() != null) {
            user.setRole(req.role());
        }
        if (req.address() == null) {
            user.setAddress(null);
        } else {
            Address a = user.getAddress() != null ? user.getAddress() : new Address();
            a.setStreet(req.address().street());
            a.setCity(req.address().city());
            a.setState(req.address().state());
            a.setCountry(req.address().country());
            a.setZipcode(req.address().zipcode());
            user.setAddress(a);
        }
    }

    public static UserResponse toResponse(User u) {
        Address a = u.getAddress();
        AddressDto addressDto = a == null ? null
                : new AddressDto(a.getStreet(), a.getCity(), a.getState(), a.getCountry(), a.getZipcode());
        return new UserResponse(u.getId(), u.getFirstName(), u.getLastName(), u.getEmail(),
                u.getPhone(), u.getRole(), addressDto);
    }
}
