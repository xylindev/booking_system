package fr.but3;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Affiche le planning mensuel (GET) et enregistre un clic sur une case (POST).
 * Mappée aussi sur la racine du site, donc http://localhost:8080/booking_system/ suffit.
 */
@WebServlet(urlPatterns = {"", "/planning"})
public class PlanningServlet extends HttpServlet {

    private static final String[] JOURS_SEMAINE = {"Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"};

    private CompteurDAO compteurDAO;

    @Override
    public void init() {
        this.compteurDAO = new CompteurDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        LocalDate aujourdhui = LocalDate.now();
        YearMonth mois = lireMois(request, YearMonth.from(aujourdhui));

        Map<LocalDate, Integer> compteurs;
        try {
            compteurs = compteurDAO.getCompteursPourMois(mois);
        } catch (SQLException e) {
            throw new ServletException("Erreur lors de la lecture des compteurs", e);
        }

        String nomMois = mois.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH);
        nomMois = nomMois.substring(0, 1).toUpperCase(Locale.FRENCH) + nomMois.substring(1);

        request.setAttribute("nomMois", nomMois);
        request.setAttribute("annee", mois.getYear());
        request.setAttribute("moisPrecedent", mois.minusMonths(1));
        request.setAttribute("moisSuivant", mois.plusMonths(1));
        request.setAttribute("joursSemaine", JOURS_SEMAINE);
        request.setAttribute("cases", construireCases(mois, aujourdhui, compteurs));

        request.getRequestDispatcher("/WEB-INF/jsp/planning.jsp").forward(request, response);
    }

    /** Un clic modifie des données : on passe par POST, puis redirection vers le GET (Post/Redirect/Get). */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        LocalDate date;
        try {
            date = LocalDate.parse(request.getParameter("date"));
        } catch (DateTimeException | NullPointerException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Paramètre date invalide (attendu : AAAA-MM-JJ)");
            return;
        }

        try {
            compteurDAO.incrementer(date);
        } catch (SQLException e) {
            throw new ServletException("Erreur lors de l'incrémentation du compteur", e);
        }

        response.sendRedirect(request.getContextPath() + "/planning?annee=" + date.getYear()
                + "&mois=" + date.getMonthValue());
    }

    /** Mois passé en paramètre (annee + mois), sinon mois par défaut (le mois courant). */
    private YearMonth lireMois(HttpServletRequest request, YearMonth parDefaut) {
        String paramAnnee = request.getParameter("annee");
        String paramMois = request.getParameter("mois");
        if (paramAnnee == null || paramMois == null) {
            return parDefaut;
        }
        try {
            return YearMonth.of(Integer.parseInt(paramAnnee.trim()), Integer.parseInt(paramMois.trim()));
        } catch (NumberFormatException | DateTimeException e) {
            return parDefaut;
        }
    }

    /** Grille de 7 colonnes (lundi en premier) : cases vides avant le 1er, jours du mois, cases vides pour finir la ligne. */
    private List<CaseCalendrier> construireCases(YearMonth mois, LocalDate aujourdhui, Map<LocalDate, Integer> compteurs) {
        int decalageDebut = mois.atDay(1).getDayOfWeek().getValue() - 1; // lundi = 0
        int nbJours = mois.lengthOfMonth();
        int totalCases = (int) Math.ceil((decalageDebut + nbJours) / 7.0) * 7;

        List<CaseCalendrier> cases = new ArrayList<>(totalCases);
        for (int i = 0; i < totalCases; i++) {
            int jour = i - decalageDebut + 1;
            if (jour < 1 || jour > nbJours) {
                cases.add(CaseCalendrier.vide());
            } else {
                LocalDate date = mois.atDay(jour);
                cases.add(CaseCalendrier.jour(date, compteurs.getOrDefault(date, 0), date.equals(aujourdhui)));
            }
        }
        return cases;
    }
}
