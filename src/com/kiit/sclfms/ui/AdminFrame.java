package com.kiit.sclfms.ui;

import com.kiit.sclfms.model.Item;
import com.kiit.sclfms.model.User;
import com.kiit.sclfms.store.DataStore;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminFrame extends JFrame {

    private final DataStore store = DataStore.getInstance();

    private DefaultTableModel pendingClaimsModel;
    private JTable pendingClaimsTable;

    private DefaultTableModel allListingsModel;
    private JTable allListingsTable;

    public AdminFrame(User admin) {
        setTitle("SCLFMS - Administrator Panel");
        setSize(760, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Pending Claims", buildPendingClaimsPanel());
        tabs.addTab("All Listings", buildAllListingsPanel());

        add(tabs);

        refreshPendingClaims();
        refreshAllListings();
    }

    private JPanel buildPendingClaimsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        pendingClaimsModel = new DefaultTableModel(
                new Object[]{"ID", "Description", "Reported By", "Claimed By", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        pendingClaimsTable = new JTable(pendingClaimsModel);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton approveBtn = new JButton("Approve Claim (Verify Ownership)");
        JButton rejectBtn = new JButton("Reject Claim");
        JButton resolveBtn = new JButton("Mark Resolved (Item Handed Over)");

        buttonPanel.add(approveBtn);
        buttonPanel.add(rejectBtn);
        buttonPanel.add(resolveBtn);

        panel.add(new JScrollPane(pendingClaimsTable), BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        approveBtn.addActionListener(e -> {
            int id = getSelectedItemId(pendingClaimsTable, pendingClaimsModel);
            if (id == -1) return;
            store.approveClaim(id);
            refreshPendingClaims();
            refreshAllListings();
        });

        rejectBtn.addActionListener(e -> {
            int id = getSelectedItemId(pendingClaimsTable, pendingClaimsModel);
            if (id == -1) return;
            store.rejectClaim(id);
            refreshPendingClaims();
            refreshAllListings();
        });

        resolveBtn.addActionListener(e -> {
            int id = getSelectedItemId(pendingClaimsTable, pendingClaimsModel);
            if (id == -1) return;
            store.markResolved(id);
            refreshPendingClaims();
            refreshAllListings();
        });

        return panel;
    }

    private JPanel buildAllListingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        allListingsModel = new DefaultTableModel(
                new Object[]{"ID", "Type", "Description", "Category", "Reported By", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        allListingsTable = new JTable(allListingsModel);

        JButton removeBtn = new JButton("Remove Selected Listing");

        panel.add(new JScrollPane(allListingsTable), BorderLayout.CENTER);
        panel.add(removeBtn, BorderLayout.SOUTH);

        removeBtn.addActionListener(e -> {
            int id = getSelectedItemId(allListingsTable, allListingsModel);
            if (id == -1) return;
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Remove this listing permanently?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                store.removeListing(id);
                refreshAllListings();
                refreshPendingClaims();
            }
        });

        return panel;
    }

    private int getSelectedItemId(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row first.");
            return -1;
        }
        return (int) model.getValueAt(row, 0);
    }

    private void refreshPendingClaims() {
        pendingClaimsModel.setRowCount(0);
        List<Item> pending = store.getPendingClaims();
        for (Item it : pending) {
            pendingClaimsModel.addRow(new Object[]{
                    it.getId(), it.getDescription(), it.getReportedBy(),
                    it.getClaimedBy(), it.getStatus()
            });
        }
    }

    private void refreshAllListings() {
        allListingsModel.setRowCount(0);
        for (Item it : store.getAllItems()) {
            allListingsModel.addRow(new Object[]{
                    it.getId(), it.getType(), it.getDescription(),
                    it.getCategory(), it.getReportedBy(), it.getStatus()
            });
        }
    }
}
