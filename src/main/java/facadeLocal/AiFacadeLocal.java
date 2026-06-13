package facadeLocal;

import entity.AiQuery;
import entity.User;
import jakarta.ejb.Local;
import java.util.List;

@Local
public interface AiFacadeLocal {

    /** Semptomu Gemini'ye gönderir, sonucu kaydeder ve AiQuery nesnesini döner. */
    AiQuery analyzeSymptom(String symptom, User patient);

    /** Belirli bir patientnın tüm geçmiş sorgularını getirir. */
    List<AiQuery> getHistory(Long userId);

    /** AbstractFacade'den gelen standart CRUD — implementasyonu AbstractFacade üstlenir. */
    void create(AiQuery entity);
    AiQuery find(Object id);
}



