package com.cloudpay.digitalwallet.users.repository;

import com.cloudpay.digitalwallet.users.entity.User;
import com.cloudpay.digitalwallet.users.entity.UserStatus;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE
)
@Testcontainers
public class UserRepositoryTest {

    @Container
    @ServiceConnection
    static MySQLContainer mysql = new MySQLContainer("mysql:8.4")
            .withDatabaseName("cloudpay_test");

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldConnectToMySQL() {
        assertThat(mysql.isRunning()).isTrue();
        assertThat(userRepository.count()).isZero();
    }

    @Test
    @Transactional
    void shouldSaveUserSuccessfully() {

        //Arrange
        User user = createTestUser();
        user.setStatus(UserStatus.SUSPENDED);

        //Act
        User savedUser = userRepository.saveAndFlush(user);
        Long userId = savedUser.getId();

        entityManager.clear();
        User reloadedUser = userRepository.findById(userId)
                .orElseThrow();

        //Assert
        assertThat(reloadedUser.getId()).isNotNull();
        assertThat(reloadedUser.getUsername()).isEqualTo("testuser");
        assertThat(reloadedUser.getEmail()).isEqualTo("testuser@example.com");
        assertThat(reloadedUser.getPhoneNumber()).isEqualTo("+14085550123");
        assertThat(reloadedUser.getStatus()).isEqualTo(UserStatus.SUSPENDED);
        assertThat(reloadedUser.getCreatedAt()).isNotNull();
        assertThat(reloadedUser.getUpdatedAt()).isNotNull();
        assertThat(reloadedUser.getPassword()).isEqualTo("dummy-password-hash");
    }

    @Test
    @Transactional
    void shouldFindUserByUsername() {

        // Arrange
        User user = createTestUser();
        userRepository.saveAndFlush(user);
        // Act
        Optional<User> result =
                userRepository.findByUsername("testuser");

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getUsername())
                .isEqualTo("testuser");
        assertThat(result.get().getEmail())
                .isEqualTo("testuser@example.com");

    }

    @Test
    @Transactional
    void shouldReturnEmptyWhenUsernameDoesNotExist() {
        // Arrange
        userRepository.saveAndFlush(createTestUser());
        // Act
        Optional<User> result =
                userRepository.findByUsername("unknownuser");

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void shouldReturnTrueWhenUsernameExists() {

        // Arrange
        userRepository.saveAndFlush(createTestUser());

        // Act
        boolean exists =
                userRepository.existsByUsername("testuser");

        // Assert
        assertThat(exists).isTrue();
    }

    @Test
    @Transactional
    void shouldReturnFalseWhenUsernameDoesNotExist() {
    // Arrange
        userRepository.saveAndFlush(createTestUser());
        boolean exists =
                userRepository.existsByUsername("unknownuser");

        assertThat(exists).isFalse();
    }

    @Test
    @Transactional
    void shouldReturnTrueWhenEmailExists() {

        // Arrange
        userRepository.saveAndFlush(createTestUser());

        // Act
        boolean exists =
                userRepository.existsByEmail("testuser@example.com");

        // Assert
        assertThat(exists).isTrue();
    }

    @Test
    @Transactional
    void shouldReturnFalseWhenEmailDoesNotExists() {
        // Arrange
        userRepository.saveAndFlush(createTestUser());
        boolean exists =
                userRepository.existsByEmail("unknownemail@example.com");

        assertThat(exists).isFalse();
    }

    @Test
    @Transactional
    void shouldReturnTrueWhenPhoneExists() {
        // Arrange
        userRepository.saveAndFlush(createTestUser());
        // Act
        boolean exists = userRepository.existsByPhoneNumber("+14085550123");
        //Assert
        assertThat(exists).isTrue();
    }

    @Test
    @Transactional
    void shouldReturnFalseWhenPhoneDoesNotExists() {
        // Arrange
        userRepository.saveAndFlush(createTestUser());
        boolean exists = userRepository.existsByPhoneNumber("+140855568891");
        assertThat(exists).isFalse();
    }

    @Test
    @Transactional
    void shouldRejectDuplicateUsername() {
        //Arrange
        userRepository.saveAndFlush(createTestUser());

        User user2 = createTestUser();
        user2.setEmail("anotheruser@example.com");
        user2.setPhoneNumber("+14085550124");

        //Assert
        assertThatThrownBy(() -> {
            userRepository.saveAndFlush(user2);
        }).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @Transactional
    void shouldRejectDuplicateEmail() {
        //Arrange
        userRepository.saveAndFlush(createTestUser());

        User user2 = createTestUser();
        user2.setUsername("abc");
        user2.setPhoneNumber("+15816888");

        //Act Asset
        assertThatThrownBy(
                () -> {
                    userRepository.saveAndFlush(user2);
                }
        ).isInstanceOf(DataIntegrityViolationException.class);

    }

    @Test
    @Transactional
    void shouldRejectDuplicatePhoneNumber() {
        //Arrange
        userRepository.saveAndFlush(createTestUser());

        User user2 = createTestUser();
        user2.setUsername("abc");
        user2.setEmail("abc@example.com");
        //Act Assert
        assertThatThrownBy(()-> userRepository.saveAndFlush(user2)).isInstanceOf(DataIntegrityViolationException.class);

    }

    private static @NotNull User createTestUser() {
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("dummy-password-hash");
        user.setEmail("testuser@example.com");
        user.setPhoneNumber("+14085550123");
        user.setStatus(UserStatus.ACTIVE);
        return user;
    }

}
