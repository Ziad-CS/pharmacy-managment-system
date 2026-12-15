package com.pharmacy.reports;

import com.pharmacy.common.MenuUi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class ReportsUi extends MenuUi {

    private final ReportsService reportsService;
    private ReportsModel currentReport;

    private static final Color BG_LIGHT = new Color(244, 246, 249);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color PRIMARY_NAVY = new Color(25, 42, 86);
    private static final Color ACCENT_TEAL = new Color(16, 137, 111);
    private static final Color TEXT_MUTED = new Color(108, 117, 125);
    private static final Color BORDER_GRAY = new Color(222, 226, 230);

    // عناصر الواجهة
    private JButton btnSalesTab;
    private JButton btnInventoryTab;
    private JButton btnExpiryTab;
    private JTextField txtDateFilter;
    private JButton btnRunReport;
    private JButton btnSaveReport;

    private JLabel lblKpi1Title, lblKpi1Value, lblKpi1Sub;
    private JLabel lblKpi2Title, lblKpi2Value, lblKpi2Sub;
    private JLabel lblKpi3Title, lblKpi3Value, lblKpi3Sub;
    private JLabel lblTableHeader;

    private JTable reportTable;
    private DefaultTableModel tableModel;

    public ReportsUi() {
        this.reportsService = new ReportsService();
        this.reportsService.seedSampleDataIfEmpty(); // تعبئة بيانات تجريبية لو الملفات فاضية
        initCustomComponents();
        loadSalesReport(LocalDate.now()); // تحميل تقرير مبيعات اليوم افتراضياً
    }

    private void initCustomComponents() {
        setLayout(new BorderLayout(15, 15));
        setBackground(BG_LIGHT);
        setBorder(new EmptyBorder(20, 25, 20, 25));

        // ================= 1. الهيدر (العنوان + فلتر التاريخ) =================
        JPanel headerPanel = new JPanel(new BorderLayout(10, 10));
        headerPanel.setOpaque(false);

        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setOpaque(false);
        JLabel lblModule = new JLabel("MODULE 04  •  ANALYTICS & REPORTS");
        lblModule.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblModule.setForeground(ACCENT_TEAL);

        JLabel lblTitle = new JLabel("Pharmacy Reports");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblTitle.setForeground(PRIMARY_NAVY);
        titleBox.add(lblModule);
        titleBox.add(lblTitle);

        JPanel filterBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        filterBox.setOpaque(false);
        JLabel lblDate = new JLabel("Date (YYYY-MM-DD):");
        lblDate.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblDate.setForeground(TEXT_MUTED);

        txtDateFilter = new JTextField(LocalDate.now().toString(), 10);
        txtDateFilter.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtDateFilter.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_GRAY, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));

        btnRunReport = createStyledButton("Run Sales Report", PRIMARY_NAVY, Color.WHITE);
        btnSaveReport = createStyledButton("Save Report", ACCENT_TEAL, Color.WHITE);

        filterBox.add(lblDate);
        filterBox.add(txtDateFilter);
        filterBox.add(btnRunReport);
        filterBox.add(btnSaveReport);

        headerPanel.add(titleBox, BorderLayout.WEST);
        headerPanel.add(filterBox, BorderLayout.EAST);

        // ================= 2. التبويبات + بطاقات الإحصائيات (KPIs) =================
        JPanel topContent = new JPanel(new BorderLayout(12, 12));
        topContent.setOpaque(false);
        topContent.add(headerPanel, BorderLayout.NORTH);

        // شريط التبويبات
        JPanel tabsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tabsPanel.setOpaque(false);
        btnSalesTab = createStyledButton("Sales Report", PRIMARY_NAVY, Color.WHITE);
        btnInventoryTab = createStyledButton("Inventory Report", CARD_BG, PRIMARY_NAVY);
        btnExpiryTab = createStyledButton("Expiry Alerts", CARD_BG, PRIMARY_NAVY);

        tabsPanel.add(btnSalesTab);
        tabsPanel.add(btnInventoryTab);
        tabsPanel.add(btnExpiryTab);

        // بطاقات الـ KPI الثلاثة
        JPanel kpiGrid = new JPanel(new GridLayout(1, 3, 15, 0));
        kpiGrid.setOpaque(false);

        lblKpi1Title = new JLabel("TAKINGS");
        lblKpi1Value = new JLabel("EGP 0.00");
        lblKpi1Sub = new JLabel("for the chosen day");
        kpiGrid.add(createKpiCard(lblKpi1Title, lblKpi1Value, lblKpi1Sub));

        lblKpi2Title = new JLabel("RECEIPTS");
        lblKpi2Value = new JLabel("0");
        lblKpi2Sub = new JLabel("transactions issued");
        kpiGrid.add(createKpiCard(lblKpi2Title, lblKpi2Value, lblKpi2Sub));

        lblKpi3Title = new JLabel("UNITS SOLD");
        lblKpi3Value = new JLabel("0");
        lblKpi3Sub = new JLabel("items handed over");
        kpiGrid.add(createKpiCard(lblKpi3Title, lblKpi3Value, lblKpi3Sub));

        JPanel centerTop = new JPanel(new BorderLayout(12, 12));
        centerTop.setOpaque(false);
        centerTop.add(tabsPanel, BorderLayout.NORTH);
        centerTop.add(kpiGrid, BorderLayout.CENTER);

        topContent.add(centerTop, BorderLayout.CENTER);
        add(topContent, BorderLayout.NORTH);

        // ================= 3. جدول عرض التفاصيل =================
        JPanel tableCard = new JPanel(new BorderLayout(10, 10));
        tableCard.setBackground(CARD_BG);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_GRAY, 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));

        lblTableHeader = new JLabel("Transactions Details");
        lblTableHeader.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTableHeader.setForeground(PRIMARY_NAVY);
        tableCard.add(lblTableHeader, BorderLayout.NORTH);

        tableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        reportTable = new JTable(tableModel);
        reportTable.setRowHeight(32);
        reportTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        reportTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        reportTable.getTableHeader().setBackground(BG_LIGHT);
        reportTable.getTableHeader().setForeground(TEXT_MUTED);
        reportTable.setSelectionBackground(new Color(232, 240, 254));
        reportTable.setGridColor(BORDER_GRAY);

        DefaultTableCellRenderer padRenderer = new DefaultTableCellRenderer();
        padRenderer.setBorder(new EmptyBorder(0, 8, 0, 8));
        reportTable.setDefaultRenderer(Object.class, padRenderer);

        JScrollPane scrollPane = new JScrollPane(reportTable);
        scrollPane.setBorder(new LineBorder(BORDER_GRAY, 1));
        tableCard.add(scrollPane, BorderLayout.CENTER);

        add(tableCard, BorderLayout.CENTER);

        // ================= 4. ربط الأحداث (Action Listeners) =================
        btnSalesTab.addActionListener(e -> {
            highlightActiveTab(btnSalesTab);
            loadSalesReport(parseFilterDate());
        });

        btnInventoryTab.addActionListener(e -> {
            highlightActiveTab(btnInventoryTab);
            loadInventoryReport();
        });

        btnExpiryTab.addActionListener(e -> {
            highlightActiveTab(btnExpiryTab);
            loadExpiryReport();
        });

        btnRunReport.addActionListener(e -> {
            highlightActiveTab(btnSalesTab);
            loadSalesReport(parseFilterDate());
        });

        btnSaveReport.addActionListener(e -> {
            if (currentReport != null) {
                reportsService.saveReport(currentReport);
                JOptionPane.showMessageDialog(this,
                        "Report [" + currentReport.getReportId() + "] saved to data/REPORTS.txt successfully!",
                        "Report Saved", JOptionPane.INFORMATION_MESSAGE);
            }
        });
    }

    private LocalDate parseFilterDate() {
        String text = txtDateFilter.getText().trim();
        if (text.isEmpty() || text.equalsIgnoreCase("ALL")) {
            return null;
        }
        try {
            return LocalDate.parse(text);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Invalid date format! Showing all sales instead. Use YYYY-MM-DD.",
                    "Date Format", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    private void loadSalesReport(LocalDate date) {
        currentReport = reportsService.generateSalesReport(date);
        String[] stats = currentReport.getSummary().split("\\|");

        lblKpi1Title.setText("TAKINGS");
        lblKpi1Value.setText("EGP " + stats[0]);
        lblKpi1Sub.setText(stats[3]);

        lblKpi2Title.setText("RECEIPTS");
        lblKpi2Value.setText(stats[1]);
        lblKpi2Sub.setText("transactions issued");

        lblKpi3Title.setText("UNITS SOLD");
        lblKpi3Value.setText(stats[2]);
        lblKpi3Sub.setText("items handed over");

        lblTableHeader.setText("Sales Transactions (" + (date != null ? date : "All Time") + ")");
        updateTable(new String[]{"INVOICE", "DATE", "CASHIER", "CUSTOMER", "ITEMS", "TOTAL"}, currentReport);
    }

    private void loadInventoryReport() {
        currentReport = reportsService.generateInventoryReport();
        String[] stats = currentReport.getSummary().split("\\|");

        lblKpi1Title.setText("OUT OF STOCK");
        lblKpi1Value.setText(stats[0]);
        lblKpi1Sub.setText("items with 0 quantity");

        lblKpi2Title.setText("LOW STOCK");
        lblKpi2Value.setText(stats[1]);
        lblKpi2Sub.setText("below reorder threshold");

        lblKpi3Title.setText("HEALTHY STOCK");
        lblKpi3Value.setText(stats[2]);
        lblKpi3Sub.setText("available on shelf");

        lblTableHeader.setText("Inventory & Reorder Status");
        updateTable(new String[]{"CODE", "MEDICINE", "CATEGORY", "PRICE", "STOCK", "STATUS"}, currentReport);
    }

    private void loadExpiryReport() {
        currentReport = reportsService.generateExpiryReport();
        String[] stats = currentReport.getSummary().split("\\|");

        lblKpi1Title.setText("EXPIRED STOCK");
        lblKpi1Value.setText(stats[0]);
        lblKpi1Sub.setText("remove from shelf immediately");

        lblKpi2Title.setText("EXPIRING <= 30 DAYS");
        lblKpi2Value.setText(stats[1]);
        lblKpi2Sub.setText("sell or return soon");

        lblKpi3Title.setText("EXPIRING <= 90 DAYS");
        lblKpi3Value.setText(stats[2]);
        lblKpi3Sub.setText("upcoming expiry watch");

        lblTableHeader.setText("Medicine Shelf-Life & Expiry Alerts");
        updateTable(new String[]{"CODE", "MEDICINE", "STOCK", "EXPIRY DATE", "DAYS LEFT", "ALERT STATUS"}, currentReport);
    }

    private void updateTable(String[] columns, ReportsModel model) {
        tableModel.setDataVector(null, columns);
        for (String[] row : model.getTableRows()) {
            tableModel.addRow(row);
        }
    }

    private JPanel createKpiCard(JLabel title, JLabel value, JLabel sub) {
        JPanel card = new JPanel(new GridLayout(3, 1, 2, 4));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_GRAY, 1, true),
                new EmptyBorder(14, 18, 14, 18)
        ));

        title.setFont(new Font("SansSerif", Font.BOLD, 11));
        title.setForeground(TEXT_MUTED);

        value.setFont(new Font("SansSerif", Font.BOLD, 24));
        value.setForeground(PRIMARY_NAVY);

        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(TEXT_MUTED);

        card.add(title);
        card.add(value);
        card.add(sub);
        return card;
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(PRIMARY_NAVY, 1, true),
                new EmptyBorder(8, 16, 8, 16)
        ));
        return btn;
    }

    private void highlightActiveTab(JButton active) {
        JButton[] tabs = {btnSalesTab, btnInventoryTab, btnExpiryTab};
        for (JButton tab : tabs) {
            if (tab == active) {
                tab.setBackground(PRIMARY_NAVY);
                tab.setForeground(Color.WHITE);
            } else {
                tab.setBackground(CARD_BG);
                tab.setForeground(PRIMARY_NAVY);
            }
        }
    }

    // دالة main للتجربة المباشرة لشاشتك لوحدها قبل الدمج مع MainUi
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Pharmacy Management System - Reports Module Preview");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(980, 650);
            frame.setLocationRelativeTo(null);
            frame.setContentPane(new ReportsUi());
            frame.setVisible(true);
        });
    }
}
