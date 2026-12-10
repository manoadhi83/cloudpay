package com.cloudpay.digitalwallet.users.dto;

import com.cloudpay.digitalwallet.users.entity.UserStatus;

public record UserRegistrationResponse(
        Long id,
        String username,
        String email,
        String phoneNumber,
        UserStatus userStatus) {
}
