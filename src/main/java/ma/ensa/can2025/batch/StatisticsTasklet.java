package ma.ensa.can2025.batch;

import ma.ensa.can2025.entity.Statistic;
import ma.ensa.can2025.repository.EntryRepository;
import ma.ensa.can2025.repository.SpectatorRepository;
import ma.ensa.can2025.repository.StatisticRepository;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Component
@Slf4j
public class StatisticsTasklet implements Tasklet {

    @Autowired
    private SpectatorRepository spectatorRepository;

    @Autowired
    private EntryRepository entryRepository;

    @Autowired
    private StatisticRepository statisticRepository;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
        log.info("========================================");
        log.info("Calcul des statistiques dérivées...");
        log.info("========================================");

        // Nombre total de spectateurs
        long totalSpectators = spectatorRepository.count();
        saveStatistic("total_spectators", String.valueOf(totalSpectators),
                "GENERAL", "Nombre total de spectateurs");
        log.info("Total spectateurs: {}", totalSpectators);

        // Nombre total d'entrées
        long totalEntries = entryRepository.count();
        saveStatistic("total_entries", String.valueOf(totalEntries),
                "GENERAL", "Nombre total d'entrées");
        log.info("Total entrées: {}", totalEntries);

        // Répartition par nationalité
        List<Object[]> nationalities = spectatorRepository.countByNationality();
        log.info("Répartition par nationalité:");
        for (Object[] nat : nationalities) {
            saveStatistic("nationality_" + nat[0], String.valueOf(nat[1]),
                    "NATIONALITY", "Spectateurs de nationalité " + nat[0]);
            log.info("  {} : {} spectateurs", nat[0], nat[1]);
        }

        // Répartition par catégorie comportementale
        List<Object[]> categories = spectatorRepository.countByBehaviorCategory();
        log.info("Répartition par catégorie comportementale:");
        for (Object[] cat : categories) {
            saveStatistic("behavior_" + cat[0], String.valueOf(cat[1]),
                    "BEHAVIOR", "Spectateurs " + cat[0]);
            log.info("  {} : {} spectateurs", cat[0], cat[1]);
        }

        // Répartition par type de ticket
        List<Object[]> ticketTypes = entryRepository.countByTicketType();
        log.info("Répartition par type de ticket:");
        for (Object[] type : ticketTypes) {
            saveStatistic("ticket_type_" + type[0], String.valueOf(type[1]),
                    "TICKET_TYPE", "Billets de type " + type[0]);
            log.info("  {} : {} billets", type[0], type[1]);
        }

        // Taux d'occupation des portes
        List<Object[]> gates = entryRepository.countByGate();
        log.info("Taux d'occupation des portes:");
        for (Object[] gate : gates) {
            saveStatistic("gate_" + gate[0], String.valueOf(gate[1]),
                    "GATE", "Entrées via " + gate[0]);
            log.info("  {} : {} entrées", gate[0], gate[1]);
        }

        // Affluence par tribune
        List<Object[]> tribunes = entryRepository.countByTribune();
        log.info("Affluence par tribune:");
        for (Object[] tribune : tribunes) {
            saveStatistic("tribune_" + tribune[0], String.valueOf(tribune[1]),
                    "TRIBUNE", "Affluence tribune " + tribune[0]);
            log.info("  Tribune {} : {} spectateurs", tribune[0], tribune[1]);
        }

        // Évolution par match
        List<Object[]> matches = entryRepository.countByMatch();
        log.info("Fréquentation par match:");
        for (Object[] match : matches) {
            saveStatistic("match_" + match[0], String.valueOf(match[1]),
                    "MATCH", "Fréquentation du match " + match[0]);
            log.info("  {} : {} spectateurs", match[0], match[1]);
        }

        // Top 10 spectateurs
        var topSpectators = spectatorRepository.findTop10ByOrderByTotalMatchesDesc();
        log.info("Top 10 des spectateurs les plus actifs:");
        int rank = 1;
        for (var spectator : topSpectators) {
            saveStatistic("top_spectator_" + rank,
                    spectator.getSpectatorId() + " (" + spectator.getTotalMatches() + " matchs)",
                    "TOP_SPECTATORS",
                    "Rang " + rank + ": " + spectator.getSpectatorId());
            log.info("  {}. {} - {} matchs ({})",
                    rank++,
                    spectator.getSpectatorId(),
                    spectator.getTotalMatches(),
                    spectator.getBehaviorCategory());
        }

        log.info("========================================");
        log.info("Calcul des statistiques terminé!");
        log.info("========================================");

        return RepeatStatus.FINISHED;
    }

    private void saveStatistic(String key, String value, String category, String description) {
        Statistic stat = statisticRepository.findByStatKey(key).orElse(new Statistic());
        stat.setStatKey(key);
        stat.setStatValue(value);
        stat.setStatCategory(category);
        stat.setDescription(description);
        statisticRepository.save(stat);
    }
}