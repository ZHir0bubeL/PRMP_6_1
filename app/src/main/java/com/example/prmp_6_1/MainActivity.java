package com.example.prmp_6_1;

import android.animation.ObjectAnimator;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;

public class MainActivity extends AppCompatActivity {

    private MediaPlayer mediaPlayer;
    private WebView webView;
    private String CHANNEL_ID = "baking_channel";
    private boolean isMusicReady = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);
        }

        createNotificationChannel();

        Button btnWeb = findViewById(R.id.btnWeb);
        Button btnMusic = findViewById(R.id.btnMusic);
        Button btnAnim = findViewById(R.id.btnAnim);
        Button btnNotify = findViewById(R.id.btnNotify);
        Button btnDelayedNotify = findViewById(R.id.btnDelayedNotify);
        ImageView imgCake = findViewById(R.id.imgCake);
        webView = findViewById(R.id.webView);

        webView.getSettings().setJavaScriptEnabled(true);
        webView.setWebViewClient(new WebViewClient());

        mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3");
            mediaPlayer.prepareAsync();
            mediaPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override
                public void onPrepared(MediaPlayer mp) {
                    isMusicReady = true; // Песня скачалась, можно играть
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Кнопка 1: Открыть рецепты
        btnWeb.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                webView.loadUrl("https://eda.ru/");
            }
        });

        // Кнопка 2: Музыка
        btnMusic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isMusicReady) {
                    if (!mediaPlayer.isPlaying()) {
                        mediaPlayer.start();
                    } else {
                        mediaPlayer.pause();
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Музыка еще загружается, подождите пару секунд...", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Кнопка 3: Крутить пирог
        btnAnim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ObjectAnimator rotateAnim = ObjectAnimator.ofFloat(imgCake, "rotation", 0f, 360f);
                rotateAnim.setDuration(5000);
                rotateAnim.start();
            }
        });

        // Кнопка 4: Обычное уведомление
        btnNotify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NotificationCompat.Builder builder = new NotificationCompat.Builder(MainActivity.this, CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.star_on)
                        .setContentTitle("Новый рецепт!")
                        .setContentText("Мы добавили рецепт вишневого пирога.")
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT);

                NotificationManager manager = getSystemService(NotificationManager.class);
                if (manager != null) {
                    manager.notify(1, builder.build());
                }
            }
        });

        // Кнопка 5: Отложенное уведомление
        btnDelayedNotify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                scheduleNotification(10000);
                Toast.makeText(MainActivity.this, "Ждите 10 секунд...", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Baking Channel", NotificationManager.IMPORTANCE_DEFAULT);
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private void scheduleNotification(long delay) {
        Intent intent = new Intent(this, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        long time = System.currentTimeMillis() + delay;

        if (alarmManager != null) {
            // Используем .set вместо .setExact, чтобы Android не блокировал приложение
            alarmManager.set(AlarmManager.RTC_WAKEUP, time, pendingIntent);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}