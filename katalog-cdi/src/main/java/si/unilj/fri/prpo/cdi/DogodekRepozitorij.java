package si.unilj.fri.prpo.cdi;

import jakarta.enterprise.context.ApplicationScoped;
import si.unilj.fri.prpo.cdi.model.Dogodek;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
class DogodekRepozitorij {

    private final Map<String, Dogodek> dogodki = new ConcurrentHashMap<>();

    Dogodek shrani(Dogodek dogodek) {
        dogodki.put(dogodek.id(), dogodek);
        return dogodek;
    }

    Optional<Dogodek> najdi(String id) {
        return Optional.ofNullable(dogodki.get(id));
    }

    List<Dogodek> najdiVse() {
        return new ArrayList<>(dogodki.values());
    }

    boolean posodobi(Dogodek dogodek) {
        return dogodki.replace(dogodek.id(), dogodek) != null;
    }

    boolean odstrani(String id) {
        return dogodki.remove(id) != null;
    }
}
