package com.bookshelf;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bookshelf.biometric.BiometricManager;

/**
 * Application клас BookShelf (Практична 4).
 *
 * Відповідає за:
 * - Відстеження переходу застосунку у фон та повернення
 * - Автоматичне блокування після N секунд у фоні
 * - Перенаправлення на LockScreenActivity при поверненні
 */
public class BookShelfApp extends Application implements Application.ActivityLifecycleCallbacks {

    private static final String TAG = "BookShelfApp";

    private int activityReferences = 0;
    private boolean isActivityChangingConfigurations = false;
    private long backgroundTimestamp = 0;
    private boolean isLocked = false;
    private Handler handler = new Handler(Looper.getMainLooper());

    @Override
    public void onCreate() {
        super.onCreate();
        registerActivityLifecycleCallbacks(this);
        Log.d(TAG, "BookShelfApp створено");
    }

    @Override
    public void onActivityStarted(@NonNull Activity activity) {
        if (++activityReferences == 1 && !isActivityChangingConfigurations) {
            // Застосунок повернувся з фону
            Log.d(TAG, "Застосунок повернувся з фону");
            checkLockRequired(activity);
        }
    }

    @Override
    public void onActivityStopped(@NonNull Activity activity) {
        isActivityChangingConfigurations = activity.isChangingConfigurations();
        if (--activityReferences == 0 && !isActivityChangingConfigurations) {
            // Застосунок пішов у фон
            Log.d(TAG, "Застосунок пішов у фон");
            backgroundTimestamp = System.currentTimeMillis();
        }
    }

    /**
     * Перевірити, чи потрібно заблокувати застосунок.
     */
    private void checkLockRequired(Activity activity) {
        // Не блокувати LoginActivity та LockScreenActivity
        if (activity instanceof LoginActivity || activity instanceof LockScreenActivity) {
            return;
        }

        BiometricManager biometricManager = BiometricManager.getInstance(this);

        // Перевірити чи біометрія увімкнена користувачем
        if (!biometricManager.isEnabledByUser()) {
            return;
        }

        // Перевірити таймаут
        if (backgroundTimestamp > 0) {
            long elapsedSeconds = (System.currentTimeMillis() - backgroundTimestamp) / 1000;
            int lockTimeout = biometricManager.getLockTimeout();

            if (elapsedSeconds >= lockTimeout) {
                Log.d(TAG, "Таймаут перевищено (" + elapsedSeconds + " >= " + lockTimeout + "). Блокування.");
                showLockScreen(activity);
            }
        }
    }

    private void showLockScreen(Activity activity) {
        Intent intent = new Intent(activity, LockScreenActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        activity.startActivity(intent);
    }

    // Решта обов'язкових методів ActivityLifecycleCallbacks
    @Override
    public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {}

    @Override
    public void onActivityResumed(@NonNull Activity activity) {}

    @Override
    public void onActivityPaused(@NonNull Activity activity) {}

    @Override
    public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {}

    @Override
    public void onActivityDestroyed(@NonNull Activity activity) {}
}
