package com.pharmacy.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

public final class Icons {

    private Icons() {
    }

    public static void paint(Graphics2D g, String name, int size, Color color) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.quality(g2);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(Math.max(1.4f, size / 12f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        double s = size / 24.0;
        g2.scale(s, s);
        if ("search".equals(name)) {
            g2.draw(new Ellipse2D.Double(4, 4, 12, 12));
            g2.draw(new Line2D.Double(15.2, 15.2, 20, 20));
        } else if ("plus".equals(name)) {
            g2.draw(new Line2D.Double(12, 5, 12, 19));
            g2.draw(new Line2D.Double(5, 12, 19, 12));
        } else if ("chevron".equals(name)) {
            g2.draw(new Line2D.Double(6, 9.5, 12, 15.5));
            g2.draw(new Line2D.Double(12, 15.5, 18, 9.5));
        } else if ("logout".equals(name)) {
            g2.draw(new Path2D.Double(new java.awt.geom.Rectangle2D.Double(4, 4, 9, 16)));
            g2.draw(new Line2D.Double(12, 12, 21, 12));
            g2.draw(new Line2D.Double(17, 8, 21, 12));
            g2.draw(new Line2D.Double(17, 16, 21, 12));
        } else if ("pill".equals(name)) {
            g2.rotate(Math.toRadians(-35), 12, 12);
            g2.draw(new RoundRectangle2D.Double(3, 8, 18, 8, 8, 8));
            g2.draw(new Line2D.Double(12, 8.4, 12, 15.6));
            g2.rotate(Math.toRadians(35), 12, 12);
        } else if ("box".equals(name)) {
            g2.draw(new Path2D.Double(new java.awt.geom.Rectangle2D.Double(3.5, 7, 17, 13)));
            g2.draw(new Line2D.Double(3.5, 11.5, 20.5, 11.5));
            g2.draw(new Path2D.Double(new java.awt.geom.Rectangle2D.Double(9, 3.5, 6, 4)));
        } else if ("chart".equals(name)) {
            g2.draw(new Line2D.Double(4, 20, 21, 20));
            g2.draw(new Line2D.Double(7, 20, 7, 12));
            g2.draw(new Line2D.Double(12, 20, 12, 6));
            g2.draw(new Line2D.Double(17, 20, 17, 15));
        } else if ("users".equals(name)) {
            g2.draw(new Ellipse2D.Double(8, 4, 8, 8));
            g2.draw(new Arc2D.Double(3, 13, 18, 14, 0, 180, Arc2D.OPEN));
        } else if ("truck".equals(name)) {
            g2.draw(new java.awt.geom.Rectangle2D.Double(2.5, 7, 12, 9));
            g2.draw(new Path2D.Double(new java.awt.geom.Rectangle2D.Double(14.5, 10, 6, 6)));
            g2.draw(new Ellipse2D.Double(5, 16, 3.5, 3.5));
            g2.draw(new Ellipse2D.Double(16, 16, 3.5, 3.5));
        } else if ("clock".equals(name)) {
            g2.draw(new Ellipse2D.Double(3.5, 3.5, 17, 17));
            g2.draw(new Line2D.Double(12, 7.5, 12, 12.5));
            g2.draw(new Line2D.Double(12, 12.5, 15.5, 14.5));
        } else if ("alert".equals(name)) {
            g2.draw(new Path2D.Double(new java.awt.geom.Rectangle2D.Double(4, 4, 16, 16)));
            g2.draw(new Line2D.Double(12, 8, 12, 13));
            g2.draw(new Line2D.Double(12, 16.2, 12, 16.4));
        } else if ("check".equals(name)) {
            g2.draw(new Line2D.Double(5, 12.5, 10, 17.5));
            g2.draw(new Line2D.Double(10, 17.5, 19.5, 6.5));
        } else if ("receipt".equals(name)) {
            g2.draw(new Path2D.Double(new java.awt.geom.Rectangle2D.Double(5, 3.5, 14, 17)));
            g2.draw(new Line2D.Double(8.5, 8, 15.5, 8));
            g2.draw(new Line2D.Double(8.5, 12, 15.5, 12));
            g2.draw(new Line2D.Double(8.5, 16, 13, 16));
        } else if ("edit".equals(name)) {
            g2.draw(new Line2D.Double(4, 20, 5.5, 15.5));
            g2.draw(new Line2D.Double(5.5, 15.5, 16, 5));
            g2.draw(new Line2D.Double(16, 5, 19, 8));
            g2.draw(new Line2D.Double(19, 8, 8.5, 18.5));
            g2.draw(new Line2D.Double(8.5, 18.5, 4, 20));
        } else if ("trash".equals(name)) {
            g2.draw(new Line2D.Double(4, 7, 20, 7));
            g2.draw(new Path2D.Double(new java.awt.geom.Rectangle2D.Double(6.5, 7, 11, 13)));
            g2.draw(new Line2D.Double(9.5, 4.5, 14.5, 4.5));
            g2.draw(new Line2D.Double(10, 11, 10, 16.5));
            g2.draw(new Line2D.Double(14, 11, 14, 16.5));
        } else if ("arrow-right".equals(name)) {
            g2.draw(new Line2D.Double(4, 12, 20, 12));
            g2.draw(new Line2D.Double(15, 7, 20, 12));
            g2.draw(new Line2D.Double(15, 17, 20, 12));
        } else if ("close".equals(name)) {
            g2.draw(new Line2D.Double(6, 6, 18, 18));
            g2.draw(new Line2D.Double(18, 6, 6, 18));
        } else if ("calendar".equals(name)) {
            g2.draw(new java.awt.geom.Rectangle2D.Double(3.5, 5.5, 17, 15));
            g2.draw(new Line2D.Double(3.5, 10.5, 20.5, 10.5));
            g2.draw(new Line2D.Double(8, 3.5, 8, 7));
            g2.draw(new Line2D.Double(16, 3.5, 16, 7));
        } else if ("cart".equals(name)) {
            g2.draw(new Line2D.Double(3, 4.5, 6, 4.5));
            g2.draw(new Path2D.Double(new java.awt.geom.Rectangle2D.Double(6, 7, 12, 8)));
            g2.draw(new Line2D.Double(6, 4.5, 7.5, 7));
            g2.draw(new Ellipse2D.Double(8, 17, 3, 3));
            g2.draw(new Ellipse2D.Double(15, 17, 3, 3));
        } else if ("shelf".equals(name)) {
            g2.draw(new Line2D.Double(3.5, 7.5, 20.5, 7.5));
            g2.draw(new Line2D.Double(3.5, 16.5, 20.5, 16.5));
            g2.draw(new java.awt.geom.Rectangle2D.Double(6, 9, 4, 7.5));
            g2.draw(new java.awt.geom.Rectangle2D.Double(13, 9, 4, 7.5));
        } else if ("home".equals(name)) {
            g2.draw(new Line2D.Double(3.5, 11, 12, 4));
            g2.draw(new Line2D.Double(12, 4, 20.5, 11));
            g2.draw(new Path2D.Double(new java.awt.geom.Rectangle2D.Double(6, 11, 12, 9.5)));
        }
        g2.dispose();
    }
}
