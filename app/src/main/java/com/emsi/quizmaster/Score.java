/*
 * Projet : QuizMaster
 * Fichier : Score.java
 * Description : Modèle d'un résultat de partie (une ligne du classement)
 * Responsable(s) :
 * - AGHAMRI Badreddine
 */
package com.emsi.quizmaster;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Score {

    private final long id;
    private final String pseudo;
    private final String category;
    private final String level;
    private final int points;
    private final long date;

    public Score(long id, String pseudo, String category, String level, int points, long date) {
        this.id = id;
        this.pseudo = pseudo;
        this.category = category;
        this.level = level;
        this.points = points;
        this.date = date;
    }

    public long getId() { return id; }
    public String getPseudo() { return pseudo; }
    public String getCategory() { return category; }
    public String getLevel() { return level; }
    public int getPoints() { return points; }
    public long getDate() { return date; }

    // Date complète : 25/11/2026 15:47
    public String getDateText() {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(new Date(date));
    }

    // Date courte : 25/11/2026
    public String getShortDateText() {
        return new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(new Date(date));
    }
}
