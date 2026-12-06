package si.unilj.fri.prpo.persistenca;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import si.unilj.fri.prpo.persistenca.jdbc.JdbcDogodekDao;
import si.unilj.fri.prpo.persistenca.jpa.JpaDogodekDao;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class DogodekPersistencaStoritevTest {

    @Mock
    JdbcDogodekDao jdbcDao;

    @Mock
    JpaDogodekDao jpaDao;

    @InjectMocks
    DogodekPersistencaStoritev storitev;

    @Test
    void testNacinJdbc() {
        storitev.nacin = DogodekPersistencaStoritev.Nacin.JDBC;

        storitev.odstrani("1");

        verify(jdbcDao).odstrani("1");
        verifyNoInteractions(jpaDao);
    }

    @Test
    void testNacinJpa() {
        storitev.nacin = DogodekPersistencaStoritev.Nacin.JPA;

        storitev.odstrani("1");

        verify(jpaDao).odstrani("1");
        verifyNoInteractions(jdbcDao);
    }
}
