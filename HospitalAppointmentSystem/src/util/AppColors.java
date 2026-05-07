package util;

import java.awt.Color;

/**
 * Central color palette for MediSlot — Professional hospital theme.
 */
public final class AppColors {
    private AppColors() {}

    // Primary
    public static final Color PRIMARY      = new Color(0x2563EB); // Blue
    public static final Color PRIMARY_DARK = new Color(0x1D4ED8);
    public static final Color NAVY         = new Color(0x0F172A); // Dark Navy

    // Secondary
    public static final Color WHITE        = Color.WHITE;
    public static final Color LIGHT_GRAY   = new Color(0xF1F5F9);
    public static final Color BORDER_GRAY  = new Color(0xE2E8F0);
    public static final Color TEXT_MUTED   = new Color(0x64748B);
    public static final Color TEXT_BODY    = new Color(0x334155);
    public static final Color TEXT_HEADING = new Color(0x0F172A);

    // Accent
    public static final Color TEAL         = new Color(0x14B8A6);
    public static final Color TEAL_DARK    = new Color(0x0D9488);
    public static final Color RED          = new Color(0xDC2626);
    public static final Color RED_LIGHT    = new Color(0xFEE2E2);
    public static final Color GREEN        = new Color(0x16A34A);
    public static final Color GREEN_LIGHT  = new Color(0xDCFCE7);
    public static final Color ORANGE       = new Color(0xEA580C);
    public static final Color ORANGE_LIGHT = new Color(0xFED7AA);
    public static final Color YELLOW       = new Color(0xCA8A04);
    public static final Color YELLOW_LIGHT = new Color(0xFEF9C3);
    public static final Color BLUE_LIGHT   = new Color(0xDBEAFE);

    // Sidebar
    public static final Color SIDEBAR_BG      = new Color(0x0F172A);
    public static final Color SIDEBAR_HOVER   = new Color(0x1E293B);
    public static final Color SIDEBAR_ACTIVE  = new Color(0x2563EB);
    public static final Color SIDEBAR_TEXT    = new Color(0xCBD5E1);
    public static final Color SIDEBAR_HEADING = new Color(0x94A3B8);

    // Status colors
    public static Color statusColor(String status) {
        if (status == null) return TEXT_MUTED;
        switch (status.toUpperCase()) {
            case "PENDING":   return YELLOW;
            case "APPROVED":  return GREEN;
            case "REJECTED":  return RED;
            case "COMPLETED": return TEAL;
            case "CANCELLED": return TEXT_MUTED;
            default:          return TEXT_BODY;
        }
    }

    public static Color statusBackground(String status) {
        if (status == null) return LIGHT_GRAY;
        switch (status.toUpperCase()) {
            case "PENDING":   return YELLOW_LIGHT;
            case "APPROVED":  return GREEN_LIGHT;
            case "REJECTED":  return RED_LIGHT;
            case "COMPLETED": return new Color(0xCCFBF1);
            case "CANCELLED": return LIGHT_GRAY;
            default:          return LIGHT_GRAY;
        }
    }

    public static Color availabilityColor(String status) {
        if (status == null) return TEXT_MUTED;
        switch (status) {
            case "Available":   return GREEN;
            case "Unavailable": return RED;
            case "On Leave":    return ORANGE;
            default:            return TEXT_MUTED;
        }
    }
}
