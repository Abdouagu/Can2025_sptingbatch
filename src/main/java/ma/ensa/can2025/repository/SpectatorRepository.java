package ma.ensa.can2025.repository;

import ma.ensa.can2025.entity.Spectator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SpectatorRepository extends JpaRepository<Spectator, String> {

    @Query(value = "SELECT * FROM spectators ORDER BY total_matches DESC LIMIT 10", nativeQuery = true)
    List<Spectator> findTop10ByOrderByTotalMatchesDesc();

    @Query("SELECT s.nationality, COUNT(s) FROM Spectator s GROUP BY s.nationality")
    List<Object[]> countByNationality();

    @Query("SELECT s.behaviorCategory, COUNT(s) FROM Spectator s GROUP BY s.behaviorCategory")
    List<Object[]> countByBehaviorCategory();
}