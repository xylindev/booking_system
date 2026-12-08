package fr.but3.model;

import java.time.LocalDate;

/** Une case de la grille du calendrier avec la synthèse de a journée. */
public class CaseCalendrier {

    private final LocalDate date;
    private final boolean aujourdhui;
    private final boolean ouvert;
    private final int creneauxLibres;
    private final int nbPersonnes;
    private final double tauxOccupation;

    private CaseCalendrier(LocalDate date, boolean aujourdhui, boolean ouvert,
                           int creneauxLibres, int nbPersonnes, double tauxOccupation) {
        this.date = date;
        this.aujourdhui = aujourdhui;
        this.ouvert = ouvert;
        this.creneauxLibres = creneauxLibres;
        this.nbPersonnes = nbPersonnes;
        this.tauxOccupation = tauxOccupation;
    }

    public static CaseCalendrier vide() {
        return new CaseCalendrier(null, false, false, 0, 0, 0);
    }

    public static CaseCalendrier fermee(LocalDate date, boolean aujourdhui) {
        return new CaseCalendrier(date, aujourdhui, false, 0, 0, 0);
    }

    public static CaseCalendrier ouverte(LocalDate date, boolean aujourdhui,
                                         int creneauxLibres, int nbPersonnes, double tauxOccupation) {
        return new CaseCalendrier(date, aujourdhui, true, creneauxLibres, nbPersonnes, tauxOccupation);
    }

    public boolean isVide() { return date == null; }
    public int getJour() { return date.getDayOfMonth(); }
    public String getDate() { return date.toString(); }
    public boolean isAujourdhui() { return aujourdhui; }
    public boolean isOuvert() { return ouvert; }
    public int getCreneauxLibres() { return creneauxLibres; }
    public int getNbPersonnes() { return nbPersonnes; }

    public String getNiveauOccupation() {
        if (!ouvert) return "case-fermee";
        if (tauxOccupation == 0) return "occupation-nulle";
        if (tauxOccupation < 0.5) return "occupation-faible";
        if (tauxOccupation < 1) return "occupation-moyenne";
        return "occupation-pleine";
    }
}