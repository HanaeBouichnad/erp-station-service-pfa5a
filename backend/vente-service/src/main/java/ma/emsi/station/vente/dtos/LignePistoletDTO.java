package ma.emsi.station.vente.dtos;

import java.math.BigDecimal;

/** Detail d'une ligne de cloture pour un pistolet : index, volume et ventilation des ventes saisies. */
public record LignePistoletDTO(String pistoletLibelle, String carburant, Double indexDebut, Double indexFin,
                               Double volumeVendu, BigDecimal prixVente, BigDecimal montantAttendu,
                               BigDecimal montantCarte, BigDecimal montantCheque, BigDecimal montantCredit) {
}
