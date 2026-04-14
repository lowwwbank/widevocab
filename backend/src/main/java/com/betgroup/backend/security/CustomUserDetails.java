package com.betgroup.backend.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Реализация {@link UserDetails} с данными пользователя приложения.
 * Хранит идентификатор, email, пароль, нативный и изучаемый языки.
 */
@Data
@AllArgsConstructor
public class CustomUserDetails implements UserDetails {
    /** Идентификатор пользователя. */
    private Long userId;

    /** Email пользователя (используется как username). */
    private String email;

    /** Хешированный пароль. */
    private String password;

    /** Код нативного языка пользователя (язык интерфейса). */
    private String nativeLanguage;

    /** Код изучаемого языка. */
    private String studyLanguage;

    /**
     * Возвращает пустой список полномочий (роли не используются).
     *
     * @return пустая коллекция
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    /**
     * Возвращает пароль пользователя.
     *
     * @return хешированный пароль
     */
    @Override
    public String getPassword() {
        return password;
    }

    /**
     * Возвращает email пользователя в качестве имени пользователя.
     *
     * @return email
     */
    @Override
    public String getUsername() {
        return email;
    }
}
