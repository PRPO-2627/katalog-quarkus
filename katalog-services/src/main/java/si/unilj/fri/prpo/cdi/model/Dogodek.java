package si.unilj.fri.prpo.cdi.model;

import java.time.Instant;

public record Dogodek(String id, String ime, Double cena, Instant datum, Lokacija lokacija) {
}
