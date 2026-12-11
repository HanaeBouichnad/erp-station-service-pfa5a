package ma.emsi.station.authentification.services;

import lombok.RequiredArgsConstructor;
import ma.emsi.station.authentification.dtos.ChangementMotDePasseRequest;
import ma.emsi.station.authentification.dtos.LoginRequest;
import ma.emsi.station.authentification.dtos.LoginResponse;
import ma.emsi.station.authentification.dtos.PhotoDTO;
import ma.emsi.station.authentification.dtos.UtilisateurDTO;
import ma.emsi.station.authentification.entities.Utilisateur;
import ma.emsi.station.authentification.exceptions.BusinessException;
import ma.emsi.station.authentification.mappers.UtilisateurMapper;
import ma.emsi.station.authentification.repositories.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private static final Set<String> TYPES_PHOTO_AUTORISES = Set.of("image/jpeg", "image/png");
    private static final long TAILLE_PHOTO_MAX = 2L * 1024 * 1024;

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest r) {
        Utilisateur u = utilisateurRepository.findByUsername(r.username())
                .filter(x -> passwordEncoder.matches(r.password(), x.getMotDePasse()))
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "Identifiants incorrects"));
        if (!u.isActif()) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "Compte desactive");
        }
        return new LoginResponse(jwtService.generateToken(u), "Bearer", jwtService.getExpirationSeconds(),
                u.getUsername(), u.getNomComplet(), u.getRole());
    }

    @Transactional(readOnly = true)
    public UtilisateurDTO moi(String username) {
        return UtilisateurMapper.toDto(getByUsername(username));
    }

    public void changerMotDePasse(String username, ChangementMotDePasseRequest r) {
        Utilisateur u = getByUsername(username);
        if (!passwordEncoder.matches(r.ancienMotDePasse(), u.getMotDePasse())) {
            throw BusinessException.badRequest("Ancien mot de passe incorrect");
        }
        u.setMotDePasse(passwordEncoder.encode(r.nouveauMotDePasse()));
    }

    public UtilisateurDTO changerPhoto(String username, MultipartFile fichier) {
        Utilisateur u = getByUsername(username);
        if (fichier == null || fichier.isEmpty()) {
            throw BusinessException.badRequest("Aucun fichier recu.");
        }
        if (fichier.getSize() > TAILLE_PHOTO_MAX) {
            throw BusinessException.badRequest("Fichier trop volumineux (2 Mo maximum).");
        }
        String type = fichier.getContentType();
        if (type == null || !TYPES_PHOTO_AUTORISES.contains(type.toLowerCase())) {
            throw BusinessException.badRequest("Format de fichier invalide : seuls les fichiers JPG et PNG sont acceptes.");
        }
        try {
            u.setPhoto(fichier.getBytes());
        } catch (IOException e) {
            throw BusinessException.badRequest("Impossible de lire le fichier envoye.");
        }
        u.setPhotoType(type);
        return UtilisateurMapper.toDto(u);
    }

    @Transactional(readOnly = true)
    public PhotoDTO photo(String username) {
        Utilisateur u = getByUsername(username);
        if (u.getPhoto() == null || u.getPhoto().length == 0) {
            throw BusinessException.notFound("Aucune photo de profil.");
        }
        return new PhotoDTO(u.getPhoto(), u.getPhotoType());
    }

    private Utilisateur getByUsername(String username) {
        if (username == null) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Utilisateur non identifie");
        }
        return utilisateurRepository.findByUsername(username)
                .orElseThrow(() -> BusinessException.notFound("Utilisateur introuvable : " + username));
    }
}
