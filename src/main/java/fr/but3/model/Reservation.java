package fr.but3.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Reservation {
    private int id;
    private LocalDate dateCreneau;
    private LocalTime heureCreneau;
    private int nbPersonnes;
    private String statut;

    public Reservation() {
    }

    public Reservation(LocalDate dateCreneau, LocalTime heureCreneau, int nbPersonnes) {
        this.dateCreneau = dateCreneau;
        this.heureCreneau = heureCreneau;
        this.nbPersonnes = nbPersonnes;
        this.statut = "CONFIRME";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public LocalDate getDateCreneau() { return dateCreneau; }
    public void setDateCreneau(LocalDate dateCreneau) { this.dateCreneau = dateCreneau; }
    public LocalTime getHeureCreneau() { return heureCreneau; }
    public void setHeureCreneau(LocalTime heureCreneau) { this.heureCreneau = heureCreneau; }
    public int getNbPersonnes() { return nbPersonnes; }
    public void setNbPersonnes(int nbPersonnes) { this.nbPersonnes = nbPersonnes; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}