import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class RoommateMatchPanel extends JPanel {

    private int currentUserId;
    private RoommateDAO roommateDAO;

    private JTable matchTable;
    private DefaultTableModel tableModel;
    private JSlider minScoreSlider;
    private JLabel minScoreLabel;
    private JButton findMatchesButton;
    private JButton viewDetailsButton;
    private List<CompatibilityResult> currentMatches;

    public RoommateMatchPanel(int userId, RoommateDAO dao) {
        this.currentUserId = userId;
        this.roommateDAO = dao;

        initializeComponents();
        layoutComponents();
    }

    private void initializeComponents() {
        minScoreSlider = new JSlider(0, 100, 40);
        minScoreSlider.setMajorTickSpacing(20);
        minScoreSlider.setMinorTickSpacing(10);
        minScoreSlider.setPaintTicks(true);
        minScoreSlider.setPaintLabels(true);

        minScoreLabel = new JLabel("Minimum Match Score: 40%");
        minScoreSlider.addChangeListener(e -> {
            int value = minScoreSlider.getValue();
            minScoreLabel.setText("Minimum Match Score: " + value + "%");
        });

        String[] columnNames = {"Rank", "Name", "Email", "Score", "Match Level"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        matchTable = new JTable(tableModel);
        matchTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        matchTable.setRowHeight(30);
        matchTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

        findMatchesButton = new JButton("Find Compatible Roommates");
        findMatchesButton.setBackground(new Color(33, 150, 243));
        findMatchesButton.setForeground(Color.WHITE);
        findMatchesButton.setFocusPainted(false);
        findMatchesButton.addActionListener(new FindMatchesListener());

        viewDetailsButton = new JButton("View Details");
        viewDetailsButton.setBackground(new Color(76, 175, 80));
        viewDetailsButton.setForeground(Color.WHITE);
        viewDetailsButton.setFocusPainted(false);
        viewDetailsButton.setEnabled(false);
        viewDetailsButton.addActionListener(new ViewDetailsListener());

        matchTable.getSelectionModel().addListSelectionListener(e -> {
            viewDetailsButton.setEnabled(matchTable.getSelectedRow() != -1);
        });
    }

    private void layoutComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Find Your Perfect Roommate");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(titleLabel, BorderLayout.NORTH);

        JPanel controlPanel = new JPanel(new BorderLayout(10, 10));
        controlPanel.setBorder(BorderFactory.createTitledBorder("Search Settings"));

        JPanel sliderPanel = new JPanel(new BorderLayout());
        sliderPanel.add(minScoreLabel, BorderLayout.NORTH);
        sliderPanel.add(minScoreSlider, BorderLayout.CENTER);

        controlPanel.add(sliderPanel, BorderLayout.CENTER);
        controlPanel.add(findMatchesButton, BorderLayout.SOUTH);

        add(controlPanel, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(matchTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Compatible Roommates"));
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(viewDetailsButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private class FindMatchesListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (!roommateDAO.hasPreferences(currentUserId)) {
                JOptionPane.showMessageDialog(RoommateMatchPanel.this,
                        "Please set your preferences first before finding matches!",
                        "No Preferences Found",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            findMatchesButton.setEnabled(false);
            findMatchesButton.setText("Searching...");

            SwingWorker<List<CompatibilityResult>, Void> worker =
                new SwingWorker<List<CompatibilityResult>, Void>() {

                @Override
                protected List<CompatibilityResult> doInBackground() throws Exception {
                    double minScore = minScoreSlider.getValue();
                    return roommateDAO.findCompatibleRoommates(currentUserId, minScore);
                }

                @Override
                protected void done() {
                    try {
                        currentMatches = get();
                        displayMatches(currentMatches);

                        if (currentMatches.isEmpty()) {
                            JOptionPane.showMessageDialog(RoommateMatchPanel.this,
                                    "No compatible roommates found.\nTry lowering the minimum score.",
                                    "No Matches",
                                    JOptionPane.INFORMATION_MESSAGE);
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(RoommateMatchPanel.this,
                                "Error finding matches: " + ex.getMessage(),
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                    } finally {
                        findMatchesButton.setEnabled(true);
                        findMatchesButton.setText("Find Compatible Roommates");
                    }
                }
            };

            worker.execute();
        }
    }

    private void displayMatches(List<CompatibilityResult> matches) {
        tableModel.setRowCount(0);

        int rank = 1;
        for (CompatibilityResult match : matches) {
            Object[] row = {
                rank++,
                match.getUserName(),
                match.getUserEmail(),
                match.getFormattedScore(),
                match.getCompatibilityLevel()
            };
            tableModel.addRow(row);
        }
    }

    private class ViewDetailsListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = matchTable.getSelectedRow();
            if (selectedRow == -1 || currentMatches == null) {
                return;
            }

            CompatibilityResult selected = currentMatches.get(selectedRow);
            showDetailsDialog(selected);
        }
    }

    private void showDetailsDialog(CompatibilityResult result) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            "Roommate Details", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(500, 400);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(33, 150, 243));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel nameLabel = new JLabel(result.getUserName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 20));
        nameLabel.setForeground(Color.WHITE);

        JLabel scoreLabel = new JLabel(result.getFormattedScore() + " Compatible");
        scoreLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        scoreLabel.setForeground(Color.WHITE);

        headerPanel.add(nameLabel, BorderLayout.NORTH);
        headerPanel.add(scoreLabel, BorderLayout.SOUTH);

        dialog.add(headerPanel, BorderLayout.NORTH);

        JPanel detailsPanel = new JPanel(new GridLayout(8, 2, 10, 10));
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        addDetailRow(detailsPanel, "Email:", result.getUserEmail());
        addDetailRow(detailsPanel, "Budget Range:", "₹" + result.getUserPreferences().getBudgetMin() + " - ₹" + result.getUserPreferences().getBudgetMax());
        addDetailRow(detailsPanel, "Food Type:", result.getUserPreferences().getFoodType());
        addDetailRow(detailsPanel, "Lifestyle:", result.getUserPreferences().getLifestyle());
        addDetailRow(detailsPanel, "Sleep Time:", result.getUserPreferences().getSleepTime());
        addDetailRow(detailsPanel, "Cleanliness:", result.getCleanliness());
        addDetailRow(detailsPanel, "Smoking:", result.getSmoking());
        addDetailRow(detailsPanel, "Pets:", result.getPets());

        dialog.add(detailsPanel, BorderLayout.CENTER);

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(ev -> dialog.dispose());
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(closeButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void addDetailRow(JPanel panel, String label, String value) {
        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel valueComp = new JLabel(value);
        valueComp.setFont(new Font("Arial", Font.PLAIN, 14));

        panel.add(labelComp);
        panel.add(valueComp);
    }
}
