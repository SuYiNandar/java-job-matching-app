package com.portfolio.jobmatching.ui;

import com.portfolio.jobmatching.database.Database;
import com.portfolio.jobmatching.model.*;
import com.portfolio.jobmatching.repository.*;
import com.portfolio.jobmatching.service.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class ResultForm extends JFrame implements ActionListener, Runnable, TableCellRenderer {

  private final User user;
  private JButton backBtn, logoutBtn, exitBtn;
  private Object[][]
      matches; // Each match is Object[]{title, company, requiredSkills, minEducation,
  // location, category, minExperience, score}

  // Constants for pixel-perfect sizing
  private final int WINDOW_WIDTH = 700;
  private final int WINDOW_HEIGHT = 750;
  private final int HEADER_HEIGHT = 180;
  private final int CARD_WIDTH = 640;
  private final int CARD_HEIGHT = 510;

  private ResultForm(User user, List<JobMatch> ranked) {
    this.user = java.util.Objects.requireNonNull(user);
    matches =
        ranked.stream()
            .map(
                m ->
                    new Object[] {
                      m.job().title(),
                      m.job().company(),
                      String.join(",", m.job().requiredSkills()),
                      m.job().minEducation(),
                      m.job().location(),
                      m.job().category(),
                      m.job().minExperience(),
                      m.score()
                    })
            .toArray(Object[][]::new);

    // Window Setup
    setTitle("Job Matching App - Result");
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

    JLabel matchTxt = new JLabel("MATCH RESULTS");
    matchTxt.setForeground(new Color(255, 255, 255, 210));
    matchTxt.setFont(new Font("Segoe UI", Font.BOLD, 12));
    matchTxt.setBounds(40, 30, 200, 20);

    JLabel titleTxt = new JLabel("Top Career Matches");
    titleTxt.setForeground(Color.WHITE);
    titleTxt.setFont(new Font("Segoe UI", Font.BOLD, 28));
    titleTxt.setBounds(40, 55, 400, 35);

    JLabel subtitleTxt = new JLabel("Here are the best matches based on your profile.");
    subtitleTxt.setForeground(new Color(255, 255, 255, 230));
    subtitleTxt.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    subtitleTxt.setBounds(40, 95, 400, 20);

    headerLabel.add(matchTxt);
    headerLabel.add(titleTxt);
    headerLabel.add(subtitleTxt);

    // --- 2. Center Card ---
    int cardX = (WINDOW_WIDTH - CARD_WIDTH) / 2;
    int cardY = 120; // This pushes the card UP so it overlaps the deeper blue header

    JLabel cardLabel = new JLabel(new ImageIcon(createCardImage()));
    cardLabel.setBounds(cardX, cardY, CARD_WIDTH, CARD_HEIGHT);
    cardLabel.setLayout(null);

    // --- Top Section: Ranked Results & Best Score Card ---
    int paddingX = 30;

    JLabel rankedTitle = new JLabel("Ranked Results");
    rankedTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
    rankedTitle.setForeground(new Color(30, 41, 59));
    rankedTitle.setBounds(paddingX, 40, 300, 25);

    JLabel rankedDesc = new JLabel("Top job roles that match your profile and skills.");
    rankedDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    rankedDesc.setForeground(new Color(100, 116, 139));
    rankedDesc.setBounds(paddingX, 70, 350, 20);

    cardLabel.add(rankedTitle);
    cardLabel.add(rankedDesc);

    // Best Score Box
    JPanel scoreBox = createScoreBox();
    scoreBox.setBounds(CARD_WIDTH - 150 - paddingX, 30, 150, 100);
    cardLabel.add(scoreBox);

    // --- 3. The Match Table ---
    JTable table = createMatchesTable();
    JScrollPane scrollPane = new JScrollPane(table);
    // Table starts lower to create the gap shown in the image
    scrollPane.setBounds(paddingX, 150, CARD_WIDTH - paddingX * 2, 212);
    scrollPane.setBorder(
        BorderFactory.createCompoundBorder(
            new LineBorder(new Color(226, 232, 240), 1), new EmptyBorder(0, 0, 0, 0)));
    scrollPane.getViewport().setBackground(Color.WHITE);
    table.setFillsViewportHeight(true);
    cardLabel.add(scrollPane);

    // --- 4. Recommendation Section ---
    JLabel recIcon = new JLabel("💡");
    recIcon.setBounds(paddingX, 390, 20, 20); // Moved down slightly
    cardLabel.add(recIcon);

    JLabel recTitle = new JLabel("Recommendation");
    recTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
    recTitle.setForeground(new Color(30, 41, 59));
    recTitle.setBounds(paddingX + 25, 390, 200, 20);
    cardLabel.add(recTitle);

    String bestJob = matches.length > 0 ? (String) matches[0][0] : "various";
    JLabel recDesc1 =
        new JLabel(
            matches.length > 0
                ? "Your highest-ranked role is " + bestJob + "."
                : "No jobs are available.");
    recDesc1.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    recDesc1.setForeground(new Color(71, 85, 105));
    recDesc1.setBounds(paddingX + 25, 415, 500, 20);
    cardLabel.add(recDesc1);

    JLabel recDesc2 =
        new JLabel("Continue improving your skills to get even better opportunities!");
    recDesc2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    recDesc2.setForeground(new Color(71, 85, 105));
    recDesc2.setBounds(paddingX + 25, 435, 500, 20);
    cardLabel.add(recDesc2);

    // Add components to layout (Z-order is determined by the order they are added)
    // Add card FIRST (so it goes on top in AbsoluteLayout when bounds overlap)
    add(cardLabel);

    // Add header SECOND (so it stays in the background)
    add(headerLabel);

    // --- 5. Bottom Buttons ---
    int btnWidth = 180;
    int btnHeight = 45;
    int gap = 15;
    int totalBtnWidth = (btnWidth * 3) + (gap * 2);
    int startX = (WINDOW_WIDTH - totalBtnWidth) / 2;
    int btnY = cardY + CARD_HEIGHT + 20;

    backBtn = createOutlineBtn("Back");
    backBtn.setBounds(startX, btnY, btnWidth, btnHeight);
    add(backBtn);

    logoutBtn = createOutlineBtn("Logout");
    logoutBtn.setBounds(startX + (btnWidth + gap), btnY, btnWidth, btnHeight);
    add(logoutBtn);

    exitBtn = createSolidBtn("Exit", new Color(234, 111, 107), new Color(220, 90, 85));
    exitBtn.setBounds(startX + (btnWidth + gap) * 2, btnY, btnWidth, btnHeight);
    add(exitBtn);
  }

  /** Validate before disposing the current screen; no empty-profile recommendations. */
  public static void open(User user, JFrame previous) {
    try {
      CandidateProfile profile =
          new ProfileRepository(Database.application())
              .findByUserId(user.id())
              .orElseThrow(
                  () ->
                      new IllegalArgumentException(
                          "Create and save a candidate profile before viewing matches."));
      List<JobMatch> ranked =
          new MatchingService()
              .recommend(profile, new JobRepository(Database.application()).findAll());
      ResultForm results = new ResultForm(user, ranked);
      previous.dispose();
      results.setVisible(true);
    } catch (IllegalArgumentException e) {
      JOptionPane.showMessageDialog(
          previous, e.getMessage(), "Profile Required", JOptionPane.WARNING_MESSAGE);
    } catch (java.sql.SQLException e) {
      JOptionPane.showMessageDialog(
          previous,
          "Unable to load matches. Please try again.",
          "Database Error",
          JOptionPane.ERROR_MESSAGE);
    }
  }

  // --- UI Creation Methods ---

  private JPanel createScoreBox() {
    JPanel panel = new JPanel(null);
    panel.setOpaque(false);

    // Draw shadow and border
    JLabel bg = new JLabel(new ImageIcon(createScoreBg()));
    bg.setBounds(0, 0, 150, 100);

    JLabel title = new JLabel("Best Score", SwingConstants.CENTER);
    title.setFont(new Font("Segoe UI", Font.BOLD, 12));
    title.setForeground(new Color(15, 23, 42)); // Almost black
    title.setBounds(0, 15, 150, 20);

    String bestScoreStr = matches.length > 0 ? matches[0][7] + "%" : "0%";
    JLabel score = new JLabel(bestScoreStr, SwingConstants.CENTER);
    score.setFont(new Font("Segoe UI", Font.BOLD, 36)); // Larger font
    score.setForeground(new Color(34, 197, 94)); // Emerald green
    score.setBounds(0, 32, 150, 45);

    JLabel desc =
        new JLabel(
            matches.length > 0 ? MatchingService.label((int) matches[0][7]) : "No Matches",
            SwingConstants.CENTER);
    desc.setFont(new Font("Segoe UI", Font.BOLD, 11)); // Smaller, bolder font
    desc.setForeground(new Color(22, 163, 74)); // Darker green
    desc.setBounds(0, 75, 150, 20);

    bg.add(title);
    bg.add(score);
    bg.add(desc);
    panel.add(bg);
    return panel;
  }

  private BufferedImage createScoreBg() {
    BufferedImage img = new BufferedImage(150, 100, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = img.createGraphics();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    g2.setColor(new Color(241, 245, 249)); // Shadow
    g2.fillRoundRect(2, 2, 146, 96, 10, 10);

    g2.setColor(Color.WHITE); // Box
    g2.fillRoundRect(0, 0, 146, 96, 10, 10);

    g2.setColor(new Color(226, 232, 240)); // Border
    g2.setStroke(new BasicStroke(1f));
    g2.drawRoundRect(0, 0, 146, 96, 10, 10);

    g2.dispose();
    return img;
  }

  private JTable createMatchesTable() {
    String[] columnNames = {"Rank", "Job Title", "Company", "Category", "Location", "Match Score"};

    Object[][] data = new Object[matches.length][6];
    for (int i = 0; i < data.length; i++) {
      data[i][0] = String.valueOf(i + 1); // Rank
      data[i][1] = matches[i][0]; // Job Title
      data[i][2] = matches[i][1]; // Company
      data[i][3] = matches[i][5]; // Category
      data[i][4] = matches[i][4]; // Location
      data[i][5] = matches[i][7] + "%"; // Match Score
    }

    JTable table = new JTable(data, columnNames);
    table.setDefaultEditor(
        Object.class, null); // Make uneditable without anonymous DefaultTableModel
    table.setFocusable(false); // Disables selection highlight ring

    // Table Styling
    table.setRowHeight(35);
    table.setSelectionBackground(new Color(241, 245, 249));
    table.setShowGrid(false);
    table.setIntercellSpacing(new Dimension(0, 0));

    // Header styling
    JTableHeader header = table.getTableHeader();
    header.setPreferredSize(new Dimension(header.getWidth(), 35));
    header.setReorderingAllowed(false);
    header.setResizingAllowed(false);

    for (int i = 0; i < table.getColumnCount(); i++) {}

    // Column widths - total width is around 580px
    table.getColumnModel().getColumn(0).setPreferredWidth(50); // Rank
    table.getColumnModel().getColumn(1).setPreferredWidth(140); // Job Title
    table.getColumnModel().getColumn(2).setPreferredWidth(120); // Company
    table.getColumnModel().getColumn(3).setPreferredWidth(110); // Category
    table.getColumnModel().getColumn(4).setPreferredWidth(80); // Location
    table.getColumnModel().getColumn(5).setPreferredWidth(80); // Match Score

    return table;
  }

  // --- TableCellRenderer Implementation ---
  @Override
  public Component getTableCellRendererComponent(
      JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
    JLabel label = new JLabel(value != null ? value.toString() : "");
    label.setOpaque(true);

    // Determine if it's header or cell based on row (-1 for header usually, or just
    // check the font logic if we pass the JTableHeader)
    // Actually, we set this renderer to both header and cells.
    // The table itself calls this for cells (row >= 0). JTableHeader calls this for
    // headers (row = -1).
    boolean isHeader = (row == -1);

    if (isHeader) {
      label.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
      label.setFont(new Font("Segoe UI", Font.BOLD, 12));
      label.setForeground(new Color(30, 41, 59));
      label.setBackground(new Color(241, 245, 249));
    } else {
      // It's a regular cell
      if (row < table.getRowCount() - 1) {
        label.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));
      } else {
        label.setBorder(
            BorderFactory.createEmptyBorder(0, 10, 0, 10)); // No bottom border for last row
      }

      if (column == 0 || column == 5) {
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
      } else {
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
      }

      label.setForeground(new Color(51, 65, 85));

      if (isSelected) {
        label.setBackground(new Color(241, 245, 249));
      } else {
        label.setBackground(Color.WHITE);
      }
    }

    return label;
  }

  private JButton createOutlineBtn(String text) {
    JButton btn = new JButton(text);
    btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
    btn.setForeground(new Color(30, 41, 59));
    btn.setBackground(Color.WHITE);
    btn.setFocusPainted(false);
    btn.setBorder(new LineBorder(new Color(203, 213, 225), 1, true));
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    btn.addActionListener(this);
    return btn;
  }

  private JButton createSolidBtn(String text, Color bg, Color hover) {
    // Without an anonymous class to override paintComponent, we use an ImageIcon
    // for the solid rounded background
    JButton btn = new JButton(text);
    btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
    btn.setForeground(Color.WHITE);
    btn.setFocusPainted(false);
    btn.setBorderPainted(false);
    btn.setContentAreaFilled(false);
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    btn.addActionListener(this);

    // Horizontal text centering on the icon
    btn.setHorizontalTextPosition(SwingConstants.CENTER);
    btn.setVerticalTextPosition(SwingConstants.CENTER);

    // Pre-render backgrounds
    int w = 180;
    int h = 45;
    BufferedImage normalImg = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g1 = normalImg.createGraphics();
    g1.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g1.setColor(bg);
    g1.fillRoundRect(0, 0, w, h, 8, 8);
    g1.dispose();

    BufferedImage hoverImg = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = hoverImg.createGraphics();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setColor(hover);
    g2.fillRoundRect(0, 0, w, h, 8, 8);
    g2.dispose();

    BufferedImage pressImg = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g3 = pressImg.createGraphics();
    g3.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g3.setColor(hover.darker());
    g3.fillRoundRect(0, 0, w, h, 8, 8);
    g3.dispose();

    btn.setIcon(new ImageIcon(normalImg));
    btn.setRolloverIcon(new ImageIcon(hoverImg));
    btn.setPressedIcon(new ImageIcon(pressImg));

    return btn;
  }

  private BufferedImage createHeaderImage() {
    BufferedImage img = new BufferedImage(WINDOW_WIDTH, HEADER_HEIGHT, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2d = img.createGraphics();
    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    GradientPaint gp =
        new GradientPaint(0, 0, new Color(29, 111, 209), WINDOW_WIDTH, 0, new Color(112, 183, 255));
    g2d.setPaint(gp);
    g2d.fillRect(0, 0, WINDOW_WIDTH, HEADER_HEIGHT);

    g2d.setColor(new Color(255, 255, 255, 30));
    g2d.fillOval(WINDOW_WIDTH - 200, -50, 300, 300);
    g2d.fillOval(WINDOW_WIDTH - 100, 50, 200, 200);

    g2d.dispose();
    return img;
  }

  private BufferedImage createCardImage() {
    BufferedImage img = new BufferedImage(CARD_WIDTH, CARD_HEIGHT, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = img.createGraphics();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    g2.setColor(new Color(0, 0, 0, 8));
    g2.fillRoundRect(2, 4, CARD_WIDTH - 4, CARD_HEIGHT - 6, 12, 12);

    g2.setColor(Color.WHITE);
    g2.fillRoundRect(0, 0, CARD_WIDTH - 4, CARD_HEIGHT - 6, 12, 12);

    g2.setColor(new Color(226, 232, 240));
    g2.setStroke(new BasicStroke(1f));
    g2.drawRoundRect(0, 0, CARD_WIDTH - 4, CARD_HEIGHT - 6, 12, 12);

    g2.dispose();
    return img;
  }

  @Override
  public void actionPerformed(ActionEvent e) {
    if (e.getSource() == backBtn) {
      this.setVisible(false);
      this.dispose();
      SwingUtilities.invokeLater(new MainMenuForm(this.user));
    } else if (e.getSource() == logoutBtn) {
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
