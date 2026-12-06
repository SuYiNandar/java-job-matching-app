package com.portfolio.jobmatching.ui;

import com.portfolio.jobmatching.database.Database;
import com.portfolio.jobmatching.model.*;
import com.portfolio.jobmatching.repository.*;
import com.portfolio.jobmatching.service.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.*;
import javax.swing.border.*;

/** classes/lambdas. */
public class ProfileForm extends JFrame implements ActionListener, Runnable {

  private final User user;
  private JTextField nameField, ageField, experienceField, locationField;
  private JComboBox<String> educationCombo, jobCombo;
  private JButton findMatchBtn, backBtn, clearBtn, skillsDropdownBtn;
  private JPopupMenu skillsPopup;
  private JCheckBox[] langCheckboxes;
  private JCheckBox[] skillCheckboxes;

  // Constants for pixel-perfect sizing (Portrait layout)
  private final int WINDOW_WIDTH = 700;
  private final int WINDOW_HEIGHT = 940; // Restored original height
  private final int HEADER_HEIGHT = 160;
  private final int CARD_WIDTH = 580;
  private final int CARD_HEIGHT = 720; // Restored original height

  public ProfileForm(User user) {
    this.user = java.util.Objects.requireNonNull(user);

    setTitle("Job Matching App - Profile Form");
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

    JLabel profileBuilderTxt = new JLabel("PROFILE BUILDER");
    profileBuilderTxt.setForeground(new Color(255, 255, 255, 210));
    profileBuilderTxt.setFont(new Font("Segoe UI", Font.BOLD, 12));
    profileBuilderTxt.setBounds(40, 30, 200, 20);

    JLabel titleTxt = new JLabel("Build Your Candidate Profile");
    titleTxt.setForeground(Color.WHITE);
    titleTxt.setFont(new Font("Segoe UI", Font.BOLD, 32));
    titleTxt.setBounds(40, 55, 600, 40); // Increased width from 450 to 600 to prevent truncation

    JLabel subtitleTxt =
        new JLabel("Add your skills, preferences, and experience to receive stronger job matches.");
    subtitleTxt.setForeground(new Color(255, 255, 255, 230));
    subtitleTxt.setFont(new Font("Segoe UI", Font.PLAIN, 15));
    subtitleTxt.setBounds(40, 100, 600, 25);

    headerLabel.add(profileBuilderTxt);
    headerLabel.add(titleTxt);
    headerLabel.add(subtitleTxt);
    add(headerLabel);

    // --- 2. Center Card Area ---
    int cardX = (WINDOW_WIDTH - CARD_WIDTH) / 2;
    int cardY = 180;

    JLabel cardLabel = new JLabel(new ImageIcon(createCardImage()));
    cardLabel.setBounds(cardX, cardY, CARD_WIDTH, CARD_HEIGHT);
    cardLabel.setLayout(null);

    int paddingX = 40;

    // Card Header Texts
    JLabel cardTitle = new JLabel("Profile Details");
    cardTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
    cardTitle.setForeground(new Color(30, 41, 59));
    cardTitle.setBounds(paddingX, 35, 300, 30);

    JLabel cardDesc = new JLabel("Complete the fields below to improve your matches.");
    cardDesc.setFont(new Font("Segoe UI", Font.PLAIN, 15));
    cardDesc.setForeground(new Color(100, 116, 139));
    cardDesc.setBounds(paddingX, 70, 500, 20);

    // --- Form Fields ---
    int col1X = paddingX;
    int col2X = paddingX + 260 + 20; // 320
    int fieldW = 240;
    int fieldH = 40;
    int rowY = 110;
    int labelYOffset = -25;
    int rowGap = 75;

    // Row 1: Name & Age
    JLabel nameLbl = createLabel("Name", col1X, rowY + labelYOffset);
    nameField = createTextField(col1X, rowY, fieldW, fieldH);
    nameField.setText(this.user.fullname());

    JLabel ageLbl = createLabel("Age", col2X, rowY + labelYOffset);
    ageField = createTextField(col2X, rowY, fieldW, fieldH);

    rowY += rowGap;

    // Row 2: Education & Skills
    JLabel eduLbl = createLabel("Education", col1X, rowY + labelYOffset);
    String[] eduOptions = {"High School", "Diploma", "Bachelor's Degree", "Master's Degree", "PhD"};
    educationCombo = createComboBox(eduOptions, col1X, rowY, fieldW, fieldH);

    JLabel skillsLbl = createLabel("Skills", col2X, rowY + labelYOffset);

    // Multi-select Dropdown for Skills
    skillsDropdownBtn = new JButton("Select Skills ▾");
    skillsDropdownBtn.setBounds(col2X, rowY, fieldW, fieldH);
    skillsDropdownBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    skillsDropdownBtn.setForeground(new Color(51, 65, 85));
    skillsDropdownBtn.setBackground(Color.WHITE);
    skillsDropdownBtn.setBorder(new LineBorder(new Color(226, 232, 240), 1));
    skillsDropdownBtn.setHorizontalAlignment(SwingConstants.LEFT);
    skillsDropdownBtn.setFocusPainted(false);
    skillsDropdownBtn.setOpaque(true);
    skillsDropdownBtn.addActionListener(this);

    skillsPopup = new JPopupMenu();
    JPanel popupPanel = new JPanel(new GridLayout(0, 1));
    popupPanel.setBackground(Color.WHITE);

    String[] skillsArr = {
      "Java",
      "Python",
      "SQL",
      "JavaScript",
      "HTML/CSS",
      "C++",
      "C#",
      "React",
      "Node.js",
      "AWS",
      "Git",
      "Excel",
      "Figma",
      "Photoshop",
      "Communication"
    };

    skillCheckboxes = new JCheckBox[skillsArr.length];
    for (int i = 0; i < skillsArr.length; i++) {
      skillCheckboxes[i] = new JCheckBox(skillsArr[i]);
      skillCheckboxes[i].setBackground(Color.WHITE);
      skillCheckboxes[i].setFont(new Font("Segoe UI", Font.PLAIN, 13));
      skillCheckboxes[i].setForeground(new Color(51, 65, 85));
      skillCheckboxes[i].setFocusPainted(false);
      skillCheckboxes[i].addActionListener(this); // Listen for checks to update button text
      popupPanel.add(skillCheckboxes[i]);
    }

    JScrollPane popupScroll = new JScrollPane(popupPanel);
    popupScroll.setPreferredSize(new Dimension(fieldW, 180));
    popupScroll.setBorder(BorderFactory.createEmptyBorder());
    popupScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    popupScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
    skillsPopup.add(popupScroll);

    rowY += rowGap;

    // Row 3: Experience & Preferred Job
    JLabel expLbl = createLabel("Experience (years)", col1X, rowY + labelYOffset);
    experienceField = createTextField(col1X, rowY, fieldW, fieldH);
    experienceField.setText("0");

    JLabel jobLbl = createLabel("Preferred Job", col2X, rowY + labelYOffset);
    String[] jobOptions = {
      "Software Developer", "Data Analyst", "UI/UX Designer", "Project Manager", "Marketing"
    };
    jobCombo = createComboBox(jobOptions, col2X, rowY, fieldW, fieldH);

    rowY += rowGap;

    // Row 4: Location (Full Width)
    JLabel locLbl = createLabel("Location", col1X, rowY + labelYOffset);
    locationField = createTextField(col1X, rowY, 500, fieldH);

    rowY += rowGap;

    // Row 5: Languages (15 Checkboxes)
    JLabel langLbl = createLabel("Languages (Select at least 2)", col1X, rowY + labelYOffset);

    JPanel langPanel = new JPanel(new GridLayout(5, 3, 5, 5));
    langPanel.setBounds(col1X, rowY, 500, 130);
    langPanel.setOpaque(false);

    String[] langList = {
      "English",
      "Thai",
      "Chinese",
      "Japanese",
      "Korean",
      "French",
      "German",
      "Spanish",
      "Myanmar",
      "Hindi",
      "Arabic",
      "Russian",
      "Vietnamese",
      "Malay",
      "Indonesian"
    };

    langCheckboxes = new JCheckBox[langList.length];
    for (int i = 0; i < langList.length; i++) {
      langCheckboxes[i] = new JCheckBox(langList[i]);
      langCheckboxes[i].setFont(new Font("Segoe UI", Font.PLAIN, 13));
      langCheckboxes[i].setForeground(new Color(51, 65, 85));
      langCheckboxes[i].setOpaque(false);
      langCheckboxes[i].setFocusPainted(false);
      langPanel.add(langCheckboxes[i]);
    }

    rowY += 150;

    // Tip text
    JLabel tipTxt = new JLabel("Tip: choose all relevant skills from the Skills dropdown.");
    tipTxt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    tipTxt.setForeground(new Color(148, 163, 184));
    tipTxt.setBounds(col1X, rowY, 500, 20);

    rowY += 40;

    // --- Buttons ---
    int btnW = 150;
    int btnH = 45;
    int btnGap = 25;

    findMatchBtn = createSolidButton("Find Match", new Color(49, 107, 196), btnW, btnH);
    findMatchBtn.setBounds(col1X, rowY, btnW, btnH);
    findMatchBtn.addActionListener(this);

    backBtn =
        createOutlineButton("Back", new Color(226, 232, 240), new Color(30, 41, 59), btnW, btnH);
    backBtn.setBounds(col1X + btnW + btnGap, rowY, btnW, btnH);
    backBtn.addActionListener(this);

    clearBtn =
        createOutlineButton("Clear", new Color(226, 232, 240), new Color(30, 41, 59), btnW, btnH);
    clearBtn.setBounds(col1X + (btnW + btnGap) * 2, rowY, btnW, btnH);
    clearBtn.addActionListener(this);

    // Add to card
    cardLabel.add(cardTitle);
    cardLabel.add(cardDesc);
    cardLabel.add(nameLbl);
    cardLabel.add(nameField);
    cardLabel.add(ageLbl);
    cardLabel.add(ageField);
    cardLabel.add(eduLbl);
    cardLabel.add(educationCombo);
    cardLabel.add(skillsLbl);
    cardLabel.add(skillsDropdownBtn);
    cardLabel.add(expLbl);
    cardLabel.add(experienceField);
    cardLabel.add(jobLbl);
    cardLabel.add(jobCombo);
    cardLabel.add(locLbl);
    cardLabel.add(locationField);
    cardLabel.add(langLbl);
    cardLabel.add(langPanel);
    cardLabel.add(tipTxt);
    cardLabel.add(findMatchBtn);
    cardLabel.add(backBtn);
    cardLabel.add(clearBtn);

    add(cardLabel);

    // Load existing profile data if it exists for this user
    loadExistingProfile();
  }

