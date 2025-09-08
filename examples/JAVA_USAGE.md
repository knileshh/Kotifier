# 📱 Java Integration Guide for Kotifier

This guide shows you how to integrate Kotifier with your Java applications to send desktop notifications.

## 🚀 Quick Start

### Prerequisites
1. **Kotifier must be running** - Start it with: `npm run tauri dev`
2. **Java 8 or higher** (Java 11+ recommended for modern HTTP client)

### Basic Usage

```java
// Simple notification
KotifierClient.sendNotification("Hello", "World");

// Notification with icon
KotifierClient.sendNotification("Alert", "Something happened!", "https://example.com/icon.png");

// Check if service is running
if (KotifierClient.isServiceRunning()) {
    KotifierClient.sendNotification("Service Check", "Kotifier is running!");
}
```

## 📁 Available Files

1. **`KotifierClient.java`** - Basic HTTP client using `HttpURLConnection`
2. **`ModernKotifierClient.java`** - Modern HTTP client using `java.net.http` (Java 11+)
3. **`NotificationUtils.java`** - Utility classes for common scenarios
4. **`SimpleKotifierExamples.java`** - Complete working examples
5. **`KotifierService.java`** - Spring Boot integration (requires Spring dependencies)

## 🔧 Integration Examples

### 1. Maven Build Integration

```xml
<!-- Add to your pom.xml -->
<plugin>
    <groupId>org.codehaus.mojo</groupId>
    <artifactId>exec-maven-plugin</artifactId>
    <version>3.1.0</version>
    <executions>
        <execution>
            <id>notify-build-start</id>
            <phase>compile</phase>
            <goals>
                <goal>java</goal>
            </goals>
            <configuration>
                <mainClass>MavenBuildIntegration</mainClass>
                <arguments>
                    <argument>compile</argument>
                    <argument>true</argument>
                    <argument>Build started</argument>
                </arguments>
            </configuration>
        </execution>
    </executions>
</plugin>
```

### 2. Gradle Build Integration

```gradle
// Add to your build.gradle
task notifyBuildStart {
    doLast {
        exec {
            commandLine 'java', '-cp', sourceSets.main.runtimeClasspath.asPath, 
                       'MavenBuildIntegration', 'compile', 'true', 'Build started'
        }
    }
}

compileJava.dependsOn notifyBuildStart
```

### 3. Unit Test Integration

```java
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MyTest {
    
    @BeforeEach
    void setUp() {
        NotificationUtils.notify("🧪 Tests Starting", "Running MyTest suite");
    }
    
    @AfterEach
    void tearDown() {
        NotificationUtils.TestNotifications.passed("MyTest", 5);
    }
    
    @Test
    void myTest() {
        // Your test logic here
        assertTrue(true);
    }
}
```

### 4. Spring Boot Integration

```java
@RestController
public class MyController {
    
    private final ModernKotifierClient notifier = new ModernKotifierClient();
    
    @PostMapping("/api/process")
    public ResponseEntity<String> processData(@RequestBody DataRequest request) {
        try {
            // Your business logic
            processBusinessLogic(request);
            
            // Send success notification
            notifier.sendNotificationAsync("✅ Processing Complete", 
                    "Data processed successfully for: " + request.getId());
            
            return ResponseEntity.ok("Success");
            
        } catch (Exception e) {
            // Send error notification
            notifier.sendNotificationAsync("❌ Processing Failed", 
                    "Error: " + e.getMessage());
            
            return ResponseEntity.status(500).body("Error");
        }
    }
}
```

### 5. Scheduled Tasks

```java
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ScheduledNotifications {
    
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    
    public void startMonitoring() {
        // Check system health every 5 minutes
        scheduler.scheduleAtFixedRate(this::checkSystemHealth, 0, 5, TimeUnit.MINUTES);
        
        // Daily reminder at 9 AM
        scheduler.scheduleAtFixedRate(this::sendDailyReminder, 0, 24, TimeUnit.HOURS);
    }
    
    private void checkSystemHealth() {
        if (isSystemHealthy()) {
            NotificationUtils.SystemNotifications.serviceUp("Application");
        } else {
            NotificationUtils.SystemNotifications.serviceDown("Application");
        }
    }
    
    private void sendDailyReminder() {
        NotificationUtils.AppNotifications.reminder("Daily standup meeting in 30 minutes");
    }
}
```

### 6. File Watcher Integration

