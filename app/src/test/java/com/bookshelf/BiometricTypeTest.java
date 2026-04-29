package com.bookshelf;

import com.bookshelf.biometric.BiometricType;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Тести для BiometricType — типи біометричних датчиків (Практична 4).
 */
public class BiometricTypeTest {

    @Test
    public void testAllTypesExist() {
        BiometricType[] types = BiometricType.values();
        assertEquals(5, types.length);
    }

    @Test
    public void testFingerprintType() {
        BiometricType type = BiometricType.FINGERPRINT;
        assertEquals("FINGERPRINT", type.name());
    }

    @Test
    public void testFaceType() {
        BiometricType type = BiometricType.FACE;
        assertEquals("FACE", type.name());
    }

    @Test
    public void testIrisType() {
        BiometricType type = BiometricType.IRIS;
        assertEquals("IRIS", type.name());
    }

    @Test
    public void testMultipleType() {
        BiometricType type = BiometricType.MULTIPLE;
        assertEquals("MULTIPLE", type.name());
    }

    @Test
    public void testNoneType() {
        BiometricType type = BiometricType.NONE;
        assertEquals("NONE", type.name());
    }

    @Test
    public void testValueOf() {
        assertEquals(BiometricType.FINGERPRINT, BiometricType.valueOf("FINGERPRINT"));
        assertEquals(BiometricType.NONE, BiometricType.valueOf("NONE"));
    }

    @Test
    public void testNoneIsNotAvailable() {
        // NONE означає що біометрія відсутня
        BiometricType type = BiometricType.NONE;
        assertNotEquals(BiometricType.FINGERPRINT, type);
        assertNotEquals(BiometricType.FACE, type);
    }
}
