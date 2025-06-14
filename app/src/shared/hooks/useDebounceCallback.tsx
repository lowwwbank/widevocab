import {useEffect, useRef} from 'react';

export function useDebounceCallback<F extends (...args: any[]) => void>(
    callback: F,
    delay = 500
): (...args: Parameters<F>) => void {
    const timerRef = useRef<NodeJS.Timeout>();

    useEffect(() => {
        return () => {
            if (timerRef.current) {
                clearTimeout(timerRef.current);
            }
        };
    }, []);

    return (...args: Parameters<F>) => {
        if (timerRef.current) {
            clearTimeout(timerRef.current);
        }

        timerRef.current = setTimeout(() => {
            callback(...args);
        }, delay);
    };
}