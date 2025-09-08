import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Java client for sending notifications to Kotifier
 * 
 * Usage examples:
 * 1. Simple notification: KotifierClient.sendNotification("Hello", "World");
 * 2. With icon: KotifierClient.sendNotification("Alert", "Message", "https://example.com/icon.png");
 * 3. GET request: KotifierClient.sendNotificationGet("Hello", "World");
 */
public class KotifierClient {
    
    private static final String KOTIFIER_BASE_URL = "http://localhost:8080";
    private static final String NOTIFY_ENDPOINT = "/notify";
    
    /**
     * Send notification using POST request with JSON payload
     */
    public static boolean sendNotification(String title, String body) {
        return sendNotification(title, body, null);
    }
    
    /**
     * Send notification using POST request with JSON payload and icon
     */
    public static boolean sendNotification(String title, String body, String iconUrl) {
        try {
            URL url = new URL(KOTIFIER_BASE_URL + NOTIFY_ENDPOINT);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            
            // Set request method and headers
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Accept", "application/json");
            connection.setDoOutput(true);
            
            // Build JSON payload
            StringBuilder jsonPayload = new StringBuilder();
            jsonPayload.append("{");
            jsonPayload.append("\"title\":\"").append(escapeJson(title)).append("\"");
            
            if (body != null && !body.trim().isEmpty()) {
                jsonPayload.append(",\"body\":\"").append(escapeJson(body)).append("\"");
            }
            
            if (iconUrl != null && !iconUrl.trim().isEmpty()) {
                jsonPayload.append(",\"icon\":\"").append(escapeJson(iconUrl)).append("\"");
            }
            
            jsonPayload.append("}");
            
            // Send request
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonPayload.toString().getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }
            
            // Check response
            int responseCode = connection.getResponseCode();
            System.out.println("Notification sent. Response code: " + responseCode);
            
            return responseCode >= 200 && responseCode < 300;
            
        } catch (IOException e) {
            System.err.println("Error sending notification: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Send notification using GET request with URL parameters
     */
    public static boolean sendNotificationGet(String title, String body) {
        return sendNotificationGet(title, body, null);
    }
    
    /**
     * Send notification using GET request with URL parameters and icon
     */
    public static boolean sendNotificationGet(String title, String body, String iconUrl) {
        try {
            StringBuilder urlBuilder = new StringBuilder();
            urlBuilder.append(KOTIFIER_BASE_URL).append(NOTIFY_ENDPOINT);
            urlBuilder.append("?title=").append(URLEncoder.encode(title, StandardCharsets.UTF_8));
            
            if (body != null && !body.trim().isEmpty()) {
                urlBuilder.append("&body=").append(URLEncoder.encode(body, StandardCharsets.UTF_8));
            }
            
            if (iconUrl != null && !iconUrl.trim().isEmpty()) {
                urlBuilder.append("&icon=").append(URLEncoder.encode(iconUrl, StandardCharsets.UTF_8));
            }
            
            URL url = new URL(urlBuilder.toString());
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            
            int responseCode = connection.getResponseCode();
            System.out.println("Notification sent. Response code: " + responseCode);
            
            return responseCode >= 200 && responseCode < 300;
            
        } catch (IOException e) {
            System.err.println("Error sending notification: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Send notification with short parameter names (t=title, m=message)
     */
    public static boolean sendNotificationShort(String title, String message) {
        try {
            String urlString = String.format("%s%s?t=%s&m=%s", 
                KOTIFIER_BASE_URL, 
                NOTIFY_ENDPOINT,
                URLEncoder.encode(title, StandardCharsets.UTF_8),
                URLEncoder.encode(message, StandardCharsets.UTF_8)
            );
            
            URL url = new URL(urlString);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            
            int responseCode = connection.getResponseCode();
            return responseCode >= 200 && responseCode < 300;
            
        } catch (IOException e) {
            System.err.println("Error sending notification: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Check if Kotifier service is running
     */
    public static boolean isServiceRunning() {
        try {
            URL url = new URL(KOTIFIER_BASE_URL + "/health");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000); // 5 second timeout
            connection.setReadTimeout(5000);
            
            int responseCode = connection.getResponseCode();
            return responseCode == 200;
            
        } catch (IOException e) {
            return false;
        }
    }
    
    /**
     * Escape special characters for JSON
     */
    private static String escapeJson(String input) {
        if (input == null) return "";
        return input.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
    
    /**
     * Main method with usage examples
     */
    public static void main(String[] args) {
        System.out.println("Kotifier Java Client - Testing notifications...");
        
        // Check if service is running
        if (!isServiceRunning()) {
            System.err.println("Kotifier service is not running on " + KOTIFIER_BASE_URL);
            System.err.println("Please start Kotifier first: npm run tauri dev");
            return;
        }
        
        System.out.println("Kotifier service is running!");
        
        // Example 1: Simple notification with POST
        System.out.println("\n1. Sending simple notification (POST)...");
        sendNotification("Java Test", "Hello from Java application!");
        
        // Example 2: Notification with body and icon
        System.out.println("\n2. Sending notification with icon (POST)...");
        sendNotification("Java Alert", "This notification has an icon", "https://www.java.com/favicon.ico");
        
        // Example 3: Using GET request
        System.out.println("\n3. Sending notification via GET...");
        sendNotificationGet("Java GET", "This was sent using GET request");
        
        // Example 4: Using short parameters
        System.out.println("\n4. Sending notification with short params...");
        sendNotificationShort("Quick Alert", "Short and sweet!");
        
        // Example 5: Build status notification
        System.out.println("\n5. Sending build status notification...");
        boolean buildSuccess = true; // Simulate build result
        if (buildSuccess) {
            sendNotification("Build Complete ✅", "Java project built successfully!", null);
        } else {
            sendNotification("Build Failed ❌", "Java project build failed. Check logs.", null);
        }
        
        System.out.println("\nAll test notifications sent!");
    }
}
