package com.bookshelf.biometric;

/**
 * Тип біометричного датчика на пристрої (Практична 4).
 */
public enum BiometricType {
    /** Відбиток пальця (Fingerprint / Touch ID) */
    FINGERPRINT,

    /** Розпізнавання обличчя (Face ID) */
    FACE,

    /** Розпізнавання райдужної оболонки ока */
    IRIS,

    /** Декілька типів підтримуються */
    MULTIPLE,

    /** Біометрія відсутня на пристрої */
    NONE
}
