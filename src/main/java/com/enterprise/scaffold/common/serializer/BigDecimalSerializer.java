package com.enterprise.scaffold.common.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.math.BigDecimal;
import java.io.IOException;
import java.math.RoundingMode;


/**
 * @author hu
 * @version 1.0
 * @description  BigDecimal序列化（保留两位小数，去除科学计数法）
 * @date 2025/9/13 14:35:50
 */
public class BigDecimalSerializer extends JsonSerializer<BigDecimal> {
    @Override
    public void serialize(BigDecimal value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value == null) {
            gen.writeNull();
        } else {
            gen.writeString(value.setScale(2, RoundingMode.HALF_UP).toPlainString());
        }
    }
}