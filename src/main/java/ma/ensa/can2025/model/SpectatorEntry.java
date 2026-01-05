package ma.ensa.can2025.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.xml.bind.annotation.*;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import ma.ensa.can2025.batch.LocalDateTimeAdapter;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlRootElement(name = "spectatorEntry")
@XmlAccessorType(XmlAccessType.FIELD)
public class SpectatorEntry {

    @XmlElement
    private String spectatorId;

    @XmlElement
    private String matchId;

    @XmlElement
    @XmlJavaTypeAdapter(LocalDateTimeAdapter.class)  // Pour XML (JAXB)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")   // Pour JSON (Jackson)
    private LocalDateTime entryTime;

    @XmlElement
    private String gate;

    @XmlElement
    private String ticketNumber;

    @XmlElement
    private Integer age;

    @XmlElement
    private String nationality;

    @XmlElement
    private String ticketType;

    @XmlElement
    private SeatLocation seatLocation;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class SeatLocation {
        @XmlElement
        private String tribune;

        @XmlElement
        private String bloc;

        @XmlElement
        private Integer rang;

        @XmlElement
        private Integer siege;
    }
}