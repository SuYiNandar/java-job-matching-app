package com.portfolio.jobmatching.ui;

import com.portfolio.jobmatching.model.*;
import com.portfolio.jobmatching.repository.*;
import com.portfolio.jobmatching.service.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import javax.swing.border.*;

/** Job Matching App - About Form */
public class AboutForm extends JFrame implements ActionListener, Runnable {

  private JButton backBtn;
  private final User user;

  // Constants for pixel-perfect sizing
  private final int WINDOW_WIDTH = 600;
  private final int WINDOW_HEIGHT = 550;
  private final int HEADER_HEIGHT = 160;
  private final int CARD_WIDTH = 500;
  private final int CARD_HEIGHT = 300;

  public AboutForm(User user) {
    this.user = java.util.Objects.requireNonNull(user);

    // Window Setup
    setTitle("Job Matching App - About");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
    setLocationRelativeTo(null);
    setResizable(false);
    setLayout(null); // Absolute layout
    getContentPane().setBackground(new Color(244, 246, 249));

    // --- 2. Center Card --- (Added first for Z-ordering)
    int cardX = (WINDOW_WIDTH - CARD_WIDTH) / 2;
    int cardY = 120; // Overlaps the header

    JLabel cardLabel = new JLabel(new ImageIcon(createCardImage()));
    cardLabel.setBounds(cardX, cardY, CARD_WIDTH, CARD_HEIGHT);
    cardLabel.setLayout(null);

    // Card Content
    int paddingX = 30;

    JLabel aboutTitle = new JLabel("About This App");
    aboutTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
    aboutTitle.setForeground(new Color(30, 41, 59));
    aboutTitle.setBounds(paddingX, 30, 400, 30);
    cardLabel.add(aboutTitle);

    JLabel aboutDesc = new JLabel("Compare your candidate profile with sample job opportunities.");
    aboutDesc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    aboutDesc.setForeground(new Color(100, 116, 139));
    aboutDesc.setBounds(paddingX, 65, 450, 20);
    cardLabel.add(aboutDesc);

    // Project details list
    int startY = 110;
    int gapY = 35;

    JLabel item1 = new JLabel("Project: Job Matching App");
    item1.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    item1.setForeground(new Color(71, 85, 105));
    item1.setBounds(paddingX, startY, 450, 20);
    cardLabel.add(item1);

    JLabel item2 = new JLabel("Technology: Java Swing desktop interface");
    item2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    item2.setForeground(new Color(71, 85, 105));
    item2.setBounds(paddingX, startY + gapY, 450, 20);
    cardLabel.add(item2);

    JLabel item3 = new JLabel("Features: login, registration, profile form, ranked matches");
    item3.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    item3.setForeground(new Color(71, 85, 105));
    item3.setBounds(paddingX, startY + gapY * 2, 450, 20);
    cardLabel.add(item3);

    JLabel item4 = new JLabel("Matching: skills, education, role, location, and experience.");
    item4.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    item4.setForeground(new Color(71, 85, 105));
    item4.setBounds(paddingX, startY + gapY * 3, 450, 20);
    cardLabel.add(item4);

    // Back Button
    backBtn = new JButton("Back");
    backBtn.setBounds(paddingX, 250, 120, 35);
    backBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
    backBtn.setForeground(new Color(51, 65, 85));
    backBtn.setBackground(Color.WHITE);
    backBtn.setOpaque(true);
    backBtn.setFocusPainted(false);
    backBtn.setBorder(new LineBorder(new Color(226, 232, 240), 1));
    backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    backBtn.addActionListener(this);
    cardLabel.add(backBtn);

    add(cardLabel);

    // --- 1. Header Area --- (Added second for Z-ordering background)
    JLabel headerLabel = new JLabel(new ImageIcon(createHeaderImage()));
    headerLabel.setBounds(0, 0, WINDOW_WIDTH, HEADER_HEIGHT);
    headerLabel.setLayout(null);

    JLabel welcomeTxt = new JLabel("ABOUT");
    welcomeTxt.setForeground(new Color(255, 255, 255, 210));
    welcomeTxt.setFont(new Font("Segoe UI", Font.BOLD, 12));
    welcomeTxt.setBounds(40, 30, 200, 20);
    headerLabel.add(welcomeTxt);

    JLabel titleTxt = new JLabel("Project Overview");
    titleTxt.setForeground(Color.WHITE);
    titleTxt.setFont(new Font("Segoe UI", Font.BOLD, 28));
    titleTxt.setBounds(40, 50, 400, 40);
    headerLabel.add(titleTxt);

    JLabel subtitleTxt = new JLabel("A simple desktop app for profile-driven job recommendations.");
    subtitleTxt.setForeground(new Color(255, 255, 255, 230));
    subtitleTxt.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    subtitleTxt.setBounds(40, 95, 500, 20);
    headerLabel.add(subtitleTxt);

    add(headerLabel);
  }

  // --- Image Generation Methods ---

  private BufferedImage createHeaderImage() {
    BufferedImage img = new BufferedImage(WINDOW_WIDTH, HEADER_HEIGHT, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = img.createGraphics();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    // Base gradient
    GradientPaint gp =
        new GradientPaint(0, 0, new Color(29, 111, 209), WINDOW_WIDTH, 0, new Color(112, 183, 255));
    g2.setPaint(gp);
    g2.fillRect(0, 0, WINDOW_WIDTH, HEADER_HEIGHT);

    // Decorative circles
    g2.setColor(new Color(255, 255, 255, 15)); // 15% opacity white
    g2.fillOval(WINDOW_WIDTH - 150, -50, 250, 250);
    g2.fillOval(WINDOW_WIDTH - 50, 50, 150, 150);

    g2.dispose();
    return img;
  }

  private BufferedImage createCardImage() {
    BufferedImage img = new BufferedImage(CARD_WIDTH, CARD_HEIGHT, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = img.createGraphics();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    int cornerRadius = 10;
    int shadowSize = 4;

    // Draw soft shadow
    g2.setColor(new Color(0, 0, 0, 6)); // 6% opacity black
    for (int i = 0; i < shadowSize; i++) {
      g2.fillRoundRect(
          shadowSize - i,
          shadowSize - i,
          CARD_WIDTH - (shadowSize - i) * 2,
          CARD_HEIGHT - (shadowSize - i) * 2,
          cornerRadius + i,
          cornerRadius + i);
    }

    // Draw card background
    g2.setColor(Color.WHITE);
    g2.fillRoundRect(
        0,
        0,
        CARD_WIDTH - shadowSize * 2,
        CARD_HEIGHT - shadowSize * 2,
        cornerRadius,
        cornerRadius);

    // Draw thin border
    g2.setColor(new Color(226, 232, 240)); // Slate 200
    g2.setStroke(new BasicStroke(1f));
    g2.drawRoundRect(
        0,
        0,
        CARD_WIDTH - shadowSize * 2 - 1,
        CARD_HEIGHT - shadowSize * 2 - 1,
        cornerRadius,
        cornerRadius);

    g2.dispose();
    return img;
  }

  @Override
  public void actionPerformed(ActionEvent e) {
    if (e.getSource() == backBtn) {
      this.setVisible(false);
      this.dispose();
      SwingUtilities.invokeLater(new MainMenuForm(this.user));
    }
  }

  @Override
  public void run() {
    setVisible(true);
  }
}
