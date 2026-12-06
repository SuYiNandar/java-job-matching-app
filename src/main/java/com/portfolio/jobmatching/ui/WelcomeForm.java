package com.portfolio.jobmatching.ui;

import com.portfolio.jobmatching.model.*;
import com.portfolio.jobmatching.repository.*;
import com.portfolio.jobmatching.service.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

/** Job Matching App - Welcome Form */
public class WelcomeForm extends JFrame implements ActionListener, Runnable {

  private JButton startBtn, exitBtn;
  // Constants for pixel-perfect sizing based on a ~1000x700 reference window
  private final int WINDOW_WIDTH = 1000;
  private final int WINDOW_HEIGHT = 700;
  private final int HEADER_HEIGHT = 160;
  private final int CARD_WIDTH = 620;
  private final int CARD_HEIGHT = 340;

  public WelcomeForm() {
    // Window Setup
    setTitle("Job Matching App - Welcome");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
    setLocationRelativeTo(null);
    setResizable(false);
    // Use absolute layout for pixel-perfect positioning
    setLayout(null);
    getContentPane().setBackground(new Color(244, 246, 249)); // Slightly lighter background

    // --- 1. Header Area ---
    JLabel headerLabel = new JLabel(new ImageIcon(createHeaderImage()));
    headerLabel.setBounds(0, 0, WINDOW_WIDTH, HEADER_HEIGHT);
    headerLabel.setLayout(null); // Absolute layout inside header

    // Header Texts
    JLabel welcomeTxt = new JLabel("WELCOME");
    welcomeTxt.setForeground(new Color(255, 255, 255, 210));
    welcomeTxt.setFont(new Font("Segoe UI", Font.BOLD, 12));
    welcomeTxt.setBounds(40, 30, 200, 20);

    JLabel titleTxt = new JLabel("Job Matching App");
    titleTxt.setForeground(Color.WHITE);
    titleTxt.setFont(new Font("Segoe UI", Font.BOLD, 32));
    titleTxt.setBounds(40, 55, 400, 40);

    JLabel subtitleTxt =
        new JLabel("Discover career matches based on your profile, skills, and preferences.");
    subtitleTxt.setForeground(new Color(255, 255, 255, 230));
    subtitleTxt.setFont(new Font("Segoe UI", Font.PLAIN, 15));
    subtitleTxt.setBounds(40, 100, 600, 25);

    headerLabel.add(welcomeTxt);
    headerLabel.add(titleTxt);
    headerLabel.add(subtitleTxt);

    add(headerLabel);

    // --- 2. Center Card Area ---
    int cardX = (WINDOW_WIDTH - CARD_WIDTH) / 2;
    // Position card appropriately below header
    int cardY = HEADER_HEIGHT + (WINDOW_HEIGHT - HEADER_HEIGHT - CARD_HEIGHT) / 2 - 20;

    JLabel cardLabel = new JLabel(new ImageIcon(createCardImage()));
    cardLabel.setBounds(cardX, cardY, CARD_WIDTH, CARD_HEIGHT);
    cardLabel.setLayout(null); // Absolute layout inside card

    // Card Texts
    JLabel cardTitle = new JLabel("Start Your Journey");
    cardTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
    cardTitle.setForeground(new Color(30, 41, 59)); // Darker slate
    cardTitle.setBounds(50, 50, 300, 30);

    JLabel cardDesc = new JLabel("Build your profile and explore the best matching jobs.");
    cardDesc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    cardDesc.setForeground(new Color(100, 116, 139));
    cardDesc.setBounds(50, 95, 500, 20);

    JLabel cardBody1 =
        new JLabel("Create your profile, review strong job matches, and move through");
    cardBody1.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    cardBody1.setForeground(new Color(100, 116, 139));
    cardBody1.setBounds(50, 155, 500, 20);

    JLabel cardBody2 = new JLabel("each step in one clean workspace.");
    cardBody2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    cardBody2.setForeground(new Color(100, 116, 139));
    cardBody2.setBounds(50, 175, 500, 20);

    // Buttons
    startBtn = createButton("Get Started", new Color(30, 98, 192)); // Deeper blue
    startBtn.setBounds(50, 245, 170, 44);
    startBtn.addActionListener(this);

    exitBtn = createButton("Exit", new Color(237, 99, 97)); // Refined coral
    exitBtn.setBounds(235, 245, 170, 44);
    exitBtn.addActionListener(this);

    cardLabel.add(cardTitle);
    cardLabel.add(cardDesc);
    cardLabel.add(cardBody1);
    cardLabel.add(cardBody2);
    cardLabel.add(startBtn);
    cardLabel.add(exitBtn);

    add(cardLabel);
  }

