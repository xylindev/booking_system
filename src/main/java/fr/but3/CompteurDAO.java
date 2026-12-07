package fr.but3;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

/**
 * Accès aux compteurs de clics par jour (semaine 2).
 * Sera remplacé par un DAO de réservations par la suite.
 */
public class CompteurDAO {

    // Base fichier dans ./db (dossier de lancement), qui survit à un redémarrage et à "mvn clean".
    // Surchargeable avec -Dbooking.db.url=... (utile pour les tests).
    private static final String URL =
            System.getProperty("booking.db.url", "jdbc:h2:file:./db/booking_db;AUTO_SERVER=TRUE");
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    static {
        try {
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Pilote JDBC H2 introuvable", e);
        }
    }

    public CompteurDAO() {
        initTable();
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private void initTable() {
        String sql = "CREATE TABLE IF NOT EXISTS compteur_clics ("
                + "date_jour DATE PRIMARY KEY, "
                + "nb_clics INT NOT NULL DEFAULT 0)";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur lors de l'initialisation de la table compteur_clics", e);
        }
    }

    /**
     * Ajoute un clic au jour donné (création de la ligne si besoin).
     * Un seul ordre MERGE, et synchronized pour éviter qu'on perde des clics
     * si deux requêtes arrivent en même temps sur un jour sans ligne.
     */
    public synchronized void incrementer(LocalDate date) throws SQLException {
        String sql = "MERGE INTO compteur_clics AS c "
                + "USING (VALUES (CAST(? AS DATE))) AS s(d) ON c.date_jour = s.d "
                + "WHEN MATCHED THEN UPDATE SET nb_clics = c.nb_clics + 1 "
                + "WHEN NOT MATCHED THEN INSERT (date_jour, nb_clics) VALUES (s.d, 1)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, date);
            ps.executeUpdate();
        }
    }

    public Map<LocalDate, Integer> getCompteursPourMois(YearMonth mois) throws SQLException {
        Map<LocalDate, Integer> compteurs = new HashMap<>();
        String sql = "SELECT date_jour, nb_clics FROM compteur_clics WHERE date_jour BETWEEN ? AND ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, mois.atDay(1));
            ps.setObject(2, mois.atEndOfMonth());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    compteurs.put(rs.getObject("date_jour", LocalDate.class), rs.getInt("nb_clics"));
                }
            }
        }
        return compteurs;
    }
}
