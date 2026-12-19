package com.example.sunnotes;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.motion.widget.MotionLayout;
import androidx.core.splashscreen.SplashScreen;

public class SplashActivity extends AppCompatActivity {

    private MotionLayout motionLayout;

    private boolean mainActivityStarted = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // Системный SplashScreen Android
        SplashScreen splashScreen =
                SplashScreen.installSplashScreen(this);

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_splash);

        motionLayout = findViewById(R.id.motionLayout);

        // Устанавливаем начальное состояние
        motionLayout.setProgress(0f);

        // Обработчик событий анимации
        motionLayout.setTransitionListener(
                new MotionLayout.TransitionListener() {

                    @Override
                    public void onTransitionStarted(
                            MotionLayout motionLayout,
                            int startId,
                            int endId) {
                    }

                    @Override
                    public void onTransitionChange(
                            MotionLayout motionLayout,
                            int startId,
                            int endId,
                            float progress) {
                    }

                    @Override
                    public void onTransitionCompleted(
                            MotionLayout motionLayout,
                            int currentId) {

                        if (currentId == R.id.end) {
                            openMainActivity();
                        }
                    }

                    @Override
                    public void onTransitionTrigger(
                            MotionLayout motionLayout,
                            int triggerId,
                            boolean positive,
                            float progress) {
                    }
                }
        );

        // Запуск MotionLayout после системного SplashScreen
        splashScreen.setOnExitAnimationListener(provider -> {

            provider.remove();

            motionLayout.post(() ->
                    motionLayout.transitionToEnd()
            );
        });
    }

    private void openMainActivity() {

        if (mainActivityStarted || isFinishing()) {
            return;
        }

        mainActivityStarted = true;

        Intent intent = new Intent(
                SplashActivity.this,
                MainActivity.class
        );

        startActivity(intent);

        finish();
    }
}