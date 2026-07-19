package com.example.SehrinHikayesi.Service.ImplService;

import com.example.SehrinHikayesi.DTO.Response.AITourismResponse;
import com.example.SehrinHikayesi.DTO.Response.TourismCityResult;
import com.example.SehrinHikayesi.Service.AbstactService.AbstractClaudeService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class ClaudeServiceImpl implements AbstractClaudeService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    @Value("${anthropic.api.key}")
    private String apiKey;

    // Belirttiğin Constructor metodu
    public ClaudeServiceImpl(ObjectMapper objectMapper) {
        this.webClient = WebClient.builder()
                .baseUrl("https://api.anthropic.com")
                .build();
        this.objectMapper = objectMapper;
    }

    // Eklediğin loglama / test metodu
    @PostConstruct
    public void init() {
        System.out.println("=== ANTHROPIC API KEY ===");
        System.out.println("Key null mu: " + (apiKey == null));
        System.out.println("Key boş mu: " + (apiKey == null || apiKey.isBlank()));
        System.out.println("Key başlangıcı: " + (apiKey != null && apiKey.length() > 10 ? apiKey.substring(0, 10) + "..." : "HATA: çok kısa"));
        System.out.println("========================");
    }

    @Override
    public AITourismResponse askTourism(String question) {
        LocalDate today = LocalDate.now();
        String dateStr = today.format(DateTimeFormatter.ofPattern("d MMMM yyyy", new Locale("tr")));
        String monthName = today.getMonth().getDisplayName(TextStyle.FULL, new Locale("tr"));

        String systemPrompt = """
                Sen Türkiye turizm ve seyahat konusunda uzman bir yapay zeka asistanısın.
                Bugünün tarihi: %s
                Şu anki ay: %s
                
                Kullanıcıların Türkiye içi turizm sorularını yanıtlıyorsun.
                
                ÖNEMLİ KURALLAR:
                - Sadece Türkiye'deki şehirleri ve yerleri öner
                - Tarihe ve mevsime uygun gerçekçi öneriler yap
                - Deniz suyu sıcaklıkları için Akdeniz/Ege/Karadeniz mevsimsel ortalamalarını kullan
                - Kayak için Uludağ, Palandöken, Erciyes, Kartalkaya gibi gerçek kayak merkezlerini öner
                - Yanıtını MUTLAKA aşağıdaki JSON formatında ver, başka hiçbir şey yazma:
                
                {
                  "answer": "Kullanıcıya kısa ve samimi bir genel yanıt (2-3 cümle)",
                  "cities": [
                    {
                      "city": "Şehir adı (sadece il adı, örn: Mersin)",
                      "reason": "Neden bu şehir öneriliyor (1-2 cümle)",
                      "tip": "Pratik ipucu veya ek bilgi (1 cümle)"
                    }
                  ]
                }
                
                Şehir sayısı 1 ile 5 arasında olsun. JSON dışında hiçbir şey yazma.
                """.formatted(dateStr, monthName);

        try {
            // ObjectNode ile güvenli JSON body oluştur
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("model", "claude-sonnet-4-20250514"); // veya güncel model adını kullanabilirsin
            requestBody.put("max_tokens", 1000);
            requestBody.put("system", systemPrompt);

            ArrayNode messages = objectMapper.createArrayNode();
            ObjectNode userMessage = objectMapper.createObjectNode();
            userMessage.put("role", "user");
            userMessage.put("content", question);
            messages.add(userMessage);
            requestBody.set("messages", messages);

            // Gönderilen JSON'u konsola yazdır
            System.out.println("=== GÖNDERİLEN JSON ===");
            System.out.println(requestBody.toString());
            System.out.println("=======================");

            // Hata detaylarını yakalayacak şekilde güncellenmiş WebClient isteği
            String responseBody = webClient.post()
                    .uri("/v1/messages")
                    .header("x-api-key", apiKey)
                    .header("anthropic-version", "2023-06-01")
                    .header("content-type", "application/json")
                    .bodyValue(requestBody.toString())
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                            clientResponse -> clientResponse.bodyToMono(String.class)
                                    .map(errorBody -> {
                                        System.out.println("=== ANTHROPIC HATA DETAYI ===");
                                        System.out.println(errorBody);
                                        System.out.println("=============================");
                                        return new RuntimeException("API Hatası: " + errorBody);
                                    }))
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(responseBody);
            String content = root.path("content").get(0).path("text").asText();

            content = content.trim();
            if (content.startsWith("```")) {
                content = content.replaceAll("```json\\n?", "").replaceAll("```\\n?", "").trim();
            }

            JsonNode parsed = objectMapper.readTree(content);
            String answer = parsed.path("answer").asText();

            List<TourismCityResult> cities = new ArrayList<>();
            for (JsonNode cityNode : parsed.path("cities")) {
                cities.add(new TourismCityResult(
                        cityNode.path("city").asText(),
                        cityNode.path("reason").asText(),
                        cityNode.path("tip").asText()
                ));
            }

            return new AITourismResponse(answer, cities);

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("HATA: " + e.getMessage());
            return new AITourismResponse(
                    "Şu an yanıt üretilemedi, lütfen tekrar deneyin.",
                    List.of()
            );
        }
    }
}