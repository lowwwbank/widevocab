import { useEffect, useRef } from 'react';

/**
 * Хук для создания debounce-функции
 * @param callback Функция, которую нужно debounce
 * @param delay Задержка в миллисекундах
 * @returns Дебаунс-версия переданной функции
 */
export function useDebounce<T extends (...args: any[]) => void>(
    callback: T,
    delay: number
): (...args: Parameters<T>) => void {
    const timeoutRef = useRef<NodeJS.Timeout>();
    const callbackRef = useRef(callback);

    // Обновляем ref callback при его изменении
    useEffect(() => {
        callbackRef.current = callback;
    }, [callback]);

    // Очищаем таймаут при размонтировании
    useEffect(() => {
        return () => {
            if (timeoutRef.current) {
                clearTimeout(timeoutRef.current);
            }
        };
    }, []);

    return (...args: Parameters<T>) => {
        if (timeoutRef.current) {
            clearTimeout(timeoutRef.current);
        }

        timeoutRef.current = setTimeout(() => {
            callbackRef.current(...args);
        }, delay);
    };
}