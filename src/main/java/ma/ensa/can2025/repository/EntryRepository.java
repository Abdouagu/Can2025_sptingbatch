package ma.ensa.can2025.repository;

import ma.ensa.can2025.entity.Entry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EntryRepository extends JpaRepository<Entry, Long> {

    List<Entry> findBySpectatorSpectatorId(String spectatorId);

    @Query("SELECT e.ticketType, COUNT(e) FROM Entry e GROUP BY e.ticketType")
    List<Object[]> countByTicketType();

    @Query("SELECT e.gate, COUNT(e) FROM Entry e GROUP BY e.gate")
    List<Object[]> countByGate();

    @Query("SELECT e.tribune, COUNT(e) FROM Entry e GROUP BY e.tribune")
    List<Object[]> countByTribune();

    @Query("SELECT e.matchId, COUNT(e) FROM Entry e GROUP BY e.matchId ORDER BY e.matchId")
    List<Object[]> countByMatch();

    @Query("SELECT MIN(e.entryTime), MAX(e.entryTime) FROM Entry e")
    List<Object[]> getMinMaxEntryTime();
}