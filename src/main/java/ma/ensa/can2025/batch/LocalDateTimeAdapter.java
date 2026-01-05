package ma.ensa.can2025.batch;

import jakarta.xml.bind.annotation.adapters.XmlAdapter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class LocalDateTimeAdapter extends XmlAdapter<String, LocalDateTime> {

    private static final DateTimeFormatter[] FORMATTERS = {
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ISO_LOCAL_DATE_TIME,
            DateTimeFormatter.ISO_DATE_TIME
    };

    @Override
    public LocalDateTime unmarshal(String value) throws Exception {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        String trimmedValue = value.trim();

        // Essayer plusieurs formats
        for (DateTimeFormatter formatter : FORMATTERS) {
            try {
                return LocalDateTime.parse(trimmedValue, formatter);
            } catch (DateTimeParseException e) {
                // Continuer avec le prochain format
            }
        }

        throw new IllegalArgumentException("Impossible de parser la date: " + value +
                ". Format attendu: yyyy-MM-dd'T'HH:mm:ss");
    }

    @Override
    public String marshal(LocalDateTime value) throws Exception {
        return value != null ? value.format(FORMATTERS[0]) : null;
    }
}