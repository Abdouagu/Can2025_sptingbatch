package ma.ensa.can2025.batch;

import ma.ensa.can2025.entity.Entry;
import ma.ensa.can2025.entity.Spectator;
import ma.ensa.can2025.model.SpectatorEntry;
import ma.ensa.can2025.repository.SpectatorRepository;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class SpectatorItemProcessor implements ItemProcessor<SpectatorEntry, Spectator> {

    @Autowired
    private SpectatorRepository spectatorRepository;

    @Override
    public Spectator process(SpectatorEntry item) throws Exception {
        // Debug: Vérifier l'entrée
        log.debug("Processing entry for spectator: {}, entryTime: {}",
                item.getSpectatorId(), item.getEntryTime());

        // Validation
        if (!isValid(item)) {
            log.warn("Invalid spectator entry: {}", item.getSpectatorId());
            return null;
        }

        // Récupérer ou créer le spectateur
        Spectator spectator = spectatorRepository
                .findById(item.getSpectatorId())
                .orElse(new Spectator());

        // Première visite du spectateur
        if (spectator.getSpectatorId() == null) {
            spectator.setSpectatorId(item.getSpectatorId());
            spectator.setAge(item.getAge());
            spectator.setNationality(item.getNationality());
            spectator.setTotalMatches(0);
        }

        // Créer une nouvelle entrée
        Entry entry = new Entry();
        entry.setMatchId(item.getMatchId());
        entry.setEntryTime(item.getEntryTime());
        entry.setGate(item.getGate());
        entry.setTicketNumber(item.getTicketNumber());
        entry.setTicketType(item.getTicketType());

        if (item.getSeatLocation() != null) {
            entry.setTribune(item.getSeatLocation().getTribune());
            entry.setBloc(item.getSeatLocation().getBloc());
            entry.setRang(item.getSeatLocation().getRang());
            entry.setSiege(item.getSeatLocation().getSiege());
        }

        spectator.addEntry(entry);
        spectator.setTotalMatches(spectator.getTotalMatches() + 1);

        // Classification comportementale
        spectator.setBehaviorCategory(classifyBehavior(spectator.getTotalMatches()));

        log.info("Processed spectator: {} - Total matches: {} - Category: {}",
                spectator.getSpectatorId(),
                spectator.getTotalMatches(),
                spectator.getBehaviorCategory());

        return spectator;
    }

    private boolean isValid(SpectatorEntry entry) {
        if (entry.getSpectatorId() == null || entry.getSpectatorId().isEmpty()) {
            log.warn("Invalid spectatorId");
            return false;
        }

        if (entry.getEntryTime() == null) {
            log.warn("Invalid entryTime for spectator: {}", entry.getSpectatorId());
            return false;
        }

        return entry.getMatchId() != null && !entry.getMatchId().isEmpty()
                && entry.getAge() != null && entry.getAge() > 0 && entry.getAge() < 120
                && entry.getNationality() != null && !entry.getNationality().isEmpty()
                && entry.getTicketNumber() != null
                && entry.getGate() != null
                && entry.getTicketType() != null
                && entry.getSeatLocation() != null
                && entry.getSeatLocation().getTribune() != null
                && entry.getSeatLocation().getBloc() != null
                && entry.getSeatLocation().getRang() != null
                && entry.getSeatLocation().getSiege() != null;
    }

    private String classifyBehavior(int totalMatches) {
        if (totalMatches == 1) return "Première visite";
        if (totalMatches <= 3) return "Spectateur occasionnel";
        if (totalMatches <= 6) return "Spectateur régulier";
        return "Super fan";
    }
}