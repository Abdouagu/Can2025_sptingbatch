package ma.ensa.can2025.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;

@Entity
@Table(name = "statistics")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Statistic {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "stat_key", nullable = false, unique = true)
    private String statKey;

    @Column(name = "stat_value", nullable = false, length = 1000)
    private String statValue;

    @Column(name = "stat_category")
    private String statCategory;

    @Column(name = "description")
    private String description;
}