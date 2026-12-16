package si.unilj.fri.prpo.persistenca;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import si.unilj.fri.prpo.cdi.DogodekDao;
import si.unilj.fri.prpo.persistenca.jdbc.JdbcPersistenca;
import si.unilj.fri.prpo.persistenca.jpa.JpaPersistenca;

@ApplicationScoped
public class DogodekDaoProducer {

    enum Nacin {
        JDBC, JPA
    }

    @Produces
    DogodekDao dogodekDao(
            @ConfigProperty(name = "katalog.persistenca.nacin", defaultValue = "jpa") Nacin nacin,
            @JdbcPersistenca DogodekDao jdbcDao,
            @JpaPersistenca DogodekDao jpaDao) {
        return switch (nacin) {
            case JDBC -> jdbcDao;
            case JPA -> jpaDao;
        };
    }
}
