package si.unilj.fri.prpo.cdi;

import si.unilj.fri.prpo.cdi.model.Dogodek;

import java.util.List;
import java.util.Optional;

public interface DogodekDao {

    Dogodek shrani(Dogodek dogodek);

    Optional<Dogodek> najdi(String id);

    List<Dogodek> najdiVse();

    boolean posodobi(Dogodek dogodek);

    boolean odstrani(String id);
}
