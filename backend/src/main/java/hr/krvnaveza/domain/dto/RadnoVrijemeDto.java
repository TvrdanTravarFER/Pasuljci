package hr.krvnaveza.domain.dto;

import java.time.LocalTime;

public record RadnoVrijemeDto(int dan, LocalTime pocetak, LocalTime kraj) {}
