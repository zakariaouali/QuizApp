/*
 * Projet : QuizMaster
 * Fichier : HomeActivity.java
 * Description : Interface d'accueil. Le joueur saisit son pseudo, choisit une catégorie
 *               et un niveau, puis lance la partie (bouton « Commencer la partie »). Le menu d'options donne accès au
 *               classement, au profil et à la rubrique « À propos ».
 * Responsable(s) :
 * - AIT AHMAD OUALI Zakaria
 */
package com.emsi.quizmaster;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class HomeActivity extends AppCompatActivity {

    // Composants de l'interface
    private EditText editPseudo;
    private RadioGroup radioLevel;
    private MaterialCardView[] categoryCards;

    // Catégorie choisie par le joueur (null tant qu'il n'a rien choisi)
    private String selectedCategory = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // 1. La Toolbar devient la barre d'action (affiche le titre et le menu)
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // 2. Récupérer les composants
        editPseudo = findViewById(R.id.editPseudo);
        radioLevel = findViewById(R.id.radioLevel);
        Button btnPlay = findViewById(R.id.btnPlay);

        MaterialCardView cardHistoire = findViewById(R.id.cardHistoire);
        MaterialCardView cardGeographie = findViewById(R.id.cardGeographie);
        MaterialCardView cardSciences = findViewById(R.id.cardSciences);
        MaterialCardView cardSport = findViewById(R.id.cardSport);
        categoryCards = new MaterialCardView[]{cardHistoire, cardGeographie, cardSciences, cardSport};

        // 3. Clic sur une carte = choisir la catégorie
        cardHistoire.setOnClickListener(v -> selectCategory(cardHistoire, R.string.cat_histoire));
        cardGeographie.setOnClickListener(v -> selectCategory(cardGeographie, R.string.cat_geographie));
        cardSciences.setOnClickListener(v -> selectCategory(cardSciences, R.string.cat_sciences));
        cardSport.setOnClickListener(v -> selectCategory(cardSport, R.string.cat_sport));

        // 4. Clic sur « Jouer »
        btnPlay.setOnClickListener(v -> startGame());

        // 5. Bouton retour du téléphone : demander confirmation avant de quitter
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                showQuitDialog();
            }
        });
    }

    /**
     * Coche la carte choisie et décoche les autres.
     * L'apparence (bordure noire + coche) est définie dans le style CategoryCard.
     */
    private void selectCategory(MaterialCardView selectedCard, int categoryNameRes) {
        selectedCategory = getString(categoryNameRes);

        for (MaterialCardView card : categoryCards) {
            card.setChecked(card == selectedCard);
        }
    }

    /**
     * Vérifie les choix du joueur puis ouvre l'écran de quiz.
     */
    private void startGame() {
        String pseudo = editPseudo.getText().toString().trim();

        // Vérification 1 : le pseudo ne doit pas être vide
        if (pseudo.isEmpty()) {
            editPseudo.setError(getString(R.string.error_pseudo));
            editPseudo.requestFocus();
            return;
        }

        // Vérification 2 : une catégorie doit être choisie
        if (selectedCategory == null) {
            Toast.makeText(this, R.string.error_category, Toast.LENGTH_SHORT).show();
            return;
        }

        // Lire le niveau coché dans le RadioGroup
        RadioButton checkedLevel = findViewById(radioLevel.getCheckedRadioButtonId());
        String level = checkedLevel.getText().toString();

        // Ouvrir QuizActivity en lui envoyant les 3 données
        Intent intent = new Intent(this, QuizActivity.class);
        intent.putExtra(Keys.EXTRA_PSEUDO, pseudo);
        intent.putExtra(Keys.EXTRA_CATEGORY, selectedCategory);
        intent.putExtra(Keys.EXTRA_LEVEL, level);
        startActivity(intent);
    }

    // ===================== Menu d'options =====================

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_leaderboard) {
            startActivity(new Intent(this, LeaderboardActivity.class));
            return true;
        } else if (id == R.id.action_profile) {
            Intent intent = new Intent(this, ProfileActivity.class);
            intent.putExtra(Keys.EXTRA_PSEUDO, editPseudo.getText().toString().trim());
            startActivity(intent);
            return true;
        } else if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ===================== Boîtes de dialogue =====================

    private void showAboutDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.about_title)
                .setMessage(R.string.about_message)
                .setPositiveButton(R.string.btn_ok, null)
                .show();
    }

    private void showQuitDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.quit_title)
                .setMessage(R.string.quit_message)
                .setPositiveButton(R.string.btn_quit, (dialog, which) -> finish())
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }
}
