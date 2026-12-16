package com.pharmacy.gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public final class Theme {

    public static final Color CANVAS = new Color(0xF6, 0xF1, 0xE6);
    public static final Color SURFACE = new Color(0xFF, 0xFC, 0xF5);
    public static final Color SURFACE_ALT = new Color(0xFB, 0xF6, 0xEB);
    public static final Color LINE = new Color(0xE6, 0xDA, 0xC4);
    public static final Color LINE_SOFT = new Color(0xF0, 0xE7, 0xD6);
    public static final Color INK = new Color(0x23, 0x20, 0x1B);
    public static final Color INK_SOFT = new Color(0x6E, 0x66, 0x56);
    public static final Color INK_FAINT = new Color(0x9A, 0x92, 0x82);
    public static final Color PINE = new Color(0x1E, 0x4B, 0x3C);
    public static final Color PINE_DEEP = new Color(0x14, 0x35, 0x28);
    public static final Color PINE_TINT = new Color(0xE7, 0xEF, 0xE7);
    public static final Color TERRACOTTA = new Color(0xC0, 0x56, 0x2F);
    public static final Color TERRACOTTA_TINT = new Color(0xF9, 0xE7, 0xDF);
    public static final Color AMBER = new Color(0xB5, 0x82, 0x2A);
    public static final Color AMBER_TINT = new Color(0xF8, 0xEE, 0xDA);
    public static final Color GREEN = new Color(0x2F, 0x7A, 0x57);
    public static final Color GREEN_TINT = new Color(0xE4, 0xF0, 0xE8);
    public static final Color SHADOW = new Color(0x23, 0x20, 0x1B, 18);
    public static final Color CREAM = new Color(0xF6, 0xF1, 0xE6);

    private static final Map<String, Font> FONTS = new HashMap<>();
    private static final DecimalFormat MONEY = new DecimalFormat("#,##0.00");
    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter LONG_DATE = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy");

    private Theme() {
    }

    public static Font display(float size) {
        return font("lora-700.ttf", Font.BOLD, size, Font.SERIF);
    }

    public static Font displaySemi(float size) {
        return font("lora-600.ttf", Font.PLAIN, size, Font.SERIF);
    }

    public static Font displayRegular(float size) {
        return font("lora-400.ttf", Font.PLAIN, size, Font.SERIF);
    }

    public static Font body(float size) {
        return font("ws-400.ttf", Font.PLAIN, size, Font.SANS_SERIF);
    }

    public static Font bodyMedium(float size) {
        return font("ws-500.ttf", Font.PLAIN, size, Font.SANS_SERIF);
    }

    public static Font bodyBold(float size) {
        return font("ws-600.ttf", Font.BOLD, size, Font.SANS_SERIF);
    }

    public static Font bodyHeavy(float size) {
        return font("ws-700.ttf", Font.BOLD, size, Font.SANS_SERIF);
    }

    private static Font font(String file, int style, float size, String fallback) {
        String key = file + size;
        Font cached = FONTS.get(key);
        if (cached != null) {
            return cached;
        }
        Font loaded = null;
        try {
            InputStream stream = Theme.class.getResourceAsStream("/assets/fonts/" + file);
            if (stream != null) {
                loaded = Font.createFont(Font.TRUETYPE_FONT, stream).deriveFont(style, size);
                stream.close();
            }
        } catch (Exception ignored) {
            loaded = null;
        }
        if (loaded == null) {
            File disk = new File("assets/fonts/" + file);
            if (disk.isFile()) {
                try {
                    loaded = Font.createFont(Font.TRUETYPE_FONT, disk).deriveFont(style, size);
                } catch (Exception ignored) {
                    loaded = null;
                }
            }
        }
        if (loaded == null) {
            loaded = new Font(fallback, style, Math.round(size));
        }
        FONTS.put(key, loaded);
        return loaded;
    }

    public static Graphics2D quality(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        return g;
    }

    public static RoundRectangle2D round(double x, double y, double w, double h, double radius) {
        return new RoundRectangle2D.Double(x, y, w, h, radius, radius);
    }

    public static void card(Graphics2D g, int x, int y, int w, int h, int radius, Color fill, Color border) {
        g.setColor(SHADOW);
        g.fill(round(x, y + 2, w, h, radius));
        g.setColor(fill);
        g.fill(round(x, y, w, h, radius));
        if (border != null) {
            g.setColor(border);
            g.draw(round(x + 0.5, y + 0.5, w - 1, h - 1, radius));
        }
    }

    public static void tracked(Graphics2D g, String text, int x, int y, Font font, Color color, float tracking) {
        g.setFont(font);
        g.setColor(color);
        float cursor = x;
        for (int i = 0; i < text.length(); i++) {
            String ch = String.valueOf(text.charAt(i));
            g.drawString(ch, cursor, y);
            cursor += g.getFontMetrics().stringWidth(ch) + tracking;
        }
    }

    public static float trackedWidth(Graphics2D g, String text, Font font, float tracking) {
        g.setFont(font);
        float width = 0;
        for (int i = 0; i < text.length(); i++) {
            width += g.getFontMetrics().stringWidth(String.valueOf(text.charAt(i))) + tracking;
        }
        return width - tracking;
    }

    public static String money(double value) {
        return MONEY.format(value);
    }

    public static String date(LocalDate date) {
        return date == null ? "-" : date.format(SHORT_DATE);
    }

    public static String longDate(LocalDate date) {
        return date.format(LONG_DATE);
    }

    public static BufferedImage rounded(BufferedImage source, int width, int height, int radius) {
        BufferedImage out = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = quality(out.createGraphics());
        double scale = Math.max((double) width / source.getWidth(), (double) height / source.getHeight());
        int drawW = (int) Math.ceil(source.getWidth() * scale);
        int drawH = (int) Math.ceil(source.getHeight() * scale);
        int dx = (width - drawW) / 2;
        int dy = (height - drawH) / 2;
        g.setClip(round(0, 0, width, height, radius));
        g.drawImage(source, dx, dy, drawW, drawH, null);
        g.setClip(null);
        g.setColor(new Color(0, 0, 0, 20));
        g.draw(round(0.5, 0.5, width - 1, height - 1, radius));
        g.dispose();
        return out;
    }
}
