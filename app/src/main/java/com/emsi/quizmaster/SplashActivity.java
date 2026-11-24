/*
 * Projet : QuizMaster
 * Fichier : SplashActivity.java
 * Description : Écran de démarrage. Affiche le logo et le nom de l'application
 *               pendant quelques instants, puis ouvre l'écran d'accueil.
 * Responsable(s) :
 * - AIT AHMAD OUALI Zakaria
 */
package com.emsi.quizmaster;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    // Durée d'affichage de l'écran de démarrage (en millisecondes)
    private static final int SPLASH_DURATION = 1800;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Petite animation : le logo et le nom apparaissent en grandissant
        View content = findViewById(R.id.splashContent);
        content.setAlpha(0f);
        content.setScaleX(0.85f);
        content.setScaleY(0.85f);
        content.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(600).start();

        // Après SPLASH_DURATION, ouvrir l'accueil et fermer cet écran
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, HomeActivity.class));
            finish(); // le bouton retour ne reviendra pas sur cet écran
        }, SPLASH_DURATION);
    }
}
