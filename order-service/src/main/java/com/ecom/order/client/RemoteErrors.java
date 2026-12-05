package com.ecom.order.client;

import com.ecom.order.exception.ApiException;
import feign.FeignException;

/** Translates low-level Feign / circuit-breaker failures into meaningful API errors. */
final class RemoteErrors {

    private RemoteErrors() {
    }

    static ApiException translate(Throwable cause, String what) {
        if (cause instanceof FeignException.NotFound) {
            return ApiException.notFound(what + " not found");
        }
        if (cause instanceof FeignException.Conflict) {
            return ApiException.conflict("Insufficient stock for " + what);
        }
        // timeouts, connection errors, open circuit (CallNotPermittedException), 5xx ...
        return ApiException.unavailable("Service temporarily unavailable while accessing " + what);
    }
}
