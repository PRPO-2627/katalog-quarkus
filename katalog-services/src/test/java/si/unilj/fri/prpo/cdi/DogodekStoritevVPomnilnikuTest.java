package si.unilj.fri.prpo.cdi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import si.unilj.fri.prpo.persistenca.DogodekDao;
import si.unilj.fri.prpo.cdi.izjeme.DogodekNiNajdenException;
import si.unilj.fri.prpo.persistenca.model.Dogodek;

@ExtendWith(MockitoExtension.class)
public class DogodekStoritevVPomnilnikuTest {
    @Mock
    DogodekDao dogodekDao;

    @InjectMocks
    DogodekStoritevVPomnilniku storitev;

    @Test
    void testOdstraniDogodek() {
        when(dogodekDao.odstrani("1")).thenReturn(true);

        storitev.odstraniDogodek("1");

        verify(dogodekDao).odstrani("1");
    }

    @Test
    void testOdstraniNeobstojecDogodek() {
        when(dogodekDao.odstrani("1")).thenReturn(false);

        assertThrows(DogodekNiNajdenException.class, () -> storitev.odstraniDogodek("1"));
    }

    @Test
    void testPosodobiDogodek() {
        when(dogodekDao.posodobi(any())).thenReturn(true);

        Dogodek posodobljen = storitev.posodobiDogodek("1", new Dogodek(null, "Koncert", 10.0, null, null));

        assertEquals("1", posodobljen.id());
    }

    @Test
    void testPridobiDogodek() {
        Dogodek dogodek = new Dogodek("1", "Koncert", 10.0, null, null);
        when(dogodekDao.najdi("1")).thenReturn(Optional.of(dogodek));

        assertEquals(dogodek, storitev.pridobiDogodek("1"));
    }

    @Test
    void testPridobiDogodke() {
        when(dogodekDao.najdiVse()).thenReturn(List.of());

        assertEquals(List.of(), storitev.pridobiDogodke());
    }

    @Test
    void testUstvariDogodek() {
        when(dogodekDao.shrani(any())).thenAnswer(klic -> klic.getArgument(0));

        Dogodek ustvarjen = storitev.ustvariDogodek(new Dogodek(null, "Koncert", 10.0, null, null));

        assertNotNull(ustvarjen.id());
        verify(dogodekDao).shrani(ustvarjen);
    }
}
