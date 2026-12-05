package com.ecom.order.client;

import com.ecom.order.dto.UserDto;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class UserClientFallbackFactory implements FallbackFactory<UserClient> {

    @Override
    public UserClient create(Throwable cause) {
        return new UserClient() {
            @Override
            public UserDto getUser(Long id) {
                throw RemoteErrors.translate(cause, "user " + id);
            }
        };
    }
}
