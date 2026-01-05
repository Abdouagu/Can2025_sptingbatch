package ma.ensa.can2025.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "entries")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Entry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "spectator_id", nullable = false)
    private Spectator spectator;

    @Column(name = "match_id", nullable = false)
    private String matchId;

    @Column(name = "entry_time", nullable = false)
    private LocalDateTime entryTime;

    @Column(nullable = false)
    private String gate;

    @Column(name = "ticket_number", nullable = false)
    private String ticketNumber;

    @Column(name = "ticket_type", nullable = false)
    private String ticketType;

    @Column(nullable = false)
    private String tribune;

    @Column(nullable = false)
    private String bloc;

    @Column(nullable = false)
    private Integer rang;

    @Column(nullable = false)
    private Integer siege;
}