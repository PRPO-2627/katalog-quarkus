package si.unilj.fri.prpo.persistenca.jpa;

import org.junit.jupiter.api.Test;
import si.unilj.fri.prpo.persistenca.model.Dogodek;
import si.unilj.fri.prpo.persistenca.model.Lokacija;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DogodekEntitetaTest {

    @Test
    void testPretvorbaOhraniTrenutek() {
        Instant datum = Instant.parse("2026-11-30T23:30:00Z");
        Dogodek dogodek = new Dogodek("1", "Koncert", 10.0, datum, new Lokacija("Dvorana", "Ulica 1"));

        DogodekEntiteta entiteta = DogodekEntiteta.izDogodka(dogodek);

        assertEquals(datum, entiteta.datum);
        assertEquals(dogodek, entiteta.vDogodek());
    }
}
