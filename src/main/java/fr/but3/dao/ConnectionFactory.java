package fr.but3.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConnectionFactory {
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

    private ConnectionFactory() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

}
