package fr.but3.dao;

import java.sql.Statement;
import java.time.LocalTime;
import java.util.ArrayList;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

import fr.but3.model.Parametre;

public class ParametreDAO {

    public ParametreDAO(){
        
    }

    public  Parametre lecture(){
        try {
            Connection con = ConnectionFactory.getConnection();
            Statement stmt = con.createStatement();
            Parametre p = new Parametre();
            ResultSet rs = stmt.executeQuery("Select * from parametre");
             while (rs.next()) {
                String cle = rs.getString("cle");
                String valeur = rs.getString("valeur");
                switch (cle) {
                    case "titre":
                        p.setTitre(valeur);                       
                        break;
                    case "heure_ouverture":
                        p.setOuverture(LocalTime.parse(valeur));   
                        break;
                    case "heure_fermeture":
                        p.setFermeture(LocalTime.parse(valeur));
                        break;
                    case "logo":
                        p.setLogo(valeur);
                        break;
                    case "jours_ouvert":
                        String[] tab = valeur.split(",");
                        ArrayList<Integer> jours_ouvert = new ArrayList<>();
                        for(String v: tab){
                            jours_ouvert.add(Integer.parseInt(v));
                        }
                        p.setJours_ouvert(jours_ouvert);
                        break;
                    case "capacite_max_par_creneau":
                        p.setCapacite_max_par_creneau(Integer.parseInt(valeur));
                        break;
                    case "nb_max_par_creneau":
                        p.setNb_max_par_creneau(Integer.parseInt(valeur));
                        break;
                    case "duree_creneau_minutes":
                        p.setDuree_creneau_minutes(Integer.parseInt(valeur));
                        break;
                    case "delai_annulation_heures":
                        p.setDelai_annulation_heures(Integer.parseInt(valeur));
                        break;
                    }
                }
                return p;


        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }


}
