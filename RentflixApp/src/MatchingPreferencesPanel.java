import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Objects;

public class MatchingPreferencesPanel extends JPanel {

    private enum CardName { OVERVIEW, DETAILS }

    private static final Color COLOR_BG_TOP = new Color(18, 18, 18);
    private static final Color COLOR_BG_BOTTOM = new Color(45, 25, 25);
    private static final int PANEL_PADDING = 16;
    private static final int TRANSITION_DURATION_MS = 220;
    private static final int TRANSITION_FPS = 30;

    private final CardLayout cardLayout;
    private final JPanel cardPanel;
    private final PreferencesOverviewPanel overviewPanel;
    private final PreferencesPanel preferencesPanel;
    private boolean isAnimating = false;
    private CardName currentCard = CardName.OVERVIEW;
    private float currentAlpha = 0.0f;

    public MatchingPreferencesPanel(int currentUserId, RoommateDAO roommateDAO) {
        setOpaque(true);
        setBackground(COLOR_BG_BOTTOM);
        setLayout(new BorderLayout());

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout) {
            @Override
            public boolean isOpaque() { return false; }
        };
        cardPanel.setBorder(new EmptyBorder(PANEL_PADDING, PANEL_PADDING, PANEL_PADDING, PANEL_PADDING));

        overviewPanel = new PreferencesOverviewPanel(currentUserId, roommateDAO);
        preferencesPanel = new PreferencesPanel(currentUserId, roommateDAO);

        cardPanel.add(overviewPanel, CardName.OVERVIEW.name());
        cardPanel.add(preferencesPanel, CardName.DETAILS.name());

        add(cardPanel, BorderLayout.CENTER);

        installListeners();
        showCard(CardName.OVERVIEW, false);
    }

    private void installListeners() {
        overviewPanel.setAddPreferenceButtonListener(e -> {
            preferencesPanel.loadExistingPreferences();
            showCard(CardName.DETAILS, true);
        });

        preferencesPanel.setSaveAction(e -> {
            overviewPanel.loadMatches();
            showCard(CardName.OVERVIEW, true);
        });

        preferencesPanel.setBackButtonListener(e -> showCard(CardName.OVERVIEW, true));
    }

    private void showCard(CardName target, boolean animated) {
        if (isAnimating || Objects.equals(currentCard, target))
            return;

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
        return switch (name) {
            case OVERVIEW -> overviewPanel;
            case DETAILS -> preferencesPanel;
        };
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

        // Temporarily show target card to capture its state
        cardLayout.show(cardPanel, (to == overviewPanel) ? CardName.OVERVIEW.name() : CardName.DETAILS.name());
        to.validate();
        Graphics2D gTo = toImg.createGraphics();
        to.paintAll(gTo);
        gTo.dispose();

        // Restore original
        cardLayout.show(cardPanel, (from == overviewPanel) ? CardName.OVERVIEW.name() : CardName.DETAILS.name());

        JPanel overlay = new JPanel() {
            @Override public boolean isOpaque() { return false; }
            @Override
            protected void paintComponent(Graphics g) {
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
        JRootPane root = SwingUtilities.getRootPane(cardPanel);

        if (root == null) {
            isAnimating = false;
            onComplete.run();
            return;
        }

        JLayeredPane layeredPane = root.getLayeredPane();
        Point p = SwingUtilities.convertPoint(cardPanel, 0, 0, layeredPane);
        overlay.setBounds(p.x, p.y, size.width, size.height);
        layeredPane.add(overlay, JLayeredPane.DRAG_LAYER);

        int frames = Math.max(1, (TRANSITION_DURATION_MS * TRANSITION_FPS) / 1000);
        final int[] tick = {0};

        Timer timer = new Timer(1000 / TRANSITION_FPS, e -> {
            tick[0]++;
            currentAlpha = Math.min(1.0f, tick[0] / (float) frames);
            overlay.repaint();
            if (tick[0] >= frames) {
                ((Timer) e.getSource()).stop();
                layeredPane.remove(overlay);
                isAnimating = false;
                onComplete.run();
                layeredPane.revalidate();
                layeredPane.repaint();
            }
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        GradientPaint paint = new GradientPaint(0, 0, COLOR_BG_TOP, 0, getHeight(), COLOR_BG_BOTTOM);
        g2.setPaint(paint);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
