package bean;

import entity.AiQuery;
import entity.User;
import facadeLocal.AiFacadeLocal;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.List;

@Named("aiBean")
@SessionScoped
public class AiBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private AiFacadeLocal aiFacade;

    private String symptom;
    private AiQuery lastQuery;
    private List<AiQuery> queryHistory;
    private boolean loading = false;

    public String analyze() {
        FacesContext fc = FacesContext.getCurrentInstance();

        if (symptom == null || symptom.isBlank()) {
            fc.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_WARN,
                    "Uyarı",
                    "Lütfen şikayetinizi yazınız."));
            return null;
        }

        User patient = getCurrentUser();
        if (patient == null) {
            fc.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR,
                    "Hata",
                    "Oturumunuz sona ermiş. Lütfen tekrar giriş yapın."));
            return "/auth/login.xhtml?faces-redirect=true";
        }

        loading = true;
        try {
            lastQuery      = aiFacade.analyzeSymptom(symptom, patient);
            queryHistory = null; // lazy reload için sıfırla
            symptom        = "";
        } catch (Exception e) {
            fc.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR,
                    "Hata",
                    "Yapay zeka servisinde bir sorun oluştu, lütfen tekrar deneyin."));
            e.printStackTrace();
        } finally {
            loading = false;
        }

        return null; // aynı sayfada kal
    }

    public void refreshHistory() {
        queryHistory = null;
    }

    // ----------------------------------------------------------------
    // Risk CSS sınıfı
    // ----------------------------------------------------------------
    public String getRiskClass(String risk) {
        if (risk == null) return "";
        switch (risk.toUpperCase()) {
            case "YUKSEK": return "risk-yuksek";
            case "DUSUK":  return "risk-dusuk";
            default:       return "risk-orta";
        }
    }

    // ----------------------------------------------------------------
    // Getter / Setter
    // ----------------------------------------------------------------
    public String getSymptom()               { return symptom; }
    public void   setSymptom(String s)       { this.symptom = s; }
    public AiQuery getLastQuery()            { return lastQuery; }
    public boolean isLoading()               { return loading; }

    public List<AiQuery> getQueryHistory() {
        if (queryHistory == null) {
            User patient = getCurrentUser();
            if (patient != null) {
                queryHistory = aiFacade.getHistory(patient.getId());
            }
        }
        return queryHistory;
    }

    // ----------------------------------------------------------------
    // Yardımcı
    // ----------------------------------------------------------------
    private User getCurrentUser() {
        FacesContext fc = FacesContext.getCurrentInstance();
        return (User) fc.getExternalContext().getSessionMap().get("user");
    }
}



