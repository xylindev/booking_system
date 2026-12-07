package fr.but3;

import java.time.LocalDate;

/** Une case de la grille du calendrier (vide pour le remplissage avant le 1er et après le dernier jour). */
public class CaseCalendrier {

    private final LocalDate date;
    private final int clics;
    private final boolean aujourdhui;

    private CaseCalendrier(LocalDate date, int clics, boolean aujourdhui) {
        this.date = date;
        this.clics = clics;
        this.aujourdhui = aujourdhui;
    }

    public static CaseCalendrier vide() {
        return new CaseCalendrier(null, 0, false);
    }

    public static CaseCalendrier jour(LocalDate date, int clics, boolean aujourdhui) {
        return new CaseCalendrier(date, clics, aujourdhui);
    }

    public boolean isVide() {
        return date == null;
    }

    public int getJour() {
        return date.getDayOfMonth();
    }

    /** Format ISO (2026-12-07), utilisé comme valeur du formulaire. */
    public String getDate() {
        return date.toString();
    }

    public int getClics() {
        return clics;
    }

    public boolean isAujourdhui() {
        return aujourdhui;
    }
}
