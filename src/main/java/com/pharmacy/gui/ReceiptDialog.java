package com.pharmacy.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;

public class ReceiptDialog extends JDialog {

    public ReceiptDialog(MainFrame frame, String receipt, String invoice) {
        super(frame, "Receipt " + invoice, true);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CANVAS);
        root.setBorder(new EmptyBorder(24, 26, 20, 26));

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel eyebrow = UiKit.eyebrow("Sale complete");
        eyebrow.setAlignmentX(LEFT_ALIGNMENT);
        JLabel title = new JLabel("Receipt " + invoice);
        title.setFont(Theme.display(23));
        title.setForeground(Theme.INK);
        title.setAlignmentX(LEFT_ALIGNMENT);
        JLabel subtitle = new JLabel("Stock has been updated. Hand this receipt to the customer.");
        subtitle.setFont(Theme.body(11.8f));
        subtitle.setForeground(Theme.INK_SOFT);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        head.add(eyebrow);
        head.add(Box.createRigidArea(new Dimension(0, 6)));
        head.add(title);
        head.add(Box.createRigidArea(new Dimension(0, 4)));
        head.add(subtitle);
        head.add(Box.createRigidArea(new Dimension(0, 14)));
        root.add(head, BorderLayout.NORTH);

        JTextArea area = new JTextArea(receipt);
        area.setEditable(false);
        area.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.PLAIN, 12));
        area.setForeground(Theme.INK);
        area.setBackground(Theme.SURFACE);
        area.setBorder(new EmptyBorder(16, 18, 16, 18));
        JScrollPane pane = new JScrollPane(area);
        pane.setBorder(null);
        pane.setPreferredSize(new Dimension(360, 380));
        root.add(pane, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.setBorder(new EmptyBorder(16, 0, 0, 0));
        UiKit.Btn copy = new UiKit.Btn("Copy text", UiKit.Kind.SECONDARY);
        copy.addActionListener(e -> {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(receipt), null);
            frame.flash("Receipt copied to the clipboard", false);
        });
        UiKit.Btn done = new UiKit.Btn("Done", UiKit.Kind.PRIMARY, "check");
        done.addActionListener(e -> dispose());
        buttons.add(copy);
        buttons.add(done);
        root.add(buttons, BorderLayout.SOUTH);

        setContentPane(root);
        pack();
        setLocationRelativeTo(frame);
    }
}
