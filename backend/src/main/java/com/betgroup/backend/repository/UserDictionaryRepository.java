package com.betgroup.backend.repository;

import com.betgroup.backend.entities.UserDictionary;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Репозиторий для работы со статистикой словаря пользователя.
 */
public interface UserDictionaryRepository extends JpaRepository<UserDictionary, Long> {
}
