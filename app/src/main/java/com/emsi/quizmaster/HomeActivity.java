/*
 * Projet : QuizMaster
 * Fichier : HomeActivity.java
 * Description : Interface d'accueil. Le joueur saisit son pseudo, choisit une catégorie
 *               et un niveau, puis lance la partie (bouton « C'est parti ! »).
 *               Le menu d'options donne accès au classement, au profil et à « À propos ».
 * Responsable(s) :
 * - AIT AHMAD OUALI Zakaria
 */
package com.emsi.quizmaster;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class HomeActivity extends AppCompatActivity {

    // Composants de l'interface
    private EditText editPseudo;
    private TextView textAvatar;
    private RadioGroup radioLevel;
    private View[] categoryTiles;

    // Catégorie choisie par le joueur (null tant qu'il n'a rien choisi)
    private String selectedCategory = null;

    private final ActivityResultLauncher<Intent> profileLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String newPseudo = result.getData().getStringExtra(Keys.EXTRA_PSEUDO);
                    if (newPseudo != null) {
                        editPseudo.setText(newPseudo);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // 1. La Toolbar devient la barre d'action (affiche le logo et le menu)
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false); // le logo remplace le titre

        // 2. Récupérer les composants
        editPseudo = findViewById(R.id.editPseudo);
        textAvatar = findViewById(R.id.textAvatar);
        radioLevel = findViewById(R.id.radioLevel);
        Button btnPlay = findViewById(R.id.btnPlay);

        View tileHistoire = findViewById(R.id.tileHistoire);
        View tileGeographie = findViewById(R.id.tileGeographie);
        View tileSciences = findViewById(R.id.tileSciences);
        View tileSport = findViewById(R.id.tileSport);
        categoryTiles = new View[]{tileHistoire, tileGeographie, tileSciences, tileSport};

        // 3. Clic sur une tuile = choisir la catégorie
        tileHistoire.setOnClickListener(v -> selectCategory(tileHistoire, R.string.cat_histoire));
        tileGeographie.setOnClickListener(v -> selectCategory(tileGeographie, R.string.cat_geographie));
        tileSciences.setOnClickListener(v -> selectCategory(tileSciences, R.string.cat_sciences));
        tileSport.setOnClickListener(v -> selectCategory(tileSport, R.string.cat_sport));

        // 4. L'avatar affiche la première lettre du pseudo pendant la saisie
        editPseudo.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                updateAvatar(s.toString().trim());
            }
        });

        // 5. Clic sur « C'est parti ! »
        btnPlay.setOnClickListener(v -> startGame());

        // 6. Bouton retour du téléphone : demander confirmation avant de quitter
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                showQuitDialog();
            }
        });
    }

    /**
     * Sélectionne la tuile choisie et désélectionne les autres.
     * L'apparence (contour noir + coche) est définie dans les fichiers drawable bg_tile_*.xml.
     */
    private void selectCategory(View selectedTile, int categoryNameRes) {
        selectedCategory = getString(categoryNameRes);

        for (View tile : categoryTiles) {
            tile.setSelected(tile == selectedTile);
        }
    }

    /**
     * Affiche la première lettre du pseudo dans l'avatar (ou « ? » si le pseudo est vide).
     */
    private void updateAvatar(String pseudo) {
        if (pseudo.isEmpty()) {
            textAvatar.setText(R.string.avatar_empty);
        } else {
            textAvatar.setText(pseudo.substring(0, 1).toUpperCase());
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
            profileLauncher.launch(intent);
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
                .setIcon(R.drawable.logo)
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
