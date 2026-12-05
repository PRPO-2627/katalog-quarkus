package si.unilj.fri.prpo.persistenca.jpa;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import si.unilj.fri.prpo.persistenca.DogodekDao;
import si.unilj.fri.prpo.persistenca.model.Dogodek;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class DogodekPanacheRepozitorij implements PanacheRepositoryBase<DogodekEntiteta, String>, DogodekDao {

    @Override
    @Transactional
    public Dogodek shrani(Dogodek dogodek) {
        persist(DogodekEntiteta.izDogodka(dogodek));
        return dogodek;
    }

    @Override
    @Transactional
    public Optional<Dogodek> najdi(String id) {
        return findByIdOptional(id).map(DogodekEntiteta::vDogodek);
    }

    @Override
    @Transactional
    public List<Dogodek> najdiVse() {
        return listAll().stream().map(DogodekEntiteta::vDogodek).toList();
    }

    @Override
    @Transactional
    public boolean posodobi(Dogodek dogodek) {
        DogodekEntiteta entiteta = findById(dogodek.id());
        if (entiteta == null) {
            return false;
        }
        // spremembe upravljane entitete se zapišejo ob zaključku transakcije
        entiteta.prepisi(dogodek);
        return true;
    }

    @Override
    @Transactional
    public boolean odstrani(String id) {
        return deleteById(id);
    }
}
