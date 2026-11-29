package si.unilj.fri.prpo.cdi;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.unilj.fri.prpo.cdi.izjeme.DogodekNiNajdenException;
import si.unilj.fri.prpo.cdi.model.Dogodek;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class DogodekStoritevVPomnilniku implements DogodekStoritev {

    @Inject
    DogodekRepozitorij repozitorij;

    @Override
    public Dogodek ustvariDogodek(Dogodek dogodek) {
        String id = UUID.randomUUID().toString();
        return repozitorij.shrani(zIdentifikatorjem(id, dogodek));
    }

    @Override
    public void odstraniDogodek(String id) {
        if (!repozitorij.odstrani(id)) {
            throw new DogodekNiNajdenException(id);
        }
    }

    @Override
    public Dogodek pridobiDogodek(String id) {
        return repozitorij.najdi(id)
                .orElseThrow(() -> new DogodekNiNajdenException(id));
    }

    @Override
    public List<Dogodek> pridobiDogodke() {
        return repozitorij.najdiVse();
    }

    @Override
    public Dogodek posodobiDogodek(String id, Dogodek dogodek) {
        Dogodek posodobljenDogodek = zIdentifikatorjem(id, dogodek);
        if (!repozitorij.posodobi(posodobljenDogodek)) {
            throw new DogodekNiNajdenException(id);
        }
        return posodobljenDogodek;
    }

    private static Dogodek zIdentifikatorjem(String id, Dogodek dogodek) {
        return new Dogodek(id, dogodek.ime(), dogodek.cena(), dogodek.datum(), dogodek.lokacija());
    }
}
