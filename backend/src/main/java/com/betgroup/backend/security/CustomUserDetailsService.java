package com.betgroup.backend.security;

import com.betgroup.backend.entities.User;
import com.betgroup.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Сервис загрузки пользователя для Spring Security.
 * Преобразует сущность {@link User} в {@link CustomUserDetails}.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserService userService;

    /**
     * Загружает пользователя по email для аутентификации.
     *
     * @param username email пользователя
     * @return данные пользователя для Spring Security
     * @throws UsernameNotFoundException если пользователь не найден
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userService.findUserByEmail(username);
        return new CustomUserDetails(
                user.getId(),
                user.getEmail(),
                user.getPassword(),
                user.getNativeLanguage(),
                user.getStudyLanguage(),
                user.getRole());
    }
}
