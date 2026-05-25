package ui;
import core.BaseConverter;
import core.HistoryManager;

import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.io.IOException;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.*;

/**
 *  ╔══════════════════════════════════════════════════════════════╗
 *  ║   BASE CALCULATOR  —  ENGINEERING WORKSPACE  v3.0           ║
 *  ║   Redesigned with industrial-terminal aesthetic              ║
 *  ╚══════════════════════════════════════════════════════════════╝
 *
 *  Features:
 *   1. Keyboard shortcuts
 *   2. Live per-field validation with inline error indicators
 *   3. History export  →  TXT / CSV
 *   4. Scientific mode  (bitwise + advanced ops, animated reveal)
 *   5. Toast clipboard notifications
 *   6. Animated card entry + theme crossfade transitions
 *
 *  Design language: industrial terminal — deep charcoal surfaces,
 *  amber signal accent, monospaced data readouts, ruled separators,
 *  pixel-precise grid.  Unique and identifiable at a glance.
 */
public class DashboardFrame extends JFrame {

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    //  COMPONENT REGISTRY
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    // Structural containers
    private JPanel contentPane;
    private JPanel sideRail;          // Left sidebar  (branding + nav indicators)
    private JPanel workArea;          // Right work area
    private JPanel topBar;            // Top status bar
    private JPanel mainGrid;          // 2×2 card grid
    private JPanel footerStrip;       // Bottom readout strip
    private JPanel shortcutBar;       // Keyboard shortcut ribbon

    // Quadrant cards
    private JPanel q1Arithmetic, q2Conversion, q3Tips, q4History;
    private JPanel pnlLeftBtns, pnlRightBtns, pnlHistoryControls;
    private JPanel pnlLeftOutputs, pnlRightOutputs;
    private JPanel scientificPanel;

    // Input fields
    private JTextField txtLeftOp1, txtLeftOp2, txtLeftPreview;
    private JTextField txtLeftDec, txtLeftBin, txtLeftOct, txtLeftHex;
    private JTextField txtRightInput;
    private JTextField txtRightBin, txtRightOct, txtRightDec, txtRightHex;

    // Combo boxes
    private JComboBox<Integer> cbLeftBase1, cbLeftBase2, cbRightFrom, cbRightTo;
    private JComboBox<String>  cbLeftOp;

    // Labels
    private JLabel lblTitle, lblBuild, lblClock;
    private JLabel lblOp1, lblOp, lblOp2, lblPrev, lblRIn, lblFrom, lblHL;
    private JLabel lblLDec, lblLBin, lblLOct, lblLHex;
    private JLabel lblRDec, lblRBin, lblROct, lblRHex;
    private JLabel lblRightLargeOutput;
    private JLabel lblValidOp1, lblValidOp2, lblValidRight;
    private JLabel lblSciTag;

    // Text area
    private JTextArea txtTips;
    private JScrollPane scrollTips, scrollHistory;
    private DefaultListModel<HistoryManager.HistoryEntry> historyModel;
    private JList<HistoryManager.HistoryEntry> lstHistory;

    // Buttons — primary actions
    private JButton btnThemeToggle, btnSciToggle;
    private JButton btnLeftCalc,  btnLeftClear,  btnLeftCopy;
    private JButton btnRightConv, btnRightClear, btnRightCopy;
    private JButton btnDelSingle, btnClearAllHist, btnSystemRefresh;
    private JButton btnExportTXT, btnExportCSV;