  /** Creates the header background image with gradient and overlapping circles. */
  private BufferedImage createHeaderImage() {
    BufferedImage img = new BufferedImage(WINDOW_WIDTH, HEADER_HEIGHT, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = img.createGraphics();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    // Exact gradient colors from image (Left: #1D6FD1, Right: #63A8FF roughly)
    GradientPaint gp =
        new GradientPaint(0, 0, new Color(29, 111, 209), WINDOW_WIDTH, 0, new Color(112, 183, 255));
    g2.setPaint(gp);
    g2.fillRect(0, 0, WINDOW_WIDTH, HEADER_HEIGHT);

    // Decorative circles (Very subtle white overlays on the right side)
    g2.setColor(new Color(255, 255, 255, 20)); // 20 alpha

    // Rightmost large circle (partially visible)
    int r1 = 300;
    g2.fillOval(WINDOW_WIDTH - r1 + 50, -50, r1 * 2, r1 * 2);

    // Inner overlapping circle
    int r2 = 200;
    g2.fillOval(WINDOW_WIDTH - r2 - 120, -20, r2 * 2, r2 * 2);

    g2.dispose();
    return img;
  }

  /** Creates the white card background with rounded corners and a soft drop shadow. */
  private BufferedImage createCardImage() {
    BufferedImage img = new BufferedImage(CARD_WIDTH, CARD_HEIGHT, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = img.createGraphics();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    int cornerRadius = 10; // Sharper corners like the reference
    int shadowSize = 4; // Much smaller shadow

    // Draw very subtle drop shadow
    for (int i = 0; i < shadowSize; i++) {
      g2.setColor(new Color(0, 0, 0, 6)); // Extremely light shadow
      g2.fillRoundRect(
          shadowSize - i,
          shadowSize - i + 2,
          CARD_WIDTH - (shadowSize - i) * 2,
          CARD_HEIGHT - (shadowSize - i) * 2,
          cornerRadius + i,
          cornerRadius + i);
    }

    // Draw the main white card
    g2.setColor(Color.WHITE);
    g2.fillRoundRect(
        shadowSize,
        shadowSize,
        CARD_WIDTH - shadowSize * 2,
        CARD_HEIGHT - shadowSize * 2,
        cornerRadius,
        cornerRadius);

    // Subtle border around the card
    g2.setColor(new Color(226, 232, 240)); // Slate 200 light border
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

  /** Creates a JButton with completely custom graphics for Normal, Rollover, and Pressed states. */
  private JButton createButton(String text, Color baseColor) {
    JButton btn = new JButton(text);
    btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
    btn.setForeground(Color.WHITE);
    btn.setFocusPainted(false);
    btn.setBorderPainted(false);
    btn.setContentAreaFilled(false);
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

    // Remove default margins to allow icon to fill
    btn.setMargin(new Insets(0, 0, 0, 0));

    // Create the three state icons
    int w = 180;
    int h = 45;
    btn.setIcon(createButtonStateIcon(baseColor, w, h));
    btn.setRolloverIcon(createButtonStateIcon(baseColor.brighter(), w, h));
    btn.setPressedIcon(createButtonStateIcon(baseColor.darker(), w, h));

    // Center text over icon
    btn.setHorizontalTextPosition(JButton.CENTER);
    btn.setVerticalTextPosition(JButton.CENTER);

    return btn;
  }

  /** Draws the rectangular button background with slight rounding. */
  private ImageIcon createButtonStateIcon(Color color, int width, int height) {
    BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = img.createGraphics();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setColor(color);
    g2.fillRoundRect(0, 0, width, height, 4, 4); // Even smaller, sharper corners for modern buttons
    g2.dispose();
    return new ImageIcon(img);
  }

  @Override
  public void actionPerformed(ActionEvent e) {
    if (e.getSource() == startBtn) {
      // Hide current form and open Login Form
      this.setVisible(false);
      this.dispose();
      SwingUtilities.invokeLater(new LoginForm());
    } else if (e.getSource() == exitBtn) {
      System.exit(0);
    }
  }

  @Override
  public void run() {
    setVisible(true);
  }
}
