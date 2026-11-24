/*
 * Projet : QuizMaster
 * Fichier : LeaderboardActivity.java
 * Description : Classement des joueurs (écran temporaire, à compléter)
 * Responsable(s) :
 * - AZEROUAL Fatima Ezzahra
 */
package com.emsi.quizmaster;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class LeaderboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        // Toolbar avec la flèche retour vers l'accueil
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Afficher les données reçues de HomeActivity (pour vérifier putExtra)
        TextView textInfo = findViewById(R.id.textInfo);
        textInfo.setText(R.string.coming_soon);
    }

    // Flèche retour de la Toolbar : revenir à l'écran précédent
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
