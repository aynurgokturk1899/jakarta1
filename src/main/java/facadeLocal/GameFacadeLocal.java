package facadeLocal;

import entity.GameRoom;
import jakarta.ejb.Local;

import java.util.List;

@Local
public interface GameFacadeLocal {
    GameRoom createRoom();
    GameRoom findRoom(Long id);
    void update(GameRoom room);
    void delete(GameRoom room);
    String randomWord();
    public List<String> threeWords();
}


