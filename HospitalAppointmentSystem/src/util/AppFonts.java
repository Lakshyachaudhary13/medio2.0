package util;

import java.awt.Font;
import java.awt.GraphicsEnvironment;

/**
 * Font definitions for MediSlot UI.
 */
public final class AppFonts {
    private AppFonts() {}

    private static final String BASE = "Segoe UI";

    public static final Font HEADING_XL  = new Font(BASE, Font.BOLD,  28);
    public static final Font HEADING_LG  = new Font(BASE, Font.BOLD,  22);
    public static final Font HEADING_MD  = new Font(BASE, Font.BOLD,  18);
    public static final Font HEADING_SM  = new Font(BASE, Font.BOLD,  15);
    public static final Font SUBHEADING  = new Font(BASE, Font.PLAIN, 14);
    public static final Font BODY        = new Font(BASE, Font.PLAIN, 13);
    public static final Font BODY_BOLD   = new Font(BASE, Font.BOLD,  13);
    public static final Font SMALL       = new Font(BASE, Font.PLAIN, 12);
    public static final Font SMALL_BOLD  = new Font(BASE, Font.BOLD,  12);
    public static final Font LABEL       = new Font(BASE, Font.BOLD,  12);
    public static final Font BUTTON      = new Font(BASE, Font.BOLD,  13);
    public static final Font TABLE_HEADER= new Font(BASE, Font.BOLD,  13);
    public static final Font TABLE_CELL  = new Font(BASE, Font.PLAIN, 13);
    public static final Font STAT_NUMBER = new Font(BASE, Font.BOLD,  32);
    public static final Font STAT_LABEL  = new Font(BASE, Font.PLAIN, 13);
    public static final Font SIDEBAR_ITEM= new Font(BASE, Font.PLAIN, 14);
    public static final Font NAV_TITLE   = new Font(BASE, Font.BOLD,  16);
}
