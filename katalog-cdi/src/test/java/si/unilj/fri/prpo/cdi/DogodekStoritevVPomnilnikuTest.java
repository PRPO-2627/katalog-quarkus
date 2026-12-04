package si.unilj.fri.prpo.cdi;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import si.unilj.fri.prpo.cdi.izjeme.DogodekNiNajdenException;
import si.unilj.fri.prpo.cdi.model.Dogodek;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DogodekStoritevVPomnilnikuTest {

    @Mock
    DogodekRepozitorij repozitorij;

    //    @InjectMocks
    DogodekStoritevVPomnilniku storitev;

    @BeforeEach
    void setUp() {
        storitev = new DogodekStoritevVPomnilniku();
        storitev.repozitorij = repozitorij;
    }

    @Test
    void testPridobiDogodke() {
        when(repozitorij.najdiVse()).thenReturn(List.of());

        final List<Dogodek> actual = storitev.pridobiDogodke();

        assertEquals(List.of(), actual);
        verify(repozitorij).najdiVse();
    }

    @Test
    void testOdstraniDogodek() {
        when(repozitorij.odstrani("1")).thenReturn(true);

        storitev.odstraniDogodek("1");

        verify(repozitorij).odstrani("1");
    }

    @Test
    void testOdstraniNeobstojecDogodek() {
        when(repozitorij.odstrani("1")).thenReturn(false);

        final DogodekNiNajdenException e = assertThrows(DogodekNiNajdenException.class, () -> storitev.odstraniDogodek("1"));
//        e.getMessage()
//                ve
    }

    @Test
    void testPosodobiDogodek() {
        when(repozitorij.posodobi(any())).thenReturn(true);

        Dogodek posodobljen = storitev.posodobiDogodek("1", new Dogodek(null, "Koncert", 10.0, null, null));

        assertEquals("1", posodobljen.id());
        // verify
        // todo
    }

    @Test
    void testPridobiDogodek() {
        Dogodek dogodek = new Dogodek("1", "Koncert", 10.0, null, null);
        when(repozitorij.najdi("1")).thenReturn(Optional.of(dogodek));

        final Dogodek actual = storitev.pridobiDogodek("1");

        assertEquals(dogodek, actual);
        verify(repozitorij).najdi(eq("1"));
    }

    @Test
    void testPridobiDogodek_notFound() {
        when(repozitorij.najdi("1")).thenReturn(Optional.empty());

        final DogodekNiNajdenException e = assertThrows(DogodekNiNajdenException.class, () -> storitev.pridobiDogodek("1"));

        assertEquals("Dogodek ni bil najden: 1", e.getMessage());
        verify(repozitorij).najdi(eq("1"));
    }


    @Test
    void testUstvariDogodek() {
        when(repozitorij.shrani(any())).thenAnswer(klic -> klic.getArgument(0));

        Dogodek ustvarjen = storitev.ustvariDogodek(new Dogodek(null, "Koncert", 10.0, null, null));

        assertNotNull(ustvarjen.id());
        verify(repozitorij).shrani(ustvarjen);
    }
}
