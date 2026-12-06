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

/** Job Matching App - Register Form Implements SQLite database registration. */
public class RegisterForm extends JFrame implements ActionListener, Runnable {

  private JButton submitBtn, backBtn;
  private JTextField fullNameField, usernameField, emailField;
  private JPasswordField passwordField, confirmPasswordField;

  private final int WINDOW_WIDTH = 1000;
  private final int WINDOW_HEIGHT = 700;
  private final int HEADER_HEIGHT = 160;
  private final int CARD_WIDTH = 620;
  private final int CARD_HEIGHT = 460;

  // SQLite DB URL (creates file locally in project folder)

  public RegisterForm() {
    setTitle("Job Matching App - Register");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
    setLocationRelativeTo(null);
    setResizable(false);
    setLayout(null);
    getContentPane().setBackground(new Color(244, 246, 249));

    // --- 1. Header Area ---
    JLabel headerLabel = new JLabel(new ImageIcon(createHeaderImage()));
    headerLabel.setBounds(0, 0, WINDOW_WIDTH, HEADER_HEIGHT);
    headerLabel.setLayout(null);

    JLabel welcomeTxt = new JLabel("NEW ACCOUNT");
    welcomeTxt.setForeground(new Color(255, 255, 255, 210));
    welcomeTxt.setFont(new Font("Segoe UI", Font.BOLD, 12));
    welcomeTxt.setBounds(40, 30, 200, 20);

    JLabel titleTxt = new JLabel("Create Your Profile Space");
    titleTxt.setForeground(Color.WHITE);
    titleTxt.setFont(new Font("Segoe UI", Font.BOLD, 32));
    titleTxt.setBounds(40, 55, 450, 40);

    JLabel subtitleTxt =
        new JLabel("Register once, then keep refining your job profile and match results.");
    subtitleTxt.setForeground(new Color(255, 255, 255, 230));
    subtitleTxt.setFont(new Font("Segoe UI", Font.PLAIN, 15));
    subtitleTxt.setBounds(40, 100, 600, 25);

    headerLabel.add(welcomeTxt);
    headerLabel.add(titleTxt);
    headerLabel.add(subtitleTxt);
    add(headerLabel);

    // --- 2. Center Card Area ---
    int cardX = (WINDOW_WIDTH - CARD_WIDTH) / 2;
    int cardY = HEADER_HEIGHT + (WINDOW_HEIGHT - HEADER_HEIGHT - CARD_HEIGHT) / 2 - 10;

    JLabel cardLabel = new JLabel(new ImageIcon(createCardImage()));
    cardLabel.setBounds(cardX, cardY, CARD_WIDTH, CARD_HEIGHT);
    cardLabel.setLayout(null);

    // Card Texts
    JLabel cardTitle = new JLabel("Register");
    cardTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
    cardTitle.setForeground(new Color(30, 41, 59));
    cardTitle.setBounds(40, 35, 300, 30);

    JLabel cardDesc = new JLabel("Start with your basic account details.");
    cardDesc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    cardDesc.setForeground(new Color(100, 116, 139));
    cardDesc.setBounds(40, 70, 500, 20);

    // Row 1: Full Name & Username
    int col1X = 40;
    int col2X = 320;
    int fieldWidth = 260;
    int fieldHeight = 42;

    JLabel nameLbl = new JLabel("Full Name");
    nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
    nameLbl.setForeground(new Color(51, 65, 85));
    nameLbl.setBounds(col1X, 115, 200, 20);
    fullNameField = new JTextField();
    fullNameField.setBounds(col1X, 140, fieldWidth, fieldHeight);
    fullNameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    fullNameField.setBorder(createInputBorder());

    JLabel userLbl = new JLabel("Username");
    userLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
    userLbl.setForeground(new Color(51, 65, 85));
    userLbl.setBounds(col2X, 115, 200, 20);
    usernameField = new JTextField();
    usernameField.setBounds(col2X, 140, fieldWidth, fieldHeight);
    usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    usernameField.setBorder(createInputBorder());

    // Row 2: Email
    JLabel emailLbl = new JLabel("Email");
    emailLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
    emailLbl.setForeground(new Color(51, 65, 85));
    emailLbl.setBounds(col1X, 195, 200, 20);
    emailField = new JTextField();
    emailField.setBounds(col1X, 220, 540, fieldHeight);
    emailField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    emailField.setBorder(createInputBorder());

    // Row 3: Password & Confirm Password
    JLabel passLbl = new JLabel("Password");
    passLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
    passLbl.setForeground(new Color(51, 65, 85));
    passLbl.setBounds(col1X, 275, 200, 20);
    passwordField = new JPasswordField();
    passwordField.setBounds(col1X, 300, fieldWidth, fieldHeight);
    passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    passwordField.setBorder(createInputBorder());

    JLabel confirmPassLbl = new JLabel("Confirm Password");
    confirmPassLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
    confirmPassLbl.setForeground(new Color(51, 65, 85));
    confirmPassLbl.setBounds(col2X, 275, 200, 20);
    confirmPasswordField = new JPasswordField();
    confirmPasswordField.setBounds(col2X, 300, fieldWidth, fieldHeight);
    confirmPasswordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    confirmPasswordField.setBorder(createInputBorder());

    // Buttons
    submitBtn = createSolidButton("Submit", new Color(30, 98, 192), fieldWidth, fieldHeight);
    submitBtn.setBounds(col1X, 370, fieldWidth, fieldHeight);
    submitBtn.addActionListener(this);

    backBtn =
        createOutlineButton(
            "Back", new Color(226, 232, 240), new Color(51, 65, 85), fieldWidth, fieldHeight);
    backBtn.setBounds(col2X, 370, fieldWidth, fieldHeight);
    backBtn.addActionListener(this);

    cardLabel.add(cardTitle);
    cardLabel.add(cardDesc);
    cardLabel.add(nameLbl);
    cardLabel.add(fullNameField);
    cardLabel.add(userLbl);
    cardLabel.add(usernameField);
    cardLabel.add(emailLbl);
    cardLabel.add(emailField);
    cardLabel.add(passLbl);
    cardLabel.add(passwordField);
    cardLabel.add(confirmPassLbl);
    cardLabel.add(confirmPasswordField);
    cardLabel.add(submitBtn);
    cardLabel.add(backBtn);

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

  // Initialize the SQLite database and create table if it doesn't exist
  private void registerUser() {
    String name = fullNameField.getText(),
        username = usernameField.getText(),
        email = emailField.getText();
    char[] password = passwordField.getPassword(),
        confirmation = confirmPasswordField.getPassword();
    try {
      ValidationService.registration(name, username, email, password, confirmation);
    } catch (IllegalArgumentException e) {
      Arrays.fill(password, '\0');
      Arrays.fill(confirmation, '\0');
      JOptionPane.showMessageDialog(
          this, e.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
      return;
    }
    submitBtn.setEnabled(false);
    backBtn.setEnabled(false);
    new SwingWorker<User, Void>() {
      protected User doInBackground() throws Exception {
        return new AuthenticationService(
                new UserRepository(Database.application()), new PasswordHasher())
            .register(name, username, email, password, confirmation);
      }

      protected void done() {
        try {
          get();
          JOptionPane.showMessageDialog(
              RegisterForm.this,
              "Registration Successful! Please login.",
              "Success",
              JOptionPane.INFORMATION_MESSAGE);
          dispose();
          new LoginForm().setVisible(true);
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        } catch (ExecutionException e) {
          String message =
              e.getCause() instanceof IllegalArgumentException
                  ? e.getCause().getMessage()
                  : "Unable to create account. Please try again.";
          JOptionPane.showMessageDialog(
              RegisterForm.this, message, "Registration Error", JOptionPane.ERROR_MESSAGE);
        } finally {
          Arrays.fill(password, '\0');
          Arrays.fill(confirmation, '\0');
          passwordField.setText("");
          confirmPasswordField.setText("");
          submitBtn.setEnabled(true);
          backBtn.setEnabled(true);
        }
      }
    }.execute();
  }

  @Override
  public void actionPerformed(ActionEvent e) {
    if (e.getSource() == submitBtn) registerUser();
    else if (e.getSource() == backBtn) {
      dispose();
      new LoginForm().setVisible(true);
    }
  }

  @Override
  public void run() {
    setVisible(true);
  }
}
