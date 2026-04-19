package com.betgroup.backend.repository;

import com.betgroup.backend.entities.UserDictionary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Репозиторий для работы со статистикой словаря пользователя.
 */
@Repository
public interface UserDictionaryRepository extends JpaRepository<UserDictionary, Long> {
}
