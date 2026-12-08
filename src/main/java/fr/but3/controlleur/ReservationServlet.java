package fr.but3.controlleur;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import fr.but3.dao.ReservationDAO;
import fr.but3.model.CreneauJour;
import fr.but3.model.Parametre;
import fr.but3.model.Reservation;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/jour")
public class ReservationServlet extends HttpServlet {

    private final ReservationDAO reservationDAO = new ReservationDAO();

    /** Affiche le planning d'un jour avec les places restantes. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        LocalDate date;
        try {
            date = LocalDate.parse(req.getParameter("date"));
        } catch (DateTimeException | NullPointerException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Paramètre date invalide (attendu : AAAA-MM-JJ)");
            return;
        }

        Parametre p = parametres();
        boolean ouvert = p.estOuvert(date);

        List<CreneauJour> creneaux = new ArrayList<>();
        if (ouvert) {
            Map<LocalTime, Integer> prises;
            try {
                prises = reservationDAO.placesPrises(date);
            } catch (SQLException e) {
                throw new ServletException("Erreur lors de la lecture des réservations", e);
            }
            LocalDateTime maintenant = LocalDateTime.now();
            for (LocalTime h : p.genererCreneaux()) {
                int restantes = p.getCapacite_max_par_creneau() - prises.getOrDefault(h, 0);
                boolean passe = !LocalDateTime.of(date, h).isAfter(maintenant);
                creneaux.add(new CreneauJour(h, restantes, passe));
            }
        }

        req.setAttribute("date", date);
        req.setAttribute("ouvert", ouvert);
        req.setAttribute("creneaux", creneaux);
        req.getRequestDispatcher("/WEB-INF/jsp/jour.jsp").forward(req, resp);
    }

    /** Enregistre une réservation, puis redirige vers le planning du jour (Post/Redirect/Get). */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        LocalDate date;
        LocalTime heure;
        int nb;
        try {
            date = LocalDate.parse(req.getParameter("date"));
            heure = LocalTime.parse(req.getParameter("heure"));
            nb = Integer.parseInt(req.getParameter("nb"));
        } catch (DateTimeException | NumberFormatException | NullPointerException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Paramètres de réservation invalides");
            return;
        }

        Parametre p = parametres();
        String erreur = null;

        if (!p.estOuvert(date) || !p.genererCreneaux().contains(heure)) {
            erreur = "Ce créneau n'existe pas.";
        } else if (!LocalDateTime.of(date, heure).isAfter(LocalDateTime.now())) {
            erreur = "Ce créneau est déjà passé ou commencé.";                      // règle 9
        } else if (nb < 1 || nb > p.getNb_max_par_creneau()) {
            erreur = "Nombre de places invalide (entre 1 et " + p.getNb_max_par_creneau() + ").";  // règle 6
        } else {
            try {
                if (!reservationDAO.reserver(new Reservation(date, heure, nb), p.getCapacite_max_par_creneau())) {
                    erreur = "Plus assez de places sur ce créneau.";                   // règle 8
                }
            } catch (SQLException e) {
                throw new ServletException("Erreur lors de l'enregistrement de la réservation", e);
            }
        }

        String url = req.getContextPath() + "/jour?date=" + date;
        url += (erreur == null) ? "&ok=1" : "&erreur=" + URLEncoder.encode(erreur, StandardCharsets.UTF_8);
        resp.sendRedirect(url);
    }

    private Parametre parametres() {
        return (Parametre) getServletContext().getAttribute("parametre");
    }
}