package com.betgroup.backend.repository;

import com.betgroup.backend.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Репозиторий для работы с пользователями.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Находит пользователя по email.
     *
     * @param email адрес электронной почты
     * @return Optional с пользователем или пустой
     */
    Optional<User> findByEmail(String email);

    /**
     * Удаляет пользователя.
     *
     * @param user пользователь для удаления
     */
    void delete(User user);
}
