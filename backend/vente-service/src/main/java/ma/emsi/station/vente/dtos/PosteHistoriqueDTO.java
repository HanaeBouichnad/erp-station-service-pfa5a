package ma.emsi.station.vente.dtos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Ligne de l'historique des postes : resume valable pour un poste OUVERT ou CLOTURE. */
public record PosteHistoriqueDTO(Long posteId, String pompiste, LocalDateTime dateOuverture, LocalDateTime dateCloture,
                                 String statut, Double volumeVendu, BigDecimal montantAttendu,
                                 BigDecimal montantVerseTotal, BigDecimal ecart, boolean ecartHorsTolerance,
                                 int nbIndexDiscontinus) {
}
