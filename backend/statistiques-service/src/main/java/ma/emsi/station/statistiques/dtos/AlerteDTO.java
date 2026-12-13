package ma.emsi.station.statistiques.dtos;

import java.math.BigDecimal;

/**
 * Alerte du tableau de bord. Un seul record couvre les 4 types (champs non pertinents a null) pour
 * laisser le frontend composer le texte et le formatage (virgule decimale) plutot que de figer des
 * chaines preformatees cote serveur.
 *
 * type : STOCK_BAS | COULAGE | ECART_CAISSE | INDEX_DISCONTINU
 */
public record AlerteDTO(
        String type,
        String cuveCode,
        String carburantNom,
        String pompiste,
        Double volumeActuel,
        Double seuilAlerte,
        Double ecartLitres,
        Double ecartPourcentage,
        Double tolerancePourcentage,
        BigDecimal ecartCaisse,
        BigDecimal seuilEcartCaisse,
        Integer nbPistoletsAVerifier) {
}
