package org.example.metadataanalyzer.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;

public class Mapper {
    private final static ObjectMapper mapper = new ObjectMapper();

    /**
     * Преобразование JSON строки в объект указанного класса
     * @param json JSON строка для парсинга
     * @param clazz класс целевого объекта
     * @return объект указанного класса
     * @param <T> тип целевого объекта
     */
    public static <T> T map(String json, Class<T> clazz) {
        try {
            return mapper.readValue(json, clazz);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка парсинга JSON", e);
        }
    }

    /**
     * Сериализация объекта в JSON строку
     * @param obj объект для сериализации
     * @return JSON строка
     */
    public static String serialize(Object obj) {
        try {
            return mapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Ошибка сериализации объекта", e);
        }
    }

    /**
     * Красивая сериализация объекта с форматированием
     * @param obj объект для сериализации
     * @return отформатированная JSON строка
     */
    public static String serializePretty(Object obj) {
        try {
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Ошибка красивой сериализации объекта", e);
        }
    }
}