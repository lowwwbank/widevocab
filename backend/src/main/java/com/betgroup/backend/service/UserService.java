package com.betgroup.backend.service;

import com.betgroup.backend.dtos.AuthRequest;
import com.betgroup.backend.entities.User;
import com.betgroup.backend.exception_handling.UserDictionaryNotFoundException;
import com.betgroup.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

/**
 * Сервис управления пользователями.
 * Обеспечивает поиск, создание, сохранение и удаление пользователей.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MessageSource messageSource;
    private final AuthValidationService authValidationService;

    /**
     * Ищет пользователя по email, возвращая Optional.
     *
     * @param email адрес электронной почты
     * @return Optional с найденным пользователем или пустой
     */
    public Optional<User> findUserOptionalByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Ищет пользователя по email. Выбрасывает исключение если не найден.
     *
     * @param email адрес электронной почты
     * @return найденный пользователь
     * @throws UsernameNotFoundException если пользователь не найден
     */
    public User findUserByEmail(String email) {
        return findUserOptionalByEmail(email).orElseThrow(() -> new UsernameNotFoundException(
                String.format(messageSource.getMessage("error.auth.failed", null, LocaleContextHolder.getLocale()))
        ));
    }

    /**
     * Ищет пользователя по идентификатору.
     *
     * @param id идентификатор пользователя
     * @return найденный пользователь
     * @throws UserDictionaryNotFoundException если пользователь не найден
     */
    public User findById(Long id) {
        return userRepository.findById(id).orElseThrow(UserDictionaryNotFoundException::new);
    }

    /**
     * Сохраняет пользователя в базу данных.
     *
     * @param user пользователь для сохранения
     * @return сохранённый пользователь
     */
    public User save(User user) {
        return userRepository.save(user);
    }

    /**
     * Создаёт нового пользователя. Изучаемый язык выбирается как противоположный
     * нативному из пары ru/en, чтобы исключить коллизию native==study на старте.
     * После set'ов выполняется fail-fast валидация языковой пары через
     * {@link AuthValidationService#validateLanguagePair(String, String)}.
     * Запись статистики словаря создаётся лениво при первом обращении к
     * UserDictionaryStatsService для конкретной языковой пары.
     *
     * @param authRequest данные для регистрации (логин, email, пароль, язык)
     * @return созданный и сохранённый пользователь
     */
    public User createNewUser(AuthRequest authRequest) {
        User user = new User();
        user.setLogin(authRequest.getLogin());
        user.setEmail(authRequest.getEmail());
        user.setPassword(passwordEncoder.encode(authRequest.getPassword()));
        String nativeLang = authRequest.getLanguage();
        String studyLang = "en".equals(nativeLang) ? "ru" : "en";
        user.setNativeLanguage(nativeLang);
        user.setStudyLanguage(studyLang);
        authValidationService.validateLanguagePair(nativeLang, studyLang);

        User savedUser = userRepository.save(user);
        log.info("Создан новый пользователь id: {}", savedUser.getId());
        return savedUser;
    }

    /**
     * Удаляет пользователя из базы данных.
     *
     * @param user пользователь для удаления
     */
    public void deleteUser(User user) {
        userRepository.delete(user);
        log.info("Пользователь id: {} удалён", user.getId());
    }


}
