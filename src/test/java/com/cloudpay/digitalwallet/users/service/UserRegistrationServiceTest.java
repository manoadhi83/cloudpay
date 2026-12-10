package com.cloudpay.digitalwallet.users.service;

import com.cloudpay.digitalwallet.users.dto.UserRegistrationRequest;
import com.cloudpay.digitalwallet.users.dto.UserRegistrationResponse;
import com.cloudpay.digitalwallet.users.entity.User;
import com.cloudpay.digitalwallet.users.entity.UserStatus;
import com.cloudpay.digitalwallet.users.exception.DuplicateUserException;
import com.cloudpay.digitalwallet.users.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.webmvc.autoconfigure.WebMvcProperties;
import org.springframework.security.crypto.password.PasswordEncoder;


import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserRegistrationServiceTest {

    private static final UserRegistrationRequest USER_REQUEST =
            new UserRegistrationRequest(
                    "testuser",
                    "Test@123",
                    "testuser@example.com",
                    "+14085550123"
            );
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserRegistrationService userRegistrationService;

    @Test
    void shouldRegisterUserSuccessfully() {
        // Arrange


        when(userRepository.existsByUsername(USER_REQUEST.username())).thenReturn(false);
        when(userRepository.existsByPhoneNumber(USER_REQUEST.phoneNumber())).thenReturn(false);
        when(userRepository.existsByEmail(USER_REQUEST.email())).thenReturn(false);

        String passwordHash = "dummy-password-hash";
        when(passwordEncoder.encode(USER_REQUEST.password())).thenReturn(passwordHash);

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User user = invocation.getArgument(0);
                    user.setId(1L);
                    return user;
                });

        ArgumentCaptor<User> userArgumentCaptor = ArgumentCaptor.forClass(User.class);


        //  Act
        UserRegistrationResponse userResponse = userRegistrationService.register(USER_REQUEST);

        // Assert

        assertThat(userResponse.id()).isEqualTo(1L);
        assertThat(userResponse.username()).isEqualTo(USER_REQUEST.username());
        assertThat(userResponse.email()).isEqualTo(USER_REQUEST.email());
        assertThat(userResponse.phoneNumber()).isEqualTo(USER_REQUEST.phoneNumber());
        assertThat(userResponse.userStatus()).isEqualTo(UserStatus.ACTIVE);

        verify(userRepository).save(userArgumentCaptor.capture());

        User capturedUser = userArgumentCaptor.getValue();
        assertThat(capturedUser.getPassword()).isEqualTo(passwordHash);
        assertThat(capturedUser.getUsername()).isEqualTo(USER_REQUEST.username());
        assertThat(capturedUser.getEmail()).isEqualTo(USER_REQUEST.email());
        assertThat(capturedUser.getPhoneNumber()).isEqualTo(USER_REQUEST.phoneNumber());
        assertThat(capturedUser.getStatus()).isEqualTo(UserStatus.ACTIVE);

        verify(passwordEncoder).encode(USER_REQUEST.password());
    }


    @Test
    void shouldThrowExceptionWhenUsernameAlreadyExists() {

        //Arrange

        when(userRepository.existsByUsername(USER_REQUEST.username())).thenReturn(true);
        //Act and Assert

        assertThatThrownBy(() ->
                userRegistrationService.register(USER_REQUEST))
                .isInstanceOf(DuplicateUserException.class)
                .hasMessage("Duplicate Username");

        verify(userRepository).existsByUsername(USER_REQUEST.username());
        verify(userRepository, never()).existsByPhoneNumber(any());
        verify(userRepository, never()).existsByEmail(any());
        verify(userRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }


    @Test
    void shouldThrowExceptionWhenPhoneNumberAlreadyExists() {

        //Arrange


        when(userRepository.existsByUsername(USER_REQUEST.username())).thenReturn(false);
        when(userRepository.existsByPhoneNumber(USER_REQUEST.phoneNumber())).thenReturn(true);
        //Act and Assert

        assertThatThrownBy(() ->
                userRegistrationService.register(USER_REQUEST))
                .isInstanceOf(DuplicateUserException.class)
                .hasMessage("Duplicate Phone Number");

        verify(userRepository).existsByUsername(USER_REQUEST.username());
        verify(userRepository).existsByPhoneNumber(USER_REQUEST.phoneNumber());
        verify(userRepository, never()).existsByEmail(any());
        verify(userRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {

        //Arrange

        when(userRepository.existsByUsername(USER_REQUEST.username())).thenReturn(false);
        when(userRepository.existsByPhoneNumber(USER_REQUEST.phoneNumber())).thenReturn(false);
        when(userRepository.existsByEmail(USER_REQUEST.email())).thenReturn(true);
        //Act and Assert

        assertThatThrownBy(() ->
                userRegistrationService.register(USER_REQUEST))
                .isInstanceOf(DuplicateUserException.class)
                .hasMessage("Duplicate Email");

        verify(userRepository).existsByUsername(USER_REQUEST.username());
        verify(userRepository).existsByPhoneNumber(USER_REQUEST.phoneNumber());
        verify(userRepository).existsByEmail(USER_REQUEST.email());
        verify(userRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }




}
