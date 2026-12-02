/*
 * Projet : QuizMaster
 * Fichier : QuestionBank.java
 * Description : Liste des questions par catégorie et par niveau
 * Responsable(s) :
 * - Fatima Ezzahra Azeroual
 */
package com.emsi.quizmaster;

import android.content.Context;

import java.util.ArrayList;
import java.util.List;

public class QuestionBank {

    public static long getDuration(Context context, String level) {
        if (context.getString(R.string.level_hard).equals(level)) {
            return 10000;
        } else if (context.getString(R.string.level_medium).equals(level)) {
            return 15000;
        }
        return 20000;
    }

    public static List<Question> getQuestions(Context context, String category, String level) {
        int levelIndex = 0;
        if (context.getString(R.string.level_medium).equals(level)) {
            levelIndex = 1;
        } else if (context.getString(R.string.level_hard).equals(level)) {
            levelIndex = 2;
        }

        if (context.getString(R.string.cat_geographie).equals(category)) {
            return geographie(levelIndex);
        } else if (context.getString(R.string.cat_sciences).equals(category)) {
            return sciences(levelIndex);
        } else if (context.getString(R.string.cat_sport).equals(category)) {
            return sport(levelIndex);
        }
        return histoire(levelIndex);
    }

    private static Question q(String text, int correct, String a, String b, String c, String d) {
        return new Question(text, new String[]{a, b, c, d}, correct);
    }

    private static List<Question> histoire(int level) {
        List<Question> list = new ArrayList<>();
        if (level == 0) {
            list.add(q("Qui a été le premier président des États-Unis ?", 1,
                    "Abraham Lincoln", "George Washington", "Thomas Jefferson", "John Adams"));
            list.add(q("En quelle année a commencé la Première Guerre mondiale ?", 0,
                    "1914", "1918", "1939", "1905"));
            list.add(q("Quelle civilisation a construit les pyramides de Gizeh ?", 2,
                    "Les Romains", "Les Grecs", "Les Égyptiens", "Les Mayas"));
            list.add(q("Qui a atteint l'Amérique en 1492 ?", 3,
                    "Vasco de Gama", "Magellan", "Marco Polo", "Christophe Colomb"));
            list.add(q("En quelle année le Maroc a-t-il obtenu son indépendance ?", 1,
                    "1962", "1956", "1945", "1970"));
        } else if (level == 1) {
            list.add(q("Quel empereur français a été exilé à Sainte-Hélène ?", 2,
                    "Louis XIV", "Charlemagne", "Napoléon Ier", "Napoléon III"));
            list.add(q("En quelle année est tombé le mur de Berlin ?", 0,
                    "1989", "1991", "1985", "1979"));
            list.add(q("Quelle dynastie règne au Maroc depuis le XVIIe siècle ?", 3,
                    "Saadienne", "Mérinide", "Almohade", "Alaouite"));
            list.add(q("Quelle ville était la capitale de l'Empire byzantin ?", 1,
                    "Rome", "Constantinople", "Athènes", "Alexandrie"));
            list.add(q("Qui a été le premier homme à marcher sur la Lune ?", 0,
                    "Neil Armstrong", "Buzz Aldrin", "Youri Gagarine", "Michael Collins"));
        } else {
            list.add(q("En quelle année a eu lieu la bataille des Trois Rois ?", 2,
                    "1492", "1610", "1578", "1544"));
            list.add(q("Quel traité a mis fin à la Première Guerre mondiale avec l'Allemagne ?", 1,
                    "Traité de Westphalie", "Traité de Versailles", "Traité d'Utrecht", "Traité de Vienne"));
            list.add(q("Quel pharaon a fait construire la plus grande pyramide de Gizeh ?", 3,
                    "Ramsès II", "Toutânkhamon", "Akhenaton", "Khéops"));
            list.add(q("Qui est le principal auteur de la Déclaration d'indépendance des États-Unis ?", 0,
                    "Thomas Jefferson", "Benjamin Franklin", "George Washington", "John Adams"));
            list.add(q("En quelle année Constantinople a-t-elle été prise par les Ottomans ?", 2,
                    "1492", "1204", "1453", "1517"));
        }
        return list;
    }

