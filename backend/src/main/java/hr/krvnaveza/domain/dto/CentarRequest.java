package hr.krvnaveza.domain.dto;

public record CentarRequest(
        String naziv,
        String adresa,
        Double latitude,
        Double longitude
) {
}
