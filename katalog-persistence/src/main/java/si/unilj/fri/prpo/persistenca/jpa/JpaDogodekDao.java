package si.unilj.fri.prpo.persistenca.jpa;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import si.unilj.fri.prpo.persistenca.DogodekDao;
import si.unilj.fri.prpo.persistenca.model.Dogodek;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
@JpaPersistenca
public class JpaDogodekDao implements DogodekDao {

    @Inject
    DogodekPanacheRepozitorij repozitorij;

    @Override
    @Transactional
    public Dogodek shrani(Dogodek dogodek) {
        repozitorij.persist(DogodekEntiteta.izDogodka(dogodek));
        return dogodek;
    }

    @Override
    @Transactional
    public Optional<Dogodek> najdi(String id) {
        return repozitorij.findByIdOptional(id).map(DogodekEntiteta::vDogodek);
    }

    @Override
    @Transactional
    public List<Dogodek> najdiVse() {
        return repozitorij.listAll().stream().map(DogodekEntiteta::vDogodek).toList();
    }

    @Override
    @Transactional
    public boolean posodobi(Dogodek dogodek) {
        DogodekEntiteta entiteta = repozitorij.findById(dogodek.id());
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
        return repozitorij.deleteById(id);
    }
}
