package si.unilj.fri.prpo.persistenca.jdbc;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.unilj.fri.prpo.persistenca.DogodekDao;
import si.unilj.fri.prpo.persistenca.model.Dogodek;
import si.unilj.fri.prpo.persistenca.model.Lokacija;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
@JdbcPersistenca
public class JdbcDogodekDao implements DogodekDao {

    private static final String VSTAVI = """
            INSERT INTO dogodek (ime, cena, datum, lokacija_ime, lokacija_naslov, id)
            VALUES (?, ?, ?, ?, ?, ?)""";
    private static final String POSODOBI = """
            UPDATE dogodek SET ime = ?, cena = ?, datum = ?, lokacija_ime = ?, lokacija_naslov = ?
            WHERE id = ?""";
    private static final String IZBERI = """
            SELECT id, ime, cena, datum, lokacija_ime, lokacija_naslov FROM dogodek""";
    private static final String IZBRISI = "DELETE FROM dogodek WHERE id = ?";

    @Inject
    DataSource dataSource;

    @Override
    public Dogodek shrani(Dogodek dogodek) {
        zapisi(VSTAVI, dogodek);
        return dogodek;
    }

    @Override
    public Optional<Dogodek> najdi(String id) {
        return poizvedi(IZBERI + " WHERE id = ?", id).stream().findFirst();
    }

    @Override
    public List<Dogodek> najdiVse() {
        return poizvedi(IZBERI);
    }

    @Override
    public boolean posodobi(Dogodek dogodek) {
        return zapisi(POSODOBI, dogodek) > 0;
    }

    @Override
    public boolean odstrani(String id) {
        try (Connection povezava = dataSource.getConnection();
             PreparedStatement stavek = povezava.prepareStatement(IZBRISI)) {
            stavek.setString(1, id);
            return stavek.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Brisanje dogodka ni uspelo: " + id, e);
        }
    }

    private int zapisi(String sql, Dogodek dogodek) {
        try (Connection povezava = dataSource.getConnection();
             PreparedStatement stavek = povezava.prepareStatement(sql)) {
            stavek.setString(1, dogodek.ime());
            stavek.setObject(2, dogodek.cena());
            stavek.setTimestamp(3, Timestamp.from(dogodek.datum()), utc());
            stavek.setString(4, dogodek.lokacija().ime());
            stavek.setString(5, dogodek.lokacija().naslov());
            stavek.setString(6, dogodek.id());
            return stavek.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Shranjevanje dogodka ni uspelo: " + dogodek.id(), e);
        }
    }

    private List<Dogodek> poizvedi(String sql, String... parametri) {
        try (Connection povezava = dataSource.getConnection();
             PreparedStatement stavek = povezava.prepareStatement(sql)) {
            for (int i = 0; i < parametri.length; i++) {
                stavek.setString(i + 1, parametri[i]);
            }
            try (ResultSet vrstice = stavek.executeQuery()) {
                List<Dogodek> dogodki = new ArrayList<>();
                while (vrstice.next()) {
                    dogodki.add(vDogodek(vrstice));
                }
                return dogodki;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Branje dogodkov ni uspelo", e);
        }
    }

    // stolpec datum ne hrani časovnega pasu; vrednosti so vedno v UTC
    private static Calendar utc() {
        return Calendar.getInstance(TimeZone.getTimeZone("UTC"));
    }

    private static Dogodek vDogodek(ResultSet vrstica) throws SQLException {
        return new Dogodek(
                vrstica.getString("id"),
                vrstica.getString("ime"),
                vrstica.getDouble("cena"),
                vrstica.getTimestamp("datum", utc()).toInstant(),
                new Lokacija(vrstica.getString("lokacija_ime"), vrstica.getString("lokacija_naslov")));
    }
}
