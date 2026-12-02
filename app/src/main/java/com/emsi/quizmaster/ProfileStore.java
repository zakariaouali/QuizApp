/*
 * Projet : QuizMaster
 * Fichier : ProfileStore.java
 * Description : Sauvegarde des profils des joueurs dans SharedPreferences
 *               (date de naissance et couleur de l'avatar, par pseudo).
 * Responsable(s) :
 * - Fatima Ezzahra Azeroual
 */
package com.emsi.quizmaster;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Locale;

public class ProfileStore {

    public static final long NO_DATE = -1;

    private static final String PREFS = "quizmaster_profiles";
    private static final String KEY_BIRTH = "birth_";
    private static final String KEY_AVATAR = "avatar_";

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static String key(String pseudo) {
        return pseudo.trim().toLowerCase(Locale.FRANCE);
    }

    public static long getBirthDate(Context context, String pseudo) {
        if (pseudo.isEmpty()) {
            return NO_DATE;
        }
        return prefs(context).getLong(KEY_BIRTH + key(pseudo), NO_DATE);
    }

    public static int getAvatarColor(Context context, String pseudo) {
        if (pseudo.isEmpty()) {
            return 0;
        }
        int index = prefs(context).getInt(KEY_AVATAR + key(pseudo), 0);
        return index >= 0 && index < ProfileActivity.AVATAR_COLORS.length ? index : 0;
    }

    public static void save(Context context, String oldPseudo, String newPseudo,
                            long birthDate, int avatarColor) {
        SharedPreferences.Editor editor = prefs(context).edit();

        if (!oldPseudo.isEmpty() && !key(oldPseudo).equals(key(newPseudo))) {
            editor.remove(KEY_BIRTH + key(oldPseudo));
            editor.remove(KEY_AVATAR + key(oldPseudo));
        }

        String newKey = key(newPseudo);
        if (birthDate != NO_DATE) {
            editor.putLong(KEY_BIRTH + newKey, birthDate);
        } else {
            editor.remove(KEY_BIRTH + newKey);
        }
        editor.putInt(KEY_AVATAR + newKey, avatarColor);
        editor.apply();
    }
}
