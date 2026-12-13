package ma.emsi.station.statistiques.dtos;

import java.math.BigDecimal;

/**
 * Bilan d'un pompiste sur la periode. ecart = montantVerse - montantAttendu (meme calcul que l'Historique des postes).
 */
public record PerformancePompisteDTO(String pompiste, int nombrePostes, Double volumeVendu,
                                     BigDecimal montantAttendu, BigDecimal montantVerse, BigDecimal ecart,
                                     int nombreEcartsHorsTolerance, int nombreIndexDiscontinus) {
}
