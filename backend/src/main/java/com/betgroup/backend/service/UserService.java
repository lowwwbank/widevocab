package com.betgroup.backend.service;

import com.betgroup.backend.dtos.AuthRequest;
import com.betgroup.backend.entities.User;
import com.betgroup.backend.entities.UserDictionary;
import com.betgroup.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MessageSource messageSource;

    public Optional<User> findUserOptionalByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User findUserByEmail(String email) {
        return findUserOptionalByEmail(email).orElseThrow(() -> new UsernameNotFoundException(
                String.format(messageSource.getMessage("error.auth.failed", null, LocaleContextHolder.getLocale()))
        ));
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = findUserByEmail(username);
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                Collections.emptyList()
        );
    }

    public User save(User user) {
        return userRepository.save(user);
    }

    public User createNewUser(AuthRequest authRequest) {
        User user = new User();
        user.setLogin(authRequest.getLogin());
        user.setEmail(authRequest.getEmail());
        user.setPassword(passwordEncoder.encode(authRequest.getPassword()));
        user.setLanguage(authRequest.getLanguage());

        UserDictionary userDictionary = new UserDictionary();
        userDictionary.setDailyWordGoal(5);

        userDictionary.setUser(user);
        user.setUserDictionary(userDictionary);

        return userRepository.save(user);
    }

    public void deleteUser(User user) {
        userRepository.delete(user);
    }


}
