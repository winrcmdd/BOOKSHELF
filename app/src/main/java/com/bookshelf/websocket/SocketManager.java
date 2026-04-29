package com.bookshelf.websocket;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

/**
 * Менеджер WebSocket-з'єднання (Практична 3).
 *
 * Керує життєвим циклом WS-з'єднання:
 * - connect(url) — відкрити з'єднання
 * - disconnect() — закрити коректно
 * - send(message) — надіслати повідомлення
 * - onMessage(handler) — підписатись на вхідні події
 *
 * Стани: DISCONNECTED -> CONNECTING -> CONNECTED -> RECONNECTING -> DISCONNECTED
 *
 * При розриві з'єднання — автоматична спроба перепідключення
 * з затримкою (exponential backoff: 2с, 4с, 8с, макс 3 спроби).
 *
 * Оскільки реального WS-сервера немає, використовується MockWebSocketServer
 * як заглушка, що імітує вхідні повідомлення.
 */
public class SocketManager {

    private static final String TAG = "SocketManager";
    private static final int MAX_RETRY_COUNT = 3;
    private static final long INITIAL_RETRY_DELAY_MS = 2000;

    // Singleton
    private static SocketManager instance;

    // Стан з'єднання (LiveData — UI може підписатись)
    private final MutableLiveData<ConnectionState> connectionState = new MutableLiveData<>(ConnectionState.DISCONNECTED);

    // Останнє отримане повідомлення (LiveData для UI)
    private final MutableLiveData<WebSocketEvent> lastEvent = new MutableLiveData<>();

    // Список обробників вхідних повідомлень
    private final List<MessageHandler> messageHandlers = new ArrayList<>();

    // Заглушка WebSocket-сервера
    private MockWebSocketServer mockServer;

    // Параметри перепідключення
    private String currentUrl;
    private int retryCount = 0;
    private boolean isManualDisconnect = false;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Gson gson = new Gson();

    /**
     * Інтерфейс для обробки вхідних WS-повідомлень.
     */
    public interface MessageHandler {
        void onMessage(WebSocketEvent event);
    }

    private SocketManager() {}

    /** Отримати єдиний екземпляр SocketManager (Singleton) */
    public static synchronized SocketManager getInstance() {
        if (instance == null) {
            instance = new SocketManager();
        }
        return instance;
    }

    /**
     * Відкрити WebSocket-з'єднання.
     * Змінює стан: DISCONNECTED -> CONNECTING -> CONNECTED
     *
     * @param url адреса WebSocket-сервера (ws://...)
     */
    public void connect(String url) {
        if (connectionState.getValue() == ConnectionState.CONNECTED) {
            Log.w(TAG, "Already connected");
            return;
        }

        this.currentUrl = url;
        this.isManualDisconnect = false;
        this.retryCount = 0;

        Log.d(TAG, "Connecting to: " + url);
        connectionState.postValue(ConnectionState.CONNECTING);

        // Імітуємо затримку підключення (як у реальному WS)
        mainHandler.postDelayed(() -> {
            connectionState.postValue(ConnectionState.CONNECTED);
            Log.d(TAG, "Connected successfully");

            // Запускаємо мок-сервер, який генерує тестові повідомлення
            startMockServer();
        }, 500);
    }

    /**
     * Закрити WebSocket-з'єднання коректно.
     * Змінює стан: * -> DISCONNECTED
     */
    public void disconnect() {
        Log.d(TAG, "Disconnecting...");
        isManualDisconnect = true;

        // Зупиняємо мок-сервер
        if (mockServer != null) {
            mockServer.stop();
            mockServer = null;
        }

        connectionState.postValue(ConnectionState.DISCONNECTED);
        retryCount = 0;
        Log.d(TAG, "Disconnected");
    }

