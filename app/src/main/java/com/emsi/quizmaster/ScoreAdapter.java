/*
 * Projet : QuizMaster
 * Fichier : ScoreAdapter.java
 * Description : Adaptateur du ListView du classement (une ligne = un score)
 * Responsable(s) :
 * - AGHAMRI Badreddine
 */
package com.emsi.quizmaster;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import java.util.List;

public class ScoreAdapter extends BaseAdapter {

    public static final long NO_HIGHLIGHT = -1;

    private final Context context;
    private final List<Score> scores;
    private final LayoutInflater inflater;
    // Score à mettre en valeur (celui que le joueur vient d'obtenir)
    private long highlightId = NO_HIGHLIGHT;

    public ScoreAdapter(Context context, List<Score> scores) {
        this.context = context;
        this.scores = scores;
        this.inflater = LayoutInflater.from(context);
    }

    public void setHighlightId(long highlightId) {
        this.highlightId = highlightId;
    }

    @Override
    public int getCount() {
        return scores.size();
    }

    @Override
    public Score getItem(int position) {
        return scores.get(position);
    }

    @Override
    public long getItemId(int position) {
        return scores.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder h;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_score, parent, false);
            h = new ViewHolder();
            h.rowCard = convertView.findViewById(R.id.rowCard);
            h.textRank = convertView.findViewById(R.id.textRank);
            h.textAvatar = convertView.findViewById(R.id.textAvatar);
            h.textPseudo = convertView.findViewById(R.id.textPseudo);
            h.textMeta = convertView.findViewById(R.id.textMeta);
            h.textPoints = convertView.findViewById(R.id.textPoints);
            h.textDate = convertView.findViewById(R.id.textDate);
            convertView.setTag(h);
        } else {
            h = (ViewHolder) convertView.getTag();
        }

        Score score = scores.get(position);

        // Rang : or, argent, bronze pour le podium, gris ensuite
        h.textRank.setText(String.valueOf(position + 1));
        Drawable rankBg = h.textRank.getBackground().mutate();
        if (position < 3) {
            int[] podium = {R.color.rank_gold, R.color.rank_silver, R.color.rank_bronze};
            rankBg.setTint(ContextCompat.getColor(context, podium[position]));
            h.textRank.setTextColor(ContextCompat.getColor(context, R.color.white));
        } else {
            rankBg.setTintList(null);
            h.textRank.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
        }

        String pseudo = score.getPseudo();
        h.textAvatar.setText(pseudo.isEmpty() ? "?" : pseudo.substring(0, 1).toUpperCase());
        h.textPseudo.setText(pseudo);
        h.textMeta.setText(context.getString(R.string.quiz_meta, score.getCategory(), score.getLevel()));
        h.textPoints.setText(context.getString(R.string.quiz_score, score.getPoints()));
        h.textDate.setText(score.getShortDateText());

        h.rowCard.setBackgroundResource(score.getId() == highlightId
                ? R.drawable.bg_row_highlight
                : R.drawable.bg_row);

        return convertView;
    }

    private static class ViewHolder {
        View rowCard;
        TextView textRank;
        TextView textAvatar;
        TextView textPseudo;
        TextView textMeta;
        TextView textPoints;
        TextView textDate;
    }
}
