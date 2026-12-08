package fr.but3.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

import fr.but3.model.Reservation;

public class ReservationDAO {

    /** Pour un jour : heure du créneau → places confirmées. */
    public Map<LocalTime, Integer> placesPrises(LocalDate date) throws SQLException {
        Map<LocalTime, Integer> prises = new HashMap<>();
        String sql = "SELECT heure_creneau, SUM(nb_personnes) AS total FROM reservation "
                + "WHERE date_creneau = ? AND statut = 'CONFIRME' GROUP BY heure_creneau";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, date);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    prises.put(rs.getObject("heure_creneau", LocalTime.class), rs.getInt("total"));
                }
            }
        }
        return prises;
    }

    /**
     * Enregistre la réservation seulement s'il reste assez de places.
     * synchronized : deux réservations simultanées ne peuvent pas dépasser la capacité (règle 8).
     */
    public synchronized boolean reserver(Reservation r, int capacite) throws SQLException {
        String sqlCompte = "SELECT COALESCE(SUM(nb_personnes), 0) FROM reservation "
                + "WHERE date_creneau = ? AND heure_creneau = ? AND statut = 'CONFIRME'";
        String sqlInsert = "INSERT INTO reservation (date_creneau, heure_creneau, nb_personnes, statut) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection conn = ConnectionFactory.getConnection()) {
            int dejaPrises;
            try (PreparedStatement ps = conn.prepareStatement(sqlCompte)) {
                ps.setObject(1, r.getDateCreneau());
                ps.setObject(2, r.getHeureCreneau());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    dejaPrises = rs.getInt(1);
                }
            }
            if (dejaPrises + r.getNbPersonnes() > capacite) {
                return false;
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                ps.setObject(1, r.getDateCreneau());
                ps.setObject(2, r.getHeureCreneau());
                ps.setInt(3, r.getNbPersonnes());
                ps.setString(4, r.getStatut());
                ps.executeUpdate();
            }
            return true;
        }
    }


     public Map<LocalDate, Map<LocalTime, Integer>> placesPrisesMois(YearMonth mois) throws SQLException {
        Map<LocalDate, Map<LocalTime, Integer>> resultat = new HashMap<>();
        String sql = "SELECT date_creneau, heure_creneau, SUM(nb_personnes) AS total FROM reservation "
                + "WHERE date_creneau BETWEEN ? AND ? AND statut = 'CONFIRME' "
                + "GROUP BY date_creneau, heure_creneau";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, mois.atDay(1));
            ps.setObject(2, mois.atEndOfMonth());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalDate jour = rs.getObject("date_creneau", LocalDate.class);
                    LocalTime heure = rs.getObject("heure_creneau", LocalTime.class);
                    resultat.computeIfAbsent(jour, k -> new HashMap<>()).put(heure, rs.getInt("total"));
                }
            }
        }
        return resultat;
    }
}