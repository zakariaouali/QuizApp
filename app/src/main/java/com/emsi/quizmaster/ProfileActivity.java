/*
 * Projet : QuizMaster
 * Fichier : ProfileActivity.java
 * Description : Profil du joueur (avatar, pseudo, date de naissance, meilleur score,
 *               nombre de parties jouées, dernières parties). Le joueur peut modifier
 *               son pseudo, la couleur de son avatar et sa date de naissance.
 * Responsable(s) :
 * - Fatima Ezzahra Azeroual
 */
package com.emsi.quizmaster;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {

    private static final int MAX_RECENT_GAMES = 5;
    private static final String STATE_PSEUDO = "pseudo";
    private static final String STATE_BIRTH = "birthDate";
    private static final String STATE_AVATAR = "avatarColor";
    private static final String STATE_SAVED = "saved";

    public static final int[] AVATAR_COLORS = {
            R.color.primary,
            R.color.cat_histoire,
            R.color.cat_geographie,
            R.color.cat_sciences,
            R.color.cat_sport
    };

    private TextView textAvatar;
    private TextView textPseudo;
    private TextView textBirth;
    private TextView textBestScore;
    private TextView textGamesCount;
    private TextView textNoGames;
    private TextView textBirthField;
    private EditText editPseudo;
    private LinearLayout listRecentGames;
    private View[] colorChoices;

    private String pseudo;
    private long birthDate;
    private int avatarColor;
    private boolean saved = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        textAvatar = findViewById(R.id.textAvatar);
        textPseudo = findViewById(R.id.textPseudo);
        textBirth = findViewById(R.id.textBirth);
        textBestScore = findViewById(R.id.textBestScore);
        textGamesCount = findViewById(R.id.textGamesCount);
        textNoGames = findViewById(R.id.textNoGames);
        textBirthField = findViewById(R.id.textBirthField);
        editPseudo = findViewById(R.id.editPseudo);
        listRecentGames = findViewById(R.id.listRecentGames);
        Button btnSave = findViewById(R.id.btnSave);

        colorChoices = new View[]{
                findViewById(R.id.color0),
                findViewById(R.id.color1),
                findViewById(R.id.color2),
                findViewById(R.id.color3),
                findViewById(R.id.color4)
        };

        if (savedInstanceState == null) {
            pseudo = getIntent().getStringExtra(Keys.EXTRA_PSEUDO);
            if (pseudo == null) {
                pseudo = "";
            }
            pseudo = pseudo.trim();
            birthDate = ProfileStore.getBirthDate(this, pseudo);
            avatarColor = ProfileStore.getAvatarColor(this, pseudo);
            editPseudo.setText(pseudo);
        } else {
            pseudo = savedInstanceState.getString(STATE_PSEUDO, "");
            birthDate = savedInstanceState.getLong(STATE_BIRTH, ProfileStore.NO_DATE);
            avatarColor = savedInstanceState.getInt(STATE_AVATAR, 0);
            saved = savedInstanceState.getBoolean(STATE_SAVED, false);
            if (saved) {
                sendResult();
            }
        }

        for (int i = 0; i < colorChoices.length; i++) {
            int index = i;
            colorChoices[i].setOnClickListener(v -> selectAvatarColor(index));
        }

        editPseudo.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                updateAvatar();
            }
        });

        textBirthField.setOnClickListener(v -> showDatePicker());
        btnSave.setOnClickListener(v -> confirmSave());

        refreshHeader();
        refreshBirthField();
        updateAvatar();
        loadGames();
    }

    private void refreshHeader() {
        textPseudo.setText(pseudo.isEmpty() ? getString(R.string.profile_no_pseudo) : pseudo);

        long savedBirth = ProfileStore.getBirthDate(this, pseudo);
        if (savedBirth != ProfileStore.NO_DATE) {
            textBirth.setText(getString(R.string.profile_birth, formatDate(savedBirth)));
        } else {
            textBirth.setText(R.string.profile_birth_unknown);
        }
    }

    private void refreshBirthField() {
        textBirthField.setText(birthDate != ProfileStore.NO_DATE ? formatDate(birthDate) : "");
    }

    private void selectAvatarColor(int index) {
        avatarColor = index;
        updateAvatar();
    }

    private void updateAvatar() {
        String name = editPseudo.getText().toString().trim();
        textAvatar.setText(name.isEmpty()
                ? getString(R.string.avatar_empty)
                : name.substring(0, 1).toUpperCase());
        textAvatar.getBackground().mutate()
                .setTint(ContextCompat.getColor(this, AVATAR_COLORS[avatarColor]));

        for (int i = 0; i < colorChoices.length; i++) {
            colorChoices[i].setSelected(i == avatarColor);
        }
    }

    private void loadGames() {
        List<Score> games = new ArrayList<>();
        if (!pseudo.isEmpty()) {
            for (Score s : ScoreStore.getAll(this)) {
                if (s.getPseudo().equalsIgnoreCase(pseudo)) {
                    games.add(s);
                }
            }
        }
        Collections.sort(games, (a, b) -> Long.compare(b.getDate(), a.getDate()));

        int best = 0;
        for (Score s : games) {
            best = Math.max(best, s.getPoints());
        }
        textBestScore.setText(games.isEmpty()
                ? getString(R.string.profile_no_score)
                : getString(R.string.quiz_score, best));
        textGamesCount.setText(String.valueOf(games.size()));

        listRecentGames.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < games.size() && i < MAX_RECENT_GAMES; i++) {
            View row = inflater.inflate(R.layout.item_game, listRecentGames, false);
            bindGame(row, games.get(i));
            listRecentGames.addView(row);
        }
        textNoGames.setVisibility(games.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void bindGame(View row, Score score) {
        ImageView imgCategory = row.findViewById(R.id.imgCategory);
        TextView textGameMeta = row.findViewById(R.id.textGameMeta);
        TextView textGameDate = row.findViewById(R.id.textGameDate);
        TextView textGamePoints = row.findViewById(R.id.textGamePoints);

        String category = score.getCategory();
        int icon = R.drawable.ic_trophy;
        int color = R.color.primary;
        if (category.equals(getString(R.string.cat_histoire))) {
            icon = R.drawable.ic_histoire;
            color = R.color.cat_histoire;
        } else if (category.equals(getString(R.string.cat_geographie))) {
            icon = R.drawable.ic_geographie;
            color = R.color.cat_geographie;
        } else if (category.equals(getString(R.string.cat_sciences))) {
            icon = R.drawable.ic_sciences;
            color = R.color.cat_sciences;
        } else if (category.equals(getString(R.string.cat_sport))) {
            icon = R.drawable.ic_sport;
            color = R.color.cat_sport;
        }

        imgCategory.setImageResource(icon);
        imgCategory.getBackground().mutate().setTint(ContextCompat.getColor(this, color));
        textGameMeta.setText(getString(R.string.quiz_meta, category, score.getLevel()));
        textGameDate.setText(score.getDateText());
        textGamePoints.setText(getString(R.string.quiz_score, score.getPoints()));
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        if (birthDate != ProfileStore.NO_DATE) {
            calendar.setTimeInMillis(birthDate);
        } else {
            calendar.add(Calendar.YEAR, -20);
        }

        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
            Calendar picked = Calendar.getInstance();
            picked.clear();
            picked.set(year, month, day);
            birthDate = picked.getTimeInMillis();
            refreshBirthField();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    private void confirmSave() {
        String newPseudo = editPseudo.getText().toString().trim();

        if (newPseudo.isEmpty()) {
            editPseudo.setError(getString(R.string.error_pseudo));
            editPseudo.requestFocus();
            return;
        }

        if (!newPseudo.equalsIgnoreCase(pseudo) && ScoreStore.pseudoExists(this, newPseudo)) {
            editPseudo.setError(getString(R.string.profile_error_taken));
            editPseudo.requestFocus();
            return;
        }

        String birthText = birthDate != ProfileStore.NO_DATE
                ? formatDate(birthDate)
                : getString(R.string.profile_birth_none);

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.profile_save_title)
                .setMessage(getString(R.string.profile_save_message, newPseudo, birthText))
                .setPositiveButton(R.string.btn_save, (dialog, which) -> saveProfile(newPseudo))
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void saveProfile(String newPseudo) {
        if (!pseudo.isEmpty() && !newPseudo.equals(pseudo)) {
            ScoreStore.renamePlayer(this, pseudo, newPseudo);
        }
        ProfileStore.save(this, pseudo, newPseudo, birthDate, avatarColor);

        pseudo = newPseudo;
        saved = true;
        sendResult();

        refreshHeader();
        loadGames();
        Toast.makeText(this, R.string.profile_saved, Toast.LENGTH_SHORT).show();
    }

    private void sendResult() {
        Intent data = new Intent();
        data.putExtra(Keys.EXTRA_PSEUDO, pseudo);
        setResult(RESULT_OK, data);
    }

    private String formatDate(long time) {
        return new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(new Date(time));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_PSEUDO, pseudo);
        outState.putLong(STATE_BIRTH, birthDate);
        outState.putInt(STATE_AVATAR, avatarColor);
        outState.putBoolean(STATE_SAVED, saved);
    }
}
