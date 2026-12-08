package ma.emsi.station.vente.repositories;

import ma.emsi.station.vente.entities.ClotureCaisse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ClotureCaisseRepository extends JpaRepository<ClotureCaisse, Long> {
    List<ClotureCaisse> findByDateClotureBetweenOrderByDateClotureDesc(LocalDateTime debut, LocalDateTime fin);

    Optional<ClotureCaisse> findByPosteId(Long posteId);
}
