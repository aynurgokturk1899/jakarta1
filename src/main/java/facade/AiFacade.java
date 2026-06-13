package facade;

import entity.AiQuery;
import entity.User;
import facadeLocal.AiFacadeLocal;
import jakarta.ejb.Stateless;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.persistence.EntityManager;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.io.OutputStream;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.cert.X509Certificate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

@Stateless
public class AiFacade extends AbstractFacade<AiQuery> implements AiFacadeLocal {

    private static final String GEMINI_MODEL  = "gemini-2.5-flash";

    private static final String SABIT_API_KEY = "AIzaSyB8llDB5mBulmXRGArrNfzF7_FtqN6xOOE";

    @Override
    protected EntityManager getEntityManager() {
        return super.getEntityManager();
    }

    public AiFacade() { super(AiQuery.class); }
   @Override
    public AiQuery analyzeSymptom(String symptom, User patient) {
        String prompt = buildPrompt(symptom, patient);
        String rawResponse;

        try {
            rawResponse = callGeminiApi(prompt);
        } catch (Exception e) {
            rawResponse = "Üzgünüm, şu an yapay zeka servisine ulaşamıyorum. "
                    + "Lütfen birkaç dakika sonra tekrar dener misiniz?\n\n"
                    + "Teknik detay: " + e.getMessage();
            e.printStackTrace();
        }

        String risk = extractRisk(rawResponse);

        AiQuery query = new AiQuery();
        query.setUser(patient);
        query.setEnteredSymptom(symptom);
        query.setAiResponse(rawResponse);
        query.setRiskStatus(risk);
        query.setCreatedAt(LocalDateTime.now());

        this.create(query);
        return query;
    }

    @Override
    public List<AiQuery> getHistory(Long userId) {
        return getEntityManager().createQuery(
                        "SELECT a FROM AiQuery a WHERE a.user.id = :userId ORDER BY a.createdAt DESC",
                        AiQuery.class)
                .setParameter("userId", userId)
                .getResultList();
    }
    private String buildPrompt(String symptom, User patient) {
        return "Sen sıcakkanlı, empatik ve deneyimli bir sağlık asistanısın. "
                + "Hastanla samimi ama profesyonel bir dille, sanki karşısında oturuyormuşsun gibi konuş. "
                + "Teknik terimler kullanmaktan kaçın, sade Türkçe yaz. "
                + "Yanıtını aşağıdaki sırayla ver:\n\n"
                + "1. Hastayı kısa, içten bir selamlama cümlesiyle karşıla.\n"
                + "2. Anlattığı şikayetiyle ilgili olası nedenleri sohbet eder gibi açıkla.\n"
                + "3. Yapması gerekenleri madde madde yaz (her madde en az bir cümle olsun).\n"
                + "4. Acil servise gitmesi gerekip gerekmediğini net ve açık bir şekilde belirt.\n"
                + "5. Kapanışta patientyı cesaretlendiren, umut veren kısa bir cümle söyle.\n"
                + "6. Son satıra YALNIZCA şunlardan birini yaz, başka hiçbir şey ekleme:\n"
                + "   RISK: YUKSEK\n"
                + "   RISK: ORTA\n"
                + "   RISK: DUSUK\n\n"
                + "--- Hasta Bilgileri ---\n"
                + "Doğum Tarihi    : " + nullSafe(patient.getBirthDate())      + "\n"
                + "Cinsiyet        : " + nullSafe(patient.getGender())          + "\n"
                + "Boy / Kilo      : " + nullSafe(patient.getHeight()) + " cm / "
                + nullSafe(patient.getWeight()) + " kg\n"
                + "Hastalık Geçmişi: " + nullSafe(patient.getHealthInfo()) + "\n\n"
                + "--- Hasta Şikayeti ---\n"
                + symptom;
    }
    private String callGeminiApi(String prompt) throws Exception {
        String apiKey    = getGeminiApiKey();
        String urlString = "https://generativelanguage.googleapis.com/v1beta/models/"
                + GEMINI_MODEL + ":generateContent";

        JsonObject jsonBody = Json.createObjectBuilder()
                .add("contents", Json.createArrayBuilder()
                        .add(Json.createObjectBuilder()
                                .add("parts", Json.createArrayBuilder()
                                        .add(Json.createObjectBuilder()
                                                .add("text", prompt)))))
                .build();

        // PKIX Sertifika Hatasını Baypas Eden Güvenlik Ayarı
        TrustManager[] trustAllCerts = new TrustManager[]{
                new X509TrustManager() {
                    public X509Certificate[] getAcceptedIssuers() { return null; }
                    public void checkClientTrusted(X509Certificate[] certs, String authType) {}
                    public void checkServerTrusted(X509Certificate[] certs, String authType) {}
                }
        };

        SSLContext scContext = SSLContext.getInstance("SSL");
        scContext.init(null, trustAllCerts, new java.security.SecureRandom());
        HttpsURLConnection.setDefaultSSLSocketFactory(scContext.getSocketFactory());

        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        conn.setRequestProperty("x-goog-api-key", apiKey);
        conn.setDoOutput(true);
        conn.setConnectTimeout(15_000);
        conn.setReadTimeout(30_000);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(jsonBody.toString().getBytes(StandardCharsets.UTF_8));
        }

        int status = conn.getResponseCode();
        java.io.InputStream stream = (status >= 200 && status < 300)
                ? conn.getInputStream() : conn.getErrorStream();

        String rawJson;
        try (Scanner sc = new Scanner(stream, StandardCharsets.UTF_8)) {
            rawJson = sc.useDelimiter("\\A").hasNext() ? sc.next() : "";
        }

        if (status < 200 || status >= 300) {
            throw new IllegalStateException(
                    "Gemini API hata döndürdü (" + status + "): " + parseGeminiError(rawJson));
        }

        return parseGeminiResponse(rawJson);
    }
    private String parseGeminiResponse(String json) {
        try (JsonReader reader = Json.createReader(new StringReader(json))) {
            JsonObject root       = reader.readObject();
            JsonArray  candidates = root.getJsonArray("candidates");
            if (candidates == null || candidates.isEmpty()) return "Yanıt alınamadı.";

            JsonObject content = candidates.getJsonObject(0).getJsonObject("content");
            if (content == null) return "Yanıt alınamadı.";

            JsonArray parts = content.getJsonArray("parts");
            if (parts == null || parts.isEmpty()) return "Yanıt alınamadı.";

            String text = parts.getJsonObject(0).getString("text", "");
            return text.isBlank() ? "Yanıt alınamadı." : text;
        } catch (Exception e) {
            return "Yanıt işlenirken bir sorun oluştu: " + e.getMessage();
        }
    }

    private String parseGeminiError(String json) {
        if (json == null || json.isBlank()) return "Boş hata yanıtı";
        try (JsonReader reader = Json.createReader(new StringReader(json))) {
            JsonObject root  = reader.readObject();
            JsonObject error = root.getJsonObject("error");
            return (error != null) ? error.getString("message", json) : json;
        } catch (Exception e) {
            return json;
        }
    }
    private String extractRisk(String response) {
        if (response == null) return "ORTA";
        String upper = response.toUpperCase();
        if (upper.contains("RISK: YUKSEK")) return "YUKSEK";
        if (upper.contains("RISK: DUSUK"))  return "DUSUK";
        return "ORTA";
    }
    private String getGeminiApiKey() {
        return SABIT_API_KEY;
    }

    private String nullSafe(String val) {
        return (val != null && !val.isBlank()) ? val : "Belirtilmemiş";
    }
}


