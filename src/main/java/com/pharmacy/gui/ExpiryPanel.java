package com.pharmacy.gui;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import com.pharmacy.medicine.MedicineModel;
import com.pharmacy.medicine.MedicineService;
import com.pharmacy.user.UserModel;

public class ExpiryPanel extends JPanel implements Screen {

    private final MainFrame frame;
    private final UserModel actor;
    private final MedicineService medicineService = new MedicineService();
    private final UiKit.TableModel expiredModel = new UiKit.TableModel("", "Medicine", "Expired", "Stock", "Status");
    private final UiKit.TableModel soonModel = new UiKit.TableModel("", "Medicine", "Code", "Expires", "Days left", "Stock");
    private final JTable expiredTable = new JTable(expiredModel);
    private final JTable soonTable = new JTable(soonModel);

    public ExpiryPanel(MainFrame frame) {
        this.frame = frame;
        this.actor = frame.getUser();
        setOpaque(false);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        add(new Widgets.PageHeader("Module 03  -  Inventory", "Expiry watch",
                "Pull expired stock from the shelf and plan what expires next."),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;
        body.add(tiles(), gbc);
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        gbc.insets = new Insets(16, 0, 0, 0);
        body.add(tables(), gbc);
        add(body, BorderLayout.CENTER);
    }

    private JPanel tiles() {
        JPanel row = new JPanel(new GridLayout(1, 3, 16, 0));
        row.setOpaque(false);
        row.setPreferredSize(new java.awt.Dimension(600, 96));
        row.setMinimumSize(new java.awt.Dimension(400, 96));
        int expired = medicineService.expired().size();
        int soon30 = medicineService.expiringSoon(30).size();
        int soon90 = medicineService.expiringSoon(90).size();
        row.add(new Widgets.StatTile("Expired on the shelf", String.valueOf(expired),
                "remove before selling", Theme.TERRACOTTA, "alert"));
        row.add(new Widgets.StatTile("Expiring in 30 days", String.valueOf(soon30),
                "move these first", Theme.AMBER, "clock"));
        row.add(new Widgets.StatTile("Expiring in 90 days", String.valueOf(soon90),
                "plan returns with the supplier", Theme.PINE, "calendar"));
        return row;
    }

    private JPanel tables() {
        JPanel row = new JPanel(new GridLayout(1, 2, 16, 0));
        row.setOpaque(false);
        row.setMinimumSize(new java.awt.Dimension(400, 220));

        UiKit.Card expiredCard = new UiKit.Card(18, 22, 16, Theme.SURFACE);
        expiredCard.setLayout(new BorderLayout());
        expiredCard.add(new Widgets.CardTitle("Expired", "do not sell"), BorderLayout.NORTH);
        UiKit.styleTable(expiredTable);
        expiredTable.setRowHeight(50);
        UiKit.setWidths(expiredTable, 52, 210, 110, 70, 130);
        expiredTable.getColumnModel().getColumn(0).setPreferredWidth(52);
        expiredTable.getColumnModel().getColumn(0).setMaxWidth(52);
        expiredTable.getColumnModel().getColumn(0).setCellRenderer(new UiKit.ImageRenderer(34));
        expiredTable.getColumnModel().getColumn(1).setCellRenderer(
                new UiKit.CellRenderer(Theme.bodyMedium(12.2f), Theme.INK, SwingConstants.LEFT));
        for (int i = 2; i < 4; i++) {
            expiredTable.getColumnModel().getColumn(i).setCellRenderer(
                    new UiKit.CellRenderer(Theme.body(11.6f), Theme.INK_SOFT, SwingConstants.LEFT));
        }
        expiredTable.getColumnModel().getColumn(4).setCellRenderer(new UiKit.BadgeRenderer());
        expiredCard.add(UiKit.scroll(expiredTable), BorderLayout.CENTER);
        row.add(expiredCard);

        UiKit.Card soonCard = new UiKit.Card(18, 22, 16, Theme.SURFACE);
        soonCard.setLayout(new BorderLayout());
        soonCard.add(new Widgets.CardTitle("Expiring within 90 days", "soonest first"), BorderLayout.NORTH);
        UiKit.styleTable(soonTable);
        soonTable.setRowHeight(50);
        UiKit.setWidths(soonTable, 52, 230, 110, 130, 100, 80);
        soonTable.getColumnModel().getColumn(0).setPreferredWidth(52);
        soonTable.getColumnModel().getColumn(0).setMaxWidth(52);
        soonTable.getColumnModel().getColumn(0).setCellRenderer(new UiKit.ImageRenderer(34));
        soonTable.getColumnModel().getColumn(1).setCellRenderer(
                new UiKit.CellRenderer(Theme.bodyMedium(12.2f), Theme.INK, SwingConstants.LEFT));
        for (int i = 2; i < 6; i++) {
            soonTable.getColumnModel().getColumn(i).setCellRenderer(
                    new UiKit.CellRenderer(Theme.body(11.6f), Theme.INK_SOFT, SwingConstants.LEFT));
        }
        soonCard.add(UiKit.scroll(soonTable), BorderLayout.CENTER);
        row.add(soonCard);
        return row;
    }

    @Override
    public void onShow() {
        expiredModel.setRowCount(0);
        soonModel.setRowCount(0);
        List<MedicineModel> expired = new ArrayList<>(medicineService.expired());
        expired.sort((a, b) -> a.getExpiryDate().compareTo(b.getExpiryDate()));
        for (MedicineModel medicine : expired) {
            long days = -medicine.getDaysToExpiry();
            expiredModel.addRow(new Object[]{
                Images.forCategory(medicine.getCategory()),
                medicine.getName(),
                Theme.date(medicine.getExpiryDate()),
                String.valueOf(medicine.getQuantity()),
                UiKit.badge(days + " days ago", Theme.TERRACOTTA, Theme.TERRACOTTA_TINT)
            });
        }
        List<MedicineModel> soon = new ArrayList<>(medicineService.expiringSoon(90));
        soon.sort((a, b) -> Long.compare(a.getDaysToExpiry(), b.getDaysToExpiry()));
        for (MedicineModel medicine : soon) {
            long days = medicine.getDaysToExpiry();
            soonModel.addRow(new Object[]{
                Images.forCategory(medicine.getCategory()),
                medicine.getName(),
                medicine.getCode(),
                Theme.date(medicine.getExpiryDate()),
                days + " days",
                String.valueOf(medicine.getQuantity())
            });
        }
        if (expiredModel.getRowCount() == 0) {
            expiredModel.addRow(new Object[]{"", "Nothing is expired.", "", "",
                UiKit.badge("clear", Theme.GREEN, Theme.GREEN_TINT)});
        }
        if (soonModel.getRowCount() == 0) {
            soonModel.addRow(new Object[]{"", "Nothing expires in the next 90 days.", "", "", "", ""});
        }
    }
}