package com.bookshelf;

import com.bookshelf.websocket.MockWebSocketServer;
import com.bookshelf.websocket.WebSocketEvent;
import com.google.gson.Gson;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

/**
 * Тести для MockWebSocketServer — перевірка генерації подій.
 */
public class MockWebSocketServerTest {

    private MockWebSocketServer server;
    private Gson gson;

    @Before
    public void setUp() {
        server = new MockWebSocketServer();
        gson = new Gson();
    }

    @After
    public void tearDown() {
        if (server != null) {
            server.stop();
        }
    }

    @Test
    public void testServerStartsAndStops() {
        assertFalse("Сервер не повинен працювати до запуску", server.isRunning());
        server.start(msg -> {});
        assertTrue("Сервер має працювати після start()", server.isRunning());
        server.stop();
        assertFalse("Сервер не повинен працювати після stop()", server.isRunning());
    }

    @Test
    public void testServerGeneratesValidJson() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<String> receivedMsg = new AtomicReference<>();

        server.start(msg -> {
            receivedMsg.set(msg);
            latch.countDown();
        });

        boolean received = latch.await(10, TimeUnit.SECONDS);
        assertTrue("Має отримати повідомлення протягом 10 секунд", received);

        // Перевіряємо що JSON валідний
        String json = receivedMsg.get();
        assertNotNull("JSON не повинен бути null", json);
        WebSocketEvent event = gson.fromJson(json, WebSocketEvent.class);
        assertNotNull("Подія не повинна бути null", event);
        assertNotNull("Тип події не повинен бути null", event.getType());
        assertNotNull("Повідомлення не повинно бути null", event.getMessage());
    }

    @Test
    public void testServerGeneratesKnownEventTypes() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<String> eventType = new AtomicReference<>();

        server.start(msg -> {
            WebSocketEvent event = gson.fromJson(msg, WebSocketEvent.class);
            eventType.set(event.getType());
            latch.countDown();
        });

        latch.await(10, TimeUnit.SECONDS);

        String type = eventType.get();
        assertTrue("Тип події має бути одним з відомих",
                type.equals(WebSocketEvent.TYPE_BOOK_ADDED) ||
                type.equals(WebSocketEvent.TYPE_RATING_CHANGED) ||
                type.equals(WebSocketEvent.TYPE_BOOK_UPDATED) ||
                type.equals(WebSocketEvent.TYPE_BOOK_DELETED));
    }

    @Test
    public void testDoubleStartDoesNotCrash() {
        server.start(msg -> {});
        server.start(msg -> {}); // Повторний запуск не має викликати помилку
        assertTrue(server.isRunning());
    }

    @Test
    public void testDoubleStopDoesNotCrash() {
        server.start(msg -> {});
        server.stop();
        server.stop(); // Повторна зупинка не має викликати помилку
        assertFalse(server.isRunning());
    }
}
