import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class PreferencesOverviewPanel extends JPanel {

    private static final Color COLOR_BG = new Color(24, 24, 28);
    private static final Color COLOR_CARD_BG = new Color(36, 36, 40);
    private static final Color COLOR_CARD_BG_HOVER = new Color(44, 44, 50);
    private static final Color COLOR_TEXT_PRIMARY = new Color(235, 235, 235);
    private static final Color COLOR_TEXT_SECONDARY = new Color(180, 180, 185);
    private static final Color COLOR_BORDER = new Color(64, 64, 72);
    private static final Color COLOR_ACCENT_RED = new Color(220, 53, 69);
    private static final Color COLOR_ACCENT_RED_BORDER = new Color(200, 30, 30);
    private static final int PANEL_PADDING = 24;
    private static final int ITEM_HEIGHT = 76;

    private final int currentUserId;
    private final RoommateDAO roommateDAO;

    private JButton addPreferenceButton;
    private JList<MatchItem> matchesList;
    private DefaultListModel<MatchItem> listModel;
    private JScrollPane scrollPane;

    private int hoverIndex = -1;

    public PreferencesOverviewPanel(int currentUserId, RoommateDAO dao) {
        this.currentUserId = currentUserId;
        this.roommateDAO = dao;

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(PANEL_PADDING, PANEL_PADDING, PANEL_PADDING, PANEL_PADDING));
        setBackground(COLOR_BG);

        addPreferenceButton = createPlusButton();

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        topPanel.setOpaque(false);
        topPanel.add(addPreferenceButton);

        JLabel titleLabel = new JLabel("Potential Roommate Matches");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(COLOR_TEXT_PRIMARY);
        topPanel.add(titleLabel);

        add(topPanel, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        matchesList = new JList<>(listModel);
        matchesList.setOpaque(true);
        matchesList.setBackground(COLOR_BG);
        matchesList.setCellRenderer(new MatchCellRenderer());
        matchesList.setFixedCellHeight(ITEM_HEIGHT);
        matchesList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        matchesList.setVisibleRowCount(-1);
        matchesList.setFocusable(false);

        matchesList.addMouseMotionListener(new MouseAdapter() {
            public void mouseMoved(MouseEvent e) {
                int idx = matchesList.locationToIndex(e.getPoint());
                if (idx != hoverIndex) {
                    hoverIndex = idx;
                    matchesList.repaint();
                }
            }
        });
        matchesList.addMouseListener(new MouseAdapter() {
            public void mouseExited(MouseEvent e) {
                if (hoverIndex != -1) {
                    hoverIndex = -1;
                    matchesList.repaint();
                }
            }
        });

        scrollPane = new JScrollPane(matchesList);
        scrollPane.setBorder(BorderFactory.createLineBorder(COLOR_BORDER, 1, true));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        loadMatches();
    }

    public void loadMatches() {
        listModel.clear();
        setListLoading(true);
        new SwingWorker<List<CompatibilityResult>, Void>() {
            protected List<CompatibilityResult> doInBackground() {
                try {
                    return roommateDAO.findCompatibleRoommates(currentUserId, 70);
                } catch (Exception ex) {
                    return null;
                }
            }
            protected void done() {
                try {
                    List<CompatibilityResult> matches = get();
                    if (matches == null || matches.isEmpty()) {
                        listModel.addElement(MatchItem.placeholder("No potential matches found."));
                    } else {
                        for (CompatibilityResult cr : matches) {
                            listModel.addElement(MatchItem.of(cr));
                        }
                    }
                } catch (Exception ex) {
                    listModel.addElement(MatchItem.placeholder("Error loading matches."));
                } finally {
                    setListLoading(false);
                }
            }
        }.execute();
    }

    private void setListLoading(boolean loading) {
        matchesList.setEnabled(!loading);
        scrollPane.setCursor(loading ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
    }

    private JButton createPlusButton() {
        JButton b = new JButton("+");
        b.setFont(new Font("Segoe UI", Font.BOLD, 24));
        b.setForeground(Color.BLACK);
        b.setBackground(COLOR_ACCENT_RED);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_ACCENT_RED_BORDER, 2, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setContentAreaFilled(true);
        b.setOpaque(true);
        b.addChangeListener(e -> {
            ButtonModel m = b.getModel();
            if (m.isRollover() || m.isPressed()) {
                b.setBackground(COLOR_ACCENT_RED.darker());
            } else {
                b.setBackground(COLOR_ACCENT_RED);
            }
        });
        return b;
    }

    public void setAddPreferenceButtonListener(ActionListener listener) {
        addPreferenceButton.addActionListener(listener);
    }

    private static class MatchItem {
        final CompatibilityResult data;
        final String message;
        final boolean placeholder;
        private MatchItem(CompatibilityResult data, String message, boolean placeholder) {
            this.data = data;
            this.message = message;
            this.placeholder = placeholder;
        }
        static MatchItem of(CompatibilityResult data) { return new MatchItem(data, null, false); }
        static MatchItem placeholder(String message) { return new MatchItem(null, message, true); }
    }

    private class MatchCellRenderer implements ListCellRenderer<MatchItem> {
        private final JPanel container = new JPanel(new BorderLayout(12, 8));
        private final JLabel nameLabel = new JLabel();
        private final JLabel scoreLabel = new JLabel();
        private final JButton messageButton = new JButton("Message");

        MatchCellRenderer() {
            container.setOpaque(true);
            container.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(COLOR_BORDER, 1, true),
                    new EmptyBorder(10, 12, 10, 12)
            ));

            nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            nameLabel.setForeground(COLOR_TEXT_PRIMARY);

            scoreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            scoreLabel.setForeground(COLOR_TEXT_SECONDARY);

            JPanel left = new JPanel(new GridLayout(2, 1));
            left.setOpaque(false);
            left.add(nameLabel);
            left.add(scoreLabel);

            styleMessageButton(messageButton);

            container.add(left, BorderLayout.CENTER);
            container.add(messageButton, BorderLayout.EAST);
        }

        public Component getListCellRendererComponent(JList<? extends MatchItem> list, MatchItem value, int index, boolean isSelected, boolean cellHasFocus) {
            boolean isHover = index == hoverIndex;

            if (value != null && value.placeholder) {
                nameLabel.setText(value.message);
                scoreLabel.setText("");
                messageButton.setVisible(false);
            } else if (value != null && value.data != null) {
                nameLabel.setText(value.data.getUserName());
                scoreLabel.setText(value.data.getFormattedScore());
                messageButton.setVisible(true);
                messageButton.putClientProperty("matchUserId", value.data.getUserId());
            }

            Color bg = isHover || isSelected ? COLOR_CARD_BG_HOVER : COLOR_CARD_BG;
            container.setBackground(bg);
            container.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 1, 3, 1, isHover ? COLOR_ACCENT_RED : COLOR_BORDER),
                    new EmptyBorder(10, 12, 10, 12)
            ));

            return container;
        }
    }

    private void styleMessageButton(JButton button) {
        button.setFocusPainted(false);
        button.setForeground(COLOR_TEXT_PRIMARY);
        button.setBackground(COLOR_BG);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_ACCENT_RED_BORDER, 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.addChangeListener(e -> {
            ButtonModel m = button.getModel();
            if (m.isRollover() || m.isPressed()) {
                button.setBackground(COLOR_CARD_BG);
            } else {
                button.setBackground(COLOR_BG);
            }
        });
        // TODO: Add your messaging logic here for button
    }
}
