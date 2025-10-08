package com.enterprise.scaffold.common.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

/**
 * @author hu
 * @version 1.0
 * @description 全局枚举序列化器（输出 code/desc）
 * @date 2025/9/13 14:35:01
 */
public class EnumSerializer extends JsonSerializer<Enum<?>> {
@Override
public void serialize(Enum<?> value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
    gen.writeStartObject();
    gen.writeStringField("code", value.name());
    gen.writeStringField("desc", value.toString());
    gen.writeEndObject();
}
}
