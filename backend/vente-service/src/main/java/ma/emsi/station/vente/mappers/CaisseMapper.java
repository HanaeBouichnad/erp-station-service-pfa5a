package ma.emsi.station.vente.mappers;

import ma.emsi.station.vente.dtos.ClotureDTO;
import ma.emsi.station.vente.dtos.LignePistoletDTO;
import ma.emsi.station.vente.dtos.PosteDTO;
import ma.emsi.station.vente.dtos.PosteHistoriqueDTO;
import ma.emsi.station.vente.dtos.ReleveIndexDTO;
import ma.emsi.station.vente.entities.ClotureCaisse;
import ma.emsi.station.vente.entities.PosteTravail;
import ma.emsi.station.vente.entities.ReleveIndex;
import ma.emsi.station.vente.entities.Vente;
import ma.emsi.station.vente.enums.ModePaiement;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Conversion PosteTravail / ReleveIndex / ClotureCaisse (entites) vers les DTO.
 */
public final class CaisseMapper {

    private CaisseMapper() {
    }

    public static PosteDTO toDto(PosteTravail p) {
        return new PosteDTO(p.getId(), p.getPompiste(), p.getDateOuverture(), p.getDateCloture(),
                p.getFondCaisse(), p.getStatut().name());
    }

    public static ReleveIndexDTO toDto(ReleveIndex r) {
        return new ReleveIndexDTO(r.getId(), r.getPistolet().getId(), r.getPistolet().getPompe().getNumero(),
                r.getPistolet().getNumero(), r.getPistolet().getCuveId(), r.getDernierIndexConnu(),
                r.getIndexDebut(), r.getIndexFin(), r.getVolumeCompteur(), r.getPrixUnitaire(),
                r.getMontantCompteur(), r.isIndexDiscontinu());
    }

    public static ClotureDTO toDto(ClotureCaisse c, List<ReleveIndex> releves, List<Vente> ventes, Map<Long, String> carburantParCuve) {
        PosteTravail p = c.getPoste();
        BigDecimal totalVentesSaisies = totalVentesSaisies(c);
        BigDecimal argentEncaisse = argentEncaisse(c, p);
        BigDecimal montantVerseTotal = totalVentesSaisies.add(argentEncaisse);
        return new ClotureDTO(c.getId(), p.getId(), p.getPompiste(), p.getDateOuverture(), c.getDateCloture(), p.getFondCaisse(),
                c.getVolumeCompteurs(), c.getMontantCompteurs(),
                c.getTotalEspeces(), c.getTotalCarte(), c.getTotalCheque(), c.getTotalCredit(),
                c.getEspecesAttendues(), c.getTotalTheorique(), c.getTotalPhysique(),
                c.getEcart(), c.getSeuilEcartApplique(), c.isEcartHorsTolerance(),
                c.getNbIndexDiscontinus(), releves.stream().map(CaisseMapper::toDto).toList(),
                toLignesPistolets(releves, ventes, carburantParCuve), totalVentesSaisies, argentEncaisse, montantVerseTotal);
    }

    /** Ligne de l'historique des postes : sans ClotureCaisse (poste encore OUVERT), seuls id/dates/statut sont connus. */
    public static PosteHistoriqueDTO toHistoriqueDto(PosteTravail p, ClotureCaisse c, int nbIndexDiscontinus) {
        if (c == null) {
            return new PosteHistoriqueDTO(p.getId(), p.getPompiste(), p.getDateOuverture(), p.getDateCloture(),
                    p.getStatut().name(), null, null, null, null, false, nbIndexDiscontinus);
        }
        BigDecimal montantVerseTotal = totalVentesSaisies(c).add(argentEncaisse(c, p));
        return new PosteHistoriqueDTO(p.getId(), p.getPompiste(), p.getDateOuverture(), p.getDateCloture(),
                p.getStatut().name(), c.getVolumeCompteurs(), c.getMontantCompteurs(), montantVerseTotal,
                c.getEcart(), c.isEcartHorsTolerance(), nbIndexDiscontinus);
    }

    private static BigDecimal totalVentesSaisies(ClotureCaisse c) {
        return c.getTotalCarte().add(c.getTotalCheque()).add(c.getTotalCredit());
    }

    private static BigDecimal argentEncaisse(ClotureCaisse c, PosteTravail p) {
        return c.getTotalPhysique().subtract(p.getFondCaisse());
    }

    /**
     * Detail par pistolet : prix et montant compteur repris tels qu'historises dans ReleveIndex a la cloture
     * (pas le prix courant du parametrage), pour que la relecture d'un ancien poste reste juste si le prix change.
     * Carburant : pris sur l'historique du releve ; a defaut (postes clotures avant son ajout), repli sur la cuve
     * du pistolet - jamais sur les ventes, pour que les pistolets sans vente (volume 0) restent renseignes.
     */
    private static List<LignePistoletDTO> toLignesPistolets(List<ReleveIndex> releves, List<Vente> ventes,
                                                             Map<Long, String> carburantParCuve) {
        Map<Long, List<Vente>> ventesParPistolet = ventes.stream()
                .collect(Collectors.groupingBy(v -> v.getPistolet().getId()));
        return releves.stream().map(r -> {
            List<Vente> vs = ventesParPistolet.getOrDefault(r.getPistolet().getId(), List.of());
            String carburant = r.getCarburantNom() != null
                    ? r.getCarburantNom()
                    : carburantParCuve.getOrDefault(r.getPistolet().getCuveId(), "");
            return new LignePistoletDTO(
                    "Pompe " + r.getPistolet().getPompe().getNumero() + " - pistolet " + r.getPistolet().getNumero(),
                    carburant,
                    r.getIndexDebut(), r.getIndexFin(), r.getVolumeCompteur(), r.getPrixUnitaire(), r.getMontantCompteur(),
                    sommeParMode(vs, ModePaiement.CARTE), sommeParMode(vs, ModePaiement.CHEQUE), sommeParMode(vs, ModePaiement.CREDIT));
        }).toList();
    }

    /** Ventes saisies de ce mode pour ce pistolet ; exclut les especes deduites des index a la cloture. */
    private static BigDecimal sommeParMode(List<Vente> ventes, ModePaiement mode) {
        return ventes.stream()
                .filter(v -> v.getModePaiement() == mode && !v.isCalculeeParIndex())
                .map(Vente::getMontantTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
