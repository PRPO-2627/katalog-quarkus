package si.unilj.fri.prpo.persistenca.jpa;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class DogodekPanacheRepozitorij implements PanacheRepositoryBase<DogodekEntiteta, String> {
}
