import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Objects;

public class MainFrame extends JFrame {

    private enum CardName { OVERVIEW, DETAILS }

    // Match PreferencesPanel reddish-black gradient
    private static final Color COLOR_BG_TOP = new Color(18, 18, 18);
    private static final Color COLOR_BG_BOTTOM = new Color(45, 25, 25);
    private static final Color COLOR_CARD_BG = new Color(24, 24, 28);
    private static final Color COLOR_BORDER = new Color(64, 64, 72);
    private static final int FRAME_PADDING = 16;
    private static final int TRANSITION_DURATION_MS = 220;
    private static final int TRANSITION_FPS = 30;

    private CardLayout cardLayout;
    private JPanel cardPanel;

    private PreferencesOverviewPanel overviewPanel;
    private PreferencesPanel detailedPreferencesPanel;

    private volatile boolean isAnimating = false;
    private CardName currentCard = CardName.OVERVIEW;
    private float currentAlpha = 0.0f;

    public MainFrame(int currentUserId, RoommateDAO roommateDAO) {
        setTitle("RentFlix - Preferences");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(720, 540));
        setResizable(true);

        // Themed content pane with gradient and padding
        JPanel content = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, COLOR_BG_TOP, 0, getHeight(), COLOR_BG_BOTTOM);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        content.setBorder(new EmptyBorder(FRAME_PADDING, FRAME_PADDING, FRAME_PADDING, FRAME_PADDING));
        setContentPane(content);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setOpaque(false);
        cardPanel.setBorder(new EmptyBorder(12, 12, 12, 12));

        overviewPanel = new PreferencesOverviewPanel(currentUserId, roommateDAO);
        detailedPreferencesPanel = new PreferencesPanel(currentUserId, roommateDAO);

        cardPanel.add(overviewPanel, CardName.OVERVIEW.name());
        cardPanel.add(detailedPreferencesPanel, CardName.DETAILS.name());

        getContentPane().add(cardPanel, BorderLayout.CENTER);

        // Show detailed preferences on "+" click with animation
        overviewPanel.setAddPreferenceButtonListener(e -> showCard(CardName.DETAILS, true));

        // Save button callback: immediately switch with transition (any internal animation remains inside panel)
        detailedPreferencesPanel.setSaveAction(e -> showCard(CardName.OVERVIEW, true));

        // Back button to manually return without saving
        detailedPreferencesPanel.setBackButtonListener(e -> showCard(CardName.OVERVIEW, true));

        setVisible(true);
    }

    private void showCard(CardName target, boolean animated) {
        if (isAnimating || Objects.equals(currentCard, target)) {
            return;
        }
        Component from = getCardComponent(currentCard);
        Component to = getCardComponent(target);
        if (!animated || from == null || to == null) {
            cardLayout.show(cardPanel, target.name());
            currentCard = target;
            return;
        }
        animateFadeTransition(from, to, () -> {
            cardLayout.show(cardPanel, target.name());
            currentCard = target;
        });
    }

    private Component getCardComponent(CardName name) {
        switch (name) {
            case OVERVIEW: return overviewPanel;
            case DETAILS: return detailedPreferencesPanel;
            default: return null;
        }
    }

    private void animateFadeTransition(Component from, Component to, Runnable onComplete) {
        isAnimating = true;
        cardPanel.validate();
        Dimension size = cardPanel.getSize();
        if (size.width <= 0 || size.height <= 0) {
            isAnimating = false;
            onComplete.run();
            return;
        }

        BufferedImage fromImg = new BufferedImage(size.width, size.height, BufferedImage.TYPE_INT_ARGB);
        BufferedImage toImg = new BufferedImage(size.width, size.height, BufferedImage.TYPE_INT_ARGB);

        Graphics2D gFrom = fromImg.createGraphics();
        from.paintAll(gFrom);
        gFrom.dispose();

        // Show target offscreen to capture correct state
        cardLayout.show(cardPanel, (to == overviewPanel) ? CardName.OVERVIEW.name() : CardName.DETAILS.name());
        to.validate();
        Graphics2D gTo = toImg.createGraphics();
        to.paintAll(gTo);
        gTo.dispose();

        // Restore current visual state
        cardLayout.show(cardPanel, (from == overviewPanel) ? CardName.OVERVIEW.name() : CardName.DETAILS.name());

        JPanel overlay = new JPanel() {
            @Override public boolean isOpaque() { return false; }
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.drawImage(fromImg, 0, 0, null);
                Composite old = g2.getComposite();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, currentAlpha));
                g2.drawImage(toImg, 0, 0, null);
                g2.setComposite(old);
                g2.dispose();
            }
        };
        overlay.setOpaque(false);

        JLayeredPane layeredPane = getLayeredPane();
        Point p = SwingUtilities.convertPoint(cardPanel, 0, 0, layeredPane);
        overlay.setBounds(p.x, p.y, size.width, size.height);
        layeredPane.add(overlay, JLayeredPane.DRAG_LAYER);
        layeredPane.revalidate();
        layeredPane.repaint();

        int frames = Math.max(1, (TRANSITION_DURATION_MS * TRANSITION_FPS) / 1000);
        final int[] tick = {0};
        Timer timer = new Timer(1000 / TRANSITION_FPS, e -> {
            tick[0]++;
            currentAlpha = Math.min(1.0f, tick[0] / (float) frames);
            overlay.repaint();
            if (tick[0] >= frames) {
                ((Timer) e.getSource()).stop();
                layeredPane.remove(overlay);
                onComplete.run();
                isAnimating = false;
                layeredPane.revalidate();
                layeredPane.repaint();
            }
        });
        timer.setRepeats(true);
        timer.start();
    }

    // For testing only (initialize DB connection properly in your app)
    public static void main(String[] args) throws Exception {
        DatabaseManager dbManager = new DatabaseManager();
        RoommateDAO dao = new RoommateDAO(dbManager.getConnection());

        int exampleUserId = 1;
        SwingUtilities.invokeLater(() -> new MainFrame(exampleUserId, dao));
    }
}
