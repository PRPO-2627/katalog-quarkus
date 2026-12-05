package si.unilj.fri.prpo.persistenca.jpa;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import si.unilj.fri.prpo.persistenca.model.Dogodek;
import si.unilj.fri.prpo.persistenca.model.Lokacija;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaDogodekDaoTest {

    private final Dogodek dogodek = new Dogodek("1", "Koncert", 10.0,
            OffsetDateTime.parse("2026-12-01T19:00:00Z"), new Lokacija("Dvorana", "Ulica 1"));

    @Mock
    DogodekPanacheRepozitorij repozitorij;

    @InjectMocks
    JpaDogodekDao dao;

    @Test
    void testShrani() {
        Dogodek shranjen = dao.shrani(dogodek);

        ArgumentCaptor<DogodekEntiteta> entiteta = ArgumentCaptor.forClass(DogodekEntiteta.class);
        verify(repozitorij).persist(entiteta.capture());
        assertEquals(dogodek, entiteta.getValue().vDogodek());
        assertEquals(dogodek, shranjen);
    }

    @Test
    void testNajdi() {
        when(repozitorij.findByIdOptional("1")).thenReturn(Optional.of(DogodekEntiteta.izDogodka(dogodek)));

        assertEquals(Optional.of(dogodek), dao.najdi("1"));
    }

    @Test
    void testNajdiVse() {
        when(repozitorij.listAll()).thenReturn(List.of(DogodekEntiteta.izDogodka(dogodek)));

        assertEquals(List.of(dogodek), dao.najdiVse());
    }

    @Test
    void testPosodobi() {
        DogodekEntiteta entiteta = DogodekEntiteta.izDogodka(dogodek);
        when(repozitorij.findById("1")).thenReturn(entiteta);
        Dogodek spremenjen = new Dogodek("1", "Predstava", 15.0, dogodek.datum(), dogodek.lokacija());

        assertTrue(dao.posodobi(spremenjen));
        assertEquals(spremenjen, entiteta.vDogodek());
    }

    @Test
    void testOdstrani() {
        when(repozitorij.deleteById("1")).thenReturn(true);

        assertTrue(dao.odstrani("1"));
    }
}
