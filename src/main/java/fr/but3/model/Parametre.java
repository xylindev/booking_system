package fr.but3.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class Parametre {
    private int capacite_max_par_creneau ;
    private int nb_max_par_creneau;
    private int duree_creneau_minutes;
    private LocalTime ouverture;
    private LocalTime fermeture;
    private int delai_annulation_heures;
    private String titre;
    private String logo;
    private ArrayList<Integer> jours_ouvert;

    public Parametre(){
    }

    public int getCapacite_max_par_creneau() {
        return capacite_max_par_creneau;
    }

    public void setCapacite_max_par_creneau(int capacite_max_par_creneau) {
        this.capacite_max_par_creneau = capacite_max_par_creneau;
    }

    public int getNb_max_par_creneau() {
        return nb_max_par_creneau;
    }

    public void setNb_max_par_creneau(int nb_max_par_creneau) {
        this.nb_max_par_creneau = nb_max_par_creneau;
    }

    public int getDuree_creneau_minutes() {
        return duree_creneau_minutes;
    }

    public void setDuree_creneau_minutes(int duree_creneau_minutes) {
        this.duree_creneau_minutes = duree_creneau_minutes;
    }

    public LocalTime getOuverture() {
        return ouverture;
    }

    public void setOuverture(LocalTime ouverture) {
        this.ouverture = ouverture;
    }

    public LocalTime getFermeture() {
        return fermeture;
    }

    public void setFermeture(LocalTime fermeture) {
        this.fermeture = fermeture;
    }

    public int getDelai_annulation_heures() {
        return delai_annulation_heures;
    }

    public void setDelai_annulation_heures(int delai_annulation_heures) {
        this.delai_annulation_heures = delai_annulation_heures;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public ArrayList<Integer> getJours_ouvert() {
        return jours_ouvert;
    }

    public void setJours_ouvert(ArrayList<Integer> jours_ouvert) {
        this.jours_ouvert = jours_ouvert;
    }

    @Override
    public String toString() {
        return "Parametre [capacite_max_par_creneau=" + capacite_max_par_creneau + ", nb_max_par_creneau="
                + nb_max_par_creneau + ", duree_creneau_minutes=" + duree_creneau_minutes + ", ouverture=" + ouverture
                + ", fermeture=" + fermeture + ", delai_annulation_heures=" + delai_annulation_heures + ", titre="
                + titre + ", logo=" + logo + ", jours_ouvert=" + jours_ouvert + "]";
    }


    public boolean estOuvert(LocalDate date) {
        return jours_ouvert.contains(date.getDayOfWeek().getValue());
    }

    public List<LocalTime> genererCreneaux() {
        List<LocalTime> liste = new ArrayList<>();
        LocalTime debut = ouverture;
        while (!debut.plusMinutes(duree_creneau_minutes).isAfter(fermeture)) {
            liste.add(debut);
            debut = debut.plusMinutes(duree_creneau_minutes);
        }
        return liste;
    }
    

    
    


    
}
