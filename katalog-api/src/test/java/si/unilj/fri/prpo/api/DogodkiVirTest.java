package si.unilj.fri.prpo.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import si.unilj.fri.prpo.api.model.Dogodek;
import si.unilj.fri.prpo.api.model.Lokacija;
import si.unilj.fri.prpo.cdi.DogodekStoritev;

@ExtendWith(MockitoExtension.class)
public class DogodkiVirTest {
    @Mock
    DogodekStoritev storitev;

    @InjectMocks
    DogodkiVir vir;

    private final si.unilj.fri.prpo.persistenca.model.Dogodek dogodek = new si.unilj.fri.prpo.persistenca.model.Dogodek(
            "1", "Koncert", 10.0, null, new si.unilj.fri.prpo.persistenca.model.Lokacija("Dvorana", "Ulica 1"));

    @Test
    void testGetDogodekById() {
        when(storitev.pridobiDogodek("1")).thenReturn(dogodek);

        Dogodek rezultat = vir.getDogodekById("1");

        assertEquals("1", rezultat.getId());
        assertEquals("Koncert", rezultat.getIme());
        assertEquals("Dvorana", rezultat.getLokacija().getIme());
    }

    @Test
    void testGetDogodki() {
        when(storitev.pridobiDogodke()).thenReturn(List.of(dogodek));

        assertEquals(1, vir.getDogodki().size());
    }

    @Test
    void testCreateDogodek() {
        when(storitev.ustvariDogodek(any())).thenReturn(dogodek);

        Dogodek nov = new Dogodek().ime("Koncert").cena(10.0).lokacija(new Lokacija().ime("Dvorana").naslov("Ulica 1"));

        final Dogodek ustvarjenDogodek = vir.createDogodek(nov);
        assertEquals("1", ustvarjenDogodek.getId());
        assertEquals("Koncert", ustvarjenDogodek.getIme());
        assertEquals("Dvorana", ustvarjenDogodek.getLokacija().getIme());
        assertEquals("Ulica 1", ustvarjenDogodek.getLokacija().getNaslov());
    }

    @Test
    void testDeleteDogodek() {
        vir.deleteDogodek("1");

        verify(storitev).odstraniDogodek("1");
    }
}