    // Buttons — scientific mode
    private JButton btnSciMod, btnSciShl, btnSciShr;
    private JButton btnSciAnd, btnSciOr,  btnSciXor;
    private JButton btnSciNot, btnSciAbs, btnSciSqr;

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    //  STATE
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    private boolean isDarkMode  = true;
    private boolean isUpdating  = false;
    private boolean sciExpanded = false;
    private Timer   toastTimer;
    private Timer   clockTimer;

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    //  PALETTE  (5-token industrial system)
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    private Color C_BG;        // deep background
    private Color C_RAIL;      // sidebar / elevated surface
    private Color C_CARD;      // card surface
    private Color C_FIELD;     // input field background
    private Color C_BORDER;    // default border / rule line
    private Color C_TEXT;      // primary text
    private Color C_MUTED;     // secondary / label text
    private Color C_ACCENT;    // signal amber / primary action
    private Color C_ACCENT2;   // dimmed accent for hover rings
    private Color C_OK;        // validation pass
    private Color C_ERR;       // validation error / danger
    private Color C_WARN;      // warning amber

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    //  TYPOGRAPHY
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    private final Font F_DISPLAY   = new Font("Consolas",  Font.BOLD,  20);
    private final Font F_HEADING   = new Font("Segoe UI",  Font.BOLD,  11);
    private final Font F_LABEL     = new Font("Segoe UI",  Font.PLAIN, 12);
    private final Font F_LABEL_B   = new Font("Segoe UI",  Font.BOLD,  12);
    private final Font F_MONO      = new Font("Consolas",  Font.PLAIN, 13);
    private final Font F_MONO_BIG  = new Font("Consolas",  Font.BOLD,  26);
    private final Font F_MINI      = new Font("Consolas",  Font.PLAIN, 10);
    private final Font F_SCI_BTN   = new Font("Consolas",  Font.BOLD,  11);
    private final Font F_CLOCK     = new Font("Consolas",  Font.PLAIN, 11);

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    //  BOOT
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                DashboardFrame frame = new DashboardFrame();
                frame.setVisible(true);
            } catch (Exception e) { e.printStackTrace(); }
        });
    }

    public DashboardFrame() {
        setTitle("BASE CALCULATOR  //  ENGINEERING WORKSPACE");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(60, 40, 1380, 900);
        setMinimumSize(new Dimension(1200, 800));
        setLocationRelativeTo(null);

        syncPalette();
        buildUI();
        applyStyles();
        registerShortcuts();
        startClock();
        animateEntry();
    }

    // ══════════════════════════════════════════════════════════════
    //  BUILD  —  STRUCTURAL LAYOUT
    // ══════════════════════════════════════════════════════════════

    private void buildUI() {
        // Root: side-rail | work-area
        contentPane = new JPanel(new BorderLayout(0, 0));
        setContentPane(contentPane);

        buildSideRail();
        buildWorkArea();
        attachFilters();
        wireEvents();
    }

    // ── Side rail ────────────────────────────────────────────────
    private void buildSideRail() {
        sideRail = new JPanel();
        sideRail.setLayout(new BoxLayout(sideRail, BoxLayout.Y_AXIS));
        sideRail.setPreferredSize(new Dimension(172, 0));
        sideRail.setBorder(new EmptyBorder(24, 0, 16, 0));
        contentPane.add(sideRail, BorderLayout.WEST);

        // Logo block
        JPanel logoBlock = new JPanel();
        logoBlock.setLayout(new BoxLayout(logoBlock, BoxLayout.Y_AXIS));
        logoBlock.setOpaque(false);
        logoBlock.setBorder(new EmptyBorder(0, 20, 0, 12));
        logoBlock.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Monogram badge
        JLabel badge = new JLabel("BC") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_ACCENT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                g2.setColor(isDarkMode ? C_BG : Color.WHITE);
                g2.setFont(new Font("Consolas", Font.BOLD, 20));
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth()  - fm.stringWidth("BC")) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString("BC", x, y);
                g2.dispose();
            }
        };
        badge.setPreferredSize(new Dimension(44, 44));
        badge.setMaximumSize(new Dimension(44, 44));
        badge.setOpaque(false);
        logoBlock.add(badge);
        logoBlock.add(Box.createVerticalStrut(10));

        lblTitle = new JLabel("<html>BASE<br>CALC</html>");
        lblTitle.setFont(F_DISPLAY);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoBlock.add(lblTitle);

        lblBuild = new JLabel("v3.0  //  ENG WS");
        lblBuild.setFont(F_MINI);
        lblBuild.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoBlock.add(Box.createVerticalStrut(4));
        logoBlock.add(lblBuild);

        sideRail.add(logoBlock);
        sideRail.add(Box.createVerticalStrut(20));

        // Horizontal rule
        sideRail.add(makeHRule());
        sideRail.add(Box.createVerticalStrut(20));

        // Nav indicators — these are purely decorative labels showing active modules
        String[][] navItems = {
            { "01", "ARITHMETIC" },
            { "02", "CONVERSION" },
            { "03", "RULES & TIPS" },
            { "04", "HISTORY" }
        };
        for (String[] item : navItems) {
            JPanel navRow = new JPanel(new BorderLayout(8, 0));
            navRow.setOpaque(false);
            navRow.setMaximumSize(new Dimension(172, 32));
            navRow.setAlignmentX(Component.LEFT_ALIGNMENT);
            navRow.setBorder(new EmptyBorder(2, 20, 2, 12));

            JLabel numLbl = new JLabel(item[0]);
            numLbl.setFont(F_MINI);
            numLbl.setForeground(C_ACCENT);
            numLbl.setPreferredSize(new Dimension(18, 20));

            JLabel nameLbl = new JLabel(item[1]);
            nameLbl.setFont(F_MINI);
            navRow.add(numLbl, BorderLayout.WEST);
            navRow.add(nameLbl, BorderLayout.CENTER);
            // accent left stripe on first item
            if (item[0].equals("01")) {
                navRow.setBorder(BorderFactory.createCompoundBorder(
                    new MatteBorder(0, 3, 0, 0, C_ACCENT),
                    new EmptyBorder(2, 17, 2, 12)
                ));
            }
            sideRail.add(navRow);
            sideRail.add(Box.createVerticalStrut(4));
        }

        sideRail.add(Box.createVerticalGlue());
        sideRail.add(makeHRule());
        sideRail.add(Box.createVerticalStrut(12));

        // Clock
        lblClock = new JLabel("00:00:00");
        lblClock.setFont(F_CLOCK);
        lblClock.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblClock.setBorder(new EmptyBorder(0, 20, 0, 0));
        sideRail.add(lblClock);
        sideRail.add(Box.createVerticalStrut(12));

        // Theme + Sci toggle at bottom of rail
        btnThemeToggle = railBtn("LIGHT MODE");
        btnSciToggle   = railBtn("⚗  SCIENTIFIC");
        sideRail.add(btnThemeToggle);
        sideRail.add(Box.createVerticalStrut(6));
        sideRail.add(btnSciToggle);
    }

    // ── Work area ────────────────────────────────────────────────
    private void buildWorkArea() {
        workArea = new JPanel(new BorderLayout(0, 0));
        workArea.setBorder(new EmptyBorder(0, 0, 0, 0));
        contentPane.add(workArea, BorderLayout.CENTER);

        buildTopBar();
        buildMainGrid();
        buildFooterStrip();
    }

    // ── Top status bar ───────────────────────────────────────────
    private void buildTopBar() {
        topBar = new JPanel(new BorderLayout(0, 0));
        topBar.setBorder(new EmptyBorder(14, 18, 10, 18));
        workArea.add(topBar, BorderLayout.NORTH);

        // Shortcut ribbon
        shortcutBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        shortcutBar.setOpaque(false);
        String[][] shortcuts = {
            {"Ctrl+↵","CALC"}, {"Ctrl+K","CONV"}, {"Ctrl+L","CLEAR"},
            {"Ctrl+S","SCI"}, {"Ctrl+E","EXPORT"}, {"F5","REFRESH"}
        };
        for (int i = 0; i < shortcuts.length; i++) {
            if (i > 0) shortcutBar.add(makeSep());
            JPanel chip = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
            chip.setOpaque(false);
            JLabel key = new JLabel(shortcuts[i][0]);
            key.setFont(F_MINI);
            JLabel act = new JLabel(shortcuts[i][1]);
            act.setFont(F_MINI);
            chip.add(key); chip.add(act);
            shortcutBar.add(chip);
        }
        topBar.add(shortcutBar, BorderLayout.WEST);

        // Status indicator (right side)
        JLabel status = new JLabel("● SYSTEM ONLINE");
        status.setFont(F_MINI);
        topBar.add(status, BorderLayout.EAST);
    }

    // ── 2×2 card grid ───────────────────────────────────────────
    private void buildMainGrid() {
        mainGrid = new JPanel(new GridLayout(2, 2, 12, 12));
        mainGrid.setBorder(new EmptyBorder(0, 18, 10, 18));
        workArea.add(mainGrid, BorderLayout.CENTER);

        Integer[] bases = { 2, 8, 10, 16 };
        buildArithmeticCard(bases);
        buildConversionCard(bases);
        buildTipsCard();
        buildHistoryCard();
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    //  CARD 1  —  ARITHMETIC ENGINE
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    private void buildArithmeticCard(Integer[] bases) {
        q1Arithmetic = card("01  ARITHMETIC ENGINE");
        mainGrid.add(q1Arithmetic);

        JPanel body = cardBody();
        q1Arithmetic.add(body, BorderLayout.CENTER);

        body.setLayout(new GridBagLayout());
        GridBagConstraints g = gbc();

        // ─ Input 1 ─
        row(body, g, 0, fieldLabel("INPUT  01"),
            txtLeftOp1 = monoField(),
            cbLeftBase1 = baseCombo(bases, 10),
            lblValidOp1 = validDot());

        // ─ Operation row ─
        g.gridx=0; g.gridy=1; g.gridwidth=1; g.weightx=0.0; g.insets=ins(6,14,4,6);
        body.add(fieldLabel("OPERATION"), g);
        cbLeftOp = new JComboBox<>(new String[]{ "+", "−", "×", "÷", "%", "<<", ">>", "&", "|", "^" });
        g.gridx=1; g.gridwidth=3; g.weightx=1.0; g.insets=ins(6,0,4,14);
        body.add(cbLeftOp, g);
        g.gridwidth=1;

        // ─ Input 2 ─
        row(body, g, 2, fieldLabel("INPUT  02"),
            txtLeftOp2 = monoField(),
            cbLeftBase2 = baseCombo(bases, 10),
            lblValidOp2 = validDot());

        // ─ Divider ─
        g.gridx=0; g.gridy=3; g.gridwidth=4; g.weightx=1.0; g.insets=ins(8,14,8,14);
        body.add(hRule(), g);

        // ─ Action buttons ─
        pnlLeftBtns = new JPanel(new GridLayout(1, 3, 8, 0));
        pnlLeftBtns.setOpaque(false);
        btnLeftCalc  = accentBtn("CALCULATE");
        btnLeftClear = ghostBtn("CLEAR");
        btnLeftCopy  = ghostBtn("COPY");
        pnlLeftBtns.add(btnLeftCalc);
        pnlLeftBtns.add(btnLeftClear);
        pnlLeftBtns.add(btnLeftCopy);
        g.gridy=4; g.insets=ins(0,14,8,14);
        body.add(pnlLeftBtns, g);

        // ─ Scientific panel (hidden) ─
        scientificPanel = buildSciPanel();
        g.gridy=5; g.insets=ins(0,14,4,14);
        body.add(scientificPanel, g);
        scientificPanel.setVisible(false);

        // ─ Expression track ─
        g.gridy=6; g.insets=ins(4,14,2,14);
        JLabel exprLbl = fieldLabel("EXPRESSION  TRACK");
        body.add(exprLbl, g);

        txtLeftPreview = monoField();
        txtLeftPreview.setEditable(false);
        g.gridy=7; g.insets=ins(2,14,14,14);
        body.add(txtLeftPreview, g);
        g.gridwidth=1;
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    //  CARD 2  —  BASE CONVERSION ENGINE
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    private void buildConversionCard(Integer[] bases) {
        q2Conversion = card("02  BASE CONVERSION ENGINE");
        mainGrid.add(q2Conversion);

        JPanel body = cardBody();
        q2Conversion.add(body, BorderLayout.CENTER);
        body.setLayout(new GridBagLayout());
        GridBagConstraints g = gbc();

        // Value input
        g.gridx=0; g.gridy=0; g.weightx=0; g.insets=ins(6,14,4,6);
        body.add(fieldLabel("VALUE  INPUT"), g);
        txtRightInput = monoField();
        g.gridx=1; g.gridwidth=2; g.weightx=1.0; g.insets=ins(6,0,4,6);
        body.add(txtRightInput, g);
        lblValidRight = validDot();
        g.gridx=3; g.gridwidth=1; g.weightx=0; g.insets=ins(6,0,4,14);
        body.add(lblValidRight, g);

        // Base mapping row
        g.gridx=0; g.gridy=1; g.weightx=0; g.insets=ins(6,14,4,6);
        body.add(fieldLabel("FROM  BASE"), g);
        cbRightFrom = baseCombo(bases, 10);
        g.gridx=1; g.weightx=0.5; g.insets=ins(6,0,4,6);
        body.add(cbRightFrom, g);
        cbRightTo = baseCombo(bases, 16);
        g.gridx=2; g.gridwidth=2; g.insets=ins(6,0,4,14);
        body.add(cbRightTo, g);
        g.gridwidth=1;

        // Divider
        g.gridx=0; g.gridy=2; g.gridwidth=4; g.weightx=1.0; g.insets=ins(8,14,8,14);
        body.add(hRule(), g);

        // Buttons
        pnlRightBtns = new JPanel(new GridLayout(1, 3, 8, 0));
        pnlRightBtns.setOpaque(false);
        btnRightConv  = accentBtn("CONVERT");
        btnRightClear = ghostBtn("CLEAR");
        btnRightCopy  = ghostBtn("COPY");
        pnlRightBtns.add(btnRightConv);
        pnlRightBtns.add(btnRightClear);
        pnlRightBtns.add(btnRightCopy);
        g.gridy=3; g.insets=ins(0,14,8,14);
        body.add(pnlRightBtns, g);

        // Result label
        g.gridy=4; g.insets=ins(4,14,2,14);
        body.add(fieldLabel("CONVERTED  OUTPUT"), g);

        // Large output display
        lblRightLargeOutput = new JLabel("——", SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g2d) {
                Graphics2D g2 = (Graphics2D) g2d.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_FIELD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                g2.setColor(C_BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 6, 6);
                g2.dispose();
                super.paintComponent(g2d);
            }
        };
        lblRightLargeOutput.setFont(F_MONO_BIG);
        lblRightLargeOutput.setOpaque(false);
        lblRightLargeOutput.setPreferredSize(new Dimension(200, 64));
        g.gridy=5; g.insets=ins(2,14,14,14); g.weighty=1.0; g.fill=GridBagConstraints.BOTH;
        body.add(lblRightLargeOutput, g);
        g.weighty=0; g.fill=GridBagConstraints.HORIZONTAL;
        g.gridwidth=1;
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    //  CARD 3  —  RULES & TIPS
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    private void buildTipsCard() {
        q3Tips = card("03  SYSTEM REFERENCE  &  RULES");
        mainGrid.add(q3Tips);

        txtTips = new JTextArea();
        txtTips.setEditable(false);
        txtTips.setFont(F_MONO);
        txtTips.setLineWrap(true);
        txtTips.setWrapStyleWord(true);
        txtTips.setMargin(new Insets(14, 16, 14, 16));
        txtTips.setText(
            "  BASE  CONSTRAINT  RULES\n" +
            "  ─────────────────────────────────────\n" +
            "  BIN  02  →  digits: 0, 1\n" +
            "  OCT  08  →  digits: 0 – 7\n" +
            "  DEC  10  →  digits: 0 – 9\n" +
            "  HEX  16  →  0 – 9  and  A – F\n\n" +
            "  SCIENTIFIC MODE  [Ctrl+S]\n" +
            "  ─────────────────────────────────────\n" +
            "  Bitwise: AND  OR  XOR  NOT(~)\n" +
            "  Shifts:  SHL(<<)  SHR(>>)\n" +
            "  Math:    MOD(%)  ABS  x²\n\n" +
            "  LIVE VALIDATION\n" +
            "  ─────────────────────────────────────\n" +
            "  Fields validate in real-time.\n" +
            "  ● = OK    ✕ = invalid char\n\n" +
            "  KEYBOARD SHORTCUTS\n" +
            "  ─────────────────────────────────────\n" +
            "  Ctrl+Enter  →  Calculate\n" +
            "  Ctrl+K      →  Convert\n" +
            "  Ctrl+L      →  Clear all fields\n" +
            "  Ctrl+S      →  Scientific mode\n" +
            "  Ctrl+E      →  Export history\n" +
            "  F5          →  System refresh\n\n" +
            "  COPY UTILITY\n" +
            "  ─────────────────────────────────────\n" +
            "  Copy buttons write to clipboard.\n" +
            "  Toast notification confirms action.\n\n" +
            "  HISTORY EXPORT  [Ctrl+E]\n" +
            "  ─────────────────────────────────────\n" +
            "  TXT  →  human-readable log\n" +
            "  CSV  →  spreadsheet-ready format"
        );

        scrollTips = new JScrollPane(txtTips);
        scrollTips.setBorder(BorderFactory.createEmptyBorder());
        scrollTips.setOpaque(false);
        q3Tips.add(scrollTips, BorderLayout.CENTER);
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    //  CARD 4  —  CALCULATION HISTORY
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    private void buildHistoryCard() {
        q4History = card("04  CALCULATION HISTORY");
        mainGrid.add(q4History);

        historyModel = new DefaultListModel<>();
        lstHistory   = new JList<>(historyModel);
        lstHistory.setFont(F_MONO);
        lstHistory.setFixedCellHeight(24);

        // Custom cell renderer for alternating rows
        lstHistory.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean hasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, hasFocus);
                l.setFont(F_MONO);
                l.setBorder(new EmptyBorder(2, 10, 2, 10));
                if (!isSelected) {
                    l.setBackground(index % 2 == 0 ? C_CARD : C_FIELD);
                    l.setForeground(C_TEXT);
                } else {
                    l.setBackground(C_ACCENT);
                    l.setForeground(isDarkMode ? C_BG : Color.WHITE);
                }
                return l;
            }
        });

        scrollHistory = new JScrollPane(lstHistory);
        scrollHistory.setBorder(BorderFactory.createEmptyBorder());
        q4History.add(scrollHistory, BorderLayout.CENTER);

        // Button strip — two rows
        JPanel histBtns = new JPanel(new GridLayout(2, 3, 6, 6));
        histBtns.setOpaque(false);
        histBtns.setBorder(new EmptyBorder(8, 14, 14, 14));
        btnDelSingle     = ghostBtn("DELETE");
        btnClearAllHist  = ghostBtn("CLEAR ALL");
        btnSystemRefresh = ghostBtn("REFRESH");
        btnExportTXT     = ghostBtn("EXPORT TXT");
        btnExportCSV     = ghostBtn("EXPORT CSV");
        histBtns.add(btnDelSingle); histBtns.add(btnClearAllHist); histBtns.add(btnSystemRefresh);
        histBtns.add(btnExportTXT); histBtns.add(btnExportCSV);    histBtns.add(new JLabel(""));
        pnlHistoryControls = histBtns;
        q4History.add(histBtns, BorderLayout.SOUTH);
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    //  FOOTER READOUT STRIP
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    private void buildFooterStrip() {
        footerStrip = new JPanel(new GridLayout(1, 2, 12, 0));
        footerStrip.setBorder(new EmptyBorder(0, 18, 14, 18));
        workArea.add(footerStrip, BorderLayout.SOUTH);

        pnlLeftOutputs  = readoutGroup("ARITHMETIC READOUT");
        pnlRightOutputs = readoutGroup("CONVERSION READOUT");

        // Left readouts
        txtLeftDec = roField(); txtLeftBin = roField();
        txtLeftOct = roField(); txtLeftHex = roField();
        lblLDec = readoutLabel("DEC"); lblLBin = readoutLabel("BIN");
        lblLOct = readoutLabel("OCT"); lblLHex = readoutLabel("HEX");
        populateReadoutGroup(pnlLeftOutputs,
            lblLDec, txtLeftDec, lblLBin, txtLeftBin,
            lblLOct, txtLeftOct, lblLHex, txtLeftHex);

        // Right readouts
        txtRightDec = roField(); txtRightBin = roField();
        txtRightOct = roField(); txtRightHex = roField();
        lblRDec = readoutLabel("DEC"); lblRBin = readoutLabel("BIN");
        lblROct = readoutLabel("OCT"); lblRHex = readoutLabel("HEX");
        populateReadoutGroup(pnlRightOutputs,
            lblRDec, txtRightDec, lblRBin, txtRightBin,
            lblROct, txtRightOct, lblRHex, txtRightHex);

        footerStrip.add(pnlLeftOutputs);
        footerStrip.add(pnlRightOutputs);
    }

    private JPanel readoutGroup(String title) {
        JPanel p = new JPanel(new GridLayout(2, 4, 6, 4));
        p.setOpaque(false);
        p.putClientProperty("title", title);
        return p;
    }

    private void populateReadoutGroup(JPanel g, JLabel l1, JTextField f1, JLabel l2, JTextField f2,
                                       JLabel l3, JTextField f3, JLabel l4, JTextField f4) {
        g.add(l1); g.add(f1); g.add(l2); g.add(f2);
        g.add(l3); g.add(f3); g.add(l4); g.add(f4);
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    //  SCIENTIFIC PANEL  (Feature 4)
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    private JPanel buildSciPanel() {
        JPanel sci = new JPanel(new GridLayout(2, 5, 5, 5));
        sci.setOpaque(false);
        btnSciMod = sciBtn("%"); btnSciShl = sciBtn("<<"); btnSciShr = sciBtn(">>");
        btnSciAnd = sciBtn("&"); btnSciOr  = sciBtn("|");  btnSciXor = sciBtn("^");
        btnSciNot = sciBtn("~"); btnSciAbs = sciBtn("ABS"); btnSciSqr = sciBtn("x²");
        lblSciTag = new JLabel("SCI MODE", SwingConstants.CENTER);
        lblSciTag.setFont(F_MINI);
        for (JButton b : new JButton[]{btnSciMod,btnSciShl,btnSciShr,btnSciAnd,btnSciOr,
                                        btnSciXor,btnSciNot,btnSciAbs,btnSciSqr,null}) {
            sci.add(b != null ? b : lblSciTag);
        }
        return sci;
    }

    // ══════════════════════════════════════════════════════════════
    //  FEATURE 1 — KEYBOARD SHORTCUTS
    // ══════════════════════════════════════════════════════════════
    private void registerShortcuts() {
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e -> {
            if (e.getID() != KeyEvent.KEY_PRESSED) return false;
            boolean ctrl = (e.getModifiersEx() & KeyEvent.CTRL_DOWN_MASK) != 0;
            int kc = e.getKeyCode();
            if (ctrl && (kc == KeyEvent.VK_ENTER || kc == KeyEvent.VK_EQUALS)) { btnLeftCalc.doClick(); return true; }
            if (ctrl && kc == KeyEvent.VK_K)  { btnRightConv.doClick(); return true; }
            if (ctrl && kc == KeyEvent.VK_L)  { clearAllFields(); return true; }
            if (ctrl && kc == KeyEvent.VK_S)  { toggleScientific(); return true; }
            if (ctrl && kc == KeyEvent.VK_E)  { showExportDialog(); return true; }
            if (kc == KeyEvent.VK_F5)         { btnSystemRefresh.doClick(); return true; }
            return false;
        });
    }

    // ══════════════════════════════════════════════════════════════
    //  FEATURE 2 — LIVE VALIDATION
    // ══════════════════════════════════════════════════════════════
    private void attachLiveValidation(JTextField field, JComboBox<Integer> combo, JLabel dot) {
        Runnable check = () -> {
            if (isUpdating) return;
            String err = BaseConverter.getLiveValidationError(field.getText().trim(), (int) combo.getSelectedItem());
            SwingUtilities.invokeLater(() -> applyValidationState(field, dot, err));
        };
        field.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { check.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { check.run(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { check.run(); }
        });
        combo.addActionListener(e -> check.run());
    }

    private void applyValidationState(JTextField field, JLabel dot, String error) {
        boolean ok = error == null || field.getText().trim().isEmpty();
        dot.setText(ok ? "●" : "✕");
        dot.setForeground(ok ? (field.getText().trim().isEmpty() ? C_MUTED : C_OK) : C_ERR);
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(ok ? C_BORDER : C_ERR, ok ? 1 : 2),
            new EmptyBorder(4, 8, 4, 8)));
        field.setToolTipText(ok ? null : error);
    }

    // ══════════════════════════════════════════════════════════════
    //  FEATURE 3 — EXPORT HISTORY
    // ══════════════════════════════════════════════════════════════
    private void showExportDialog() {
        if (HistoryManager.getHistory().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No history to export.", "Export", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Object[] opts = { "Export TXT", "Export CSV", "Cancel" };
        int ch = JOptionPane.showOptionDialog(this,
            HistoryManager.getHistory().size() + " entries — choose format:",
            "Export History", JOptionPane.YES_NO_CANCEL_OPTION,
            JOptionPane.QUESTION_MESSAGE, null, opts, opts[0]);
        if (ch == 0) exportHistory(false);
        else if (ch == 1) exportHistory(true);
    }

    private void exportHistory(boolean csv) {
        JFileChooser fc = new JFileChooser();
        String ext = csv ? "csv" : "txt";
        fc.setDialogTitle("Export as " + ext.toUpperCase());
        fc.setFileFilter(new FileNameExtensionFilter(ext.toUpperCase() + " files", ext));
        fc.setSelectedFile(new File("calc_history." + ext));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        String path = fc.getSelectedFile().getAbsolutePath();
        if (!path.endsWith("." + ext)) path += "." + ext;
        try {
            String out = csv ? HistoryManager.exportAsCSV(path) : HistoryManager.exportAsTXT(path);
            showToast("EXPORTED  →  " + new File(out).getName());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  FEATURE 4 — SCIENTIFIC MODE
    // ══════════════════════════════════════════════════════════════
    private void toggleScientific() {
        sciExpanded = !sciExpanded;
        btnSciToggle.setText(sciExpanded ? "⚗  BASIC MODE" : "⚗  SCIENTIFIC");
        scientificPanel.setVisible(sciExpanded);
        q1Arithmetic.revalidate();
        q1Arithmetic.repaint();
    }

    private void doSciBinaryOp(String op) {
        String s1 = txtLeftOp1.getText().trim(), s2 = txtLeftOp2.getText().trim();
        if (s1.isEmpty() || s2.isEmpty()) { errBox(); return; }
        int b1 = (int) cbLeftBase1.getSelectedItem(), b2 = (int) cbLeftBase2.getSelectedItem();
        try {
            String res = BaseConverter.performArithmetic(s1, s2, b1, b2, op);
            long   dec = Long.parseLong(res);
            txtLeftPreview.setText(s1 + "(B" + b1 + ") " + op + " " + s2 + "(B" + b2 + ")");
            fillLeftOutputs(dec, res);
            HistoryManager.addHistory(s1+"(B"+b1+")"+op+s2+"(B"+b2+")", res+" (DEC)");
            refreshHistory();
        } catch (Exception ex) { errBox(); }
    }

    private void doSciUnaryOp(String op) {
        String s1 = txtLeftOp1.getText().trim();
        if (s1.isEmpty()) { errBox(); return; }
        int b1 = (int) cbLeftBase1.getSelectedItem();
        try {
            String res = BaseConverter.performUnary(s1, b1, op);
            long   dec = Long.parseLong(res);
            txtLeftPreview.setText(op + "(" + s1 + " B" + b1 + ")");
            fillLeftOutputs(dec, res);
            HistoryManager.addHistory(op+"("+s1+" B"+b1+")", res+" (DEC)");
            refreshHistory();
        } catch (Exception ex) { errBox(); }
    }

    // ══════════════════════════════════════════════════════════════
    //  FEATURE 5 — TOAST NOTIFICATION
    // ══════════════════════════════════════════════════════════════
    private void showToast(String msg) {
        JWindow toast = new JWindow(this) {
            @Override public void paint(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_ACCENT);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.setColor(C_ACCENT2);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.dispose();
                super.paint(g);
            }
        };
        toast.setBackground(new Color(0, 0, 0, 0));

        JLabel lbl = new JLabel("  " + msg + "  ", SwingConstants.CENTER);
        lbl.setFont(F_LABEL_B);
        lbl.setForeground(isDarkMode ? C_BG : Color.WHITE);
        lbl.setOpaque(false);
        lbl.setBorder(new EmptyBorder(10, 18, 10, 18));
        toast.add(lbl);
        toast.pack();

        Rectangle fb = getBounds();
        toast.setLocation(fb.x + (fb.width - toast.getWidth()) / 2,
                          fb.y + fb.height - toast.getHeight() - 60);
        toast.setAlwaysOnTop(true);
        toast.setVisible(true);

        if (toastTimer != null && toastTimer.isRunning()) toastTimer.stop();
        final float[] op = {1.0f};
        final long t0 = System.currentTimeMillis();
        toastTimer = new Timer(25, ev -> {
            if (System.currentTimeMillis() - t0 < 1800) return;
            op[0] -= 0.055f;
            if (op[0] <= 0) { toast.dispose(); toastTimer.stop(); }
            else { try { toast.setOpacity(op[0]); } catch (Exception ignored) {} }
        });
        toastTimer.start();
    }

    // ══════════════════════════════════════════════════════════════
    //  FEATURE 6 — ANIMATED ENTRY + THEME CROSSFADE
    // ══════════════════════════════════════════════════════════════
    private void animateEntry() {
        JPanel[] cards = { q1Arithmetic, q2Conversion, q3Tips, q4History };
        for (int i = 0; i < cards.length; i++) {
            cards[i].setVisible(false);
            final JPanel c = cards[i];
            Timer t = new Timer(i * 100 + 80, e -> { c.setVisible(true); });
            t.setRepeats(false); t.start();
        }
    }

    private void animateTheme() {
        JPanel[] cards = { q1Arithmetic, q2Conversion, q3Tips, q4History };
        for (JPanel c : cards) {
            final Timer[] ft = {null};
            final float[] a = {1.0f};
            ft[0] = new Timer(16, ev -> {
                a[0] -= 0.12f;
                if (a[0] <= 0.1f) {
                    ft[0].stop();
                    applyStyles();
                    c.repaint();
                }
            });
            ft[0].start();
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  EVENT WIRING
    // ══════════════════════════════════════════════════════════════
    private void attachFilters() {
        attachBaseInputFilter(txtLeftOp1, cbLeftBase1);
        attachBaseInputFilter(txtLeftOp2, cbLeftBase2);
        attachBaseInputFilter(txtRightInput, cbRightFrom);
        attachLiveValidation(txtLeftOp1, cbLeftBase1, lblValidOp1);
        attachLiveValidation(txtLeftOp2, cbLeftBase2, lblValidOp2);
        attachLiveValidation(txtRightInput, cbRightFrom, lblValidRight);
    }

    private void wireEvents() {
        btnThemeToggle.addActionListener(e -> {
            isDarkMode = !isDarkMode;
            btnThemeToggle.setText(isDarkMode ? "LIGHT MODE" : "DARK  MODE");
            syncPalette();
            animateTheme();
        });

        btnSciToggle.addActionListener(e -> toggleScientific());

        btnLeftCalc.addActionListener(e -> doCalculate());
        btnRightConv.addActionListener(e -> updateDashboard());

        cbLeftBase1.addActionListener(e -> { isUpdating=true; txtLeftOp1.setText(""); isUpdating=false; });
        cbLeftBase2.addActionListener(e -> { isUpdating=true; txtLeftOp2.setText(""); isUpdating=false; });
        cbRightFrom.addActionListener(e -> resetRightOutputs());
        cbRightTo.addActionListener(e -> { if (!txtRightInput.getText().trim().isEmpty()) updateDashboard(); });

        txtRightInput.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { updateDashboard(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { updateDashboard(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateDashboard(); }
        });

        btnLeftClear.addActionListener(e  -> clearLeftFields());
        btnRightClear.addActionListener(e -> resetRightOutputs());
        btnLeftCopy.addActionListener(e   -> copyData(txtLeftDec.getText()));
        btnRightCopy.addActionListener(e  -> copyData(lblRightLargeOutput.getText()));

        btnDelSingle.addActionListener(e -> {
            int i = lstHistory.getSelectedIndex();
            if (i != -1) { HistoryManager.removeHistoryEntry(i); refreshHistory(); }
        });
        btnClearAllHist.addActionListener(e  -> { HistoryManager.clearAllHistory(); refreshHistory(); });
        btnExportTXT.addActionListener(e    -> exportHistory(false));
        btnExportCSV.addActionListener(e    -> exportHistory(true));
        btnSystemRefresh.addActionListener(e -> {
            clearAllFields();
            JOptionPane.showMessageDialog(this, "System synchronized.", "Refresh", JOptionPane.INFORMATION_MESSAGE);
        });

        btnSciMod.addActionListener(e -> doSciBinaryOp("%"));
        btnSciShl.addActionListener(e -> doSciBinaryOp("<<"));
        btnSciShr.addActionListener(e -> doSciBinaryOp(">>"));
        btnSciAnd.addActionListener(e -> doSciBinaryOp("&"));
        btnSciOr.addActionListener(e  -> doSciBinaryOp("|"));
        btnSciXor.addActionListener(e -> doSciBinaryOp("^"));
        btnSciNot.addActionListener(e -> doSciUnaryOp("~"));
        btnSciAbs.addActionListener(e -> doSciUnaryOp("ABS"));
        btnSciSqr.addActionListener(e -> doSciUnaryOp("POW2"));
    }

    // ══════════════════════════════════════════════════════════════
    //  CORE LOGIC  (all original logic preserved)
    // ══════════════════════════════════════════════════════════════
    private void doCalculate() {
        String s1 = txtLeftOp1.getText().trim(), s2 = txtLeftOp2.getText().trim();
        if (s1.isEmpty() || s2.isEmpty()) { errBox(); return; }
        int b1 = (int) cbLeftBase1.getSelectedItem(), b2 = (int) cbLeftBase2.getSelectedItem();
        String op = (String) cbLeftOp.getSelectedItem();
        if (!BaseConverter.validateInput(s1, b1) || !BaseConverter.validateInput(s2, b2)) { errBox(); return; }
        try {
            String res = BaseConverter.performArithmetic(s1, s2, b1, b2, op);
            long   dec = Long.parseLong(res);
            txtLeftPreview.setText(s1 + " (B"+b1+") " + op + " " + s2 + " (B"+b2+")");
            fillLeftOutputs(dec, res);
            HistoryManager.addHistory(s1+"(B"+b1+")"+op+s2+"(B"+b2+")", res+" (DEC)");
            refreshHistory();
        } catch (ArithmeticException ex) {
            JOptionPane.showMessageDialog(this, "Math Error: "+ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) { errBox(); }
    }

    public void updateDashboard() {
        if (isUpdating) return;
        String input = txtRightInput.getText().trim();
        if (input.isEmpty()) {
            lblRightLargeOutput.setText("——");
            txtRightBin.setText(""); txtRightOct.setText(""); txtRightDec.setText(""); txtRightHex.setText("");
            return;
        }
        int from = (int) cbRightFrom.getSelectedItem(), to = (int) cbRightTo.getSelectedItem();
        if (!BaseConverter.validateInput(input, from)) return;
        try {
            long   dec    = BaseConverter.convertToDecimal(input, from);
            String target = BaseConverter.convertFromDecimal(dec, to);
            lblRightLargeOutput.setText(target);
            txtRightDec.setText(BaseConverter.convertFromDecimal(dec, 10));
            txtRightBin.setText(BaseConverter.convertFromDecimal(dec, 2));
            txtRightOct.setText(BaseConverter.convertFromDecimal(dec, 8));
            txtRightHex.setText(BaseConverter.convertFromDecimal(dec, 16));
            HistoryManager.addHistory(input+" (B"+from+") → B"+to, target);
            refreshHistory();
        } catch (Exception ignored) {}
    }

    private void fillLeftOutputs(long dec, String decStr) {
        txtLeftDec.setText(decStr);
        txtLeftBin.setText(BaseConverter.convertFromDecimal(dec, 2));
        txtLeftOct.setText(BaseConverter.convertFromDecimal(dec, 8));
        txtLeftHex.setText(BaseConverter.convertFromDecimal(dec, 16));
    }

    private void clearLeftFields() {
        isUpdating = true;
        txtLeftOp1.setText(""); txtLeftOp2.setText(""); txtLeftPreview.setText("");
        txtLeftDec.setText(""); txtLeftBin.setText(""); txtLeftOct.setText(""); txtLeftHex.setText("");
        isUpdating = false;
    }

    private void clearAllFields() { clearLeftFields(); resetRightOutputs(); }

    private void resetRightOutputs() {
        boolean old = isUpdating; isUpdating = true;
        txtRightInput.setText(""); lblRightLargeOutput.setText("——");
        txtRightBin.setText(""); txtRightOct.setText(""); txtRightDec.setText(""); txtRightHex.setText("");
        isUpdating = old;
    }

    private void refreshHistory() {
        historyModel.clear();
        for (HistoryManager.HistoryEntry e : HistoryManager.getHistory()) historyModel.addElement(e);
        if (!historyModel.isEmpty()) lstHistory.ensureIndexIsVisible(historyModel.size()-1);
    }

    private void errBox() {
        JOptionPane.showMessageDialog(this, "Invalid or missing input.", "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    private void copyData(String text) {
        if (text == null || text.trim().isEmpty() || text.equals("——")) return;
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
        showToast("CLIPBOARD  ←  " + text);
    }

    private void attachBaseInputFilter(JTextField tf, JComboBox<Integer> cb) {
        ((AbstractDocument) tf.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override public void insertString(FilterBypass fb, int offset, String s, AttributeSet a) throws BadLocationException {
                if (valid(s, (int) cb.getSelectedItem(), offset == 0)) super.insertString(fb, offset, s.toUpperCase(), a);
            }
            @Override public void replace(FilterBypass fb, int offset, int len, String s, AttributeSet a) throws BadLocationException {
                if (valid(s, (int) cb.getSelectedItem(), offset == 0)) super.replace(fb, offset, len, s.toUpperCase(), a);
            }
            private boolean valid(String s, int base, boolean start) {
                if (s == null || s.isEmpty()) return true;
                int i = 0;
                if (start && s.charAt(0) == '-') { i = 1; if (s.length() == 1) return true; }
                for (; i < s.length(); i++) if (Character.digit(s.charAt(i), base) == -1) return false;
                return true;
            }
        });
    }

    // ══════════════════════════════════════════════════════════════
    //  CLOCK
    // ══════════════════════════════════════════════════════════════
    private void startClock() {
        clockTimer = new Timer(1000, e -> {
            java.time.LocalTime t = java.time.LocalTime.now();
            lblClock.setText(String.format("%02d:%02d:%02d", t.getHour(), t.getMinute(), t.getSecond()));
        });
        clockTimer.start();
    }

    // ══════════════════════════════════════════════════════════════
    //  PALETTE + STYLE APPLICATION
    // ══════════════════════════════════════════════════════════════
    private void syncPalette() {
        if (isDarkMode) {
            C_BG      = new Color(0x111518);   // near-black charcoal
            C_RAIL    = new Color(0x0D1117);   // darker sidebar
            C_CARD    = new Color(0x1C2128);   // elevated card
            C_FIELD   = new Color(0x161B22);   // input well
            C_BORDER  = new Color(0x30363D);   // rule lines
            C_TEXT    = new Color(0xE6EDF3);   // primary text
            C_MUTED   = new Color(0x8B949E);   // secondary text
            C_ACCENT  = new Color(0xF0A500);   // amber signal
            C_ACCENT2 = new Color(0xA06800);   // deep amber
            C_OK      = new Color(0x3FB950);   // green pass
            C_ERR     = new Color(0xF85149);   // red fail
            C_WARN    = new Color(0xD29922);   // yellow warn
        } else {
            C_BG      = new Color(0xF6F8FA);
            C_RAIL    = new Color(0xEAECEF);
            C_CARD    = new Color(0xFFFFFF);
            C_FIELD   = new Color(0xF0F2F5);
            C_BORDER  = new Color(0xD0D7DE);
            C_TEXT    = new Color(0x1F2328);
            C_MUTED   = new Color(0x656D76);
            C_ACCENT  = new Color(0xBF7A00);
            C_ACCENT2 = new Color(0x8A5500);
            C_OK      = new Color(0x1A7F37);
            C_ERR     = new Color(0xCF222E);
            C_WARN    = new Color(0x9A6700);
        }
    }

    private void applyStyles() {
        contentPane.setBackground(C_BG);

        // Side rail
        sideRail.setBackground(C_RAIL);
        lblTitle.setForeground(C_ACCENT);
        lblBuild.setForeground(C_MUTED);
        lblClock.setForeground(C_MUTED);
        styleRailBtn(btnThemeToggle);
        styleRailBtn(btnSciToggle);
        // Nav item labels in rail
        for (Component c : sideRail.getComponents()) {
            if (c instanceof JPanel) {
                JPanel row = (JPanel) c;
                row.setBackground(C_RAIL);
                for (Component cc : row.getComponents()) {
                    if (cc instanceof JLabel) ((JLabel) cc).setForeground(C_MUTED);
                }
            }
        }

        // Top bar
        topBar.setBackground(C_BG);
        for (Component c : shortcutBar.getComponents()) {
            if (c instanceof JPanel) {
                ((JPanel) c).setBackground(C_BG);
                for (Component cc : ((JPanel) c).getComponents()) {
                    if (cc instanceof JLabel) {
                        JLabel l = (JLabel) cc;
                        String t = l.getText();
                        boolean isKey = t.startsWith("Ctrl") || t.equals("F5");
                        l.setForeground(isKey ? C_ACCENT : C_MUTED);
                    }
                }
            }
            if (c instanceof JSeparator) c.setForeground(C_BORDER);
        }
        // status label (right of topBar)
        for (Component c : topBar.getComponents()) {
            if (c instanceof JLabel) {
                JLabel l = (JLabel) c;
                if (l.getText().contains("ONLINE")) l.setForeground(C_OK);
            }
        }

        // Work area + grid bg
        workArea.setBackground(C_BG);
        mainGrid.setBackground(C_BG);
        footerStrip.setBackground(C_BG);

        // Cards
        styleCard(q1Arithmetic, "01  ARITHMETIC ENGINE");
        styleCard(q2Conversion, "02  BASE CONVERSION ENGINE");
        styleCard(q3Tips,       "03  SYSTEM REFERENCE  &  RULES");
        styleCard(q4History,    "04  CALCULATION HISTORY");

        // Q1 internals
        styleCardBody(q1Arithmetic);
        styleCardBody(q2Conversion);

        // Labels
        for (JLabel l : new JLabel[]{lblOp1,lblOp,lblOp2,lblPrev,lblRIn,lblFrom,lblHL}) {
            if (l != null) l.setForeground(C_MUTED);
        }
        lblValidOp1.setForeground(C_MUTED);
        lblValidOp2.setForeground(C_MUTED);
        lblValidRight.setForeground(C_MUTED);

        // Large output
        lblRightLargeOutput.setForeground(C_ACCENT);

        // Fields
        for (JTextField tf : new JTextField[]{
                txtLeftOp1,txtLeftOp2,txtLeftPreview,
                txtLeftDec,txtLeftBin,txtLeftOct,txtLeftHex,
                txtRightInput,txtRightDec,txtRightBin,txtRightOct,txtRightHex}) {
            if (tf != null) applyFieldStyle(tf);
        }

        // Combos
        for (JComboBox<?> cb : new JComboBox[]{cbLeftBase1,cbLeftBase2,cbLeftOp,cbRightFrom,cbRightTo}) {
            if (cb != null) applyComboStyle(cb);
        }

        // Buttons
        applyAccentBtn(btnLeftCalc);
        applyAccentBtn(btnRightConv);
        for (JButton b : new JButton[]{btnLeftClear,btnLeftCopy,btnRightClear,btnRightCopy,
                btnDelSingle,btnClearAllHist,btnSystemRefresh,btnExportTXT,btnExportCSV}) {
            if (b != null) applyGhostBtn(b);
        }
        // Sci buttons
        for (JButton b : new JButton[]{btnSciMod,btnSciShl,btnSciShr,btnSciAnd,btnSciOr,
                btnSciXor,btnSciNot,btnSciAbs,btnSciSqr}) {
            if (b != null) applySciBtn(b);
        }
        if (lblSciTag != null) { lblSciTag.setForeground(C_ACCENT); lblSciTag.setBackground(C_CARD); }

        // Sci panel + button sub-panels
        scientificPanel.setBackground(C_CARD);
        pnlLeftBtns.setBackground(C_CARD);
        pnlRightBtns.setBackground(C_CARD);
        pnlHistoryControls.setBackground(C_CARD);

        // Tips
        txtTips.setBackground(C_CARD);
        txtTips.setForeground(C_TEXT);
        txtTips.setCaretColor(C_ACCENT);
        scrollTips.setBackground(C_CARD);
        scrollTips.getViewport().setBackground(C_CARD);

        // History list
        lstHistory.setBackground(C_CARD);
        lstHistory.setForeground(C_TEXT);
        scrollHistory.setBackground(C_CARD);
        scrollHistory.getViewport().setBackground(C_CARD);
        scrollHistory.setBorder(BorderFactory.createEmptyBorder());

        // Footer readout groups
        styleReadoutGroup(pnlLeftOutputs,  "ARITHMETIC READOUT");
        styleReadoutGroup(pnlRightOutputs, "CONVERSION READOUT");
        for (JLabel l : new JLabel[]{lblLDec,lblLBin,lblLOct,lblLHex,lblRDec,lblRBin,lblROct,lblRHex}) {
            if (l != null) l.setForeground(C_MUTED);
        }

        contentPane.revalidate();
        contentPane.repaint();
    }

    // ── Style helpers ─────────────────────────────────────────────
    private void styleCard(JPanel card, String title) {
        card.setBackground(C_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(C_BORDER, 1),
            new EmptyBorder(0, 0, 0, 0)
        ));
        // Re-title via the card's north-label if present
        Component north = ((BorderLayout)card.getLayout()).getLayoutComponent(BorderLayout.NORTH);
        if (north instanceof JLabel) {
            JLabel titleLbl = (JLabel) north;
            titleLbl.setText("  " + title);
            titleLbl.setForeground(C_TEXT);
            titleLbl.setBackground(C_FIELD);
            titleLbl.setOpaque(true);
        }
    }

    private void styleCardBody(JPanel card) {
        Component center = ((BorderLayout)card.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        if (center instanceof JPanel) center.setBackground(C_CARD);
    }

    private void styleReadoutGroup(JPanel grp, String title) {
        grp.setBackground(C_CARD);
        grp.setBorder(BorderFactory.createTitledBorder(
            new LineBorder(C_BORDER, 1), "  " + title,
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Consolas", Font.PLAIN, 10), C_MUTED
        ));
    }

    private void styleRailBtn(JButton b) {
        b.setBackground(C_RAIL);
        b.setForeground(C_MUTED);
        b.setFont(F_MINI);
        b.setFocusPainted(false);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(172, 30));
        b.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(1, 0, 0, 0, C_BORDER),
            new EmptyBorder(6, 20, 6, 20)
        ));
    }

    private void applyFieldStyle(JTextField tf) {
        tf.setBackground(C_FIELD);
        tf.setForeground(C_TEXT);
        tf.setCaretColor(C_ACCENT);
        tf.setSelectionColor(C_ACCENT2);
        tf.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(C_BORDER, 1),
            new EmptyBorder(4, 8, 4, 8)));
    }

    private void applyComboStyle(JComboBox<?> cb) {
        cb.setBackground(C_FIELD);
        cb.setForeground(C_TEXT);
        cb.setFont(F_MONO);
        cb.setBorder(new LineBorder(C_BORDER, 1));
    }

    private void applyAccentBtn(JButton b) {
        b.setBackground(C_ACCENT);
        b.setForeground(isDarkMode ? C_BG : Color.WHITE);
        b.setFont(F_LABEL_B);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(C_ACCENT2, 1),
            new EmptyBorder(7, 18, 7, 18)));
    }

    private void applyGhostBtn(JButton b) {
        b.setBackground(C_CARD);
        b.setForeground(C_MUTED);
        b.setFont(F_MINI);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(C_BORDER, 1),
            new EmptyBorder(6, 12, 6, 12)));
    }

    private void applySciBtn(JButton b) {
        b.setBackground(C_FIELD);
        b.setForeground(C_ACCENT);
        b.setFont(F_SCI_BTN);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(C_ACCENT2, 1),
            new EmptyBorder(4, 8, 4, 8)));
    }

    // ══════════════════════════════════════════════════════════════
    //  WIDGET FACTORIES
    // ══════════════════════════════════════════════════════════════

    /** A card panel with BorderLayout, a header label north, and inset body area */
    private JPanel card(String title) {
        JPanel p = new JPanel(new BorderLayout(0, 0));

        JLabel hdr = new JLabel("  " + title, SwingConstants.LEFT);
        hdr.setFont(new Font("Consolas", Font.BOLD, 11));
        hdr.setOpaque(true);
        hdr.setPreferredSize(new Dimension(0, 30));
        hdr.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(0, 0, 1, 0, C_BORDER),
            new EmptyBorder(0, 10, 0, 10)
        ));
        p.add(hdr, BorderLayout.NORTH);
        return p;
    }

    private JPanel cardBody() {
        JPanel b = new JPanel();
        b.setOpaque(false);
        return b;
    }

    /** One input row: label | field | base combo | validation dot */
    private void row(JPanel panel, GridBagConstraints g, int gridy,
                     JLabel label, JTextField field, JComboBox<Integer> combo, JLabel dot) {
        g.gridx=0; g.gridy=gridy; g.gridwidth=1; g.weightx=0; g.insets=ins(6,14,4,6);
        panel.add(label, g);
        g.gridx=1; g.weightx=1.0; g.insets=ins(6,0,4,6);
        panel.add(field, g);
        g.gridx=2; g.weightx=0; g.insets=ins(6,0,4,6);
        panel.add(combo, g);
        g.gridx=3; g.weightx=0; g.insets=ins(6,0,4,14);
        panel.add(dot, g);
    }

    private JTextField monoField() {
        JTextField tf = new JTextField();
        tf.setFont(F_MONO);
        return tf;
    }

    private JTextField roField() {
        JTextField tf = monoField(); tf.setEditable(false); return tf;
    }

    private JComboBox<Integer> baseCombo(Integer[] items, int selected) {
        JComboBox<Integer> cb = new JComboBox<>(items);
        cb.setSelectedItem(selected);
        cb.setFont(F_MONO);
        cb.setPreferredSize(new Dimension(64, 28));
        return cb;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Consolas", Font.PLAIN, 10));
        return l;
    }

    private JLabel validDot() {
        JLabel l = new JLabel("●");
        l.setFont(new Font("Consolas", Font.BOLD, 14));
        l.setPreferredSize(new Dimension(16, 20));
        return l;
    }

    private JLabel readoutLabel(String text) {
        JLabel l = new JLabel(text, SwingConstants.RIGHT);
        l.setFont(new Font("Consolas", Font.PLAIN, 10));
        return l;
    }

    private JButton accentBtn(String text) {
        JButton b = new JButton(text); b.setFont(F_LABEL_B); b.setFocusPainted(false); return b;
    }

    private JButton ghostBtn(String text) {
        JButton b = new JButton(text); b.setFont(F_MINI); b.setFocusPainted(false); return b;
    }

    private JButton sciBtn(String text) {
        JButton b = new JButton(text); b.setFont(F_SCI_BTN); b.setFocusPainted(false); return b;
    }

    private JButton railBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(F_MINI);
        b.setFocusPainted(false);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(172, 30));
        return b;
    }

    private JPanel makeHRule() {
        JPanel r = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(C_BORDER);
                g.drawLine(20, getHeight()/2, getWidth()-12, getHeight()/2);
            }
        };
        r.setOpaque(false);
        r.setMaximumSize(new Dimension(172, 8));
        r.setAlignmentX(Component.LEFT_ALIGNMENT);
        return r;
    }

    private Component hRule() {
        JSeparator sep = new JSeparator();
        sep.setForeground(C_BORDER);
        return sep;
    }

    private Component makeSep() {
        JLabel s = new JLabel("  |  ");
        s.setFont(F_MINI);
        s.setForeground(C_BORDER);
        return s;
    }

    private GridBagConstraints gbc() {
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = ins(6, 14, 4, 14);
        return g;
    }

    private Insets ins(int t, int l, int b, int r) {
        return new Insets(t, l, b, r);
    }
}