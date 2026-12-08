package fr.but3.model;

import java.time.LocalTime;

public class CreneauJour {
    private final LocalTime heure;
    private final int placesRestantes;
    private final boolean passe;

    public CreneauJour(LocalTime heure, int placesRestantes, boolean passe) {
        this.heure = heure;
        this.placesRestantes = placesRestantes;
        this.passe = passe;
    }

    public LocalTime getHeure() { return heure; }
    public int getPlacesRestantes() { return placesRestantes; }
    public boolean isPasse() { return passe; }
    public boolean isComplet() { return placesRestantes <= 0; }
} 