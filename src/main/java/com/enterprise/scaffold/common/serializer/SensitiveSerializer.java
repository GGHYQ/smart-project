package com.enterprise.scaffold.common.serializer;

/**
 * @author hu
 * @version 1.0
 * @description 脱敏序列化
 * @date 2025/9/13 14:33:18
 */

import com.enterprise.scaffold.common.annotation.Sensitive;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

public class SensitiveSerializer extends JsonSerializer<String> {
    private final Sensitive.SensitiveType type;
    public SensitiveSerializer(Sensitive.SensitiveType type) {
        this.type = type;
    }
    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value == null) {
            gen.writeNull();
            return;
        }
        switch (type) {
            case MOBILE:
                gen.writeString(maskMobile(value));
                break;
            case EMAIL:
                gen.writeString(maskEmail(value));
                break;
            case ID_CARD:
                gen.writeString(maskIdCard(value));
                break;
            default:
                gen.writeString(value);
        }
    }
    private String maskMobile(String mobile) {
        if (mobile.length() < 7) return mobile;
        return mobile.substring(0, 3) + "****" + mobile.substring(mobile.length() - 4);
    }
    private String maskEmail(String email) {
        int idx = email.indexOf("@");
        if (idx <= 1) return email;
        return email.charAt(0) + "****" + email.substring(idx - 1);
    }
    private String maskIdCard(String id) {
        if (id.length() < 8) return id;
        return id.substring(0, 4) + "********" + id.substring(id.length() - 4);
    }
}