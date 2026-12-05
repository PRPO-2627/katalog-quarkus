package si.unilj.fri.prpo.persistenca.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import si.unilj.fri.prpo.persistenca.model.Dogodek;
import si.unilj.fri.prpo.persistenca.model.Lokacija;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "dogodek")
public class DogodekEntiteta {

    @Id
    @Column(length = 36)
    String id;

    String ime;

    Double cena;

    // stolpec ne hrani časovnega pasu, vrednost je vedno v UTC
    LocalDateTime datum;

    @Column(name = "lokacija_ime")
    String lokacijaIme;

    @Column(name = "lokacija_naslov")
    String lokacijaNaslov;

    static DogodekEntiteta izDogodka(Dogodek dogodek) {
        DogodekEntiteta entiteta = new DogodekEntiteta();
        entiteta.id = dogodek.id();
        entiteta.prepisi(dogodek);
        return entiteta;
    }

    void prepisi(Dogodek dogodek) {
        ime = dogodek.ime();
        cena = dogodek.cena();
        datum = dogodek.datum().withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime();
        lokacijaIme = dogodek.lokacija().ime();
        lokacijaNaslov = dogodek.lokacija().naslov();
    }

    Dogodek vDogodek() {
        return new Dogodek(id, ime, cena, datum.atOffset(ZoneOffset.UTC), new Lokacija(lokacijaIme, lokacijaNaslov));
    }
}