    private static List<Question> geographie(int level) {
        List<Question> list = new ArrayList<>();
        if (level == 0) {
            list.add(q("Quelle est la capitale du Maroc ?", 2,
                    "Casablanca", "Marrakech", "Rabat", "Fès"));
            list.add(q("Quel est le plus grand océan du monde ?", 0,
                    "Pacifique", "Atlantique", "Indien", "Arctique"));
            list.add(q("Sur quel continent se trouve l'Égypte ?", 1,
                    "Asie", "Afrique", "Europe", "Océanie"));
            list.add(q("Quelle est la capitale de la France ?", 3,
                    "Lyon", "Marseille", "Bordeaux", "Paris"));
            list.add(q("Quel est le plus long fleuve d'Afrique ?", 0,
                    "Le Nil", "Le Congo", "Le Niger", "Le Zambèze"));
        } else if (level == 1) {
            list.add(q("Quelle est la capitale du Canada ?", 3,
                    "Toronto", "Montréal", "Vancouver", "Ottawa"));
            list.add(q("Quel est le plus haut sommet du Maroc ?", 0,
                    "Le Toubkal", "Le Mgoun", "Le Jbel Ayachi", "Le Bou Naceur"));
            list.add(q("Quel est le plus grand désert chaud du monde ?", 2,
                    "Le Gobi", "Le Kalahari", "Le Sahara", "L'Atacama"));
            list.add(q("Quel détroit sépare le Maroc de l'Espagne ?", 1,
                    "Le Bosphore", "Gibraltar", "Ormuz", "Magellan"));
            list.add(q("Dans quel pays se trouve la ville de Kyoto ?", 2,
                    "Chine", "Corée du Sud", "Japon", "Vietnam"));
        } else {
            list.add(q("Quelle est la capitale de l'Australie ?", 1,
                    "Sydney", "Canberra", "Melbourne", "Perth"));
            list.add(q("Quel est le plus petit pays du monde ?", 3,
                    "Monaco", "Malte", "Saint-Marin", "Le Vatican"));
            list.add(q("Quel est le lac le plus profond du monde ?", 0,
                    "Le Baïkal", "Le Tanganyika", "Le Victoria", "Le lac Supérieur"));
            list.add(q("Quelle est la capitale du Kazakhstan ?", 2,
                    "Almaty", "Bichkek", "Astana", "Tachkent"));
            list.add(q("Quel fleuve traverse la ville de Bagdad ?", 1,
                    "L'Euphrate", "Le Tigre", "Le Nil", "Le Jourdain"));
        }
        return list;
    }

    private static List<Question> sciences(int level) {
        List<Question> list = new ArrayList<>();
        if (level == 0) {
            list.add(q("Quelle planète est la plus proche du Soleil ?", 0,
                    "Mercure", "Vénus", "Mars", "La Terre"));
            list.add(q("Quelle est la formule chimique de l'eau ?", 2,
                    "CO2", "O2", "H2O", "NaCl"));
            list.add(q("Combien de pattes a une araignée ?", 1,
                    "6", "8", "10", "12"));
            list.add(q("Quel organe pompe le sang dans le corps ?", 3,
                    "Le foie", "Les poumons", "Le cerveau", "Le cœur"));
            list.add(q("Quel gaz les plantes absorbent-elles pour la photosynthèse ?", 0,
                    "Le dioxyde de carbone", "L'oxygène", "L'azote", "L'hydrogène"));
        } else if (level == 1) {
            list.add(q("Quelle est la plus grande planète du système solaire ?", 1,
                    "Saturne", "Jupiter", "Neptune", "Uranus"));
            list.add(q("Quel est le symbole chimique du fer ?", 0,
                    "Fe", "Fr", "F", "Ir"));
            list.add(q("Combien d'os compte le squelette d'un adulte ?", 2,
                    "186", "226", "206", "300"));
            list.add(q("Quelle est la vitesse de la lumière dans le vide (environ) ?", 3,
                    "3 000 km/s", "30 000 km/s", "3 000 000 km/s", "300 000 km/s"));
            list.add(q("Qui a formulé la théorie de la relativité ?", 1,
                    "Isaac Newton", "Albert Einstein", "Galilée", "Niels Bohr"));
        } else {
            list.add(q("Quel est l'élément chimique le plus abondant dans l'univers ?", 2,
                    "L'hélium", "L'oxygène", "L'hydrogène", "Le carbone"));
            list.add(q("Quelle particule porte une charge électrique négative ?", 0,
                    "L'électron", "Le proton", "Le neutron", "Le photon"));
            list.add(q("Quel est le numéro atomique du carbone ?", 3,
                    "12", "8", "14", "6"));
            list.add(q("Dans quelle partie de la cellule se trouve l'essentiel de l'ADN ?", 1,
                    "Le ribosome", "Le noyau", "La membrane", "Le cytoplasme"));
            list.add(q("Quelle unité mesure la résistance électrique ?", 2,
                    "Le volt", "L'ampère", "L'ohm", "Le watt"));
        }
        return list;
    }