  // --- Helper Methods for UI ---

  private void updateSkillsButtonText() {
    if (skillCheckboxes == null || skillsDropdownBtn == null) return;

    StringBuilder sb = new StringBuilder();
    int count = 0;
    for (JCheckBox cb : skillCheckboxes) {
      if (cb.isSelected()) {
        if (count > 0) sb.append(", ");
        sb.append(cb.getText());
        count++;
      }
    }

    if (count == 0) {
      skillsDropdownBtn.setText("Select Skills ▾");
    } else {
      String text = sb.toString();
      if (text.length() > 25) {
        text = text.substring(0, 22) + "...";
      }
      skillsDropdownBtn.setText(text + " ▾");
    }
  }

  private JLabel createLabel(String text, int x, int y) {
    JLabel lbl = new JLabel(text);
    lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
    lbl.setForeground(new Color(51, 65, 85));
    lbl.setBounds(x, y, 250, 20);
    return lbl;
  }

  private JTextField createTextField(int x, int y, int w, int h) {
    JTextField tf = new JTextField();
    tf.setBounds(x, y, w, h);
    tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    tf.setForeground(new Color(51, 65, 85));
    tf.setBorder(
        BorderFactory.createCompoundBorder(
            new LineBorder(new Color(226, 232, 240), 1), new EmptyBorder(5, 12, 5, 12)));
    return tf;
  }

