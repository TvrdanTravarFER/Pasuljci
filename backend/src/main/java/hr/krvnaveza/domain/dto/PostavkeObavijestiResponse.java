package hr.krvnaveza.domain.dto;

public record PostavkeObavijestiResponse(
        boolean sms,
        boolean email,
        short maksimalnaUdaljenostKm
) {
}
