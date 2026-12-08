package ma.emsi.station.vente.services;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import ma.emsi.station.vente.dtos.*;
import ma.emsi.station.vente.entities.Pistolet;
import ma.emsi.station.vente.entities.Pompe;
import ma.emsi.station.vente.exceptions.BusinessException;
import ma.emsi.station.vente.feign.CuveInfo;
import ma.emsi.station.vente.feign.StockClient;
import ma.emsi.station.vente.mappers.PisteMapper;
import ma.emsi.station.vente.repositories.PistoletRepository;
import ma.emsi.station.vente.repositories.PompeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Parametrage de la piste : pompes et pistolets. */
@Service
@RequiredArgsConstructor
@Transactional
public class PisteService {

    private final PompeRepository pompeRepository;
    private final PistoletRepository pistoletRepository;
    private final StockClient stockClient;

    @Transactional(readOnly = true)
    public List<PompeDTO> findPompes() {
        return pompeRepository.findAll().stream().map(PisteMapper::toDto).toList();
    }

    /** Trie toujours par numero de pompe puis de pistolet (P1-1, P1-2, P2-1...) et joint le nom du carburant. */
    @Transactional(readOnly = true)
    public List<PistoletDTO> findPistolets() {
        Map<Long, String> carburantParCuve;
        try {
            carburantParCuve = stockClient.findAll().stream()
                    .collect(Collectors.toMap(CuveInfo::id, CuveInfo::carburantNom, (a, b) -> a));
        } catch (FeignException e) {
            carburantParCuve = Map.of();
        }
        Map<Long, String> carburants = carburantParCuve;
        return pistoletRepository.findAll().stream()
                .sorted(Comparator.comparing((Pistolet p) -> p.getPompe().getNumero()).thenComparing(Pistolet::getNumero))
                .map(p -> PisteMapper.toDto(p, carburants.get(p.getCuveId())))
                .toList();
    }

    public PompeDTO createPompe(PompeRequest r) {
        if (pompeRepository.existsByNumero(r.numero())) {
            throw BusinessException.conflict("La pompe n." + r.numero() + " existe deja");
        }
        return PisteMapper.toDto(pompeRepository.save(Pompe.builder().numero(r.numero()).build()));
    }

    public PistoletDTO addPistolet(Long pompeId, PistoletRequest r) {
        Pompe pompe = pompeRepository.findById(pompeId)
                .orElseThrow(() -> BusinessException.notFound("Pompe introuvable : " + pompeId));
        // Verification applicative de l'integrite referentielle (pas de FK entre bases)
        try {
            stockClient.getCuve(r.cuveId());
        } catch (FeignException.NotFound e) {
            throw BusinessException.badRequest("La cuve " + r.cuveId() + " n'existe pas dans stock-service");
        } catch (FeignException e) {
            throw BusinessException.unavailable("stock-service indisponible, impossible de verifier la cuve");
        }
        Pistolet p = Pistolet.builder().numero(r.numero()).cuveId(r.cuveId())
                .dernierIndex(r.indexInitial() != null ? r.indexInitial() : 0.0).pompe(pompe).build();
        pompe.getPistolets().add(p);
        return PisteMapper.toDto(pistoletRepository.save(p));
    }

    public Pistolet getPistolet(Long id) {
        return pistoletRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("Pistolet introuvable : " + id));
    }
}
