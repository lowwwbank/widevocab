package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.NativeLanguageRequest;
import com.betgroup.backend.dtos.NativeLanguageRequest;
import com.betgroup.backend.dtos.Profile;
import com.betgroup.backend.dtos.OkApiResponse;
import com.betgroup.backend.dtos.StudyLanguageRequest;
import com.betgroup.backend.dtos.UpdateProfileRequest;
import com.betgroup.backend.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.security.Principal;
import java.util.Locale;

/**
 * Контроллер управления профилем пользователя.
 * Предоставляет операции просмотра, обновления, удаления профиля и загрузки аватара.
 */
@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
@Tag(name = "Профиль", description = "Эндпоинты для управления профилем пользователя: просмотр, редактирование, удаление и выход из системы")
public class ProfileController {
    private final ProfileService profileService;

    /**
     * Возвращает профиль текущего аутентифицированного пользователя.
     *
     * @param authentication объект аутентификации с данными текущего пользователя
     * @return профиль пользователя
     */
    @GetMapping
    @Operation(
            summary = "Получение профиля",
            description = "Возвращает данные профиля текущего аутентифицированного пользователя."
    )
    public ResponseEntity<Profile> getProfile(Authentication authentication) {
        return profileService.getProfile(authentication);
    }

    /**
     * Обновляет данные профиля текущего пользователя.
     *
     * @param profileRequest данные для обновления профиля
     * @param request        HTTP-запрос
     * @param principal      текущий пользователь
     * @param locale         локаль запроса
     * @return ответ с результатом обновления
     */
    @PutMapping
    @Operation(
            summary = "Обновление профиля",
            description = "Обновляет данные профиля (имя, язык и другие настройки) для текущего пользователя."
    )
    public ResponseEntity<OkApiResponse> updateProfile(@RequestBody UpdateProfileRequest profileRequest, HttpServletRequest request, Principal principal, Locale locale) {
        return profileService.updateProfile(profileRequest, request, principal, locale);
    }

    /**
     * Загружает аватар пользователя.
     *
     * @param file      файл изображения аватара
     * @param principal текущий пользователь
     * @return ответ с результатом загрузки аватара
     */
    @PostMapping("/avatar")
    @Operation(
            summary = "Загрузка аватара",
            description = "Загружает изображение аватара для текущего пользователя. Принимает файл в формате изображения."
    )
    public ResponseEntity<?> uploadAvatar(@RequestParam("file") MultipartFile file,
                                          Principal principal) {
        return profileService.uploadAvatar(file, principal);
    }

    /**
     * Меняет изучаемый язык текущего пользователя.
     *
     * @param request   запрос с кодом нового изучаемого языка
     * @param principal текущий пользователь
     * @return ответ с результатом операции
     */
    @PutMapping("/study-language")
    @Operation(
            summary = "Смена изучаемого языка",
            description = "Меняет изучаемый язык текущего пользователя. Сбрасывает активную учебную сессию."
    )
    public ResponseEntity<OkApiResponse> changeStudyLanguage(@RequestBody StudyLanguageRequest request,
                                                             Principal principal) {
        return profileService.changeStudyLanguage(request.getStudyLanguage(), principal);
    }

    /**
     * Меняет нативный язык текущего пользователя.
     *
     * @param request   запрос с кодом нового нативного языка
     * @param principal текущий пользователь
     * @return ответ с результатом операции
     */
    @PutMapping("/native-language")
    @Operation(
            summary = "Смена нативного языка",
            description = "Меняет нативный язык текущего пользователя. При коллизии с изучаемым языком свапает изучаемый на противоположный из пары ru/en. Сбрасывает активную учебную сессию."
    )
    public ResponseEntity<OkApiResponse> changeNativeLanguage(@RequestBody NativeLanguageRequest request,
                                                              Principal principal) {
        return ResponseEntity.ok(profileService.changeNativeLanguage(request.getNativeLanguage(), principal));
    }

    /**
     * Удаляет учётную запись текущего пользователя.
     *
     * @param principal текущий пользователь
     * @param request   HTTP-запрос
     * @return ответ с результатом удаления
     */
    @DeleteMapping
    @Operation(
            summary = "Удаление профиля",
            description = "Полностью удаляет учётную запись текущего пользователя и все связанные данные. Действие необратимо."
    )
    public ResponseEntity<OkApiResponse> deleteProfile(Principal principal, HttpServletRequest request) {
        return profileService.deleteCurrentUser(principal, request);
    }

    /**
     * Выполняет выход пользователя из системы.
     *
     * @param request  HTTP-запрос
     * @param response HTTP-ответ для очистки cookies
     * @return ответ с результатом выхода
     */
    @GetMapping("/exit")
    @Operation(
            summary = "Выход из системы",
            description = "Завершает текущую сессию пользователя и очищает токены аутентификации."
    )
    public ResponseEntity<OkApiResponse> exit(HttpServletRequest request, HttpServletResponse response) {
        return profileService.exit(request, response);
    }

}
