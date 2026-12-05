package si.unilj.fri.prpo.persistenca.jpa;

import org.junit.jupiter.api.Test;
import si.unilj.fri.prpo.persistenca.model.Dogodek;
import si.unilj.fri.prpo.persistenca.model.Lokacija;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DogodekEntitetaTest {

    @Test
    void testDatumSeShraniVUtc() {
        OffsetDateTime datum = OffsetDateTime.parse("2026-12-01T00:30:00+01:00");
        Dogodek dogodek = new Dogodek("1", "Koncert", 10.0, datum, new Lokacija("Dvorana", "Ulica 1"));

        DogodekEntiteta entiteta = DogodekEntiteta.izDogodka(dogodek);

        assertEquals(LocalDateTime.parse("2026-11-30T23:30:00"), entiteta.datum);
        assertEquals(datum.toInstant(), entiteta.vDogodek().datum().toInstant());
    }
}
