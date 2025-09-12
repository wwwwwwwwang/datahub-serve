package net.qrxa.framework.config.jackson;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * 灵活的LocalDateTime反序列化器
 * 支持多种时间格式，包括ISO 8601和标准格式
 *
 * @author qrxa
 * @date 2025/01/12
 */
@Slf4j
public class FlexibleLocalDateTimeDeserializer extends JsonDeserializer<LocalDateTime> {

    /**
     * 支持的时间格式数组，按优先级排序
     */
    private static final DateTimeFormatter[] FORMATTERS = {
            // ISO 8601格式 (带时区)
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXX"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX"),

            // 标准格式
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"),

            // 其他常用格式
            DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss.SSS"),
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss"),
            DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS")
    };

    @Override
    public LocalDateTime deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        String dateTimeString = parser.getText();

        if (dateTimeString == null || dateTimeString.trim().isEmpty()) {
            return null;
        }

        log.debug("尝试解析时间字符串: {}", dateTimeString);

        // 尝试解析ISO 8601格式（带时区）
        if (dateTimeString.contains("T") && (dateTimeString.endsWith("Z") || dateTimeString.contains("+"))) {
            try {
                ZonedDateTime zonedDateTime = ZonedDateTime.parse(dateTimeString);
                LocalDateTime localDateTime = zonedDateTime.withZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
                log.debug("成功解析ISO 8601格式: {} -> {}", dateTimeString, localDateTime);
                return localDateTime;
            } catch (DateTimeParseException e) {
                log.debug("ISO 8601格式解析失败: {}, 错误: {}", dateTimeString, e.getMessage());
            }
        }

        // 尝试使用预定义格式解析
        for (DateTimeFormatter formatter : FORMATTERS) {
            try {
                LocalDateTime localDateTime = LocalDateTime.parse(dateTimeString, formatter);
                log.debug("成功解析时间格式: {} -> {} (使用格式: {})", dateTimeString, localDateTime, formatter.toString());
                return localDateTime;
            } catch (DateTimeParseException e) {
                log.debug("格式解析失败: {}, 格式: {}, 错误: {}", dateTimeString, formatter.toString(), e.getMessage());
            }
        }

        // 所有格式都解析失败
        log.error("无法解析时间字符串: {}, 支持的所有格式都失败", dateTimeString);
        throw new IOException("无法解析时间字符串: " + dateTimeString +
                ", 支持的格式包括: ISO 8601 (2025-09-12T15:59:57.000Z), 标准格式 (2025-09-12 15:59:57) 等");
    }
}
