package com.portfolio.jobmatching.ui;

import com.portfolio.jobmatching.database.Database;
import com.portfolio.jobmatching.model.*;
import com.portfolio.jobmatching.repository.*;
import com.portfolio.jobmatching.service.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import javax.swing.border.*;

/** inner classes/lambdas. */
public class MainMenuForm extends JFrame implements ActionListener, Runnable {

  private final User user;
  private JButton createProfileBtn, viewMatchesBtn, aboutBtn, logoutBtn, exitBtn;

  // Constants for pixel-perfect sizing (Portrait layout based on image)
  private final int WINDOW_WIDTH = 700;
  private final int WINDOW_HEIGHT = 760;
  private final int HEADER_HEIGHT = 160;
  private final int CARD_WIDTH = 580;
  private final int CARD_HEIGHT = 520;

  public MainMenuForm(User user) {
    this.user = java.util.Objects.requireNonNull(user);

    setTitle("Job Matching App - Main Menu");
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

    JLabel dashboardTxt = new JLabel("DASHBOARD");
    dashboardTxt.setForeground(new Color(255, 255, 255, 210));
    dashboardTxt.setFont(new Font("Segoe UI", Font.BOLD, 12));
    dashboardTxt.setBounds(40, 30, 200, 20);

    JLabel titleTxt = new JLabel("Your Career Workspace");
    titleTxt.setForeground(Color.WHITE);
    titleTxt.setFont(new Font("Segoe UI", Font.BOLD, 32));
    titleTxt.setBounds(40, 55, 450, 40);

    JLabel subtitleTxt =
        new JLabel("Create your profile, check ranked matches, and manage your session.");
    subtitleTxt.setForeground(new Color(255, 255, 255, 230));
    subtitleTxt.setFont(new Font("Segoe UI", Font.PLAIN, 15));
    subtitleTxt.setBounds(40, 100, 600, 25);

    headerLabel.add(dashboardTxt);
    headerLabel.add(titleTxt);
    headerLabel.add(subtitleTxt);
    add(headerLabel);

    // --- 2. Center Card Area ---
    int cardX = (WINDOW_WIDTH - CARD_WIDTH) / 2;
    int cardY = 200; // Carefully placed based on reference

    JLabel cardLabel = new JLabel(new ImageIcon(createCardImage()));
    cardLabel.setBounds(cardX, cardY, CARD_WIDTH, CARD_HEIGHT);
    cardLabel.setLayout(null);

    int paddingX = 40;

    // Card Header Texts
    JLabel cardTitle = new JLabel("Main Menu");
    cardTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
    cardTitle.setForeground(new Color(30, 41, 59));
    cardTitle.setBounds(paddingX, 35, 300, 30);

    JLabel welcomeLbl = new JLabel("Welcome, " + this.user.fullname());
    welcomeLbl.setFont(new Font("Segoe UI", Font.PLAIN, 16));
    welcomeLbl.setForeground(new Color(100, 116, 139));
    welcomeLbl.setBounds(paddingX, 70, 500, 20);

    JLabel actionLbl = new JLabel("Choose an action to continue.");
    actionLbl.setFont(new Font("Segoe UI", Font.PLAIN, 15));
    actionLbl.setForeground(new Color(100, 116, 139));
    actionLbl.setBounds(paddingX, 95, 500, 20);

    // Status Panel (Profile Status)
    JLabel statusBg = new JLabel(new ImageIcon(createStatusBgImage(500, 100)));
    statusBg.setBounds(paddingX, 135, 500, 100);
    statusBg.setLayout(null);

    JLabel statusLbl = new JLabel("PROFILE STATUS");
    statusLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
    statusLbl.setForeground(new Color(148, 163, 184)); // Slate 400
    statusLbl.setBounds(20, 15, 200, 15);
    statusBg.add(statusLbl);

    String profileStatus = "Not Started";
    try {
      if (new ProfileRepository(Database.application()).findByUserId(user.id()).isPresent())
        profileStatus = "Saved";
    } catch (java.sql.SQLException e) {
      profileStatus = "Unavailable";
    }
    JLabel inProgressLbl = new JLabel(profileStatus);
    inProgressLbl.setFont(new Font("Segoe UI", Font.BOLD, 28));
    inProgressLbl.setForeground(new Color(30, 41, 59)); // Slate 800
    inProgressLbl.setBounds(20, 35, 300, 35);
    statusBg.add(inProgressLbl);

    JLabel statusDesc = new JLabel("Add details to improve results");
    statusDesc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    statusDesc.setForeground(new Color(148, 163, 184));
    statusDesc.setBounds(20, 70, 300, 20);
    statusBg.add(statusDesc);

    // Quick Actions Label
    JLabel quickLbl = new JLabel("Quick Actions");
    quickLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
    quickLbl.setForeground(new Color(148, 163, 184));
    quickLbl.setBounds(paddingX, 260, 200, 20);

    // Buttons (2x2 Grid)
    int btnW = 240;
    int btnH = 50;
    int gap = 20;

    createProfileBtn = createSolidButton("Create Profile", new Color(30, 98, 192), btnW, btnH);
    createProfileBtn.setBounds(paddingX, 290, btnW, btnH);
    createProfileBtn.addActionListener(this);

    viewMatchesBtn =
        createOutlineButton(
            "View Matches", new Color(226, 232, 240), new Color(51, 65, 85), btnW, btnH);
    viewMatchesBtn.setBounds(paddingX + btnW + gap, 290, btnW, btnH);
    viewMatchesBtn.addActionListener(this);

    aboutBtn =
        createOutlineButton("About", new Color(226, 232, 240), new Color(51, 65, 85), btnW, btnH);
    aboutBtn.setBounds(paddingX, 290 + btnH + 15, btnW, btnH); // Y = 355
    aboutBtn.addActionListener(this);

    logoutBtn =
        createOutlineButton("Logout", new Color(226, 232, 240), new Color(51, 65, 85), btnW, btnH);
    logoutBtn.setBounds(paddingX + btnW + gap, 290 + btnH + 15, btnW, btnH);
    logoutBtn.addActionListener(this);

    // Bottom Exit Button (Full Width)
    exitBtn = createSolidButton("Exit", new Color(237, 99, 97), 500, btnH);
    exitBtn.setBounds(paddingX, 355 + btnH + 20, 500, btnH); // Y = 425
    exitBtn.addActionListener(this);

    cardLabel.add(cardTitle);
    cardLabel.add(welcomeLbl);
    cardLabel.add(actionLbl);
    cardLabel.add(statusBg);
    cardLabel.add(quickLbl);
    cardLabel.add(createProfileBtn);
    cardLabel.add(viewMatchesBtn);
    cardLabel.add(aboutBtn);
    cardLabel.add(logoutBtn);
    cardLabel.add(exitBtn);

    add(cardLabel);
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

  private BufferedImage createStatusBgImage(int w, int h) {
    BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = img.createGraphics();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    g2.setColor(Color.WHITE);
    g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);

    g2.setColor(new Color(226, 232, 240));
    g2.setStroke(new BasicStroke(1.5f));
    g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);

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

  @Override
  public void actionPerformed(ActionEvent e) {
    if (e.getSource() == createProfileBtn) {
      this.setVisible(false);
      this.dispose();
      SwingUtilities.invokeLater(new ProfileForm(this.user));
    } else if (e.getSource() == viewMatchesBtn) {
      ResultForm.open(user, this);
    } else if (e.getSource() == logoutBtn) {
      this.setVisible(false);
      this.dispose();
      SwingUtilities.invokeLater(new LoginForm());
    } else if (e.getSource() == aboutBtn) {
      this.setVisible(false);
      this.dispose();
      SwingUtilities.invokeLater(new AboutForm(this.user));
    } else if (e.getSource() == exitBtn) {
      System.exit(0);
    } else {
      // Placeholder for other action buttons
      JButton clicked = (JButton) e.getSource();
      JOptionPane.showMessageDialog(
          this,
          clicked.getText() + " feature coming soon!",
          "Info",
          JOptionPane.INFORMATION_MESSAGE);
    }
  }

  @Override
  public void run() {
    setVisible(true);
  }
}
