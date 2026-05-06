package com.betgroup.backend.integration.repository;

import com.betgroup.backend.repository.UserRepository;

import com.betgroup.backend.config.BaseDataJpaTest;
import com.betgroup.backend.entities.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Интеграционные тесты для {@link UserRepository}.
 * Проверяют взаимодействие с PostgreSQL через Testcontainers.
 */
@DisplayName("UserRepository: интеграционные тесты")
class UserRepositoryTestsIT extends BaseDataJpaTest {

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    /**
     * Проверяет поиск пользователя по существующему email.
     */
    @Test
    @DisplayName("findByEmail - существующий пользователь - возвращает Present Optional")
    @Transactional
    void findByEmailExistingUserReturnsPresentOptional() {
        User user = createUser("test@example.com", "testuser");
        userRepository.save(user);

        Optional<User> found = userRepository.findByEmail("test@example.com");

        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("test@example.com");
        assertThat(found.get().getLogin()).isEqualTo("testuser");
    }

    /**
     * Проверяет поиск по несуществующему email.
     */
    @Test
    @DisplayName("findByEmail - несуществующий email - возвращает Empty Optional")
    @Transactional
    void findByEmailNonExistentEmailReturnsEmptyOptional() {
        Optional<User> found = userRepository.findByEmail("nonexistent@example.com");

        assertThat(found).isEmpty();
    }

    /**
     * Проверяет, что при сохранении нового пользователя генерируется id.
     */
    @Test
    @DisplayName("save - новый пользователь - генерирует id")
    @Transactional
    void saveNewUserGeneratesId() {
        User user = createUser("new@example.com", "newuser");

        User saved = userRepository.save(user);

        assertThat(saved.getId()).isNotNull();
    }

    /**
     * Проверяет, что DB-CHECK constraint users_native_neq_study запрещает
     * вставку строки с равными native_language и study_language.
     */
    @Test
    @DisplayName("save с native=study — DB-CHECK бросает DataIntegrityViolationException")
    @Transactional
    void saveWithEqualNativeAndStudyViolatesCheckConstraint() {
        User user = createUser("invalid@example.com", "invalid");
        user.setNativeLanguage("ru");
        user.setStudyLanguage("ru");

        assertThatThrownBy(() -> {
            userRepository.save(user);
            userRepository.flush();
        }).isInstanceOf(DataIntegrityViolationException.class);
    }

    private User createUser(String email, String login) {
        User user = new User();
        user.setEmail(email);
        user.setLogin(login);
        user.setPassword("encoded_password");
        user.setNativeLanguage("ru");
        user.setStudyLanguage("en");
        return user;
    }
}
