package fr.but3.controlleur;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import fr.but3.dao.ReservationDAO;
import fr.but3.model.CaseCalendrier;
import fr.but3.model.Parametre;

/**
 * Affiche le planning mensuel avec la synthèse de chaque jour.
 * Mappée aussi sur la racine du site, donc http://localhost:8080/booking_system/ suffit.
 */
@WebServlet(urlPatterns = {"", "/planning"})
public class PlanningServlet extends HttpServlet {

    private static final String[] JOURS_SEMAINE = {"Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"};

    private final ReservationDAO reservationDAO = new ReservationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        LocalDate aujourdhui = LocalDate.now();
        YearMonth mois = lireMois(request, YearMonth.from(aujourdhui));
        Parametre p = (Parametre) getServletContext().getAttribute("parametre");

        Map<LocalDate, Map<LocalTime, Integer>> prisesDuMois;
        try {
            prisesDuMois = reservationDAO.placesPrisesMois(mois);
        } catch (SQLException e) {
            throw new ServletException("Erreur lors de la lecture des réservations", e);
        }

        String nomMois = mois.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH);
        nomMois = nomMois.substring(0, 1).toUpperCase(Locale.FRENCH) + nomMois.substring(1);

        request.setAttribute("nomMois", nomMois);
        request.setAttribute("annee", mois.getYear());
        request.setAttribute("moisPrecedent", mois.minusMonths(1));
        request.setAttribute("moisSuivant", mois.plusMonths(1));
        request.setAttribute("joursSemaine", JOURS_SEMAINE);
        request.setAttribute("cases", construireCases(mois, aujourdhui, p, prisesDuMois));

        request.getRequestDispatcher("/WEB-INF/jsp/planning.jsp").forward(request, response);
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
    private List<CaseCalendrier> construireCases(YearMonth mois, LocalDate aujourdhui, Parametre p,
                                                 Map<LocalDate, Map<LocalTime, Integer>> prisesDuMois) {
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
                cases.add(construireCase(date, aujourdhui, p, prisesDuMois.getOrDefault(date, Map.of())));
            }
        }
        return cases;
    }

    /** Synthèse d'une journée : créneaux encore réservables et nombre de personnes inscrites. */
    private CaseCalendrier construireCase(LocalDate date, LocalDate aujourdhui, Parametre p,
                                          Map<LocalTime, Integer> prises) {
        boolean estAujourdhui = date.equals(aujourdhui);
        if (!p.estOuvert(date)) {
            return CaseCalendrier.fermee(date, estAujourdhui);
        }

        List<LocalTime> creneaux = p.genererCreneaux();
        int capacite = p.getCapacite_max_par_creneau();
        LocalDateTime maintenant = LocalDateTime.now();

        int libres = 0;
        int personnes = 0;
        for (LocalTime h : creneaux) {
            int prisesH = prises.getOrDefault(h, 0);
            personnes += prisesH;
            if (prisesH < capacite && LocalDateTime.of(date, h).isAfter(maintenant)) {
                libres++;
            }
        }

        double taux = creneaux.isEmpty() ? 0 : (double) personnes / (creneaux.size() * capacite);
        return CaseCalendrier.ouverte(date, estAujourdhui, libres, personnes, taux);
    }
}