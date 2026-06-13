package entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "ai_queries")
@NamedQueries({
        @NamedQuery(
                name  = "AiQuery.findByUser",
                query = "SELECT a FROM AiQuery a WHERE a.user.id = :userId ORDER BY a.createdAt DESC"
        )
})
public class AiQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Soruyu soran kullanici (genellikle PATIENT roleü).
     * Mevcut User entity'siyle ManyToOne ilişki.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "entered_symptom", columnDefinition = "TEXT", nullable = false)
    private String enteredSymptom;

    @Column(name = "ai_response", columnDefinition = "TEXT")
    private String aiResponse;

    /**
     * Gemini'nin döndürdüğü risk seviyesi.
     * "YUKSEK", "ORTA", "DUSUK" değerlerinden biri olacak şekilde
     * prompt ile yönlendirilecek.
     */
    @Column(name = "risk_status", length = 10)
    private String riskStatus;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // ----------------------------------------------------------------
    // Yaşam döngüsü — kayıt öncesi createdAt otomatik atanır
    // ----------------------------------------------------------------
    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    // ----------------------------------------------------------------
    // Getter / Setter
    // ----------------------------------------------------------------
    public Long getId()                      { return id; }
    public void setId(Long id)               { this.id = id; }

    public User getUser()          { return user; }
    public void setUser(User user) { this.user = user; }

    public String getEnteredSymptom()        { return enteredSymptom; }
    public void setEnteredSymptom(String s)  { this.enteredSymptom = s; }

    public String getAiResponse()            { return aiResponse; }
    public void setAiResponse(String a)      { this.aiResponse = a; }

    public String getRiskStatus()            { return riskStatus; }
    public void setRiskStatus(String r)      { this.riskStatus = r; }

    public LocalDateTime getCreatedAt()      { return createdAt; }
    public void setCreatedAt(LocalDateTime t){ this.createdAt = t; }
}


