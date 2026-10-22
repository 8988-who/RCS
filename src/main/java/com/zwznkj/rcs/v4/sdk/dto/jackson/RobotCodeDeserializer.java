package com.zwznkj.rcs.v4.sdk.dto.jackson;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 兼容 robotCode 传空字符串、单个字符串或字符串数组。
 *
 * <ul>
 *     <li>{@code ""}：按空列表处理</li>
 *     <li>{@code "ROBOT-01"}：按单元素列表处理</li>
 *     <li>{@code ["ROBOT-01", "ROBOT-02"]}：按数组处理，自动过滤空字符串</li>
 * </ul>
 */
public class RobotCodeDeserializer extends JsonDeserializer<List<String>> {

    @Override
    public List<String> deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        JsonToken token = parser.currentToken();
        if (token == JsonToken.VALUE_NULL) {
            return null;
        }
        if (token == JsonToken.VALUE_STRING) {
            return singleValue(parser.getText());
        }
        if (token == JsonToken.START_ARRAY) {
            List<String> result = new ArrayList<>();
            while (parser.nextToken() != JsonToken.END_ARRAY) {
                if (parser.currentToken() == JsonToken.VALUE_NULL) {
                    continue;
                }
                String value = parser.getValueAsString();
                if (value != null && !value.trim().isEmpty()) {
                    result.add(value.trim());
                }
            }
            return result;
        }
        return singleValue(parser.getValueAsString());
    }

    private List<String> singleValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return Collections.singletonList(value.trim());
    }
}
