package com.studymate.util;

import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

/** Runs once at deployment: creates the tables if they are missing. */
@WebListener
public class InitListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent e) {
        try {
            DBUtil.initSchema();
        } catch (Exception ex) {
            Logger.getLogger(InitListener.class.getName()).log(Level.SEVERE,
                "Could not initialise database. Is MySQL running, and did you import tutor_match.sql?", ex);
        }
    }
    @Override
    public void contextDestroyed(ServletContextEvent e) { }
}
