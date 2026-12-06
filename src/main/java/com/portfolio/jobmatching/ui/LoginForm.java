package com.portfolio.jobmatching.ui;

import com.portfolio.jobmatching.database.Database;
import com.portfolio.jobmatching.model.*;
import com.portfolio.jobmatching.repository.*;
import com.portfolio.jobmatching.security.PasswordHasher;
import com.portfolio.jobmatching.service.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.border.*;

public class LoginForm extends JFrame implements ActionListener, Runnable {

  private JButton loginBtn, registerBtn, exitBtn;
  private JTextField usernameField;
  private JPasswordField passwordField;

  // Constants for pixel-perfect sizing
  private final int WINDOW_WIDTH = 1000;
  private final int WINDOW_HEIGHT = 700;
  private final int HEADER_HEIGHT = 160;
  private final int CARD_WIDTH = 620;
  private final int CARD_HEIGHT = 380; // Slightly taller for input fields

  public LoginForm() {
    // Window Setup
    setTitle("Job Matching App - Login");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
    setLocationRelativeTo(null);
    setResizable(false);
    setLayout(null); // Absolute layout
    getContentPane().setBackground(new Color(244, 246, 249));

    // --- 1. Header Area ---
    JLabel headerLabel = new JLabel(new ImageIcon(createHeaderImage()));
    headerLabel.setBounds(0, 0, WINDOW_WIDTH, HEADER_HEIGHT);
    headerLabel.setLayout(null);

    JLabel welcomeTxt = new JLabel("WELCOME BACK");
    welcomeTxt.setForeground(new Color(255, 255, 255, 210));
    welcomeTxt.setFont(new Font("Segoe UI", Font.BOLD, 12));
    welcomeTxt.setBounds(40, 30, 200, 20);

    JLabel titleTxt = new JLabel("Job Matching App");
    titleTxt.setForeground(Color.WHITE);
    titleTxt.setFont(new Font("Segoe UI", Font.BOLD, 32));
    titleTxt.setBounds(40, 55, 400, 40);

    JLabel subtitleTxt =
        new JLabel("Sign in to continue building your profile and reviewing matches.");
    subtitleTxt.setForeground(new Color(255, 255, 255, 230));
    subtitleTxt.setFont(new Font("Segoe UI", Font.PLAIN, 15));
    subtitleTxt.setBounds(40, 100, 600, 25);

    headerLabel.add(welcomeTxt);
    headerLabel.add(titleTxt);
    headerLabel.add(subtitleTxt);
    add(headerLabel);

    // --- 2. Center Card Area ---
    int cardX = (WINDOW_WIDTH - CARD_WIDTH) / 2;
    int cardY = HEADER_HEIGHT + (WINDOW_HEIGHT - HEADER_HEIGHT - CARD_HEIGHT) / 2 - 20;

    JLabel cardLabel = new JLabel(new ImageIcon(createCardImage()));
    cardLabel.setBounds(cardX, cardY, CARD_WIDTH, CARD_HEIGHT);
    cardLabel.setLayout(null);

    // Card Texts
    JLabel cardTitle = new JLabel("Login");
    cardTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
    cardTitle.setForeground(new Color(30, 41, 59));
    cardTitle.setBounds(40, 40, 300, 30);

    JLabel cardDesc = new JLabel("Use your username and password to access your accou...");
    cardDesc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    cardDesc.setForeground(new Color(100, 116, 139));
    cardDesc.setBounds(40, 80, 500, 20);

    // Form Fields
    JLabel userLbl = new JLabel("Username");
    userLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
    userLbl.setForeground(new Color(51, 65, 85));
    userLbl.setBounds(40, 125, 200, 20);

    usernameField = new JTextField();
    usernameField.setBounds(40, 150, 540, 42);
    usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    usernameField.setBorder(createInputBorder());
    usernameField.setForeground(new Color(51, 65, 85));

    JLabel passLbl = new JLabel("Password");
    passLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
    passLbl.setForeground(new Color(51, 65, 85));
    passLbl.setBounds(40, 205, 200, 20);

    passwordField = new JPasswordField();
    passwordField.setBounds(40, 230, 540, 42);
    passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    passwordField.setBorder(createInputBorder());
    passwordField.setForeground(new Color(51, 65, 85));

    // Buttons
    int btnWidth = 166;
    int btnHeight = 44;
    int gap = 20;

    loginBtn = createSolidButton("Login", new Color(30, 98, 192), btnWidth, btnHeight);
    loginBtn.setBounds(40, 295, btnWidth, btnHeight);
    loginBtn.addActionListener(this);

    registerBtn =
        createOutlineButton(
            "Register", new Color(226, 232, 240), new Color(51, 65, 85), btnWidth, btnHeight);
    registerBtn.setBounds(40 + btnWidth + gap, 295, btnWidth, btnHeight);
    registerBtn.addActionListener(this);

    exitBtn = createSolidButton("Exit", new Color(237, 99, 97), btnWidth, btnHeight);
    exitBtn.setBounds(40 + (btnWidth + gap) * 2, 295, btnWidth, btnHeight);
    exitBtn.addActionListener(this);

    cardLabel.add(cardTitle);
    cardLabel.add(cardDesc);
    cardLabel.add(userLbl);
    cardLabel.add(usernameField);
    cardLabel.add(passLbl);
    cardLabel.add(passwordField);
    cardLabel.add(loginBtn);
    cardLabel.add(registerBtn);
    cardLabel.add(exitBtn);

    add(cardLabel);
  }

