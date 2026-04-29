package com.bookshelf;

import com.bookshelf.biometric.BiometricAuthCallback;
import com.bookshelf.biometric.BiometricType;
import com.bookshelf.biometric.MockBiometricManager;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Тести для MockBiometricManager — заглушка біометрії (Практична 4).
 */
public class MockBiometricManagerTest {

    private MockBiometricManager mockManager;

    @Before
    public void setUp() {
        mockManager = new MockBiometricManager();
    }

    @Test
    public void testDefaultModeIsSuccess() {
        assertEquals(MockBiometricManager.MockMode.SUCCESS, mockManager.getMockMode());
    }

    @Test
    public void testSetMockMode() {
        mockManager.setMockMode(MockBiometricManager.MockMode.FAIL);
        assertEquals(MockBiometricManager.MockMode.FAIL, mockManager.getMockMode());
    }

    @Test
    public void testSetMockModeCancel() {
        mockManager.setMockMode(MockBiometricManager.MockMode.CANCEL);
        assertEquals(MockBiometricManager.MockMode.CANCEL, mockManager.getMockMode());
    }

    @Test
    public void testSetMockModeUnavailable() {
        mockManager.setMockMode(MockBiometricManager.MockMode.UNAVAILABLE);
        assertEquals(MockBiometricManager.MockMode.UNAVAILABLE, mockManager.getMockMode());
    }

    @Test
    public void testCheckAvailabilityReturnsFingerprint() {
        mockManager.setMockMode(MockBiometricManager.MockMode.SUCCESS);
        BiometricType type = mockManager.checkAvailability();
        assertEquals(BiometricType.FINGERPRINT, type);
    }

    @Test
    public void testCheckAvailabilityReturnsNoneWhenUnavailable() {
        mockManager.setMockMode(MockBiometricManager.MockMode.UNAVAILABLE);
        BiometricType type = mockManager.checkAvailability();
        assertEquals(BiometricType.NONE, type);
    }

    @Test
    public void testSetMockBiometricType() {
        mockManager.setMockBiometricType(BiometricType.FACE);
        mockManager.setMockMode(MockBiometricManager.MockMode.SUCCESS);
        BiometricType type = mockManager.checkAvailability();
        assertEquals(BiometricType.FACE, type);
    }

    @Test
    public void testAllMockModesExist() {
        MockBiometricManager.MockMode[] modes = MockBiometricManager.MockMode.values();
        assertEquals(4, modes.length);
    }

    @Test
    public void testMockModeValueOf() {
        assertEquals(MockBiometricManager.MockMode.SUCCESS,
                MockBiometricManager.MockMode.valueOf("SUCCESS"));
        assertEquals(MockBiometricManager.MockMode.FAIL,
                MockBiometricManager.MockMode.valueOf("FAIL"));
    }

    @Test
    public void testCheckAvailabilityWithDifferentTypes() {
        // Перевіряємо що setMockBiometricType працює для всіх типів
        mockManager.setMockBiometricType(BiometricType.IRIS);
        assertEquals(BiometricType.IRIS, mockManager.checkAvailability());

        mockManager.setMockBiometricType(BiometricType.MULTIPLE);
        assertEquals(BiometricType.MULTIPLE, mockManager.checkAvailability());
    }

    @Test
    public void testUnavailableModeOverridesBiometricType() {
        // Навіть якщо тип встановлено — UNAVAILABLE повертає NONE
        mockManager.setMockBiometricType(BiometricType.FACE);
        mockManager.setMockMode(MockBiometricManager.MockMode.UNAVAILABLE);
        assertEquals(BiometricType.NONE, mockManager.checkAvailability());
    }

    @Test
    public void testSwitchingModes() {
        // Перемикання між режимами
        mockManager.setMockMode(MockBiometricManager.MockMode.SUCCESS);
        assertEquals(MockBiometricManager.MockMode.SUCCESS, mockManager.getMockMode());

        mockManager.setMockMode(MockBiometricManager.MockMode.FAIL);
        assertEquals(MockBiometricManager.MockMode.FAIL, mockManager.getMockMode());

        mockManager.setMockMode(MockBiometricManager.MockMode.CANCEL);
        assertEquals(MockBiometricManager.MockMode.CANCEL, mockManager.getMockMode());

        mockManager.setMockMode(MockBiometricManager.MockMode.UNAVAILABLE);
        assertEquals(MockBiometricManager.MockMode.UNAVAILABLE, mockManager.getMockMode());
    }
}