    private static List<Question> sport(int level) {
        List<Question> list = new ArrayList<>();
        if (level == 0) {
            list.add(q("Combien de joueurs compte une équipe de football sur le terrain ?", 2,
                    "9", "10", "11", "12"));
            list.add(q("Dans quel sport utilise-t-on une raquette et un volant ?", 0,
                    "Le badminton", "Le tennis", "Le squash", "Le ping-pong"));
            list.add(q("Tous les combien d'années ont lieu les Jeux olympiques d'été ?", 3,
                    "2 ans", "3 ans", "5 ans", "4 ans"));
            list.add(q("Quel pays a organisé la Coupe du monde de football 2022 ?", 1,
                    "La Russie", "Le Qatar", "Le Maroc", "Le Brésil"));
            list.add(q("Dans quel sport peut-on marquer un essai ?", 0,
                    "Le rugby", "Le football", "Le handball", "Le volley-ball"));
        } else if (level == 1) {
            list.add(q("Quel club a remporté le plus de Ligues des champions ?", 3,
                    "FC Barcelone", "Bayern Munich", "AC Milan", "Real Madrid"));
            list.add(q("Jusqu'à quel stade le Maroc est-il arrivé à la Coupe du monde 2022 ?", 1,
                    "Les quarts de finale", "Les demi-finales", "Les huitièmes de finale", "La finale"));
            list.add(q("Combien de joueurs une équipe de basket a-t-elle sur le terrain ?", 0,
                    "5", "6", "7", "4"));
            list.add(q("Dans quelle ville se sont déroulés les Jeux olympiques d'été 2024 ?", 2,
                    "Londres", "Tokyo", "Paris", "Los Angeles"));
            list.add(q("Combien de sets faut-il gagner pour remporter un match masculin de Grand Chelem ?", 1,
                    "2", "3", "4", "5"));
        } else {
            list.add(q("Quel athlète marocain a gagné le 1500 m et le 5000 m aux JO d'Athènes 2004 ?", 0,
                    "Hicham El Guerrouj", "Saïd Aouita", "Soufiane El Bakkali", "Brahim Boutayeb"));
            list.add(q("Quelle est la distance officielle d'un marathon ?", 3,
                    "40 km", "42 km", "45,5 km", "42,195 km"));
            list.add(q("Quelle Marocaine est devenue championne olympique du 400 m haies en 1984 ?", 2,
                    "Hasna Benhassi", "Nezha Bidouane", "Nawal El Moutawakel", "Zhor El Kamch"));
            list.add(q("En quelle année a eu lieu la première Coupe du monde de football ?", 1,
                    "1924", "1930", "1934", "1950"));
            list.add(q("Dans quel pays sont nés les Jeux olympiques antiques ?", 0,
                    "La Grèce", "L'Italie", "L'Égypte", "La Turquie"));
        }
        return list;
    }
}