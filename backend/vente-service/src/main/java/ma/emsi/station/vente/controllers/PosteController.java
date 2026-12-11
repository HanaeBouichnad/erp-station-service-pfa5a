package ma.emsi.station.vente.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.emsi.station.vente.dtos.*;
import ma.emsi.station.vente.exceptions.BusinessException;
import ma.emsi.station.vente.services.PosteService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PosteController {

    private final PosteService posteService;

    /** X-User est ajoute par la Gateway a partir du JWT. Seul le pompiste peut ouvrir un poste. */
    @PostMapping("/postes/ouvrir")
    @ResponseStatus(HttpStatus.CREATED)
    public PosteDTO ouvrir(@Valid @RequestBody OuverturePosteRequest request,
                           @RequestHeader(value = "X-User", required = false) String utilisateur,
                           @RequestHeader(value = "X-Role", required = false) String role) {
        exigerPompiste(role);
        return posteService.ouvrir(request, utilisateur);
    }

    @PostMapping("/postes/{id}/index-debut")
    @ResponseStatus(HttpStatus.CREATED)
    public List<ReleveIndexDTO> indexDebut(@PathVariable Long id, @Valid @RequestBody ReleveIndexRequest request,
            @RequestHeader(value = "X-User", required = false) String utilisateur,
            @RequestHeader(value = "X-Role", required = false) String role) {
        exigerPompiste(role);
        return posteService.saisirIndexDebut(id, request, utilisateur, voitTousLesPostes(role));
    }

    @GetMapping("/postes/{id}/releves")
    public List<ReleveIndexDTO> releves(@PathVariable Long id) {
        return posteService.releves(id);
    }

    /** Un pompiste ne voit que ses propres postes ouverts ; gerant/admin voient tout (X-Role ajoute par la Gateway). */
    @GetMapping("/postes/ouverts")
    public List<PosteDTO> ouverts(
            @RequestHeader(value = "X-User", required = false) String utilisateur,
            @RequestHeader(value = "X-Role", required = false) String role) {
        return posteService.findOuverts(utilisateur, voitTousLesPostes(role));
    }

    @PostMapping("/postes/{id}/cloturer")
    public ClotureDTO cloturer(@PathVariable Long id, @Valid @RequestBody ClotureRequest request,
            @RequestHeader(value = "X-User", required = false) String utilisateur,
            @RequestHeader(value = "X-Role", required = false) String role) {
        exigerPompiste(role);
        return posteService.cloturer(id, request, utilisateur, voitTousLesPostes(role));
    }

    /** Un pompiste ne voit que ses propres postes ; gerant/admin voient tout (X-Role ajoute par la Gateway). */
    @GetMapping("/postes/historique")
    public List<PosteHistoriqueDTO> historique(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
            @RequestHeader(value = "X-User", required = false) String utilisateur,
            @RequestHeader(value = "X-Role", required = false) String role) {
        LocalDate f = fin != null ? fin : LocalDate.now();
        LocalDate d = debut != null ? debut : f;
        return posteService.historique(d, f, utilisateur, voitTousLesPostes(role));
    }

    @GetMapping("/postes/{id}/cloture")
    public ClotureDTO clotureDetail(@PathVariable Long id,
            @RequestHeader(value = "X-User", required = false) String utilisateur,
            @RequestHeader(value = "X-Role", required = false) String role) {
        return posteService.clotureDetail(id, utilisateur, voitTousLesPostes(role));
    }

    private boolean voitTousLesPostes(String role) {
        return "GERANT".equals(role) || "ADMIN".equals(role);
    }

    private void exigerPompiste(String role) {
        if (!"POMPISTE".equals(role)) {
            throw BusinessException.forbidden("Seul le pompiste peut effectuer cette action");
        }
    }

    @GetMapping("/clotures")
    public List<ClotureDTO> clotures(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        LocalDate f = fin != null ? fin : LocalDate.now();
        return posteService.findClotures(debut != null ? debut : f.minusDays(7), f);
    }
}
