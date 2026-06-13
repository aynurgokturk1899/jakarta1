package facade;

import entity.GameRoom;
import facadeLocal.GameFacadeLocal;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;

import java.util.*;

@Stateless
public class GameFacade extends AbstractFacade<GameRoom> implements GameFacadeLocal {

    private static final List<String> KELIMELER = Arrays.asList(
            "Kalp", "Diş", "Göz", "Kulak", "Burun", "El", "Ayak", "Kol", "Bacak", "Parmak",
            "Beyin", "Kemik", "Kan", "Akciğer", "Mide", "Bel", "Boyun", "Omuz", "Diz", "Bilek",

            "Ambulans", "Iğne", "Bandaj", "Termometre", "Maske", "Eldiven", "Hap", "Şırınga",
            "Tekerlekli Sandalye", "Sedye", "Muayene Masası", "Stethoscope",

            "Koşu", "Bisiklet", "Yüzme", "Yoga", "Halter", "Atlama İpi", "Futbol", "Basketbol",
            "Tenis", "Dans",

            "Elma", "Muz", "Havuç", "Brokoli", "Salata", "Su", "Süt", "Yumurta", "Bal", "Limon",

            "Diş Fırçası", "Sabun", "Uyku", "Güneş", "Yürüyüş", "Nefes", "Gülümseme"
    );

    @Override
    protected EntityManager getEntityManager() {
        return super.getEntityManager();
    }

    public GameFacade() { super(GameRoom.class); }

    @Override
    public GameRoom createRoom() {
        GameRoom room = new GameRoom();
        room.setActiveWord(randomWord());
        room.setStatus("BEKLIYOR");
        room.setDuration(60);
        this.create(room);
        return room;
    }

    @Override
    public GameRoom findRoom(Long id) {
        return find(id);
    }

    @Override
    public void update(GameRoom room) {
        edit(room);
    }
    @Override
    public List<String> threeWords() {
        List<String> karisik = new ArrayList<>(KELIMELER);
        Collections.shuffle(karisik);
        return karisik.subList(0, 3);
    }

    @Override
    public void delete(GameRoom room) {
        remove(room);
    }

    @Override
    public String randomWord() {
        return KELIMELER.get(new Random().nextInt(KELIMELER.size()));
    }
}


