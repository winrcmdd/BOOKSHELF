package com.bookshelf.deeplink;

/**
 * Практична 5: Deep Links — типізовані маршрути навігації.
 *
 * Перелік усіх можливих маршрутів (Destination) застосунку BookShelf.
 * Кожен маршрут відповідає конкретному екрану або стану навігації.
 *
 * Оскільки enum-значення в Java — це сінглтони, параметри (id, filter, token)
 * зберігаються в окремому об'єкті DestinationParams, який повертається
 * разом з enum через обгортку DestinationResult.
 *
 * Для простоти використання параметри зберігаються у ThreadLocal,
 * щоб уникнути перезапису при повторних викликах parseURL.
 */
public enum Destination {
    /** Головний екран (список книг) */
    HOME,
    /** Деталі конкретної книги за ID */
    DETAIL,
    /** Каталог книг із опційним фільтром */
    CATALOG,
    /** Запрошення за токеном */
    INVITE,
    /** Екран сповіщень */
    NOTIFICATIONS;

    /**
     * Допоміжний клас для зберігання параметрів маршруту.
     * Створюється новий екземпляр при кожному виклику фабричного методу.
     */
    public static class Params {
        private final Destination destination;
        private final String id;
        private final String filter;
        private final String token;

        private Params(Destination destination, String id, String filter, String token) {
            this.destination = destination;
            this.id = id;
            this.filter = filter;
            this.token = token;
        }

        public Destination getDestination() { return destination; }
        public String getId() { return id; }
        public String getFilter() { return filter; }
        public String getToken() { return token; }

        /**
         * Генерує URL для цього маршруту у форматі bookshelf://...
         */
        public String toUrl() {
            switch (destination) {
                case HOME:
                    return "bookshelf://home";
                case DETAIL:
                    return id != null ? "bookshelf://books/" + id : "bookshelf://home";
                case CATALOG:
                    return filter != null ? "bookshelf://catalog?filter=" + filter : "bookshelf://catalog";
                case INVITE:
                    return token != null ? "bookshelf://invite/" + token : null;
                case NOTIFICATIONS:
                    return "bookshelf://notifications";
                default:
                    return null;
            }
        }

        @Override
        public String toString() {
            switch (destination) {
                case HOME:
                    return "HOME";
                case DETAIL:
                    return "DETAIL(id=" + id + ")";
                case CATALOG:
                    return "CATALOG(filter=" + filter + ")";
                case INVITE:
                    return "INVITE(token=" + token + ")";
                case NOTIFICATIONS:
                    return "NOTIFICATIONS";
                default:
                    return destination.name();
            }
        }
    }

    // --- Поля екземпляра (для зворотної сумісності) ---
    // Використовуємо ThreadLocal щоб уникнути перезапису при паралельних/послідовних викликах
    private static final ThreadLocal<String> currentId = new ThreadLocal<>();
    private static final ThreadLocal<String> currentFilter = new ThreadLocal<>();
    private static final ThreadLocal<String> currentToken = new ThreadLocal<>();

    // --- Фабричні методи ---

    /**
     * Створює маршрут HOME.
     */
    public static Destination home() {
        HOME.clearParams();
        return HOME;
    }

    /**
     * Створює маршрут DETAIL з ID книги.
     */
    public static Destination detail(String id) {
        DETAIL.clearParams();
        currentId.set(id);
        return DETAIL;
    }

    /**
     * Створює маршрут CATALOG з опційним фільтром.
     */
    public static Destination catalog(String filter) {
        CATALOG.clearParams();
        currentFilter.set(filter);
        return CATALOG;
    }

    /**
     * Створює маршрут INVITE з токеном.
     */
    public static Destination invite(String token) {
        INVITE.clearParams();
        currentToken.set(token);
        return INVITE;
    }

    /**
     * Створює маршрут NOTIFICATIONS.
     */
    public static Destination notifications() {
        NOTIFICATIONS.clearParams();
        return NOTIFICATIONS;
    }

    private void clearParams() {
        currentId.remove();
        currentFilter.remove();
        currentToken.remove();
    }

    // --- Геттери (зворотна сумісність) ---

    public String getId() {
        return currentId.get();
    }

    public String getFilter() {
        return currentFilter.get();
    }

    public String getToken() {
        return currentToken.get();
    }

    /**
     * Генерує URL для цього маршруту у форматі bookshelf://...
     */
    public String toUrl() {
        switch (this) {
            case HOME:
                return "bookshelf://home";
            case DETAIL:
                return getId() != null ? "bookshelf://books/" + getId() : "bookshelf://home";
            case CATALOG:
                return getFilter() != null ? "bookshelf://catalog?filter=" + getFilter() : "bookshelf://catalog";
            case INVITE:
                return getToken() != null ? "bookshelf://invite/" + getToken() : null;
            case NOTIFICATIONS:
                return "bookshelf://notifications";
            default:
                return null;
        }
    }

    @Override
    public String toString() {
        switch (this) {
            case HOME:
                return "HOME";
            case DETAIL:
                return "DETAIL(id=" + getId() + ")";
            case CATALOG:
                return "CATALOG(filter=" + getFilter() + ")";
            case INVITE:
                return "INVITE(token=" + getToken() + ")";
            case NOTIFICATIONS:
                return "NOTIFICATIONS";
            default:
                return name();
        }
    }
}
