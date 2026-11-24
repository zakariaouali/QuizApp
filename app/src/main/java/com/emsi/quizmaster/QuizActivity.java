/*
 * Projet : QuizMaster
 * Fichier : QuizActivity.java
 * Description : Partie de quiz (écran temporaire, à compléter)
 * Responsable(s) :
 * - AGHAMRI Badreddine
 */
package com.emsi.quizmaster;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class QuizActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        // Toolbar avec la flèche retour vers l'accueil
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Afficher les données reçues de HomeActivity (pour vérifier putExtra)
        TextView textInfo = findViewById(R.id.textInfo);
        String pseudo = getIntent().getStringExtra(Keys.EXTRA_PSEUDO);
        String category = getIntent().getStringExtra(Keys.EXTRA_CATEGORY);
        String level = getIntent().getStringExtra(Keys.EXTRA_LEVEL);
        textInfo.setText(getString(R.string.coming_soon) + "\n\n" + pseudo + "\n" + category + " • " + level);
    }

    // Flèche retour de la Toolbar : revenir à l'écran précédent
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
