/*
 * Projet : QuizMaster
 * Fichier : ProfileActivity.java
 * Description : Profil du joueur (écran temporaire, à compléter)
 * Responsable(s) :
 * - EL AZIZ Amira
 */
package com.emsi.quizmaster;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Toolbar avec la flèche retour vers l'accueil
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Afficher les données reçues de HomeActivity (pour vérifier putExtra)
        TextView textInfo = findViewById(R.id.textInfo);
        String pseudo = getIntent().getStringExtra(Keys.EXTRA_PSEUDO);
        textInfo.setText(getString(R.string.coming_soon) + "\n\n" + pseudo);
    }

    // Flèche retour de la Toolbar : revenir à l'écran précédent
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
