package com.betgroup.backend.security;

import com.betgroup.backend.entities.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Реализация {@link UserDetails} с данными пользователя приложения.
 * Хранит идентификатор, email, пароль, нативный и изучаемый языки, роль.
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

    /** Роль пользователя. */
    private Role role;

    /**
     * Возвращает полномочие на основе роли пользователя в формате ROLE_{role}.
     *
     * @return коллекция из одного полномочия
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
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
