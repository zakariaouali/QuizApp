/*
 * Projet : QuizMaster
 * Fichier : LeaderboardActivity.java
 * Description : Classement des joueurs (ListView trié par score, filtres catégorie / niveau,
 *               détail d'un résultat, accès au profil). Le score de la partie qui vient de
 *               se terminer est ajouté automatiquement à la liste.
 * Responsable(s) :
 * - AGHAMRI Badreddine
 */
package com.emsi.quizmaster;

import android.content.Intent;
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LeaderboardActivity extends AppCompatActivity {

    private static final String STATE_NEW_ID = "newScoreId";

    // Tous les scores (triés) et ceux qui passent les filtres (affichés dans le ListView)
    private final List<Score> allScores = new ArrayList<>();
    private final List<Score> shownScores = new ArrayList<>();

    private ScoreAdapter adapter;
    private ListView listScores;
    private Spinner spinnerCategory;
    private Spinner spinnerLevel;
    private TextView textCount;

    private String[] categories;
    private String[] levels;

    // Score que le joueur vient d'obtenir (-1 si on arrive depuis l'accueil)
    private long newScoreId = ScoreAdapter.NO_HIGHLIGHT;
    private boolean scrollToNew = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        // Toolbar avec la flèche retour
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        listScores = findViewById(R.id.listScores);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerLevel = findViewById(R.id.spinnerLevel);
        textCount = findViewById(R.id.textCount);
        Button btnHome = findViewById(R.id.btnHome);

        // 1. Ajouter le nouveau score (une seule fois : pas après une rotation de l'écran)
        if (savedInstanceState == null) {
            addNewScoreFromIntent();
        } else {
            newScoreId = savedInstanceState.getLong(STATE_NEW_ID, ScoreAdapter.NO_HIGHLIGHT);
        }

        // 2. Charger et trier les scores
        loadScores();

        // 3. Liste + filtres
        adapter = new ScoreAdapter(this, shownScores);
        adapter.setHighlightId(newScoreId);
        listScores.setAdapter(adapter);
        listScores.setEmptyView(findViewById(R.id.textEmpty));
        setupSpinners();
        applyFilters();

        // 4. Appui sur un joueur : menu contextuel (détail / profil)
        listScores.setOnItemClickListener((parent, view, position, id) ->
                showPlayerMenu(view, shownScores.get(position)));

        // 5. Bouton « Accueil »
        btnHome.setOnClickListener(v -> goHome());
    }

    // ===================== Données =====================

    /** Lit les extras envoyés par QuizActivity et enregistre le nouveau score. */
    private void addNewScoreFromIntent() {
        Intent intent = getIntent();
        if (!intent.hasExtra(Keys.EXTRA_SCORE)) {
            return; // arrivée depuis le menu de l'accueil : rien à ajouter
        }
        String pseudo = intent.getStringExtra(Keys.EXTRA_PSEUDO);
        String category = intent.getStringExtra(Keys.EXTRA_CATEGORY);
        String level = intent.getStringExtra(Keys.EXTRA_LEVEL);
        int points = intent.getIntExtra(Keys.EXTRA_SCORE, 0);
        if (pseudo == null || category == null || level == null) {
            return;
        }

        Score added = ScoreStore.add(this, pseudo, category, level, points);
        newScoreId = added.getId();
        scrollToNew = true;
        Toast.makeText(this, R.string.new_score_added, Toast.LENGTH_SHORT).show();
    }

    /** Charge les scores sauvegardés et les trie : meilleur score d'abord (égalité : le plus ancien). */
    private void loadScores() {
        allScores.clear();
        allScores.addAll(ScoreStore.getAll(this));
        Collections.sort(allScores, (a, b) -> {
            if (a.getPoints() != b.getPoints()) {
                return Integer.compare(b.getPoints(), a.getPoints());
            }
            return Long.compare(a.getDate(), b.getDate());
        });
    }

    // ===================== Filtres =====================

    private void setupSpinners() {
        categories = new String[]{
                getString(R.string.filter_all_categories),
                getString(R.string.cat_histoire),
                getString(R.string.cat_geographie),
                getString(R.string.cat_sciences),
                getString(R.string.cat_sport)
        };
        levels = new String[]{
                getString(R.string.filter_all_levels),
                getString(R.string.level_easy),
                getString(R.string.level_medium),
                getString(R.string.level_hard)
        };

        ArrayAdapter<String> categoryAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        ArrayAdapter<String> levelAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, levels);
        levelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLevel.setAdapter(levelAdapter);

        AdapterView.OnItemSelectedListener listener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                applyFilters();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        };
        spinnerCategory.setOnItemSelectedListener(listener);
        spinnerLevel.setOnItemSelectedListener(listener);
    }

    /** Reconstruit la liste affichée selon la catégorie et le niveau choisis, puis actualise l'écran. */
    private void applyFilters() {
        int categoryPos = spinnerCategory.getSelectedItemPosition();
        int levelPos = spinnerLevel.getSelectedItemPosition();
        // Position 0 = « Toutes / Tous » : pas de filtre
        String category = categoryPos > 0 ? categories[categoryPos] : null;
        String level = levelPos > 0 ? levels[levelPos] : null;

        shownScores.clear();
        for (Score s : allScores) {
            if (category != null && !category.equals(s.getCategory())) {
                continue;
            }
            if (level != null && !level.equals(s.getLevel())) {
                continue;
            }
            shownScores.add(s);
        }
        adapter.notifyDataSetChanged();

        int n = shownScores.size();
        textCount.setText(getResources().getQuantityString(R.plurals.leaderboard_count, n, n));

        // Faire défiler jusqu'au nouveau score (seulement à l'ouverture)
        if (scrollToNew) {
            scrollToNew = false;
            for (int i = 0; i < n; i++) {
                if (shownScores.get(i).getId() == newScoreId) {
                    int index = i;
                    listScores.post(() -> listScores.setSelection(index));
                    break;
                }
            }
        }
    }

    // ===================== Appui sur un joueur =====================

    private void showPlayerMenu(android.view.View anchor, Score score) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenuInflater().inflate(R.menu.menu_leaderboard_item, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_details) {
                showDetails(score);
                return true;
            } else if (id == R.id.action_view_profile) {
                openProfile(score);
                return true;
            }
            return false;
        });
        popup.show();
    }

    /** Détail du résultat : score, catégorie, niveau, date. */
    private void showDetails(Score score) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(score.getPseudo())
                .setMessage(getString(R.string.detail_message,
                        score.getPoints(), score.getCategory(), score.getLevel(), score.getDateText()))
                .setPositiveButton(R.string.btn_ok, null)
                .show();
    }

    private void openProfile(Score score) {
        Intent intent = new Intent(this, ProfileActivity.class);
        intent.putExtra(Keys.EXTRA_PSEUDO, score.getPseudo());
        intent.putExtra(Keys.EXTRA_SCORE, score.getPoints());
        startActivity(intent);
    }

    // ===================== Navigation =====================

    private void goHome() {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        loadScores();
        applyFilters();
    }

    // Flèche retour de la Toolbar
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(STATE_NEW_ID, newScoreId);
    }
}