```java
import java.nio.file.*;
import java.io.IOException;

public class FileWatcherNotifications {
    
    public void watchDirectory(String directoryPath) throws IOException {
        WatchService watchService = FileSystems.getDefault().newWatchService();
        Path path = Paths.get(directoryPath);
        
        path.register(watchService, 
                StandardWatchEventKinds.ENTRY_CREATE,
                StandardWatchEventKinds.ENTRY_DELETE,
                StandardWatchEventKinds.ENTRY_MODIFY);
        
        while (true) {
            try {
                WatchKey key = watchService.take();
                
                for (WatchEvent<?> event : key.pollEvents()) {
                    String fileName = event.context().toString();
                    String eventType = event.kind().name();
                    
                    NotificationUtils.notify("📁 File Change", 
                            String.format("%s: %s", eventType, fileName));
                }
                
                key.reset();
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
```

## 📊 Common Use Cases

### Build Notifications
```java
// At start of build
NotificationUtils.BuildNotifications.started("MyProject");

// On success
NotificationUtils.BuildNotifications.success("MyProject");

// On failure
NotificationUtils.BuildNotifications.failure("MyProject", "Compilation error");
```

### Test Results
```java
// All tests passed
NotificationUtils.TestNotifications.passed("Unit Tests", 42);

// Some tests failed
NotificationUtils.TestNotifications.failed("Integration Tests", 8, 2);
```

### System Monitoring
```java
// Resource alerts
NotificationUtils.SystemNotifications.lowMemory(85.5);
NotificationUtils.SystemNotifications.highCpuUsage(92.3);
NotificationUtils.SystemNotifications.diskSpace("C:", 95.2);

// Service status
NotificationUtils.SystemNotifications.serviceDown("Database");
NotificationUtils.SystemNotifications.serviceUp("Database");
```

### Application Events
```java
// Task completion
NotificationUtils.AppNotifications.taskCompleted("Data Backup");
NotificationUtils.AppNotifications.taskFailed("Email Send", "SMTP timeout");

// User interactions
NotificationUtils.AppNotifications.newMessage("John Doe", "Can you review my PR?");
NotificationUtils.AppNotifications.reminder("Meeting starts in 10 minutes");
```

### Development Workflow
```java
// Deployment notifications
NotificationUtils.DevNotifications.deploymentSuccess("Production");
NotificationUtils.DevNotifications.deploymentFailed("Staging", "Database migration failed");

// Code review notifications
NotificationUtils.DevNotifications.codeReview("Jane Smith", "PR #123: Add user authentication");
NotificationUtils.DevNotifications.mergeRequest("Bob Johnson", "feature/user-dashboard");
```

## 🛠 Compilation and Running

### Compile the Examples
```bash
# Navigate to the examples directory
cd "d:\All the code win 11\Personal Project Testing\RustNotifier\kotifier\examples"

# Compile all Java files
javac *.java

# Run the basic client test
java KotifierClient

# Run the modern client test (Java 11+)
java ModernKotifierClient

# Run utility examples
java SimpleKotifierExamples
```

### Using with your existing project

1. **Copy the client class** you want to use into your project
2. **Ensure Kotifier is running** on port 8080
3. **Call the notification methods** from your code

```java
// In your existing Java application
public class MyApplication {
    
    public static void main(String[] args) {
        // Your application logic
        System.out.println("Starting application...");
        
        // Send startup notification
        KotifierClient.sendNotification("🚀 App Started", 
                "MyApplication is now running");
        
        // Your business logic here
        doBusinessLogic();
        
        // Send completion notification
        KotifierClient.sendNotification("✅ App Complete", 
                "MyApplication finished successfully");
    }
    
    private static void doBusinessLogic() {
        // Your code here
    }
}
```

## 🔍 Troubleshooting

### Common Issues

1. **"Failed to connect"**: Make sure Kotifier is running (`npm run tauri dev`)
2. **"Port 8080 not available"**: Check if another service is using port 8080
3. **No notifications appearing**: Check your system notification settings

### Testing Connection
```java
// Quick connection test
public class ConnectionTest {
    public static void main(String[] args) {
        if (KotifierClient.isServiceRunning()) {
            System.out.println("✅ Kotifier is running!");
            KotifierClient.sendNotification("Connection Test", "Java can talk to Kotifier!");
        } else {
            System.out.println("❌ Kotifier is not running!");
            System.out.println("Please start it with: npm run tauri dev");
        }
    }
}
```

## 🎯 Best Practices

1. **Check service availability** before sending notifications
2. **Use async methods** for non-critical notifications to avoid blocking
3. **Handle failures gracefully** - don't let notification failures break your app
4. **Use appropriate emoji** and clear messages for better user experience
5. **Avoid spam** - don't send too many notifications in quick succession

---

**Happy coding with Kotifier! 🎉**
