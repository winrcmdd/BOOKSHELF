package com.bookshelf;

import com.bookshelf.websocket.ConnectionState;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Тести для ConnectionState enum — перевірка станів WebSocket-з'єднання.
 */
public class ConnectionStateTest {

    @Test
    public void testConnectionStateValues() {
        ConnectionState[] values = ConnectionState.values();
        assertEquals("Має бути 4 стани з'єднання", 4, values.length);
    }

    @Test
    public void testDisconnectedState() {
        assertEquals("DISCONNECTED", ConnectionState.DISCONNECTED.name());
    }

    @Test
    public void testConnectingState() {
        assertEquals("CONNECTING", ConnectionState.CONNECTING.name());
    }

    @Test
    public void testConnectedState() {
        assertEquals("CONNECTED", ConnectionState.CONNECTED.name());
    }

    @Test
    public void testReconnectingState() {
        assertEquals("RECONNECTING", ConnectionState.RECONNECTING.name());
    }

    @Test
    public void testConnectionStateTransitions() {
        // Перевіряємо що всі стани існують та доступні через valueOf
        assertNotNull(ConnectionState.valueOf("DISCONNECTED"));
        assertNotNull(ConnectionState.valueOf("CONNECTING"));
        assertNotNull(ConnectionState.valueOf("CONNECTED"));
        assertNotNull(ConnectionState.valueOf("RECONNECTING"));
    }
}
