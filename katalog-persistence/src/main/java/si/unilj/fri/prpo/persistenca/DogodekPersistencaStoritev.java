package si.unilj.fri.prpo.persistenca;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.unilj.fri.prpo.persistenca.model.Dogodek;

import java.util.List;
import java.util.Optional;

/**
 * Vstopna točka v persistenčni nivo. Nastavitev {@code katalog.persistenca.nacin}
 * določa, ali se uporabi JDBC DAO ali JPA (Panache) DAO.
 */
@ApplicationScoped
public class DogodekPersistencaStoritev {

    @Inject
    DogodekDao dao;

    public Dogodek shrani(Dogodek dogodek) {
        return dao.shrani(dogodek);
    }

    public Optional<Dogodek> najdi(String id) {
        return dao.najdi(id);
    }

    public List<Dogodek> najdiVse() {
        return dao.najdiVse();
    }

    public boolean posodobi(Dogodek dogodek) {
        return dao.posodobi(dogodek);
    }

    public boolean odstrani(String id) {
        return dao.odstrani(id);
    }
}
