package ma.emsi.station.authentification.dtos;

/** Contenu binaire d'une photo de profil, avec son type MIME. */
public record PhotoDTO(byte[] donnees, String contentType) {
}
