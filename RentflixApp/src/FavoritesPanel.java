import javax.swing.*;
import java.awt.*;
import java.util.List;

public class FavoritesPanel extends JPanel {

    private RentflixApp app;
    private JPanel propertiesContainer;

    public FavoritesPanel(RentflixApp app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(ThemeColors.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initComponents();
        loadFavorites();
    }

    private void initComponents() {
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(ThemeColors.BACKGROUND);

        JLabel titleLabel = new JLabel("❤️ My Favorites");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(ThemeColors.TEXT_PRIMARY);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        // Properties container with grid layout
        propertiesContainer = new JPanel();
        propertiesContainer.setLayout(new GridLayout(0, 3, 20, 20));
        propertiesContainer.setBackground(ThemeColors.BACKGROUND);

        JScrollPane scrollPane = new JScrollPane(propertiesContainer);
        scrollPane.setBorder(null);
        scrollPane.setBackground(ThemeColors.BACKGROUND);
        scrollPane.getViewport().setBackground(ThemeColors.BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadFavorites() {
        propertiesContainer.removeAll();
        List<Property> favorites = app.getFavorites();

        if (favorites == null || favorites.isEmpty()) {
            JLabel noFavLabel = new JLabel("No favorites yet! Start browsing properties.");
            noFavLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            noFavLabel.setForeground(ThemeColors.TEXT_SECONDARY);
            noFavLabel.setHorizontalAlignment(SwingConstants.CENTER);
            propertiesContainer.setLayout(new BorderLayout());
            propertiesContainer.add(noFavLabel, BorderLayout.CENTER);
        } else {
            propertiesContainer.setLayout(new GridLayout(0, 3, 20, 20));
            for (Property property : favorites) {
                PropertyCard card = new PropertyCard(app, property);
                propertiesContainer.add(card);
            }
        }
        propertiesContainer.revalidate();
        propertiesContainer.repaint();
    }

    // Bug fix 2.2: Reload method
    public void reloadFavorites() {
        loadFavorites();
    }
}
