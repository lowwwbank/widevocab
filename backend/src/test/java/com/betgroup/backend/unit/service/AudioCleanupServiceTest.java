package com.betgroup.backend.unit.service;

import com.betgroup.backend.repository.AudioRepository;
import com.betgroup.backend.repository.WordRepository;
import com.betgroup.backend.repository.WordSetItemRepository;
import com.betgroup.backend.service.AudioCleanupService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Юнит-тесты для {@link AudioCleanupService}.
 * Проверяют удаление осиротевших аудиозаписей с учётом ссылок из dictionary_words и word_set_item.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AudioCleanupService: юнит-тесты")
class AudioCleanupServiceTest {

    @Mock
    private AudioRepository audioRepository;

    @Mock
    private WordRepository wordRepository;

    @Mock
    private WordSetItemRepository wordSetItemRepository;

    @InjectMocks
    private AudioCleanupService audioCleanupService;

    @Nested
    @DisplayName("deleteIfOrphaned")
    class DeleteIfOrphaned {

        /**
         * Проверяет: нет ссылок ни из Word, ни из WordSetItem — аудио удаляется.
         */
        @Test
        @DisplayName("нет ссылок — удаляет аудио")
        void deletesWhenNoReferences() {
            when(wordRepository.existsByWordAudioId(10L)).thenReturn(false);
            when(wordSetItemRepository.existsByAudioId(10L)).thenReturn(false);

            audioCleanupService.deleteIfOrphaned(10L);

            verify(audioRepository).deleteById(10L);
        }

        /**
         * Проверяет: есть ссылка из Word — аудио не удаляется.
         */
        @Test
        @DisplayName("есть ссылка из Word — не удаляет")
        void doesNotDeleteWhenWordReferences() {
            when(wordRepository.existsByWordAudioId(10L)).thenReturn(true);

            audioCleanupService.deleteIfOrphaned(10L);

            verify(audioRepository, never()).deleteById(anyLong());
        }

        /**
         * Проверяет: есть ссылка из WordSetItem — аудио не удаляется.
         */
        @Test
        @DisplayName("есть ссылка из WordSetItem — не удаляет")
        void doesNotDeleteWhenWordSetItemReferences() {
            when(wordRepository.existsByWordAudioId(10L)).thenReturn(false);
            when(wordSetItemRepository.existsByAudioId(10L)).thenReturn(true);

            audioCleanupService.deleteIfOrphaned(10L);

            verify(audioRepository, never()).deleteById(anyLong());
        }

        /**
         * Проверяет: audioId == null — метод ничего не делает.
         */
        @Test
        @DisplayName("audioId null — ничего не вызывает")
        void doesNothingForNullAudioId() {
            audioCleanupService.deleteIfOrphaned(null);

            verifyNoInteractions(wordRepository);
            verifyNoInteractions(wordSetItemRepository);
            verifyNoInteractions(audioRepository);
        }
    }

    private static long anyLong() {
        return org.mockito.ArgumentMatchers.anyLong();
    }
}
