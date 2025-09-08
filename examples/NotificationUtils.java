/**
 * Utility class for common notification scenarios
 * Provides high-level methods for typical use cases
 */
public class NotificationUtils {
    
    private static ModernKotifierClient client = new ModernKotifierClient();
    
    /**
     * Build status notifications
     */
    public static class BuildNotifications {
        
        public static boolean success(String projectName) {
            return client.sendNotification(
                "✅ Build Success", 
                projectName + " built successfully!"
            );
        }
        
        public static boolean failure(String projectName, String error) {
            return client.sendNotification(
                "❌ Build Failed", 
                projectName + " build failed: " + error
            );
        }
        
        public static boolean started(String projectName) {
            return client.sendNotification(
                "🔄 Build Started", 
                "Building " + projectName + "..."
            );
        }
    }
    
    /**
     * Test notifications
     */
    public static class TestNotifications {
        
        public static boolean passed(String testSuite, int testCount) {
            return client.sendNotification(
                "✅ Tests Passed", 
                String.format("%s: %d tests passed", testSuite, testCount)
            );
        }
        
        public static boolean failed(String testSuite, int passed, int failed) {
            return client.sendNotification(
                "❌ Tests Failed", 
                String.format("%s: %d passed, %d failed", testSuite, passed, failed)
            );
        }
    }
    
    /**
     * System monitoring notifications
     */
    public static class SystemNotifications {
        
        public static boolean lowMemory(double percentageUsed) {
            return client.sendNotification(
                "⚠️ Low Memory", 
                String.format("Memory usage: %.1f%%", percentageUsed)
            );
        }
        
        public static boolean highCpuUsage(double percentageUsed) {
            return client.sendNotification(
                "⚠️ High CPU Usage", 
                String.format("CPU usage: %.1f%%", percentageUsed)
            );
        }
        
        public static boolean diskSpace(String drive, double percentageUsed) {
            return client.sendNotification(
                "⚠️ Low Disk Space", 
                String.format("Drive %s: %.1f%% full", drive, percentageUsed)
            );
        }
        
        public static boolean serviceDown(String serviceName) {
            return client.sendNotification(
                "🚨 Service Down", 
                serviceName + " service is not responding"
            );
        }
        
        public static boolean serviceUp(String serviceName) {
            return client.sendNotification(
                "✅ Service Restored", 
                serviceName + " service is back online"
            );
        }
    }
    
    /**
     * Application notifications
     */
    public static class AppNotifications {
        
        public static boolean taskCompleted(String taskName) {
            return client.sendNotification(
                "✅ Task Complete", 
                taskName + " finished successfully"
            );
        }
        
        public static boolean taskFailed(String taskName, String reason) {
            return client.sendNotification(
                "❌ Task Failed", 
                taskName + " failed: " + reason
            );
        }
        
        public static boolean reminder(String message) {
            return client.sendNotification(
                "🔔 Reminder", 
                message
            );
        }
        
        public static boolean newMessage(String sender, String preview) {
            return client.sendNotification(
                "💬 New Message from " + sender, 
                preview
            );
        }
        
        public static boolean updateAvailable(String appName, String version) {
            return client.sendNotification(
                "🆙 Update Available", 
                appName + " " + version + " is now available"
            );
        }
    }
    
    /**
     * Development notifications
     */
    public static class DevNotifications {
        
        public static boolean deploymentSuccess(String environment) {
            return client.sendNotification(
                "🚀 Deployment Success", 
                "Successfully deployed to " + environment
            );
        }
        
        public static boolean deploymentFailed(String environment, String error) {
            return client.sendNotification(
                "💥 Deployment Failed", 
                "Failed to deploy to " + environment + ": " + error
            );
        }
        
        public static boolean codeReview(String reviewer, String pullRequest) {
            return client.sendNotification(
                "👀 Code Review", 
                reviewer + " reviewed " + pullRequest
            );
        }
        
        public static boolean mergeRequest(String author, String branch) {
            return client.sendNotification(
                "🔀 Merge Request", 
                author + " wants to merge " + branch
            );
        }
    }
    
    /**
     * Simple notification method
     */
    public static boolean notify(String title, String message) {
        return client.sendNotification(title, message);
    }
    
    /**
     * Check if notification service is available
     */
    public static boolean isServiceAvailable() {
        return client.isServiceRunning();
    }
    
    /**
     * Example usage of utility methods
     */
    public static void main(String[] args) {
        System.out.println("Notification Utils - Testing various scenarios...");
        
        if (!isServiceAvailable()) {
            System.err.println("Kotifier service is not running!");
            return;
        }
        
        // Build notifications
        System.out.println("Testing build notifications...");
        BuildNotifications.started("MyProject");
        
        try { Thread.sleep(1000); } catch (InterruptedException e) {}
        
        BuildNotifications.success("MyProject");
        
        // Test notifications
        System.out.println("Testing test notifications...");
        TestNotifications.passed("Unit Tests", 42);
        
        try { Thread.sleep(1000); } catch (InterruptedException e) {}
        
        TestNotifications.failed("Integration Tests", 8, 2);
        
        // System notifications
        System.out.println("Testing system notifications...");
        SystemNotifications.lowMemory(85.5);
        
        try { Thread.sleep(1000); } catch (InterruptedException e) {}
        
        SystemNotifications.serviceDown("Database");
        
        // App notifications
        System.out.println("Testing app notifications...");
        AppNotifications.taskCompleted("Data Backup");
        
        try { Thread.sleep(1000); } catch (InterruptedException e) {}
        
        AppNotifications.newMessage("John Doe", "Hey, can you review my code?");
        
        // Development notifications
        System.out.println("Testing dev notifications...");
        DevNotifications.deploymentSuccess("Production");
        
        try { Thread.sleep(1000); } catch (InterruptedException e) {}
        
        DevNotifications.codeReview("Jane Smith", "PR #123");
        
        System.out.println("All utility tests completed!");
    }
}
