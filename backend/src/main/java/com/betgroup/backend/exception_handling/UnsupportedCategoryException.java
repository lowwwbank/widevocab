package com.betgroup.backend.exception_handling;

/**
 * Исключение, выбрасываемое при попытке использовать категорию набора слов,
 * отсутствующую в фиксированном whitelist.
 */
public class UnsupportedCategoryException extends RuntimeException {

    private final String attempted;

    /**
     * Создаёт исключение с переданным входным значением.
     *
     * @param attempted строка, которую пытались распарсить в категорию
     */
    public UnsupportedCategoryException(String attempted) {
        super("Unsupported category: " + attempted);
        this.attempted = attempted;
    }

    /**
     * Возвращает исходную строку, вызвавшую исключение, для локализованного сообщения.
     *
     * @return входное значение (может быть {@code null} или пустым)
     */
    public String getAttempted() {
        return attempted;
    }
}
