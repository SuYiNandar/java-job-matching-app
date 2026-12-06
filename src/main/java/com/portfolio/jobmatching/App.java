package com.portfolio.jobmatching;

import com.portfolio.jobmatching.database.Database;
import com.portfolio.jobmatching.ui.WelcomeForm;
import javax.swing.*;

public final class App {
  private App() {}

  public static void main(String[] args) {
    try {
      Database.application().initialize();
    } catch (java.sql.SQLException e) {
      SwingUtilities.invokeLater(
          () ->
              JOptionPane.showMessageDialog(
                  null,
                  "Cannot initialize the application database. Check the configured path and write"
                      + " permissions. Existing databases are never imported automatically.",
                  "Startup error",
                  JOptionPane.ERROR_MESSAGE));
      return;
    }
    SwingUtilities.invokeLater(
        () -> {
          try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
          } catch (Exception ignored) {
            /* Swing's default look and feel remains usable. */
          }
          new WelcomeForm().setVisible(true);
        });
  }
}
