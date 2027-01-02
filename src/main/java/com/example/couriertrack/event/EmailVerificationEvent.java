package com.example.couriertrack.event;

public record EmailVerificationEvent(
        String email,
        String code
) {
}