  private JComboBox<String> createComboBox(String[] items, int x, int y, int w, int h) {
    JComboBox<String> cb = new JComboBox<>(items);
    cb.setBounds(x, y, w, h);
    cb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    cb.setForeground(new Color(51, 65, 85));
    cb.setBackground(Color.WHITE);
    cb.setBorder(new LineBorder(new Color(226, 232, 240), 1));
    return cb;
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
    g2.fillOval(WINDOW_WIDTH - 300 + 50, -50, 600, 600);
    g2.fillOval(WINDOW_WIDTH - 200 - 120, -20, 400, 400);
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

  // --- Database & Actions ---

  private void loadExistingProfile() {
    try {
      var existing = new ProfileRepository(Database.application()).findByUserId(user.id());
      if (existing.isEmpty()) return;
      CandidateProfile p = existing.get();
      nameField.setText(p.name());
      ageField.setText(Integer.toString(p.age()));
      educationCombo.setSelectedItem(p.education());
      experienceField.setText(Integer.toString(p.experience()));
      jobCombo.setSelectedItem(p.preferredJob());
      locationField.setText(p.location());
      Set<String> skills = ValidationService.normalized(p.skills()),
          languages = ValidationService.normalized(p.languages());
      for (JCheckBox cb : skillCheckboxes)
        cb.setSelected(skills.contains(cb.getText().toLowerCase(java.util.Locale.ROOT)));
      for (JCheckBox cb : langCheckboxes)
        cb.setSelected(languages.contains(cb.getText().toLowerCase(java.util.Locale.ROOT)));
      updateSkillsButtonText();
    } catch (java.sql.SQLException e) {
      JOptionPane.showMessageDialog(
          this,
          "Unable to load your saved profile. Please try again.",
          "Database Error",
          JOptionPane.ERROR_MESSAGE);
    }
  }

  private void saveProfile() {
    try {
      Set<String> skills = new TreeSet<>(), languages = new TreeSet<>();
      for (JCheckBox cb : skillCheckboxes) if (cb.isSelected()) skills.add(cb.getText());
      for (JCheckBox cb : langCheckboxes) if (cb.isSelected()) languages.add(cb.getText());
      CandidateProfile p =
          ValidationService.profile(
              new CandidateProfile(
                  user.id(),
                  nameField.getText(),
                  ValidationService.number(ageField.getText(), "Age", 1, 120),
                  (String) educationCombo.getSelectedItem(),
                  skills,
                  ValidationService.number(experienceField.getText(), "Experience", 0, 80),
                  (String) jobCombo.getSelectedItem(),
                  locationField.getText(),
                  languages));
      new ProfileRepository(Database.application()).save(p);
      JOptionPane.showMessageDialog(
          this,
          "Profile Saved Successfully! Finding matches...",
          "Success",
          JOptionPane.INFORMATION_MESSAGE);
      ResultForm.open(user, this);
    } catch (IllegalArgumentException e) {
      JOptionPane.showMessageDialog(
          this, e.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
    } catch (java.sql.SQLException e) {
      JOptionPane.showMessageDialog(
          this,
          "Unable to save your profile. Please try again.",
          "Database Error",
          JOptionPane.ERROR_MESSAGE);
    }
  }

  @Override
  public void actionPerformed(ActionEvent e) {
    if (e.getSource() == findMatchBtn) {
      saveProfile();
    } else if (e.getSource() == backBtn) {
      this.setVisible(false);
      this.dispose();
      SwingUtilities.invokeLater(new MainMenuForm(this.user));
    } else if (e.getSource() == clearBtn) {
      ageField.setText("");
      experienceField.setText("0");
      locationField.setText("");
      educationCombo.setSelectedIndex(0);
      jobCombo.setSelectedIndex(0);
      for (JCheckBox cb : langCheckboxes) {
        cb.setSelected(false);
      }
      for (JCheckBox cb : skillCheckboxes) {
        cb.setSelected(false);
      }
      updateSkillsButtonText();
    } else if (e.getSource() == skillsDropdownBtn) {
      skillsPopup.show(skillsDropdownBtn, 0, skillsDropdownBtn.getHeight());
    } else {
      // Check if a skill checkbox was clicked to update button text
      boolean isSkillCb = false;
      if (skillCheckboxes != null) {
        for (JCheckBox cb : skillCheckboxes) {
          if (e.getSource() == cb) {
            isSkillCb = true;
            break;
          }
        }
      }
      if (isSkillCb) {
        updateSkillsButtonText();
      }
    }
  }

  @Override
  public void run() {
    setVisible(true);
  }
}
