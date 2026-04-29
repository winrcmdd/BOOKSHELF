package com.bookshelf.websocket;

/**
 * Стани WebSocket-з'єднання (Практична 3).
 *
 * Діаграма переходів:
 * DISCONNECTED → CONNECTING → CONNECTED → RECONNECTING → DISCONNECTED
 */
public enum ConnectionState {
    /** З'єднання не встановлено */
    DISCONNECTED,
    /** Встановлення з'єднання */
    CONNECTING,
    /** З'єднання активне */
    CONNECTED,
    /** Перепідключення після розриву */
    RECONNECTING
}