  private Border createInputBorder() {
    return BorderFactory.createCompoundBorder(
        new LineBorder(new Color(226, 232, 240), 1), new EmptyBorder(5, 12, 5, 12));
  }

  private BufferedImage createHeaderImage() {
    BufferedImage img = new BufferedImage(WINDOW_WIDTH, HEADER_HEIGHT, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = img.createGraphics();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    GradientPaint gp =
        new GradientPaint(0, 0, new Color(29, 111, 209), WINDOW_WIDTH, 0, new Color(112, 183, 255));
    g2.setPaint(gp);
    g2.fillRect(0, 0, WINDOW_WIDTH, HEADER_HEIGHT);

    g2.setColor(new Color(255, 255, 255, 20));

    int r1 = 300;
    g2.fillOval(WINDOW_WIDTH - r1 + 50, -50, r1 * 2, r1 * 2);

    int r2 = 200;
    g2.fillOval(WINDOW_WIDTH - r2 - 120, -20, r2 * 2, r2 * 2);

    g2.dispose();
    return img;
  }

  private BufferedImage createCardImage() {
    BufferedImage img = new BufferedImage(CARD_WIDTH, CARD_HEIGHT, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = img.createGraphics();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    int cornerRadius = 10;
    int shadowSize = 4;

    for (int i = 0; i < shadowSize; i++) {
      g2.setColor(new Color(0, 0, 0, 6));
      g2.fillRoundRect(
          shadowSize - i,
          shadowSize - i + 2,
          CARD_WIDTH - (shadowSize - i) * 2,
          CARD_HEIGHT - (shadowSize - i) * 2,
          cornerRadius + i,
          cornerRadius + i);
    }

    g2.setColor(Color.WHITE);
    g2.fillRoundRect(
        shadowSize,
        shadowSize,
        CARD_WIDTH - shadowSize * 2,
        CARD_HEIGHT - shadowSize * 2,
        cornerRadius,
        cornerRadius);

    g2.setColor(new Color(226, 232, 240));
    g2.setStroke(new BasicStroke(1f));
    g2.drawRoundRect(
        shadowSize,
        shadowSize,
        CARD_WIDTH - shadowSize * 2,
        CARD_HEIGHT - shadowSize * 2,
        cornerRadius,
        cornerRadius);

    g2.dispose();
    return img;
  }

  private JButton createSolidButton(String text, Color baseColor, int w, int h) {
    JButton btn = new JButton(text);
    btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
    btn.setForeground(Color.WHITE);
    btn.setFocusPainted(false);
    btn.setBorderPainted(false);
    btn.setContentAreaFilled(false);
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    btn.setMargin(new Insets(0, 0, 0, 0));

    btn.setIcon(createSolidStateIcon(baseColor, w, h));
    btn.setRolloverIcon(createSolidStateIcon(baseColor.brighter(), w, h));
    btn.setPressedIcon(createSolidStateIcon(baseColor.darker(), w, h));

    btn.setHorizontalTextPosition(JButton.CENTER);
    btn.setVerticalTextPosition(JButton.CENTER);

    return btn;
  }

  private ImageIcon createSolidStateIcon(Color color, int width, int height) {
    BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = img.createGraphics();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setColor(color);
    g2.fillRoundRect(0, 0, width, height, 4, 4);
    g2.dispose();
    return new ImageIcon(img);
  }

  private JButton createOutlineButton(
      String text, Color borderColor, Color textColor, int w, int h) {
    JButton btn = new JButton(text);
    btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
    btn.setForeground(textColor);
    btn.setFocusPainted(false);
    btn.setBorderPainted(false);
    btn.setContentAreaFilled(false);
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    btn.setMargin(new Insets(0, 0, 0, 0));

    btn.setIcon(createOutlineStateIcon(borderColor, Color.WHITE, w, h));
    btn.setRolloverIcon(createOutlineStateIcon(borderColor, new Color(248, 250, 252), w, h));
    btn.setPressedIcon(
        createOutlineStateIcon(borderColor.darker(), new Color(241, 245, 249), w, h));

    btn.setHorizontalTextPosition(JButton.CENTER);
    btn.setVerticalTextPosition(JButton.CENTER);

    return btn;
  }

  private ImageIcon createOutlineStateIcon(
      Color borderColor, Color bgColor, int width, int height) {
    BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = img.createGraphics();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    g2.setColor(bgColor);
    g2.fillRoundRect(0, 0, width - 1, height - 1, 4, 4);

    g2.setColor(borderColor);
    g2.setStroke(new BasicStroke(1f));
    g2.drawRoundRect(0, 0, width - 1, height - 1, 4, 4);

    g2.dispose();
    return new ImageIcon(img);
  }

  private void loginUser(String username, char[] password) {
    loginBtn.setEnabled(false);
    registerBtn.setEnabled(false);
    new SwingWorker<java.util.Optional<User>, Void>() {
      protected java.util.Optional<User> doInBackground() throws Exception {
        return new AuthenticationService(
                new UserRepository(Database.application()), new PasswordHasher())
            .login(username, password);
      }

      protected void done() {
        try {
          var authenticated = get();
          if (authenticated.isEmpty()) {
            JOptionPane.showMessageDialog(
                LoginForm.this,
                "Invalid username or password.",
                "Login Failed",
                JOptionPane.ERROR_MESSAGE);
          } else {
            JOptionPane.showMessageDialog(
                LoginForm.this,
                "Login Successful! Welcome " + authenticated.get().fullname(),
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new MainMenuForm(authenticated.get()).setVisible(true);
          }
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        } catch (ExecutionException e) {
          String message =
              e.getCause() instanceof IllegalArgumentException
                  ? e.getCause().getMessage()
                  : "Unable to sign in. Please try again.";
          JOptionPane.showMessageDialog(
              LoginForm.this, message, "Login Failed", JOptionPane.ERROR_MESSAGE);
        } finally {
          Arrays.fill(password, '\0');
          passwordField.setText("");
          loginBtn.setEnabled(true);
          registerBtn.setEnabled(true);
        }
      }
    }.execute();
  }

  @Override
  public void actionPerformed(ActionEvent e) {
    if (e.getSource() == loginBtn) {
      loginUser(usernameField.getText(), passwordField.getPassword());
    } else if (e.getSource() == registerBtn) {
      this.setVisible(false);
      this.dispose();
      SwingUtilities.invokeLater(new RegisterForm());
    } else if (e.getSource() == exitBtn) {
      System.exit(0);
    }
  }

  @Override
  public void run() {
    setVisible(true);
  }
}
