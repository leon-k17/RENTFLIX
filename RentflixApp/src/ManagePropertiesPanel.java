import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.util.List;

public class ManagePropertiesPanel extends JPanel {
    private final PropertyDAO propertyDAO;
    private final int landlordId;
    private JPanel listPanel;

    public ManagePropertiesPanel(int landlordId, Connection dbConnection) {
        this.landlordId = landlordId;
        this.propertyDAO = new PropertyDAO(dbConnection);

        setLayout(new BorderLayout());
        setBackground(new Color(30, 0, 0)); // Rentflix dark

        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        JScrollPane scrollPane = new JScrollPane(listPanel);
        add(scrollPane, BorderLayout.CENTER);

        JButton addBtn = new JButton("Add Property");
        addBtn.addActionListener(e -> showAddDialog());
        add(addBtn, BorderLayout.SOUTH);

        refreshList();
    }

    private void refreshList() {
        listPanel.removeAll();
        try {
            List<Property> properties = propertyDAO.getPropertiesByLandlord(landlordId);
            for (Property p : properties) {
                listPanel.add(createPropertyRow(p));
            }
        } catch (Exception e) {
            listPanel.add(new JLabel("Error loading your properties."));
        }
        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel createPropertyRow(Property p) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row.setMaximumSize(new Dimension(900, 40));
        JLabel label = new JLabel(p.getTitle() + " | " + p.getAddress() + " | ₹" + p.getPrice() + " | " + p.getStatus());
        JButton deleteBtn = new JButton("Delete");
        deleteBtn.addActionListener(e -> handleDelete(p));
        row.add(label);
        row.add(deleteBtn);
        return row;
    }

    private void showAddDialog() {
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "Add Property", true);
        dialog.setSize(400, 600);
        dialog.setLayout(new GridLayout(0, 1, 7, 7));

        JTextField titleField = new JTextField();
        JTextField addressField = new JTextField();
        JTextField cityField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField bedroomsField = new JTextField();
        JTextField bathroomsField = new JTextField();
        JTextField imageUrlField = new JTextField();
        JTextField propertyTypeField = new JTextField();
        JTextArea descriptionArea = new JTextArea(3, 20);

        dialog.add(new JLabel("Title:"));
        dialog.add(titleField);
        dialog.add(new JLabel("Address:"));
        dialog.add(addressField);
        dialog.add(new JLabel("City:"));
        dialog.add(cityField);
        dialog.add(new JLabel("Price:"));
        dialog.add(priceField);
        dialog.add(new JLabel("Bedrooms:"));
        dialog.add(bedroomsField);
        dialog.add(new JLabel("Bathrooms:"));
        dialog.add(bathroomsField);
        dialog.add(new JLabel("Image URL:"));
        dialog.add(imageUrlField);
        dialog.add(new JLabel("Type:"));
        dialog.add(propertyTypeField);
        dialog.add(new JLabel("Description:"));
        dialog.add(new JScrollPane(descriptionArea));

        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> {
            try {
                Property p = new Property();
                p.setTitle(titleField.getText());
                p.setAddress(addressField.getText());
                p.setCity(cityField.getText());
                p.setPrice(Double.parseDouble(priceField.getText()));
                p.setBedrooms(Integer.parseInt(bedroomsField.getText()));
                p.setBathrooms(Integer.parseInt(bathroomsField.getText()));
                p.setImageUrl(imageUrlField.getText());
                p.setPropertyType(propertyTypeField.getText());
                p.setStatus("Active");
                p.setDescription(descriptionArea.getText());
                boolean success = propertyDAO.addProperty(p, landlordId);
                if (success) {
                    JOptionPane.showMessageDialog(dialog, "Property added!", "Done", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshList();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to add.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Check all fields. " + ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.add(saveBtn);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void handleDelete(Property p) {
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this property?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean ok = propertyDAO.deleteProperty(p.getId());
                if (ok) {
                    refreshList();
                } else {
                    JOptionPane.showMessageDialog(this, "Delete failed.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
