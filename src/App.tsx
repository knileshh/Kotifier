import { useState, useEffect } from 'react';
import { invoke } from '@tauri-apps/api/core';
import { listen } from '@tauri-apps/api/event';
import './App.css';

interface NotificationData {
  title: string;
  body?: string;
  icon?: string;
}

interface NotificationRecord {
  id: string;
  title: string;
  body?: string;
  icon?: string;
  timestamp: string;
  sent: boolean;
}

interface ServerInfo {
  status: string;
  service: string;
}

function App() {
  const [serverInfo, setServerInfo] = useState<ServerInfo | null>(null);
  const [notifications, setNotifications] = useState<NotificationRecord[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [testTitle, setTestTitle] = useState('Test Notification');
  const [testBody, setTestBody] = useState('This is a test from the Kotifier app!');

  useEffect(() => {
    initializeApp();
    setupEventListeners();
  }, []);

  const initializeApp = async () => {
    try {
      // Get server info
      const info = await invoke<ServerInfo>('get_server_info');
      setServerInfo(info);
      
      // Fetch initial notifications (if any)
      await fetchNotifications();
    } catch (error) {
      console.error('Failed to initialize app:', error);
    } finally {
      setIsLoading(false);
    }
  };

  const setupEventListeners = async () => {
    // Listen for notification events from the backend
    const unlisten = await listen<NotificationRecord>('notification-sent', (event) => {
      console.log('New notification received:', event.payload);
      setNotifications(prev => [event.payload, ...prev]);
    });

    // Cleanup listener on component unmount
    return () => {
      unlisten();
    };
  };

  const fetchNotifications = async () => {
    try {
      const response = await fetch('http://localhost:8080/notifications');
      if (response.ok) {
        const result = await response.json();
        if (result.success && result.data) {
          setNotifications(result.data.reverse()); // Show newest first
        }
      }
    } catch (error) {
      console.error('Failed to fetch notifications:', error);
    }
  };

  const sendTestNotification = async () => {
    try {
      const payload: NotificationData = {
        title: testTitle || 'Test Notification',
        body: testBody || 'Test message from Kotifier',
      };

      const response = await fetch('http://localhost:8080/notify', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(payload),
      });

      if (response.ok) {
        const result = await response.json();
        console.log('Test notification sent:', result);
      } else {
        console.error('Failed to send test notification');
      }
    } catch (error) {
      console.error('Error sending test notification:', error);
    }
  };

  const clearNotifications = () => {
    setNotifications([]);
  };

  const formatTimestamp = (timestamp: string) => {
    return new Date(timestamp).toLocaleString();
  };

  if (isLoading) {
    return (
      <div className="app">
        <div className="loading">
          <h2>🔄 Loading Kotifier...</h2>
        </div>
      </div>
    );
  }

  return (
    <div className="app">
      <header className="app-header">
        <h1>🔔 Kotifier</h1>
        <p>Desktop Notification Service</p>
        {serverInfo && (
          <div className="server-status">
            <span className="status-badge">
              {serverInfo.status === 'running' ? '🟢' : '🔴'} {serverInfo.service}
            </span>
          </div>
        )}
      </header>

      <main className="main-content">
        <div className="server-info">
          <h3>🚀 Server Information</h3>
          <div className="info-grid">
            <div className="info-item">
              <strong>Port:</strong> 8080
            </div>
            <div className="info-item">
              <strong>Status:</strong> Running
            </div>
            <div className="info-item">
              <strong>Endpoint:</strong> http://localhost:8080/notify
            </div>
          </div>
        </div>

        <div className="api-examples">
          <h3>📡 API Usage Examples</h3>
          <div className="example-section">
            <h4>POST Request (JSON)</h4>
            <code className="code-block">
              curl -X POST http://localhost:8080/notify \<br/>
              -H "Content-Type: application/json" \<br/>
              -d '{"{"}title": "Hello", "body": "World"{"}"}'
            </code>
          </div>
          
          <div className="example-section">
            <h4>GET Request (URL Parameters)</h4>
            <code className="code-block">
              curl "http://localhost:8080/notify?title=Hello&body=World"
            </code>
          </div>
          
          <div className="example-section">
            <h4>Simple Browser Request</h4>
            <code className="code-block">
              http://localhost:8080/notify?title=Quick%20Alert&body=Message
            </code>
          </div>
        </div>

        <div className="test-section">
          <h3>🧪 Test Notification</h3>
          <div className="test-form">
            <div className="form-group">
              <label htmlFor="test-title">Title:</label>
              <input
                id="test-title"
                type="text"
                value={testTitle}
                onChange={(e) => setTestTitle(e.target.value)}
                placeholder="Test Notification"
              />
            </div>
            <div className="form-group">
              <label htmlFor="test-body">Body:</label>
              <input
                id="test-body"
                type="text"
                value={testBody}
                onChange={(e) => setTestBody(e.target.value)}
                placeholder="Test message"
              />
            </div>
            <button onClick={sendTestNotification} className="test-btn">
              Send Test Notification
            </button>
          </div>
        </div>

        {notifications.length > 0 && (
          <div className="notifications-section">
            <div className="section-header">
              <h3>📋 Recent Notifications ({notifications.length})</h3>
              <button onClick={clearNotifications} className="clear-btn">
                Clear All
              </button>
            </div>
            <div className="notifications-list">
              {notifications.map((notification) => (
                <div key={notification.id} className="notification-item">
                  <div className="notification-header">
                    <span className="notification-title">{notification.title}</span>
                    <span className={`status-indicator ${notification.sent ? 'sent' : 'failed'}`}>
                      {notification.sent ? '✅' : '❌'}
                    </span>
                  </div>
                  {notification.body && (
                    <div className="notification-body">{notification.body}</div>
                  )}
                  <div className="notification-meta">
                    <span className="timestamp">{formatTimestamp(notification.timestamp)}</span>
                    {notification.icon && (
                      <span className="icon-info">🖼️ Icon included</span>
                    )}
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {notifications.length === 0 && (
          <div className="no-notifications">
            <h3>🔕 No notifications yet</h3>
            <p>Send a notification using the API endpoints above or click the test button.</p>
          </div>
        )}
      </main>
    </div>
  );
}

export default App;