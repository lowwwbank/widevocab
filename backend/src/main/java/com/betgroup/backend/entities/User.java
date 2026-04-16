package com.betgroup.backend.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Сущность пользователя.
 * Хранит учётные данные, настройки языка и информацию о верификации email.
 */
@Entity
@Data
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Логин (отображаемое имя) пользователя. */
    @Column
    private String login;

    /** Хешированный пароль. */
    @Column(nullable = false)
    private String password;

    /** Электронная почта (уникальная). */
    @Column(nullable = false, unique = true)
    private String email;

    /** Код нативного языка пользователя (язык интерфейса и переводов). */
    @Column(name = "native_language", length = 10)
    private String nativeLanguage;

    /** Код изучаемого языка. */
    @Column(name = "study_language", length = 5)
    private String studyLanguage;

    /** Относительный URL аватара пользователя. */
    @Column(name = "avatar_url")
    private String avatarUrl;

    /** Дата последней тренировки. */
    @Column(name = "last_date_training")
    private LocalDate lastDateTraining;

    /** Признак подтверждённого email. */
    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified = false;

    /** Код верификации email (6 символов). */
    @Column(name = "verification_code", length = 6)
    private String verificationCode;

    /** Время истечения срока действия кода верификации. */
    @Column(name = "verification_code_expires_at")
    private LocalDateTime verificationCodeExpiresAt;

    /** Роль пользователя (USER / ADMIN). По умолчанию USER. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Role role = Role.USER;

    /** Словарь пользователя со статистикой изучения. */
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private UserDictionary userDictionary;
}
