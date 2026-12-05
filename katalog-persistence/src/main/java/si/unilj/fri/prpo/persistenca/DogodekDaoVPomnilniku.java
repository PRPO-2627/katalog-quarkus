package si.unilj.fri.prpo.persistenca;

import jakarta.enterprise.context.ApplicationScoped;
import si.unilj.fri.prpo.persistenca.model.Dogodek;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
class DogodekDaoVPomnilniku implements DogodekDao {

    private final Map<String, Dogodek> dogodki = new ConcurrentHashMap<>();

    @Override
    public Dogodek shrani(Dogodek dogodek) {
        dogodki.put(dogodek.id(), dogodek);
        return dogodek;
    }

    @Override
    public Optional<Dogodek> najdi(String id) {
        return Optional.ofNullable(dogodki.get(id));
    }

    @Override
    public List<Dogodek> najdiVse() {
        return new ArrayList<>(dogodki.values());
    }

    @Override
    public boolean posodobi(Dogodek dogodek) {
        return dogodki.replace(dogodek.id(), dogodek) != null;
    }

    @Override
    public boolean odstrani(String id) {
        return dogodki.remove(id) != null;
    }
}
