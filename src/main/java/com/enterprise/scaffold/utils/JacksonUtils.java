package com.enterprise.scaffold.utils;

import com.enterprise.scaffold.common.annotation.Sensitive;
import com.enterprise.scaffold.common.serializer.SensitiveSerializer;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.introspect.Annotated;
import com.fasterxml.jackson.databind.introspect.JacksonAnnotationIntrospector;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

/**
 * @author hu
 * @version 1.0
 * @description json 序列化 与 反序列化
 * @date 2025/9/13 14:27:43
 */
@Slf4j
public class JacksonUtils {

    private static final ObjectMapper GLOBAL_MAPPER = createDefaultMapper();

    public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String TIME_FORMAT = "HH:mm:ss";

    private static ObjectMapper createDefaultMapper() {
        ObjectMapper mapper = new ObjectMapper();

        // 只序列化非null字段
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        // 忽略未知字段
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        // 忽略空Bean序列化错误
        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        // 日期格式
        mapper.setDateFormat(new SimpleDateFormat(DATETIME_FORMAT));

        // Long转String
        SimpleModule longModule = new SimpleModule();
        longModule.addSerializer(Long.class, ToStringSerializer.instance);
        longModule.addSerializer(Long.TYPE, ToStringSerializer.instance);
        mapper.registerModule(longModule);
        // Java8时间
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        javaTimeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(DateTimeFormatter.ofPattern(DATETIME_FORMAT)));
        javaTimeModule.addSerializer(LocalDate.class, new LocalDateSerializer(DateTimeFormatter.ofPattern(DATE_FORMAT)));
        javaTimeModule.addSerializer(LocalTime.class, new LocalTimeSerializer(DateTimeFormatter.ofPattern(TIME_FORMAT)));
        javaTimeModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(DateTimeFormatter.ofPattern(DATETIME_FORMAT)));
        javaTimeModule.addDeserializer(LocalDate.class, new LocalDateDeserializer(DateTimeFormatter.ofPattern(DATE_FORMAT)));
        javaTimeModule.addDeserializer(LocalTime.class, new LocalTimeDeserializer(DateTimeFormatter.ofPattern(TIME_FORMAT)));
        mapper.registerModule(javaTimeModule);
//        // BigDecimal
//        SimpleModule decimalModule = new SimpleModule();
//        decimalModule.addSerializer(BigDecimal.class, new BigDecimalSerializer());
//        mapper.registerModule(decimalModule);
//        // 全局枚举序列化
//        SimpleModule enumModule = new SimpleModule();
//        enumModule.addSerializer(Enum.class, new EnumSerializer());
//        mapper.registerModule(enumModule);
        // 全局脱敏处理
        mapper.setAnnotationIntrospector(new JacksonAnnotationIntrospector() {
            @Override
            public Object findSerializer(Annotated a) {
                Sensitive sensitive = a.getAnnotation(Sensitive.class);
                if (sensitive != null) {
                    return new SensitiveSerializer(sensitive.value());
                }
                return super.findSerializer(a);
            }
        });
        // 空字符串转null
