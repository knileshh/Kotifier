use axum::{
    extract::{Query, State},
    http::StatusCode,
    response::Json,
    routing::{get, post},
    Router,
};
use serde::{Deserialize, Serialize};
use std::{
    collections::HashMap,
    net::SocketAddr,
    sync::{Arc, Mutex},
};
use tauri::{AppHandle, Emitter};
use tauri_plugin_notification::NotificationExt;
use tokio::net::TcpListener;
use tower_http::cors::CorsLayer;
use uuid::Uuid;
use chrono::{DateTime, Utc};

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct NotificationRequest {
    pub title: String,
    pub body: Option<String>,
    pub icon: Option<String>,
    pub sound: Option<String>,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct NotificationRecord {
    pub id: String,
    pub title: String,
    pub body: Option<String>,
    pub icon: Option<String>,
    pub sound: Option<String>,
    pub timestamp: DateTime<Utc>,
    pub sent: bool,
}

#[derive(Debug, Clone)]
pub struct AppState {
    pub tauri_app: AppHandle,
    pub notifications: Arc<Mutex<Vec<NotificationRecord>>>,
    pub port: u16,
}

#[derive(Serialize)]
pub struct ApiResponse<T> {
    success: bool,
    data: Option<T>,
    message: String,
}

impl<T> ApiResponse<T> {
    fn success(data: T, message: &str) -> Self {
        Self {
            success: true,
            data: Some(data),
            message: message.to_string(),
        }
    }

    fn error(message: &str) -> Self {
        Self {
            success: false,
            data: None,
            message: message.to_string(),
        }
    }
}

// Handler for sending notifications via POST
async fn send_notification_handler(
    State(state): State<AppState>,
    Json(payload): Json<NotificationRequest>,
) -> Result<Json<ApiResponse<NotificationRecord>>, StatusCode> {
    println!("Received notification request: {:?}", payload);

    let notification_id = Uuid::new_v4().to_string();
    let timestamp = Utc::now();

    // Create notification record
    let mut record = NotificationRecord {
        id: notification_id.clone(),
        title: payload.title.clone(),
        body: payload.body.clone(),
        icon: payload.icon.clone(),
        sound: payload.sound.clone(),
        timestamp,
        sent: false,
    };

    // Try to send the notification through Tauri
    let notification_result = state.tauri_app.notification()
        .builder()
        .title(&payload.title)
        .body(&payload.body.clone().unwrap_or_else(|| "Notification from Kotifier".to_string()));

    let notification_result = if let Some(icon) = &payload.icon {
        notification_result.icon(icon)
    } else {
        notification_result
    };

    match notification_result.show() {
        Ok(_) => {
            record.sent = true;
            println!("✅ Notification sent successfully: {}", payload.title);
        }
        Err(e) => {
            println!("❌ Failed to send notification: {}", e);
        }
    }

    // Store the notification record
    {
        let mut notifications = state.notifications.lock().unwrap();
        notifications.push(record.clone());
        
        // Keep only the last 100 notifications
        let len = notifications.len();
        if len > 100 {
            notifications.drain(0..len - 100);
        }
    }

    // Emit event to frontend
    let _ = state.tauri_app.emit("notification-sent", &record);

    Ok(Json(ApiResponse::success(
        record,
        "Notification processed successfully",
    )))
}

// Handler for sending notifications via GET (for simple URL requests)
async fn send_notification_get_handler(
    State(state): State<AppState>,
    Query(params): Query<HashMap<String, String>>,
) -> Result<Json<ApiResponse<NotificationRecord>>, StatusCode> {
    let title = params
        .get("title")
        .or_else(|| params.get("t"))
        .unwrap_or(&"Kotifier Notification".to_string())
        .clone();

    let body = params
        .get("body")
        .or_else(|| params.get("message"))
        .or_else(|| params.get("m"))
        .cloned();

    let icon = params.get("icon").cloned();

    let payload = NotificationRequest {
        title,
        body,
        icon,
        sound: None,
    };

    send_notification_handler(State(state), Json(payload)).await
}

// Handler to get notification history
async fn get_notifications_handler(
    State(state): State<AppState>,
) -> Json<ApiResponse<Vec<NotificationRecord>>> {
    let notifications = state.notifications.lock().unwrap();
    let notifications_clone = notifications.clone();
    drop(notifications);

    Json(ApiResponse::success(
        notifications_clone,
        "Notifications retrieved successfully",
    ))
}

// Handler for health check
async fn health_handler() -> Json<ApiResponse<HashMap<String, String>>> {
    let mut info = HashMap::new();
    info.insert("service".to_string(), "Kotifier".to_string());
    info.insert("status".to_string(), "running".to_string());
    info.insert("version".to_string(), "0.1.0".to_string());
    info.insert("timestamp".to_string(), Utc::now().to_rfc3339());

    Json(ApiResponse::success(info, "Service is healthy"))
}

// Handler for root path with usage instructions
async fn root_handler(State(state): State<AppState>) -> Json<ApiResponse<HashMap<String, serde_json::Value>>> {
    let mut info = HashMap::new();
    info.insert("service".to_string(), serde_json::Value::String("Kotifier - Desktop Notification Service".to_string()));
    info.insert("version".to_string(), serde_json::Value::String("0.1.0".to_string()));
    info.insert("port".to_string(), serde_json::Value::Number(state.port.into()));
    
    let endpoints = serde_json::json!({
        "POST /notify": "Send notification with JSON body: {\"title\": \"Title\", \"body\": \"Message\", \"icon\": \"url\"}",
        "GET /notify": "Send notification with query params: ?title=Title&body=Message&icon=url",
        "GET /notifications": "Get notification history",
        "GET /health": "Health check",
        "GET /": "This help message"
    });
    
    let examples = serde_json::json!([
        format!("curl -X POST http://localhost:{}/notify -H \"Content-Type: application/json\" -d '{{\"title\": \"Hello\", \"body\": \"World\"}}'", state.port),
        format!("curl \"http://localhost:{}/notify?title=Hello&body=World\"", state.port),
        format!("http://localhost:{}/notify?t=Quick&m=Message", state.port)
    ]);

    info.insert("endpoints".to_string(), endpoints);
    info.insert("examples".to_string(), examples);

    Json(ApiResponse::success(info, "Welcome to Kotifier"))
}

pub async fn start_server(app_handle: AppHandle, port: u16) -> Result<(), Box<dyn std::error::Error>> {
    let state = AppState {
        tauri_app: app_handle,
        notifications: Arc::new(Mutex::new(Vec::new())),
        port,
    };

    let app = Router::new()
        .route("/", get(root_handler))
        .route("/notify", post(send_notification_handler))
        .route("/notify", get(send_notification_get_handler))
        .route("/notifications", get(get_notifications_handler))
        .route("/health", get(health_handler))
        .layer(CorsLayer::permissive())
        .with_state(state);

    let addr = SocketAddr::from(([127, 0, 0, 1], port));
    println!("🚀 Kotifier server starting at http://{}", addr);
    println!("📡 Send notifications via:");
    println!("   POST http://{}/notify", addr);
    println!("   GET  http://{}/notify?title=Hello&body=World", addr);

    let listener = TcpListener::bind(addr).await?;
    axum::serve(listener, app).await?;

    Ok(())
}

#[tauri::command]
async fn get_server_info(_app_handle: AppHandle) -> Result<HashMap<String, serde_json::Value>, String> {
    let mut info = HashMap::new();
    info.insert("status".to_string(), serde_json::Value::String("running".to_string()));
    info.insert("service".to_string(), serde_json::Value::String("Kotifier".to_string()));
    Ok(info)
}

#[cfg_attr(mobile, tauri::mobile_entry_point)]
pub fn run() {
    tauri::Builder::default()
        .plugin(tauri_plugin_notification::init())
        .plugin(tauri_plugin_opener::init())
        .invoke_handler(tauri::generate_handler![get_server_info])
        .setup(|app| {
            let app_handle = app.handle().clone();
            let port = 8080; // Default port

            // Start the server in a background task
            tauri::async_runtime::spawn(async move {
                if let Err(e) = start_server(app_handle, port).await {
                    eprintln!("Server error: {}", e);
                }
            });

            Ok(())
        })
        .run(tauri::generate_context!())
        .expect("error while running tauri application");
}
