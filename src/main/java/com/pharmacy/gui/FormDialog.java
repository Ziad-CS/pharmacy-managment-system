package com.pharmacy.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class FormDialog extends JDialog {

    private final JPanel form = new JPanel();
    private final JLabel error = new JLabel(" ");
    private Runnable onSave;
    private final UiKit.Btn saveButton;

    public FormDialog(Window owner, String eyebrow, String title, String subtitle, int width) {
        super(owner, ModalityType.APPLICATION_MODAL);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CANVAS);
        root.setBorder(new EmptyBorder(24, 28, 20, 28));

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel eyebrowLabel = UiKit.eyebrow(eyebrow);
        eyebrowLabel.setAlignmentX(LEFT_ALIGNMENT);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.display(24));
        titleLabel.setForeground(Theme.INK);
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(Theme.body(12f));
        subtitleLabel.setForeground(Theme.INK_SOFT);
        subtitleLabel.setAlignmentX(LEFT_ALIGNMENT);
        head.add(eyebrowLabel);
        head.add(Box.createRigidArea(new Dimension(0, 7)));
        head.add(titleLabel);
        head.add(Box.createRigidArea(new Dimension(0, 5)));
        head.add(subtitleLabel);
        head.add(Box.createRigidArea(new Dimension(0, 18)));
        root.add(head, BorderLayout.NORTH);

        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        root.add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(10, 0, 0, 0));
        error.setFont(Theme.body(11.6f));
        error.setForeground(Theme.TERRACOTTA);
        footer.add(error, BorderLayout.NORTH);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        buttons.setOpaque(false);
        UiKit.Btn cancel = new UiKit.Btn("Cancel", UiKit.Kind.SECONDARY);
        cancel.addActionListener(e -> dispose());
        saveButton = new UiKit.Btn("Save", UiKit.Kind.PRIMARY);
        saveButton.addActionListener(e -> {
            if (onSave != null) {
                onSave.run();
            }
        });
        buttons.add(cancel);
        buttons.add(saveButton);
        footer.add(buttons, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        setSize(width, 200);
    }

    public void setSaveText(String text) {
        saveButton.setText(text);
        saveButton.setPreferredSize(new Dimension(
                saveButton.getFontMetrics(saveButton.getFont()).stringWidth(text) + 62, 38));
    }

    public void setOnSave(Runnable action) {
        this.onSave = action;
    }

    public void addRow(String label, JComponent field) {
        Widgets.FieldLabel caption = new Widgets.FieldLabel(label);
        caption.setAlignmentX(LEFT_ALIGNMENT);
        form.add(caption);
        form.add(Box.createRigidArea(new Dimension(0, 6)));
        field.setAlignmentX(LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(2000, 42));
        field.setPreferredSize(new Dimension(200, 42));
        form.add(field);
        form.add(Box.createRigidArea(new Dimension(0, 14)));
    }

    public void addPair(String leftLabel, JComponent left, String rightLabel, JComponent right) {
        JPanel row = new JPanel(new GridLayout(1, 2, 14, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(2000, 70));
        JPanel leftCell = new JPanel();
        leftCell.setOpaque(false);
        leftCell.setLayout(new BoxLayout(leftCell, BoxLayout.Y_AXIS));
        Widgets.FieldLabel l1 = new Widgets.FieldLabel(leftLabel);
        l1.setAlignmentX(LEFT_ALIGNMENT);
        left.setAlignmentX(LEFT_ALIGNMENT);
        left.setMaximumSize(new Dimension(2000, 42));
        left.setPreferredSize(new Dimension(120, 42));
        leftCell.add(l1);
        leftCell.add(Box.createRigidArea(new Dimension(0, 6)));
        leftCell.add(left);
        JPanel rightCell = new JPanel();
        rightCell.setOpaque(false);
        rightCell.setLayout(new BoxLayout(rightCell, BoxLayout.Y_AXIS));
        Widgets.FieldLabel l2 = new Widgets.FieldLabel(rightLabel);
        l2.setAlignmentX(LEFT_ALIGNMENT);
        right.setAlignmentX(LEFT_ALIGNMENT);
        right.setMaximumSize(new Dimension(2000, 42));
        right.setPreferredSize(new Dimension(120, 42));
        rightCell.add(l2);
        rightCell.add(Box.createRigidArea(new Dimension(0, 6)));
        rightCell.add(right);
        row.add(leftCell);
        row.add(rightCell);
        form.add(row);
        form.add(Box.createRigidArea(new Dimension(0, 14)));
    }

    public void showError(String message) {
        error.setText(message);
        revalidate();
        repaint();
    }

    public void finish() {
        int height = getContentPane().getPreferredSize().height;
        setSize(getWidth(), Math.max(320, height + 40));
        setLocationRelativeTo(getOwner());
    }
}
