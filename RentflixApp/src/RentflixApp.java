import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class RentflixApp extends JFrame {

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private NavigationPanel navigationPanel;
    private List<Property> properties;
    private List<Property> favorites;
    private String currentUser = "Student";
    private int currentUserId = -1;
    private String currencySymbol = "₹";
    private LocationService locationService;
    private DatabaseManager dbManager;

    // Panels for use in cards
    private RoommateDAO roommateDAO;
    private MatchingPreferencesPanel matchingPreferencesPanel;
    private FavoritesPanel favoritesPanel;

    public RentflixApp(int userId, String username, DatabaseManager sharedDbManager) {
    System.out.println("✅ RentflixApp launched with userId: " + userId + ", username: " + username);
    this.currentUserId = userId;
    this.currentUser = username;

    // ✅ Use the shared database connection instead of creating a new one
    this.dbManager = sharedDbManager;

    setTitle("RENTFLIX - Student Rental Platform");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(1280, 800);
    setLocationRelativeTo(null);
    setResizable(true);

    favorites = new ArrayList<>();
    locationService = new LocationService();

    try {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    } catch (Exception e) {
        e.printStackTrace();
    }

    initLocationAndProperties();
    initComponents();
    setVisible(true);
}

    private void initLocationAndProperties() {
        boolean allowed = locationService.requestLocationPermission();
        currencySymbol = locationService.getCurrencySymbol();
        if (!allowed) {
            System.out.println("❌ Location permission denied, defaulting to ₹ and generic data.");
        }
        properties = dbManager.getAllProperties();
        System.out.println("✅ Properties loaded from DB: " + properties.size());
        favorites = dbManager.getUserFavorites(currentUserId);
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(ThemeColors.BACKGROUND);

        navigationPanel = new NavigationPanel(this);
        mainPanel.add(navigationPanel, BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(ThemeColors.BACKGROUND);

        roommateDAO = new RoommateDAO(dbManager.getConnection());

        contentPanel.add(new IndexPanel(this), "INDEX");
        contentPanel.add(new BrowsePanel(this), "BROWSE");

        favoritesPanel = new FavoritesPanel(this); // Properly assigned here
        contentPanel.add(favoritesPanel, "FAVORITES");

        contentPanel.add(new CommunityPanel(this), "COMMUNITY");
        contentPanel.add(new StudentProfilePanel(this), "STUDENT_PROFILE");
        

        matchingPreferencesPanel = new MatchingPreferencesPanel(currentUserId, roommateDAO);
        contentPanel.add(matchingPreferencesPanel, "MATCHING_PREFERENCES");

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);
        SwingUtilities.invokeLater(() -> { showPanel("INDEX"); });
    }

    public void showPanel(String panelName) {
        System.out.println("Showing panel: " + panelName);
        cardLayout.show(contentPanel, panelName);
        if (navigationPanel != null) {
            navigationPanel.updateSelectedButton(panelName);
        }
    }

    public void showPropertyDetail(Property property) {
        Component[] comps = contentPanel.getComponents();
        for (Component c : comps) {
            if (c instanceof PropertyDetailPanel) contentPanel.remove(c);
        }
        PropertyDetailPanel detail = new PropertyDetailPanel(this, property);
        contentPanel.add(detail, "PROPERTY_DETAIL");
        cardLayout.show(contentPanel, "PROPERTY_DETAIL");
    }

    public List<Property> getProperties() { return properties; }
    public List<Property> getFavorites() { return favorites; }

    public void addProperty(Property p) {
        boolean success = dbManager.addProperty(p, currentUserId);
        if (success) {
            properties = dbManager.getAllProperties();
        }
    }

    public void toggleFavorite(Property p) {
        boolean isFav = isFavorite(p.getId());
        if (isFav) {
            favorites.removeIf(fp -> fp.getId() == p.getId());
            dbManager.removeFavorite(currentUserId, p.getId());
            p.setFavorite(false);
        } else {
            favorites.add(p);
            dbManager.addFavorite(currentUserId, p.getId());
            p.setFavorite(true);
        }
    }

    public boolean isFavorite(int propertyId) {
        for (Property fp : favorites) {
            if (fp.getId() == propertyId) return true;
        }
        return false;
    }

    // This is the correct bug-fixed method
    public void refreshFavoritesPanel() {
        if (favoritesPanel != null) {
            favorites = dbManager.getUserFavorites(currentUserId);
            favoritesPanel.reloadFavorites();
        }
    }

    public String getCurrentUser() { return currentUser; }
    public int getCurrentUserId() { return currentUserId; }
    public String getCurrencySymbol() { return currencySymbol; }
    public LocationService getLocationService() { return locationService; }
    public DatabaseManager getDB() { return dbManager; }
    public RoommateDAO getRoommateDAO() { return roommateDAO; }

    public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
        DatabaseManager dbManager = new DatabaseManager();
        new RentflixApp(1, "Test Student", dbManager);
    });
}
}

