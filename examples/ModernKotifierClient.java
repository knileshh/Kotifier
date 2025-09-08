import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

/**
 * Modern Java 11+ HTTP Client for Kotifier notifications
 * Uses the new java.net.http package for better performance and async support
 * 
 * Requirements: Java 11 or higher
 */
public class ModernKotifierClient {
    
    private static final String KOTIFIER_BASE_URL = "http://localhost:8080";
    private static final String NOTIFY_ENDPOINT = "/notify";
    
    private final HttpClient httpClient;
    
    public ModernKotifierClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }
    
    /**
     * Send notification synchronously using POST
     */
    public boolean sendNotification(String title, String body) {
        return sendNotification(title, body, null);
    }
    
    /**
     * Send notification synchronously using POST with icon
     */
    public boolean sendNotification(String title, String body, String iconUrl) {
        try {
            String jsonPayload = buildJsonPayload(title, body, iconUrl);
            
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(KOTIFIER_BASE_URL + NOTIFY_ENDPOINT))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .timeout(Duration.ofSeconds(30))
                    .build();
            
            HttpResponse<String> response = httpClient.send(request, 
                    HttpResponse.BodyHandlers.ofString());
            
            System.out.println("Notification sent. Status: " + response.statusCode());
            return response.statusCode() >= 200 && response.statusCode() < 300;
            
        } catch (Exception e) {
            System.err.println("Error sending notification: " + e.getMessage());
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
                .uri(URI.create(KOTIFIER_BASE_URL + NOTIFY_ENDPOINT))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .timeout(Duration.ofSeconds(30))
                .build();
        
        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    System.out.println("Async notification sent. Status: " + response.statusCode());
                    return response.statusCode() >= 200 && response.statusCode() < 300;
                })
                .exceptionally(throwable -> {
                    System.err.println("Error sending async notification: " + throwable.getMessage());
                    return false;
                });
    }
    
    /**
     * Send notification using GET request
     */
    public boolean sendNotificationGet(String title, String body) {
        try {
            String url = String.format("%s%s?title=%s&body=%s", 
                    KOTIFIER_BASE_URL, 
                    NOTIFY_ENDPOINT,
                    java.net.URLEncoder.encode(title, "UTF-8"),
                    java.net.URLEncoder.encode(body != null ? body : "", "UTF-8")
            );
            
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .timeout(Duration.ofSeconds(30))
                    .build();
            
            HttpResponse<String> response = httpClient.send(request, 
                    HttpResponse.BodyHandlers.ofString());
            
            return response.statusCode() >= 200 && response.statusCode() < 300;
            
        } catch (Exception e) {
            System.err.println("Error sending GET notification: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Check if Kotifier service is running
     */
    public boolean isServiceRunning() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(KOTIFIER_BASE_URL + "/health"))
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
    
    /**
     * Build JSON payload for notification
     */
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
    
    /**
     * Escape special characters for JSON
     */
    private String escapeJson(String input) {
        if (input == null) return "";
        return input.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
    
    /**
     * Example usage and testing
     */
    public static void main(String[] args) {
        ModernKotifierClient client = new ModernKotifierClient();
        
        System.out.println("Modern Kotifier Java Client (Java 11+)");
        
        // Check if service is running
        if (!client.isServiceRunning()) {
            System.err.println("Kotifier service is not running!");
            return;
        }
        
        System.out.println("Service is running. Sending test notifications...");
        
        // Synchronous notifications
        client.sendNotification("Java 11+ Test", "Modern HTTP client working!");
        client.sendNotification("With Icon", "This has a Java icon", "https://www.java.com/favicon.ico");
        
        // Asynchronous notifications
        client.sendNotificationAsync("Async Test", "This was sent asynchronously")
                .thenAccept(success -> {
                    if (success) {
                        System.out.println("Async notification sent successfully!");
                    } else {
                        System.err.println("Async notification failed!");
                    }
                });
        
        // Multiple async notifications
        System.out.println("Sending multiple async notifications...");
        for (int i = 1; i <= 3; i++) {
            final int notificationNumber = i;
            client.sendNotificationAsync("Async Batch " + i, "Message number " + i)
                    .thenAccept(success -> {
                        System.out.println("Batch notification " + notificationNumber + 
                                         (success ? " succeeded" : " failed"));
                    });
        }
        
        // Wait a bit for async operations to complete
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("All notifications sent!");
    }
}
