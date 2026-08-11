package com.kiit.sclfms.ui;

import com.kiit.sclfms.model.Item;
import com.kiit.sclfms.model.User;
import com.kiit.sclfms.store.DataStore;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {

    private final User currentUser;
    private final DataStore store = DataStore.getInstance();

    private static final String[] CATEGORIES = {
            "ID Card", "Electronics", "Wallet/Purse", "Books", "Bottle/Container", "Other"
    };

    // Search tab components
    private DefaultTableModel searchTableModel;
    private JTable searchTable;

    // My Reports tab components
    private DefaultTableModel myItemsModel;
    private DefaultTableModel myClaimsModel;

    public MainFrame(User user) {
        this.currentUser = user;

        setTitle("SCLFMS - Welcome, " + user.getFullName());
        setSize(720, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Report Lost Item", buildReportPanel(Item.Type.LOST));
        tabs.addTab("Report Found Item", buildReportPanel(Item.Type.FOUND));
        tabs.addTab("Search & Claim", buildSearchPanel());
        tabs.addTab("My Reports & Claims", buildMyReportsPanel());

        add(tabs);
        refreshSearchTable(null, "All");
        refreshMyReports();
    }

    // ---------------- Report Lost / Found ----------------

    private JPanel buildReportPanel(Item.Type type) {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField descField = new JTextField(25);
        JComboBox<String> categoryBox = new JComboBox<>(CATEGORIES);
        JTextField locationField = new JTextField(25);
        JTextField dateField = new JTextField(25);

        int row = 0;
        gbc.gridx = 0; gbc.gridy = row; panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; panel.add(descField, gbc); row++;

        gbc.gridx = 0; gbc.gridy = row; panel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1; panel.add(categoryBox, gbc); row++;

        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel(type == Item.Type.LOST ? "Last Known Location:" : "Location Found:"), gbc);
        gbc.gridx = 1; panel.add(locationField, gbc); row++;

        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel(type == Item.Type.LOST ? "Date Lost (dd-mm-yyyy):" : "Date Found (dd-mm-yyyy):"), gbc);
        gbc.gridx = 1; panel.add(dateField, gbc); row++;

        JButton submitBtn = new JButton(type == Item.Type.LOST ? "Report Lost Item" : "Report Found Item");
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        panel.add(submitBtn, gbc);

        submitBtn.addActionListener(e -> {
            String desc = descField.getText().trim();
            String location = locationField.getText().trim();
            String date = dateField.getText().trim();
            String category = (String) categoryBox.getSelectedItem();

            if (desc.isEmpty() || location.isEmpty() || date.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.");
                return;
            }

            store.reportItem(type, desc, category, location, date, currentUser.getUsername());
            JOptionPane.showMessageDialog(this, "Item reported successfully.");

            descField.setText("");
            locationField.setText("");
            dateField.setText("");

            refreshSearchTable(null, "All");
            refreshMyReports();
        });

        return panel;
    }

    // ---------------- Search & Claim ----------------

    private JPanel buildSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField keywordField = new JTextField(18);
        JComboBox<String> categoryFilter = new JComboBox<>();
        categoryFilter.addItem("All");
        for (String c : CATEGORIES) categoryFilter.addItem(c);
        JButton searchBtn = new JButton("Search");

        topPanel.add(new JLabel("Keyword:"));
        topPanel.add(keywordField);
        topPanel.add(new JLabel("Category:"));
        topPanel.add(categoryFilter);
        topPanel.add(searchBtn);

        searchTableModel = new DefaultTableModel(
                new Object[]{"ID", "Description", "Category", "Location", "Date", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        searchTable = new JTable(searchTableModel);
        JScrollPane scrollPane = new JScrollPane(searchTable);

        JButton claimBtn = new JButton("Raise Claim on Selected Item");

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(claimBtn, BorderLayout.SOUTH);

        searchBtn.addActionListener(e ->
                refreshSearchTable(keywordField.getText().trim(), (String) categoryFilter.getSelectedItem()));

        claimBtn.addActionListener(e -> {
            int row = searchTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select an item first.");
                return;
            }
            int itemId = (int) searchTableModel.getValueAt(row, 0);
            boolean ok = store.raiseClaim(itemId, currentUser.getUsername());
            if (ok) {
                JOptionPane.showMessageDialog(this,
                        "Claim raised. An administrator will verify it before hand-over.");
            } else {
                JOptionPane.showMessageDialog(this,
                        "Could not raise a claim on this item (it may already be claimed).");
            }
            refreshSearchTable(keywordField.getText().trim(), (String) categoryFilter.getSelectedItem());
            refreshMyReports();
        });

        return panel;
    }

    private void refreshSearchTable(String keyword, String category) {
        searchTableModel.setRowCount(0);
        List<Item> results = store.searchFoundItems(keyword, category);
        for (Item it : results) {
            searchTableModel.addRow(new Object[]{
                    it.getId(), it.getDescription(), it.getCategory(),
                    it.getLocation(), it.getDate(), it.getStatus()
            });
        }
    }

    // ---------------- My Reports & Claims ----------------

    private JPanel buildMyReportsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 8, 8));

        myItemsModel = new DefaultTableModel(
                new Object[]{"ID", "Type", "Description", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable myItemsTable = new JTable(myItemsModel);
        JPanel itemsPanel = new JPanel(new BorderLayout());
        itemsPanel.add(new JLabel("  Items I reported:"), BorderLayout.NORTH);
        itemsPanel.add(new JScrollPane(myItemsTable), BorderLayout.CENTER);

        myClaimsModel = new DefaultTableModel(
                new Object[]{"ID", "Description", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable myClaimsTable = new JTable(myClaimsModel);
        JPanel claimsPanel = new JPanel(new BorderLayout());
        claimsPanel.add(new JLabel("  Claims I raised:"), BorderLayout.NORTH);
        claimsPanel.add(new JScrollPane(myClaimsTable), BorderLayout.CENTER);

        panel.add(itemsPanel);
        panel.add(claimsPanel);

        return panel;
    }

    private void refreshMyReports() {
        myItemsModel.setRowCount(0);
        for (Item it : store.getItemsReportedBy(currentUser.getUsername())) {
            myItemsModel.addRow(new Object[]{it.getId(), it.getType(), it.getDescription(), it.getStatus()});
        }

        myClaimsModel.setRowCount(0);
        for (Item it : store.getClaimsRaisedBy(currentUser.getUsername())) {
            myClaimsModel.addRow(new Object[]{it.getId(), it.getDescription(), it.getStatus()});
        }
    }
}
