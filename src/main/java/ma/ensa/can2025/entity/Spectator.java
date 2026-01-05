package ma.ensa.can2025.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "spectators")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Spectator {
    @Id
    @Column(name = "spectator_id")
    private String spectatorId;

    @Column(nullable = false)
    private Integer age;

    @Column(nullable = false)
    private String nationality;

    @Column(name = "total_matches")
    private Integer totalMatches = 0;

    @Column(name = "behavior_category")
    private String behaviorCategory;

    @OneToMany(mappedBy = "spectator", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Entry> entries = new ArrayList<>();

    public void addEntry(Entry entry) {
        entries.add(entry);
        entry.setSpectator(this);
    }
}