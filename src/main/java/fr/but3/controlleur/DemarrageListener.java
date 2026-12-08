package fr.but3.controlleur;

import fr.but3.dao.ParametreDAO;
import fr.but3.model.Parametre;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class DemarrageListener implements ServletContextListener {
      @Override
    public void contextInitialized(ServletContextEvent event) {
        ParametreDAO paramDao = new ParametreDAO();
        Parametre param = paramDao.lecture();
        ServletContext context = event.getServletContext();
        context.setAttribute("parametre", param);
    }
    
}