    /**
     * Надіслати повідомлення через WebSocket.
     *
     * @param message JSON-рядок повідомлення
     */
    public void send(String message) {
        if (connectionState.getValue() != ConnectionState.CONNECTED) {
            Log.w(TAG, "Cannot send: not connected. State=" + connectionState.getValue());
            return;
        }
        Log.d(TAG, "Sending: " + message);
        // У реальному застосунку тут був би webSocket.send(message)
        // Мок-сервер може обробити повідомлення при потребі
    }

    /**
     * Підписатись на вхідні WebSocket-події.
     *
     * @param handler обробник вхідних повідомлень
     */
    public void onMessage(MessageHandler handler) {
        if (handler != null && !messageHandlers.contains(handler)) {
            messageHandlers.add(handler);
        }
    }

    /**
     * Відписатись від вхідних подій.
     */
    public void removeHandler(MessageHandler handler) {
        messageHandlers.remove(handler);
    }

    /** LiveData зі станом з'єднання (UI підписується) */
    public LiveData<ConnectionState> getConnectionState() {
        return connectionState;
    }

    /** LiveData з останньою подією (UI підписується) */
    public LiveData<WebSocketEvent> getLastEvent() {
        return lastEvent;
    }

    // ==================== ВНУТРІШНЯ ЛОГІКА ====================

    /**
     * Запустити мок-сервер, який імітує WS-повідомлення.
     */
    private void startMockServer() {
        mockServer = new MockWebSocketServer();
        mockServer.start(jsonMessage -> {
            // Парсимо JSON у модель WebSocketEvent
            try {
                WebSocketEvent event = gson.fromJson(jsonMessage, WebSocketEvent.class);
                Log.d(TAG, "Received event: " + event.getType() + " - " + event.getMessage());

                // Публікуємо в LiveData (для UI)
                lastEvent.postValue(event);

                // Сповіщаємо всіх підписників
                mainHandler.post(() -> {
                    for (MessageHandler handler : messageHandlers) {
                        handler.onMessage(event);
                    }
                });
            } catch (Exception e) {
                Log.e(TAG, "Failed to parse WS message: " + e.getMessage());
            }
        });
    }

    /**
     * Обробити розрив з'єднання.
     * Якщо розрив не ручний — спробувати перепідключитись.
     */
    public void simulateDisconnect() {
        if (isManualDisconnect) return;

        Log.w(TAG, "Connection lost. Attempting reconnect...");
        connectionState.postValue(ConnectionState.RECONNECTING);

        // Зупиняємо мок-сервер
        if (mockServer != null) {
            mockServer.stop();
            mockServer = null;
        }

        attemptReconnect();
    }

    /**
     * Спроба перепідключення з exponential backoff.
     * Затримка: 2с, 4с, 8с. Максимум 3 спроби.
     */
    private void attemptReconnect() {
        if (retryCount >= MAX_RETRY_COUNT) {
            Log.e(TAG, "Max retry count reached. Giving up.");
            connectionState.postValue(ConnectionState.DISCONNECTED);
            retryCount = 0;
            return;
        }

        retryCount++;
        long delay = INITIAL_RETRY_DELAY_MS * (long) Math.pow(2, retryCount - 1);
        Log.d(TAG, "Reconnect attempt " + retryCount + "/" + MAX_RETRY_COUNT + " in " + delay + "ms");

        mainHandler.postDelayed(() -> {
            if (!isManualDisconnect) {
                connectionState.postValue(ConnectionState.CONNECTING);
                // Імітуємо успішне перепідключення
                mainHandler.postDelayed(() -> {
                    connectionState.postValue(ConnectionState.CONNECTED);
                    Log.d(TAG, "Reconnected successfully");
                    retryCount = 0;
                    startMockServer();
                }, 500);
            }
        }, delay);
    }

    /** Отримати поточний стан з'єднання */
    public ConnectionState getCurrentState() {
        ConnectionState state = connectionState.getValue();
        return state != null ? state : ConnectionState.DISCONNECTED;
    }

    /** Чи підключено зараз */
    public boolean isConnected() {
        return connectionState.getValue() == ConnectionState.CONNECTED;
    }
}