//        mapper.configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);
        return mapper;
    }

    public static ObjectMapper getGlobalMapper() {
        return GLOBAL_MAPPER;
    }

    /** 创建局部定制ObjectMapper，互不影响全局 */
    public static ObjectMapper createCustomMapper(Consumer<ObjectMapper> customizer) {
        ObjectMapper mapper = createDefaultMapper();
        if (customizer != null) {
            customizer.accept(mapper);
        }
        return mapper;
    }

    /**
     * 对象转 json 字符串
     * @param obj 对象
     * @return json 字符串
     */
    public static String toJson(Object obj) {
        return toJson(obj, GLOBAL_MAPPER);
    }


    public static <T> T fromJson(String json, Class<T> clazz) {
        return fromJson(json, clazz, GLOBAL_MAPPER);
    }

    public static <T> T fromJson(String json, TypeReference<T> typeRef) {
        return fromJson(json, typeRef, GLOBAL_MAPPER);
    }

    public static String toJson(Object obj, ObjectMapper mapper) {
        try {
            return mapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("JSON序列化失败", e);
        }
    }

    public static <T> T fromJson(String json, Class<T> clazz, ObjectMapper mapper) {
        try {
            return mapper.readValue(json, clazz);
        } catch (Exception e) {
            throw new RuntimeException("JSON反序列化失败", e);
        }
    }

    public static <T> T fromJson(String json, TypeReference<T> typeRef, ObjectMapper mapper) {
        try {
            return mapper.readValue(json, typeRef);
        } catch (Exception e) {
            throw new RuntimeException("JSON反序列化失败", e);
        }
    }

    /**
     * 将JSON字符串转换为JsonNode树模型
     *
     * @param json JSON字符串
     * @return JsonNode对象
     * @throws RuntimeException 转换失败时抛出
     */
    public static JsonNode readTree(String json) {
        return readTree(json, GLOBAL_MAPPER);
    }

    /**
     * 使用指定的ObjectMapper将JSON字符串转换为JsonNode树模型
     *
     * @param json JSON字符串
     * @param mapper ObjectMapper实例
     * @return JsonNode对象
     * @throws RuntimeException 转换失败时抛出
     */
    public static JsonNode readTree(String json, ObjectMapper mapper) {
        if (StringUtils.isEmpty(json)) {
            return null;
        }
        try {
            return mapper.readTree(json);
        } catch (Exception e) {
            throw new RuntimeException("JSON反序列化失败", e);
        }
    }

    /**
     * 克隆对象(深 copy)
     *
     * @param source 源对象
     * @param clazz 目标类型
     * @param <T> 泛型类型
     * @return 克隆后的对象
     * @throws RuntimeException 克隆失败时抛出
     */
    public static <T> T clone(T source, Class<T> clazz) {
        return clone(source, clazz, GLOBAL_MAPPER);
    }

    /**
     * 使用指定的ObjectMapper克隆对象
     *
     * @param source 源对象
     * @param clazz 目标类型
     * @param mapper ObjectMapper实例
     * @param <T> 泛型类型
     * @return 克隆后的对象
     * @throws RuntimeException 克隆失败时抛出
     */
    public static <T> T clone(T source, Class<T> clazz, ObjectMapper mapper) {
        if (source == null) {
            return null;
        }
        try {
            String json = mapper.writeValueAsString(source);
            return mapper.readValue(json, clazz);
        } catch (Exception e) {
            throw new RuntimeException("对象克隆异常", e);
        }
    }

    /**
     * 判断JSON字符串是否有效
     *
     * @param json JSON字符串
     * @return 是否有效
     */
    public static boolean isValidJson(String json) {
        return isValidJson(json, GLOBAL_MAPPER);
    }

    /**
     * 使用指定的ObjectMapper判断JSON字符串是否有效
     *
     * @param json JSON字符串
     * @param mapper ObjectMapper实例
     * @return 是否有效
     */
    public static boolean isValidJson(String json, ObjectMapper mapper) {
        if (StringUtils.isEmpty(json)) {
            return false;
        }
        try {
            mapper.readTree(json);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 美化JSON字符串（格式化输出）
     *
     * @param json JSON字符串
     * @return 格式化后的JSON字符串
     * @throws RuntimeException 格式化失败时抛出
     */
    public static String prettyPrint(String json) {
        return prettyPrint(json, GLOBAL_MAPPER);
    }

    /**
     * 使用指定的ObjectMapper美化JSON字符串（格式化输出）
     *
     * @param json JSON字符串
     * @param mapper ObjectMapper实例
     * @return 格式化后的JSON字符串
     * @throws RuntimeException 格式化失败时抛出
     */
    public static String prettyPrint(String json, ObjectMapper mapper) {
        if (StringUtils.isEmpty(json)) {
            return json;
        }
        try {
            Object obj = mapper.readValue(json, Object.class);
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
        } catch (IOException e) {
            throw new RuntimeException("JSON格式化失败", e);
        }
    }

}
