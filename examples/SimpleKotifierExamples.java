/**
 * Simple standalone Java examples for Kotifier notifications
 * No external dependencies required - just standard Java
 */
public class SimpleKotifierExamples {
    
    public static void main(String[] args) {
        System.out.println("=== Kotifier Java Examples ===\n");
        
        // Example 1: Quick notification test
        System.out.println("1. Testing connection and sending simple notification...");
        if (KotifierClient.isServiceRunning()) {
            KotifierClient.sendNotification("Java Test", "Kotifier is working with Java!");
            System.out.println("   ✅ Notification sent successfully!\n");
        } else {
            System.out.println("   ❌ Kotifier service is not running. Please start it first.\n");
            return;
        }
        
        // Example 2: Build process simulation
        System.out.println("2. Simulating build process...");
        simulateBuildProcess();
        
        // Example 3: Error handling
        System.out.println("3. Testing error scenarios...");
        testErrorHandling();
        
        // Example 4: Different notification types
        System.out.println("4. Testing different notification types...");
        testNotificationTypes();
        
        System.out.println("=== All examples completed! ===");
    }
    
    /**
     * Simulate a typical build process with notifications
     */
    private static void simulateBuildProcess() {
        String projectName = "MyJavaProject";
        
        // Build started
        KotifierClient.sendNotification("🔄 Build Started", 
                "Building " + projectName + "...");
        
        // Simulate build time
        sleep(1000);
        
        // Build completed
        boolean buildSuccess = Math.random() > 0.3; // 70% success rate
        
        if (buildSuccess) {
            KotifierClient.sendNotification("✅ Build Success", 
                    projectName + " built successfully in 2.3 seconds");
            
            // Run tests
            sleep(500);
            KotifierClient.sendNotification("🧪 Tests Running", 
                    "Running unit tests for " + projectName + "...");
            
            sleep(1000);
            KotifierClient.sendNotification("✅ All Tests Passed", 
                    "42 tests passed, 0 failed");
            
        } else {
            KotifierClient.sendNotification("❌ Build Failed", 
                    projectName + " build failed: Compilation error in Main.java:23");
        }
        
        System.out.println("   Build process simulation completed\n");
    }
    
    /**
     * Test error handling scenarios
     */
    private static void testErrorHandling() {
        // Test with empty title (should handle gracefully)
        boolean result1 = KotifierClient.sendNotification("", "Empty title test");
        System.out.println("   Empty title test: " + (result1 ? "Success" : "Failed"));
        
        // Test with null body (should handle gracefully)
        boolean result2 = KotifierClient.sendNotification("Null body test", null);
        System.out.println("   Null body test: " + (result2 ? "Success" : "Failed"));
        
        // Test with special characters
        boolean result3 = KotifierClient.sendNotification("Special chars: \"quotes\" & symbols", 
                "Testing: newline\nand tab\tcharacters");
        System.out.println("   Special characters test: " + (result3 ? "Success" : "Failed"));
        
        System.out.println();
    }
    
    /**
     * Test different types of notifications
     */
    private static void testNotificationTypes() {
        // System alert
        KotifierClient.sendNotification("⚠️ System Alert", 
                "Memory usage is above 80%");
        sleep(500);
        
        // Success message
        KotifierClient.sendNotification("✅ Task Complete", 
                "Database backup completed successfully");
        sleep(500);
        
        // Information
        KotifierClient.sendNotification("ℹ️ Information", 
                "Server maintenance scheduled for tonight");
        sleep(500);
        
        // Warning
        KotifierClient.sendNotification("⚠️ Warning", 
                "SSL certificate expires in 7 days");
        sleep(500);
        
        // Error
        KotifierClient.sendNotification("🚨 Error", 
                "Failed to connect to database server");
        sleep(500);
        
        // Custom with icon
        KotifierClient.sendNotification("📧 New Email", 
                "You have 3 unread messages", 
                "https://example.com/email-icon.png");
        
        System.out.println("   Various notification types sent\n");
    }
    
    /**
     * Helper method to pause execution
     */
    private static void sleep(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

/**
 * Example of integrating Kotifier with a Maven build process
 */
class MavenBuildIntegration {
    
    /**
     * Call this from your Maven build script or CI/CD pipeline
     */
    public static void notifyBuildResult(String phase, boolean success, String details) {
        if (!KotifierClient.isServiceRunning()) {
            System.out.println("Kotifier service not available - skipping notification");
            return;
        }
        
        String emoji = success ? "✅" : "❌";
        String status = success ? "Success" : "Failed";
        String title = String.format("%s %s %s", emoji, phase, status);
        
        KotifierClient.sendNotification(title, details);
    }
    
    /**
     * Example usage in build script
     */
    public static void main(String[] args) {
        // These would be called at different phases of your build
        notifyBuildResult("Compile", true, "All sources compiled successfully");
        notifyBuildResult("Test", true, "All 156 tests passed");
        notifyBuildResult("Package", true, "JAR created: myapp-1.0.jar");
        notifyBuildResult("Deploy", false, "Deployment failed: Connection timeout");
    }
}

/**
 * Example of monitoring integration
 */
class MonitoringIntegration {
    
    private static final double CPU_THRESHOLD = 80.0;
    private static final double MEMORY_THRESHOLD = 85.0;
    
    /**
     * Monitor system resources and send alerts
     */
    public static void checkSystemHealth() {
        // These would get real system metrics
        double cpuUsage = getCurrentCpuUsage();
        double memoryUsage = getCurrentMemoryUsage();
        
        if (cpuUsage > CPU_THRESHOLD) {
            KotifierClient.sendNotification("⚠️ High CPU Usage", 
                    String.format("CPU usage is %.1f%% (threshold: %.1f%%)", 
                            cpuUsage, CPU_THRESHOLD));
        }
        
        if (memoryUsage > MEMORY_THRESHOLD) {
            KotifierClient.sendNotification("⚠️ High Memory Usage", 
                    String.format("Memory usage is %.1f%% (threshold: %.1f%%)", 
                            memoryUsage, MEMORY_THRESHOLD));
        }
    }
    
    // Mock methods - replace with actual system monitoring
    private static double getCurrentCpuUsage() {
        return Math.random() * 100;
    }
    
    private static double getCurrentMemoryUsage() {
        return Math.random() * 100;
    }
    
    public static void main(String[] args) {
        System.out.println("Running system health check...");
        checkSystemHealth();
    }
}
