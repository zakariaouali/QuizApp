/*
 * Projet : QuizMaster
 * Fichier : ScoreStore.java
 * Description : Sauvegarde des scores dans SharedPreferences (format JSON).
 *               Les scores restent disponibles même après la fermeture de l'application.
 * Responsable(s) :
 * - AGHAMRI Badreddine
 */
package com.emsi.quizmaster;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ScoreStore {

    private static final String PREFS = "quizmaster_scores";
    private static final String KEY_SCORES = "scores";
    private static final String KEY_SEEDED = "seeded";

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Retourne tous les scores enregistrés (non triés). */
    public static synchronized List<Score> getAll(Context context) {
        ensureSeeded(context);
        return load(context);
    }

    /** Ajoute le score d'une partie terminée et retourne l'objet créé. */
    public static synchronized Score add(Context context, String pseudo, String category,
                                         String level, int points) {
        ensureSeeded(context);
        List<Score> list = load(context);

        long nextId = 1;
        for (Score s : list) {
            nextId = Math.max(nextId, s.getId() + 1);
        }
        Score score = new Score(nextId, pseudo, category, level, points, System.currentTimeMillis());
        list.add(score);
        save(context, list);
        return score;
    }

    public static synchronized boolean pseudoExists(Context context, String pseudo) {
        ensureSeeded(context);
        for (Score s : load(context)) {
            if (s.getPseudo().equalsIgnoreCase(pseudo)) {
                return true;
            }
        }
        return false;
    }

    public static synchronized void renamePlayer(Context context, String oldPseudo, String newPseudo) {
        ensureSeeded(context);
        List<Score> list = load(context);
        List<Score> renamed = new ArrayList<>();
        for (Score s : list) {
            if (s.getPseudo().equalsIgnoreCase(oldPseudo)) {
                renamed.add(new Score(s.getId(), newPseudo, s.getCategory(), s.getLevel(),
                        s.getPoints(), s.getDate()));
            } else {
                renamed.add(s);
            }
        }
        save(context, renamed);
    }

    // ---------- Lecture / écriture JSON ----------

    private static List<Score> load(Context context) {
        List<Score> list = new ArrayList<>();
        String json = prefs(context).getString(KEY_SCORES, "[]");
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.getJSONObject(i);
                list.add(new Score(
                        o.getLong("id"),
                        o.getString("pseudo"),
                        o.getString("category"),
                        o.getString("level"),
                        o.getInt("points"),
                        o.getLong("date")));
            }
        } catch (JSONException e) {
            // Données illisibles : on repart d'une liste vide
            list.clear();
        }
        return list;
    }

    private static void save(Context context, List<Score> list) {
        JSONArray array = new JSONArray();
        try {
            for (Score s : list) {
                JSONObject o = new JSONObject();
                o.put("id", s.getId());
                o.put("pseudo", s.getPseudo());
                o.put("category", s.getCategory());
                o.put("level", s.getLevel());
                o.put("points", s.getPoints());
                o.put("date", s.getDate());
                array.put(o);
            }
        } catch (JSONException e) {
            return;
        }
        prefs(context).edit().putString(KEY_SCORES, array.toString()).apply();
    }

    // ---------- Données de démonstration (une seule fois, au premier lancement) ----------

    private static void ensureSeeded(Context context) {
        SharedPreferences prefs = prefs(context);
        if (prefs.getBoolean(KEY_SEEDED, false)) {
            return;
        }

        String histoire = context.getString(R.string.cat_histoire);
        String geographie = context.getString(R.string.cat_geographie);
        String sciences = context.getString(R.string.cat_sciences);
        String sport = context.getString(R.string.cat_sport);
        String easy = context.getString(R.string.level_easy);
        String medium = context.getString(R.string.level_medium);
        String hard = context.getString(R.string.level_hard);

        long now = System.currentTimeMillis();
        long day = 24L * 60 * 60 * 1000;

        List<Score> seeds = new ArrayList<>();
        seeds.add(new Score(1, "Yassine", histoire, medium, 80, now - 6 * day));
        seeds.add(new Score(2, "Salma", geographie, easy, 100, now - 5 * day));
        seeds.add(new Score(3, "Omar", sciences, hard, 60, now - 4 * day));
        seeds.add(new Score(4, "Imane", sport, medium, 80, now - 3 * day));
        seeds.add(new Score(5, "Hamza", histoire, easy, 100, now - 2 * day));
        seeds.add(new Score(6, "Khadija", sciences, medium, 40, now - 2 * day));
        seeds.add(new Score(7, "Anas", geographie, hard, 60, now - day));
        seeds.add(new Score(8, "Meryem", sport, easy, 80, now - day));

        save(context, seeds);
        prefs.edit().putBoolean(KEY_SEEDED, true).apply();
    }
}
