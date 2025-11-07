import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicProgressBarUI;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class PreferencesPanel extends JPanel {

    private int currentUserId;
    private RoommateDAO roommateDAO;

    private JSlider budgetMinSlider;
    private JSlider budgetMaxSlider;
    private JLabel budgetMinLabel;
    private JLabel budgetMaxLabel;
    private JLabel budgetMinValueLabel;
    private JLabel budgetMaxValueLabel;
    private JComboBox<String> foodTypeCombo;
    private JComboBox<String> lifestyleCombo;
    private JComboBox<String> sleepTimeCombo;
    private JComboBox<String> cleanlinessCombo;
    private JComboBox<String> smokingCombo;
    private JComboBox<String> petsCombo;
    private JButton saveButton;
    private JButton cancelButton;
    private JButton backButton;
    private JProgressBar progressBar;
    private JLabel previewLabel;

    private ActionListener externalSaveListener;
    private ActionListener backButtonListener;

    public PreferencesPanel(int userId, RoommateDAO dao) {
        this.currentUserId = userId;
        this.roommateDAO = dao;

        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(30, 40, 30, 40));

        // Gradient background
        setOpaque(false);

        // Header Panel without red box; transparent container
        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBorder(new EmptyBorder(20, 0, 25, 0));
        
        JPanel titleSection = new JPanel();
        titleSection.setLayout(new BoxLayout(titleSection, BoxLayout.Y_AXIS));
        titleSection.setOpaque(false);
        
        JLabel titleLabel = createShadowLabel("Roommate Preferences", new Font("Segoe UI", Font.BOLD, 36), Color.WHITE, new Color(0,0,0,140));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitleLabel = createShadowLabel("Find your perfect match by setting your preferences", new Font("Segoe UI", Font.PLAIN, 15), new Color(220,220,220), new Color(0,0,0,120));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Progress Bar
        progressBar = new JProgressBar(0, 6);
        progressBar.setValue(0);
        progressBar.setStringPainted(true);
        progressBar.setString("0/6 Preferences Set");
        progressBar.setForeground(ThemeColors.PRIMARY_RED);
        progressBar.setBackground(new Color(50, 50, 50));
        progressBar.setPreferredSize(new Dimension(400, 25));
        progressBar.setMaximumSize(new Dimension(400, 25));
        progressBar.setAlignmentX(Component.CENTER_ALIGNMENT);
        progressBar.setUI(new BasicProgressBarUI() {
            @Override
            protected Color getSelectionBackground() {
                return Color.WHITE;
            }
            @Override
            protected Color getSelectionForeground() {
                return Color.WHITE;
            }
        });
        
        titleSection.add(titleLabel);
        titleSection.add(Box.createVerticalStrut(8));
        titleSection.add(subtitleLabel);
        titleSection.add(Box.createVerticalStrut(20));
        titleSection.add(progressBar);
        
        headerPanel.add(titleSection, BorderLayout.CENTER);
        add(headerPanel, BorderLayout.NORTH);

        // Scrollable form panel
        JPanel formPanel = new JPanel();
        formPanel.setOpaque(false);
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        // Budget range panel with glass effect
        JPanel budgetCard = createGlassPanel();
        budgetCard.setLayout(new BorderLayout(0, 15));

        JLabel budgetTitle = new JLabel("Budget Range");
        budgetTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        budgetTitle.setForeground(ThemeColors.PRIMARY_RED);
        budgetCard.add(budgetTitle, BorderLayout.NORTH);

        JPanel budgetContent = new JPanel();
        budgetContent.setLayout(new BoxLayout(budgetContent, BoxLayout.Y_AXIS));
        budgetContent.setOpaque(false);

        // Minimum budget with value badge
        JPanel minBudgetRow = new JPanel(new BorderLayout(10, 0));
        minBudgetRow.setOpaque(false);
        minBudgetRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        
        budgetMinLabel = new JLabel("Minimum Budget");
        budgetMinLabel.setForeground(Color.WHITE);
        budgetMinLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        budgetMinValueLabel = createValueBadge("₹8000");
        
        minBudgetRow.add(budgetMinLabel, BorderLayout.WEST);
        minBudgetRow.add(budgetMinValueLabel, BorderLayout.EAST);

        budgetMinSlider = new JSlider(5000, 20000, 8000);
        styleSlider(budgetMinSlider);
        budgetMinSlider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        budgetMinSlider.setToolTipText("Set your minimum comfortable rent amount");

        // Maximum budget with value badge
        JPanel maxBudgetRow = new JPanel(new BorderLayout(10, 0));
        maxBudgetRow.setOpaque(false);
        maxBudgetRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        
        budgetMaxLabel = new JLabel("Maximum Budget");
        budgetMaxLabel.setForeground(Color.WHITE);
        budgetMaxLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        budgetMaxValueLabel = createValueBadge("₹12000");
        
        maxBudgetRow.add(budgetMaxLabel, BorderLayout.WEST);
        maxBudgetRow.add(budgetMaxValueLabel, BorderLayout.EAST);

        budgetMaxSlider = new JSlider(5000, 20000, 12000);
        styleSlider(budgetMaxSlider);
        budgetMaxSlider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        budgetMaxSlider.setToolTipText("Set your maximum comfortable rent amount");

        budgetMinSlider.addChangeListener(e -> {
            int value = budgetMinSlider.getValue();
            budgetMinValueLabel.setText("₹" + value);
            if (budgetMaxSlider.getValue() < value) {
                budgetMaxSlider.setValue(value);
            }
            updateProgress();
        });

        budgetMaxSlider.addChangeListener(e -> {
            int value = budgetMaxSlider.getValue();
            budgetMaxValueLabel.setText("₹" + value);
            if (budgetMinSlider.getValue() > value) {
                budgetMinSlider.setValue(value);
            }
            updateProgress();
        });

        budgetContent.add(minBudgetRow);
        budgetContent.add(Box.createVerticalStrut(5));
        budgetContent.add(budgetMinSlider);
        budgetContent.add(Box.createVerticalStrut(20));
        budgetContent.add(maxBudgetRow);
        budgetContent.add(Box.createVerticalStrut(5));
        budgetContent.add(budgetMaxSlider);

        budgetCard.add(budgetContent, BorderLayout.CENTER);
        formPanel.add(budgetCard);
        formPanel.add(Box.createVerticalStrut(20));

        // Animated divider
        formPanel.add(createAnimatedDivider());
        formPanel.add(Box.createVerticalStrut(20));

        // Lifestyle Preferences Section with collapse/expand
        JPanel lifestyleSection = createCollapsibleSection("Lifestyle Preferences");
        formPanel.add(lifestyleSection);
        formPanel.add(Box.createVerticalStrut(15));

        // Create 2-column layout for preferences
        JPanel row1 = new JPanel(new GridLayout(1, 2, 20, 0));
        row1.setOpaque(false);
        row1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        
        foodTypeCombo = new JComboBox<>();
        row1.add(createModernComboPanel("Food Type", new String[]{"VEG", "NON_VEG", "BOTH"}, foodTypeCombo, "Choose your dietary preference"));
        
        lifestyleCombo = new JComboBox<>();
        row1.add(createModernComboPanel("Lifestyle", new String[]{"STUDIOUS", "SOCIAL", "BALANCED"}, lifestyleCombo, "How do you spend your time?"));
        
        formPanel.add(row1);
        formPanel.add(Box.createVerticalStrut(15));

        JPanel row2 = new JPanel(new GridLayout(1, 2, 20, 0));
        row2.setOpaque(false);
        row2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        
        sleepTimeCombo = new JComboBox<>();
        row2.add(createModernComboPanel("Sleep Time", new String[]{"EARLY", "LATE", "FLEXIBLE"}, sleepTimeCombo, "When do you usually sleep?"));
        
        cleanlinessCombo = new JComboBox<>();
        row2.add(createModernComboPanel("Cleanliness", new String[]{"VERY_CLEAN", "MODERATE", "RELAXED"}, cleanlinessCombo, "Your cleanliness expectations"));
        
        formPanel.add(row2);
        formPanel.add(Box.createVerticalStrut(20));

        // Animated divider
        formPanel.add(createAnimatedDivider());
        formPanel.add(Box.createVerticalStrut(20));

        // Additional Preferences Section
        JPanel additionalSection = createCollapsibleSection("Additional Preferences");
        formPanel.add(additionalSection);
        formPanel.add(Box.createVerticalStrut(15));

        JPanel row3 = new JPanel(new GridLayout(1, 2, 20, 0));
        row3.setOpaque(false);
        row3.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        
        smokingCombo = new JComboBox<>();
        row3.add(createModernComboPanel("Smoking", new String[]{"NO", "YES"}, smokingCombo, "Do you smoke?"));
        
        petsCombo = new JComboBox<>();
        row3.add(createModernComboPanel("Pets", new String[]{"NO", "YES"}, petsCombo, "Are pets allowed?"));
        
        formPanel.add(row3);
        formPanel.add(Box.createVerticalStrut(20));

        // Live Preview Card
        JPanel previewCard = createGlassPanel();
        previewCard.setLayout(new BorderLayout(10, 10));
        previewCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        
        JLabel previewTitle = new JLabel("Live Preview");
        previewTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        previewTitle.setForeground(ThemeColors.PRIMARY_RED);
        
        previewLabel = new JLabel("Select preferences to see preview");
        previewLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        previewLabel.setForeground(new Color(200, 200, 200));
        
        previewCard.add(previewTitle, BorderLayout.NORTH);
        previewCard.add(previewLabel, BorderLayout.CENTER);
        
        formPanel.add(previewCard);
        formPanel.add(Box.createVerticalStrut(20));

        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        add(scrollPane, BorderLayout.CENTER);

        // Floating button panel with glass effect - SINGLE DECLARATION
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        buttonPanel.setOpaque(false); // remove white background box behind buttons
        buttonPanel.setBorder(new EmptyBorder(10, 0, 10, 0));

        saveButton = createModernButton("Save Preferences", ThemeColors.PRIMARY_RED, new Color(220, 53, 69));
        // Make Cancel and Back black with white text and hover red border
        cancelButton = createModernButton("Cancel", Color.BLACK, new Color(30, 30, 30));
        cancelButton.setForeground(Color.WHITE);
        backButton = createModernButton("Back", Color.BLACK, new Color(30, 30, 30));
        backButton.setForeground(Color.WHITE);
        
        installHoverBorder(saveButton);
        installHoverBorder(cancelButton);
        installHoverBorder(backButton);

        buttonPanel.add(backButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        add(buttonPanel, BorderLayout.SOUTH);

        // Add action listeners to update progress
        foodTypeCombo.addActionListener(e -> updateProgress());
        lifestyleCombo.addActionListener(e -> updateProgress());
        sleepTimeCombo.addActionListener(e -> updateProgress());
        cleanlinessCombo.addActionListener(e -> updateProgress());
        smokingCombo.addActionListener(e -> updateProgress());
        petsCombo.addActionListener(e -> updateProgress());

        loadExistingPreferences();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        GradientPaint gradient = new GradientPaint(
            0, 0, new Color(18, 18, 18), 
            0, getHeight(), new Color(45, 25, 25)
        );
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, getWidth(), getHeight());
    }

    private JPanel createGradientPanel() {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gradient = new GradientPaint(
                    0, 0, ThemeColors.PRIMARY_RED, 
                    getWidth(), getHeight(), new Color(160, 30, 20)
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            }
        };
    }

    private JPanel createGlassPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2d.setColor(new Color(35, 35, 35, 220));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                
                g2d.setColor(new Color(229, 62, 48, 80));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 20, 20);
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));
        return panel;
    }

    private JSeparator createAnimatedDivider() {
        JSeparator divider = new JSeparator() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setPaint(new Color(229, 62, 48, 180));
                g2d.fillRect(0, 0, getWidth(), 3);
            }
        };
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 3));
        divider.setOpaque(false);
        return divider;
    }

    private JLabel createShadowLabel(String text, Font font, Color mainColor, Color shadowColor) {
        return new JLabel(text) {
            {
                setFont(font);
                setForeground(mainColor);
            }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(shadowColor);
                g2.translate(1, 2);
                super.paintComponent(g2);
                g2.dispose();
                super.paintComponent(g);
            }
        };
    }

    private void installHoverBorder(JButton button) {
        button.setBorder(new EmptyBorder(0, 0, 0, 0));
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ThemeColors.PRIMARY_RED, 2, true),
                        new EmptyBorder(0, 0, 0, 0)));
            }
            public void mouseExited(MouseEvent e) {
                button.setBorder(new EmptyBorder(0, 0, 0, 0));
            }
        });
    }

    private JPanel createCollapsibleSection(String text) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label.setForeground(Color.WHITE);
        
        panel.add(label);
        return panel;
    }

    private JLabel createValueBadge(String text) {
        JLabel badge = new JLabel(text);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 14));
        badge.setForeground(Color.WHITE);
        badge.setBackground(ThemeColors.PRIMARY_RED);
        badge.setOpaque(true);
        badge.setBorder(new EmptyBorder(5, 15, 5, 15));
        return badge;
    }

    private JPanel createModernComboPanel(String label, String[] options, JComboBox<String> combo, String tooltip) {
        JPanel panel = new JPanel(new BorderLayout(0, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(50, 50, 50, 180));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2d.setColor(new Color(80, 80, 80));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setToolTipText(tooltip);

        JLabel titleLabel = new JLabel(label);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(Color.WHITE);

        combo.setModel(new DefaultComboBoxModel<>(options));
        combo.setBackground(ThemeColors.PRIMARY_RED);
        combo.setForeground(Color.BLACK);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setFocusable(false);
        combo.setBorder(new EmptyBorder(8, 10, 8, 10));
        
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, 
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setBackground(isSelected ? ThemeColors.PRIMARY_RED.darker() : Color.WHITE);
                label.setForeground(isSelected ? Color.WHITE : Color.BLACK);
                label.setBorder(new EmptyBorder(5, 10, 5, 10));
                return label;
            }
        });

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(combo, BorderLayout.CENTER);
        
        panel.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                panel.repaint();
            }
            public void mouseExited(MouseEvent e) {
                panel.repaint();
            }
        });
        
        return panel;
    }

    private void styleSlider(JSlider slider) {
        slider.setMajorTickSpacing(5000);
        slider.setMinorTickSpacing(1000);
        slider.setPaintTicks(true);
        slider.setPaintLabels(true);
        slider.setOpaque(false);
        slider.setForeground(Color.WHITE);
        slider.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    }

    private JButton createModernButton(String text, Color bgColor, Color hoverColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                super.paintComponent(g);
            }
        };
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setPreferredSize(new Dimension(230, 55));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
            public void mousePressed(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }
            public void mouseReleased(MouseEvent e) {
                button.setBackground(hoverColor);
            }
        });
        
        return button;
    }

    public void setSaveAction(ActionListener listener) {
        ActionListener wrappedListener = e -> {
            saveButton.setText("✓ Saved!");
            saveButton.setBackground(new Color(40, 167, 69));
            Timer timer = new Timer(1500, evt -> {
                saveButton.setText("Save Preferences");
                saveButton.setBackground(ThemeColors.PRIMARY_RED);
            });
            timer.setRepeats(false);
            timer.start();
            listener.actionPerformed(e);
        };
        saveButton.addActionListener(wrappedListener);
    }

    public void setBackButtonListener(ActionListener listener) {
        backButton.addActionListener(listener);
    }

    public void loadExistingPreferences() {
        try {
            UserPreferences prefs = roommateDAO.getUserPreferences(currentUserId);
            if (prefs != null) {
                budgetMinSlider.setValue((int) prefs.getBudgetMin());
                budgetMaxSlider.setValue((int) prefs.getBudgetMax());
                budgetMinValueLabel.setText("₹" + (int) prefs.getBudgetMin());
                budgetMaxValueLabel.setText("₹" + (int) prefs.getBudgetMax());

                foodTypeCombo.setSelectedItem(prefs.getFoodType());
                lifestyleCombo.setSelectedItem(prefs.getLifestyle());
                sleepTimeCombo.setSelectedItem(prefs.getSleepTime());

                String cleanlinessStr;
                switch (prefs.getCleanlinessLevel()) {
                    case 0: cleanlinessStr = "VERY_CLEAN"; break;
                    case 1: cleanlinessStr = "MODERATE"; break;
                    case 2: cleanlinessStr = "RELAXED"; break;
                    default: cleanlinessStr = "MODERATE";
                }
                cleanlinessCombo.setSelectedItem(cleanlinessStr);

                smokingCombo.setSelectedItem(prefs.isSmoking() ? "YES" : "NO");
                petsCombo.setSelectedItem(prefs.isPets() ? "YES" : "NO");

                updateProgress();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateProgress() {
        int count = 2; // Budget is always considered set
        if (foodTypeCombo.getSelectedIndex() >= 0) count++;
        if (lifestyleCombo.getSelectedIndex() >= 0) count++;
        if (sleepTimeCombo.getSelectedIndex() >= 0) count++;
        if (cleanlinessCombo.getSelectedIndex() >= 0) count++;
        if (smokingCombo.getSelectedIndex() >= 0) count++;
        if (petsCombo.getSelectedIndex() >= 0) count++;
        
        progressBar.setValue(count);
        progressBar.setString(count + "/6 Preferences Set");
        
        updatePreview();
    }

    private void updatePreview() {
        StringBuilder preview = new StringBuilder();
        preview.append("₹").append(budgetMinSlider.getValue()).append(" - ₹").append(budgetMaxSlider.getValue());
        if (foodTypeCombo.getSelectedIndex() > 0) {
            preview.append(" | Food: ").append(foodTypeCombo.getSelectedItem());
        }
        if (lifestyleCombo.getSelectedIndex() > 0) {
            preview.append(" | ").append(lifestyleCombo.getSelectedItem());
        }
        if (petsCombo.getSelectedIndex() > 0) {
            preview.append(" | Pets: ").append(petsCombo.getSelectedItem());
        }
        previewLabel.setText(preview.toString());
    }

    public void setCancelAction(ActionListener listener) {
        cancelButton.addActionListener(listener);
    }
}