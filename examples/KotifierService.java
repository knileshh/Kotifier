import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

/**
 * Spring Boot service for Kotifier notifications
 * 
 * Add to your application.properties:
 * kotifier.enabled=true
 * kotifier.base-url=http://localhost:8080
 * kotifier.timeout-seconds=30
 * 
 * Usage in your Spring components:
 * @Autowired
 * private KotifierService kotifierService;
 * 
 * kotifierService.sendNotification("Title", "Message");
 */

@Service
@ConditionalOnProperty(name = "kotifier.enabled", havingValue = "true", matchIfMissing = false)
public class KotifierService {
    
    private final HttpClient httpClient;
    private final String baseUrl;
    private final Duration timeout;
    
    public KotifierService(
            @Value("${kotifier.base-url:http://localhost:8080}") String baseUrl,
            @Value("${kotifier.timeout-seconds:30}") int timeoutSeconds) {
        
        this.baseUrl = baseUrl;
        this.timeout = Duration.ofSeconds(timeoutSeconds);
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }
    
    /**
     * Send notification synchronously
     */
    public boolean sendNotification(String title, String body) {
        return sendNotification(title, body, null);
    }
    
    /**
     * Send notification synchronously with icon
     */
    public boolean sendNotification(String title, String body, String iconUrl) {
        try {
            String jsonPayload = buildJsonPayload(title, body, iconUrl);
            
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/notify"))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .timeout(timeout)
                    .build();
            
            HttpResponse<String> response = httpClient.send(request, 
                    HttpResponse.BodyHandlers.ofString());
            
            return response.statusCode() >= 200 && response.statusCode() < 300;
            
        } catch (Exception e) {
            // Log the error (use your logging framework)
            System.err.println("Failed to send notification: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Send notification asynchronously
     */
    public CompletableFuture<Boolean> sendNotificationAsync(String title, String body) {
        return sendNotificationAsync(title, body, null);
    }
    
    /**
     * Send notification asynchronously with icon
     */
    public CompletableFuture<Boolean> sendNotificationAsync(String title, String body, String iconUrl) {
        String jsonPayload = buildJsonPayload(title, body, iconUrl);
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/notify"))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .timeout(timeout)
                .build();
        
        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> response.statusCode() >= 200 && response.statusCode() < 300)
                .exceptionally(throwable -> {
                    System.err.println("Async notification failed: " + throwable.getMessage());
                    return false;
                });
    }
    
    /**
     * Check if Kotifier service is available
     */
    public boolean isServiceAvailable() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/health"))
                    .GET()
                    .timeout(Duration.ofSeconds(5))
                    .build();
            
            HttpResponse<String> response = httpClient.send(request, 
                    HttpResponse.BodyHandlers.ofString());
            
            return response.statusCode() == 200;
            
        } catch (Exception e) {
            return false;
        }
    }
    
    private String buildJsonPayload(String title, String body, String iconUrl) {
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"title\":\"").append(escapeJson(title)).append("\"");
        
        if (body != null && !body.trim().isEmpty()) {
            json.append(",\"body\":\"").append(escapeJson(body)).append("\"");
        }
        
        if (iconUrl != null && !iconUrl.trim().isEmpty()) {
            json.append(",\"icon\":\"").append(escapeJson(iconUrl)).append("\"");
        }
        
        json.append("}");
        return json.toString();
    }
    
    private String escapeJson(String input) {
        if (input == null) return "";
        return input.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
}

/**
 * Configuration class for Kotifier integration
 */
@Configuration
@ConditionalOnProperty(name = "kotifier.enabled", havingValue = "true")
class KotifierConfiguration {
    
    // Additional configuration beans can be added here
    // For example, custom HTTP client configuration, retry policies, etc.
}

/**
 * Example Spring Boot controller using Kotifier
 */
/*
@RestController
@RequestMapping("/api")
public class ExampleController {
    
    @Autowired
    private KotifierService kotifierService;
    
    @PostMapping("/process")
    public ResponseEntity<String> processData(@RequestBody DataRequest request) {
        try {
            // Process your data here
            processBusinessLogic(request);
            
            // Send success notification
            kotifierService.sendNotificationAsync(
                "Processing Complete", 
                "Data processing finished successfully"
            );
            
            return ResponseEntity.ok("Processing started");
            
        } catch (Exception e) {
            // Send error notification
            kotifierService.sendNotificationAsync(
                "Processing Failed", 
                "Error: " + e.getMessage()
            );
            
            return ResponseEntity.status(500).body("Processing failed");
        }
    }
    
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("service", "running");
        status.put("kotifier", kotifierService.isServiceAvailable());
        
        return ResponseEntity.ok(status);
    }
    
    private void processBusinessLogic(DataRequest request) {
        // Your business logic here
    }
}
*/
