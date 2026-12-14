package com.careflow.gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

import static com.careflow.gui.UiTheme.BACKGROUND;
import static com.careflow.gui.UiTheme.BLUE;
import static com.careflow.gui.UiTheme.BORDER;
import com.careflow.gui.UiTheme.Card;
import static com.careflow.gui.UiTheme.GREEN;
import static com.careflow.gui.UiTheme.INK;
import static com.careflow.gui.UiTheme.MUTED;
import static com.careflow.gui.UiTheme.RED;
import static com.careflow.gui.UiTheme.STRIPE;
import com.careflow.gui.UiTheme.StatusRenderer;
import static com.careflow.gui.UiTheme.TEAL;
import static com.careflow.gui.UiTheme.TEAL_LIGHT;
import static com.careflow.gui.UiTheme.TEAL_TINT;
import static com.careflow.gui.UiTheme.button;
import static com.careflow.gui.UiTheme.font;
import static com.careflow.gui.UiTheme.label;
import static com.careflow.gui.UiTheme.money;
import static com.careflow.gui.UiTheme.readOnlyModel;
import static com.careflow.gui.UiTheme.secondaryButton;
import static com.careflow.gui.UiTheme.smooth;
import static com.careflow.gui.UiTheme.styleTable;
import com.careflow.model.Appointment;
import com.careflow.model.DashboardSummary;
import com.careflow.model.Doctor;
import com.careflow.model.Invoice;
import com.careflow.model.Medication;
import com.careflow.model.Patient;
import com.careflow.model.User;
import com.careflow.pattern.facade.IHospitalFacade;
import com.careflow.pattern.observer.HospitalEvent;
import com.careflow.pattern.observer.HospitalEventListener;

public class OverviewPanel extends JPanel implements HospitalEventListener {

    // ================= NAVIGATION =================

    public enum NavSection {
        OVERVIEW("Overview", null),
        PATIENTS("Patients", "PatientDirectoryPanel"),
        DOCTORS_DEPARTMENTS("Doctors & Depts", "DoctorDepartmentPanel"),
        APPOINTMENTS("Appointments", "AppointmentSchedulePanel"),
        LIVE_QUEUE("Live Queue", "LiveQueuePanel"),
        CONSULTATIONS("Consultations", "ConsultationPanel"),
        PHARMACY("Pharmacy", "PharmacyInventoryPanel"),
        BILLING("Billing", "BillingPanel"),
        REPORTS("Reports", "ReportsPanel"),
        USERS("Users & Roles", "UserManagementPanel");

        private final String label;
        private final String panelClassName;

        NavSection(String label, String panelClassName) {
            this.label = label;
            this.panelClassName = panelClassName;
        }

        public String getLabel() {
            return label;
        }

        public String getPanelClassName() {
            return panelClassName;
        }
    }

    public enum AppointmentAction { CHECK_IN, COMPLETE, CANCEL }

    private enum MetricsScope { DAY, TOTAL }

    private enum ScheduleFilter {
        ALL("All"),
        UPCOMING("Upcoming"),
        OVERDUE("Overdue"),
        COMPLETED("Completed"),
        CANCELLED("Cancelled");

        private final String label;

        ScheduleFilter(String label) {
            this.label = label;
        }
    }

    // ================= FORMATS & STATE =================

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("hh:mm a");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy");
    private static final DateTimeFormatter PILL_DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter SHORT_DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM");
    private static final DateTimeFormatter MONTH_YEAR_FORMAT = DateTimeFormatter.ofPattern("MMMM yyyy");

    private final IHospitalFacade facade;
    private LocalDate selectedDate;
    private int dayOffset;
    private NavSection activeSection = NavSection.OVERVIEW;
    private MetricsScope metricsScope = MetricsScope.DAY;
    private ScheduleFilter activeFilter = ScheduleFilter.ALL;

    private Supplier<List<String>> lowStockSource;
    private Supplier<DashboardSummary> totalSummarySource;
    private BiConsumer<Appointment, AppointmentAction> statusHandler;
    private Consumer<NavSection> navigationListener;
    private Runnable logoutListener;

    private final List<Appointment> shown = new ArrayList<>();
    private List<Appointment> dayAppointments = new ArrayList<>();
    private final Map<String, String> patientNameCache = new HashMap<>();
    private final Map<String, String> doctorNameCache = new HashMap<>();
    private DashboardSummary latestDaySummary;
    private TotalSnapshot cachedTotals;

    private final Timer autoRefresh = new Timer(60_000, e -> refreshDashboard());

    private final JPanel sidebarPanel = new JPanel();
    private final InitialsAvatar userAvatar = new InitialsAvatar();
    private final JLabel userNameLabel = label("Hospital Staff", Font.BOLD, 13, INK);
    private final JLabel userRoleLabel = label("Guest", Font.BOLD, 11, TEAL);
    private final CardLayout pagesLayout = new CardLayout();
    private final JPanel pagesPanel = new JPanel(pagesLayout);
    private final JPanel overviewPage = new JPanel(new BorderLayout(0, 16));
    private final Map<NavSection, NavButton> navButtons = new EnumMap<>(NavSection.class);
    private final Map<NavSection, JPanel> loadedPanels = new EnumMap<>(NavSection.class);

    private final JLabel dateLabel = label("", Font.PLAIN, 13, MUTED);
    private final JButton backToTodayBtn = createTodayPillButton();
    private final DateNavigator dateNavigator = new DateNavigator();

    private final JLabel metricsSectionTitle = label("Today's Snapshot", Font.BOLD, 14, INK);
    private final JLabel liveStatsHint = label("", Font.PLAIN, 12, MUTED);
    private final ScopeToggleButton dayScopeBtn = new ScopeToggleButton("Today");
    private final ScopeToggleButton totalScopeBtn = new ScopeToggleButton("All-Time");
    private final JPanel metricsPanel = new JPanel(new GridLayout(1, 4, 14, 0));

    private final JPanel chartPanel = new Card(null);
    private final JLabel scheduleTitle = label("", Font.BOLD, 15, INK);
    private final JLabel scheduleCountBadge = label("", Font.BOLD, 11, TEAL);
    private final JLabel scheduleActionHint = label("", Font.PLAIN, 11, MUTED);
    private final SearchBox searchBox = new SearchBox("Search patient or doctor...");
    private final Map<ScheduleFilter, FilterChip> filterChips = new EnumMap<>(ScheduleFilter.class);
    private final DefaultTableModel scheduleModel = readOnlyModel("Time", "Patient", "Doctor", "Status");
    private final JTable scheduleTable = new JTable(scheduleModel);
    private final JLabel statusLabel = label("Ready", Font.PLAIN, 11, MUTED);

    public OverviewPanel(IHospitalFacade facade) {
        if (facade == null) {
            throw new IllegalArgumentException("Hospital facade cannot be null.");
        }
        this.facade = facade;
        this.selectedDate = LocalDate.now();

        setLayout(new BorderLayout());
        setBackground(BACKGROUND);

        overviewPage.setBackground(BACKGROUND);
        overviewPage.setBorder(new EmptyBorder(22, 26, 14, 26));

        buildSidebar();
        buildHeader();
        buildContent();

        pagesPanel.setBackground(BACKGROUND);
        pagesPanel.add(overviewPage, NavSection.OVERVIEW.name());
        loadedPanels.put(NavSection.OVERVIEW, overviewPage);

        add(sidebarPanel, BorderLayout.WEST);
        add(pagesPanel, BorderLayout.CENTER);

        styleTable(scheduleTable);
        scheduleTable.setRowHeight(38);
        scheduleTable.setAutoCreateRowSorter(false);
        scheduleTable.setRowSorter(null);
        alignStatusColumn();
        scheduleTable.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { showMenu(e); }
            @Override public void mouseReleased(MouseEvent e) { showMenu(e); }
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    openMenuAtRow(scheduleTable.rowAtPoint(e.getPoint()), e.getX(), e.getY());
                }
            }
        });

        searchBox.addChangeListener(this::applyFilter);

        refreshUserSession();
        selectSection(NavSection.OVERVIEW);
        refreshDashboard();
    }

    // ================= PUBLIC API =================

    public void registerPanel(NavSection section, JPanel panel) {
        if (section == null || panel == null || section == NavSection.OVERVIEW) return;
        loadedPanels.put(section, panel);
        pagesPanel.add(panel, section.name());
        pagesPanel.revalidate();
    }

    public void setNavigationListener(Consumer<NavSection> listener) {
        this.navigationListener = listener;
    }

    public void setLogoutListener(Runnable listener) {
        this.logoutListener = listener;
    }

    public void setSidebarVisible(boolean visible) {
        sidebarPanel.setVisible(visible);
        revalidate();
        repaint();
    }

    public void setLowStockSource(Supplier<List<String>> source) {
        this.lowStockSource = source;
        refreshDashboard();
    }

    public void setTotalSummarySource(Supplier<DashboardSummary> source) {
        this.totalSummarySource = source;
        this.cachedTotals = null;
        if (metricsScope == MetricsScope.TOTAL) {
            renderMetricsCards(latestDaySummary);
        }
    }

    public void setStatusHandler(BiConsumer<Appointment, AppointmentAction> handler) {
        this.statusHandler = handler;
        scheduleActionHint.setText(handler == null ? "" : "Right-click or double-click a row to update status");
    }

    public final void refreshUserSession() {
        Optional<User> current = Optional.empty();
        try {
            Optional<User> fetched = facade.getCurrentUser();
            if (fetched != null) {
                current = fetched;
            }
        } catch (RuntimeException ex) {
        }

        String displayName = "Not signed in";
        String roleName = "GUEST";
        if (current.isPresent()) {
            User user = current.get();
            if (user.getFullName() != null && !user.getFullName().isBlank()) {
                displayName = user.getFullName();
            }
            roleName = extractRoleName(user);
        }

        userAvatar.setInitials(computeInitials(displayName));
        userNameLabel.setText(displayName);
        userRoleLabel.setText(formatRole(roleName));

        Set<NavSection> allowed = allowedSectionsForRole(roleName);
        for (Map.Entry<NavSection, NavButton> entry : navButtons.entrySet()) {
            entry.getValue().setVisible(allowed.contains(entry.getKey()));
        }
        if (!allowed.contains(activeSection)) {
            selectSection(NavSection.OVERVIEW);
        }
        sidebarPanel.revalidate();
        sidebarPanel.repaint();
    }

    public final void selectSection(NavSection section) {
        if (section == null) return;
        NavButton targetBtn = navButtons.get(section);
        if (targetBtn != null && !targetBtn.isVisible()) {
            section = NavSection.OVERVIEW;
        }
        if (!loadedPanels.containsKey(section)) {
            JPanel resolved = instantiateSectionPanel(section);
            loadedPanels.put(section, resolved);
            pagesPanel.add(resolved, section.name());
        }
        activeSection = section;
        pagesLayout.show(pagesPanel, section.name());
        navButtons.forEach((sec, btn) -> btn.setActive(sec == activeSection));
        if (navigationListener != null) {
            navigationListener.accept(section);
        }
    }

    @Override public void addNotify() { super.addNotify(); autoRefresh.start(); }
    @Override public void removeNotify() { autoRefresh.stop(); super.removeNotify(); }

    // ================= SIDEBAR =================

    private void buildSidebar() {
        sidebarPanel.setLayout(new BorderLayout(0, 12));
        sidebarPanel.setPreferredSize(new Dimension(236, 0));
        sidebarPanel.setBackground(Color.WHITE);
        sidebarPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER),
                new EmptyBorder(20, 14, 16, 14)));

        JPanel brandPanel = new JPanel();
        brandPanel.setOpaque(false);
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        JLabel brand = label("CareFlow", Font.BOLD, 22, TEAL);
        JLabel subtitle = label("Hospital Management", Font.PLAIN, 12, MUTED);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.setBorder(new EmptyBorder(0, 8, 2, 8));
        subtitle.setBorder(new EmptyBorder(0, 8, 8, 8));
        brandPanel.add(brand);
        brandPanel.add(subtitle);

        JPanel navList = new JPanel();
        navList.setOpaque(false);
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        for (NavSection section : NavSection.values()) {
            NavButton btn = new NavButton(section);
            btn.addActionListener(e -> selectSection(section));
            navButtons.put(section, btn);
            navList.add(btn);
            navList.add(Box.createVerticalStrut(4));
        }
        navList.add(Box.createVerticalGlue());

        JScrollPane navScroll = new JScrollPane(navList);
        navScroll.setBorder(null);
        navScroll.setOpaque(false);
        navScroll.getViewport().setOpaque(false);
        navScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        sidebarPanel.add(brandPanel, BorderLayout.NORTH);
        sidebarPanel.add(navScroll, BorderLayout.CENTER);
        sidebarPanel.add(buildUserCard(), BorderLayout.SOUTH);
    }

    private JPanel buildUserCard() {
        JPanel card = new JPanel(new BorderLayout(0, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(STRIPE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel profileRow = new JPanel(new BorderLayout(10, 0));
        profileRow.setOpaque(false);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        userNameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        userRoleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(userNameLabel);
        info.add(Box.createVerticalStrut(2));
        info.add(userRoleLabel);

        profileRow.add(userAvatar, BorderLayout.WEST);
        profileRow.add(info, BorderLayout.CENTER);

        JButton logoutBtn = secondaryButton("Logout", this::handleLogout);
        card.add(profileRow, BorderLayout.NORTH);
        card.add(logoutBtn, BorderLayout.SOUTH);
        return card;
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Sign out of CareFlow?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            facade.logout();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Logout failed: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (logoutListener != null) {
            logoutListener.run();
        } else {
            refreshUserSession();
            JOptionPane.showMessageDialog(
                    this,
                    "Logged out successfully.",
                    "Session Ended",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private static Set<NavSection> allowedSectionsForRole(String roleName) {
        String r = roleName == null ? "" : roleName.toUpperCase(Locale.ROOT);
        if (r.contains("ADMIN")) {
            return EnumSet.allOf(NavSection.class);
        }
        if (r.contains("RECEPTION")) {
            return EnumSet.of(
                    NavSection.OVERVIEW,
                    NavSection.PATIENTS,
                    NavSection.DOCTORS_DEPARTMENTS,
                    NavSection.APPOINTMENTS,
                    NavSection.LIVE_QUEUE,
                    NavSection.BILLING);
        }
        if (r.contains("DOCTOR")) {
            return EnumSet.of(
                    NavSection.OVERVIEW,
                    NavSection.PATIENTS,
                    NavSection.APPOINTMENTS,
                    NavSection.LIVE_QUEUE,
                    NavSection.CONSULTATIONS);
        }
        if (r.contains("PHARM")) {
            return EnumSet.of(
                    NavSection.OVERVIEW,
                    NavSection.PHARMACY,
                    NavSection.REPORTS);
        }
        if (r.contains("ACCOUNT")) {
            return EnumSet.of(
                    NavSection.OVERVIEW,
                    NavSection.BILLING,
                    NavSection.REPORTS);
        }
        return EnumSet.of(NavSection.OVERVIEW);
    }

    private static String extractRoleName(User user) {
        try {
            Method m = user.getClass().getMethod("getRole");
            Object val = m.invoke(user);
            if (val != null) return val.toString();
        } catch (IllegalAccessException | NoSuchMethodException | InvocationTargetException ignored) {
        }
        for (Class<?> c = user.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField("role");
                f.setAccessible(true);
                Object val = f.get(user);
                if (val != null) return val.toString();
            } catch (IllegalAccessException | IllegalArgumentException | NoSuchFieldException ignored) {
            }
        }
        return user.getClass().getSimpleName().toUpperCase(Locale.ROOT);
    }

    private static String formatRole(String roleName) {
        if (roleName == null || roleName.isBlank()) return "Staff";
        String clean = roleName.replace('_', ' ').toLowerCase(Locale.ROOT);
        return Character.toUpperCase(clean.charAt(0)) + clean.substring(1);
    }

    private static String computeInitials(String name) {
        if (name == null || name.isBlank()) return "CF";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase(Locale.ROOT);
        }
        return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase(Locale.ROOT);
    }

    private JPanel instantiateSectionPanel(NavSection section) {
        String className = section.getPanelClassName();
        if (className != null) {
            try {
                Class<?> clazz = Class.forName("com.careflow.gui." + className);
                if (JPanel.class.isAssignableFrom(clazz)) {
                    try {
                        Constructor<?> ctor = clazz.getConstructor(IHospitalFacade.class);
                        return (JPanel) ctor.newInstance(facade);
                    } catch (NoSuchMethodException ignored) {
                        Constructor<?> noArg = clazz.getConstructor();
                        return (JPanel) noArg.newInstance();
                    }
                }
            } catch (ClassNotFoundException | IllegalAccessException | IllegalArgumentException | InstantiationException | NoSuchMethodException | InvocationTargetException ex) {
                System.err.println("Could not open " + className);
            }
        }
        return buildPlaceholderPanel(section);
    }

    private JPanel buildPlaceholderPanel(NavSection section) {
        JPanel container = new JPanel(new BorderLayout(0, 16));
        container.setBackground(BACKGROUND);
        container.setBorder(new EmptyBorder(24, 26, 16, 26));
        container.add(label(section.getLabel(), Font.BOLD, 28, INK), BorderLayout.NORTH);

        JPanel card = new Card(TEAL);
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(label(section.getLabel() + " panel is not connected yet.", Font.BOLD, 16, INK));
        body.add(Box.createVerticalStrut(8));
        body.add(label(
                "Add com.careflow.gui." + section.getPanelClassName()
                        + " or call registerPanel(NavSection." + section.name() + ", panel).",
                Font.PLAIN, 13, MUTED));
        card.add(body, BorderLayout.NORTH);

        container.add(card, BorderLayout.CENTER);
        return container;
    }

    // ================= HEADER & DATE NAVIGATION =================

    private void buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        JLabel heading = label("Overview", Font.BOLD, 26, INK);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(heading);
        left.add(Box.createVerticalStrut(2));
        left.add(dateLabel);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        right.setOpaque(false);

        backToTodayBtn.setVisible(false);
        backToTodayBtn.addActionListener(e -> goToOffset(0));
        backToTodayBtn.setToolTipText("Jump back to today (Alt + Home)");

        JButton refreshBtn = button("Refresh", this::refreshDashboard);
        refreshBtn.setToolTipText("Refresh dashboard (F5)");

        right.add(backToTodayBtn);
        right.add(dateNavigator);
        right.add(refreshBtn);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        overviewPage.add(header, BorderLayout.NORTH);

        bindKey(KeyEvent.VK_LEFT, KeyEvent.ALT_DOWN_MASK, "previousDay", () -> goToOffset(dayOffset - 1));
        bindKey(KeyEvent.VK_RIGHT, KeyEvent.ALT_DOWN_MASK, "nextDay", () -> goToOffset(dayOffset + 1));
        bindKey(KeyEvent.VK_HOME, KeyEvent.ALT_DOWN_MASK, "today", () -> goToOffset(0));
        bindKey(KeyEvent.VK_F5, 0, "refresh", this::refreshDashboard);
    }

    private JButton createTodayPillButton() {
        JButton btn = new JButton("Back to Today") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                ButtonModel m = getModel();
                g2.setColor(m.isPressed() ? TEAL_LIGHT : m.isRollover() ? new Color(205, 236, 234) : TEAL_TINT);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(TEAL_LIGHT);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(font(Font.BOLD, 12));
        btn.setForeground(TEAL);
        btn.setBorder(new EmptyBorder(8, 12, 8, 12));
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setRolloverEnabled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void goToOffset(int offset) {
        dayOffset = offset;
        metricsScope = MetricsScope.DAY;
        dayScopeBtn.setSelectedState(true);
        totalScopeBtn.setSelectedState(false);
        refreshDashboard();
    }

    private void goToDate(LocalDate targetDate) {
        if (targetDate == null) return;
        dayOffset = (int) ChronoUnit.DAYS.between(LocalDate.now(), targetDate);
        metricsScope = MetricsScope.DAY;
        dayScopeBtn.setSelectedState(true);
        totalScopeBtn.setSelectedState(false);
        refreshDashboard();
    }

    private void bindKey(int key, int modifiers, String name, Runnable task) {
        overviewPage.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(key, modifiers), name);
        overviewPage.getActionMap().put(name, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                if (overviewPage.isShowing()) task.run();
            }
        });
    }

    // ================= CONTENT LAYOUT =================

    private void buildContent() {
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JPanel metricsHeader = new JPanel(new BorderLayout(12, 0));
        metricsHeader.setOpaque(false);
        metricsHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        metricsHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel metricsTitleGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        metricsTitleGroup.setOpaque(false);
        metricsTitleGroup.add(metricsSectionTitle);
        metricsTitleGroup.add(liveStatsHint);

        metricsHeader.add(metricsTitleGroup, BorderLayout.WEST);
        metricsHeader.add(buildScopeToggle(), BorderLayout.EAST);

        content.add(metricsHeader);
        content.add(Box.createVerticalStrut(8));

        metricsPanel.setOpaque(false);
        metricsPanel.setPreferredSize(new Dimension(0, 118));
        metricsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 122));
        metricsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(metricsPanel);
        content.add(Box.createVerticalStrut(16));

        chartPanel.setPreferredSize(new Dimension(900, 270));
        chartPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        chartPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(chartPanel);
        content.add(Box.createVerticalStrut(16));

        JPanel scheduleCard = buildScheduleCard();
        scheduleCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(scheduleCard);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        overviewPage.add(scroll, BorderLayout.CENTER);
        overviewPage.add(statusLabel, BorderLayout.SOUTH);
    }

    private JPanel buildScopeToggle() {
        JPanel pill = new JPanel(new GridLayout(1, 2, 2, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pill.setOpaque(false);
        pill.setBorder(new EmptyBorder(3, 3, 3, 3));

        dayScopeBtn.addActionListener(e -> setMetricsScope(MetricsScope.DAY));
        totalScopeBtn.addActionListener(e -> setMetricsScope(MetricsScope.TOTAL));
        dayScopeBtn.setSelectedState(true);
        totalScopeBtn.setSelectedState(false);

        pill.add(dayScopeBtn);
        pill.add(totalScopeBtn);
        return pill;
    }

    private void setMetricsScope(MetricsScope scope) {
        if (this.metricsScope == scope) return;
        this.metricsScope = scope;
        dayScopeBtn.setSelectedState(scope == MetricsScope.DAY);
        totalScopeBtn.setSelectedState(scope == MetricsScope.TOTAL);
        if (scope == MetricsScope.TOTAL) {
            safely("Totals", () -> cachedTotals = fetchTotalSnapshot());
        } else {
            safely("Metrics", () -> latestDaySummary = facade.getDashboardMetrics(selectedDate));
        }
        renderMetricsCards(latestDaySummary);
    }

    private JPanel buildScheduleCard() {
        JPanel card = new Card(null);
        card.setPreferredSize(new Dimension(900, 320));

        JPanel topArea = new JPanel();
        topArea.setOpaque(false);
        topArea.setLayout(new BoxLayout(topArea, BoxLayout.Y_AXIS));

        JPanel titleRow = new JPanel(new BorderLayout(12, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel titleLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleLeft.setOpaque(false);
        scheduleCountBadge.setOpaque(false);
        titleLeft.add(scheduleTitle);
        titleLeft.add(createCountBadgeWrapper());

        titleRow.add(titleLeft, BorderLayout.WEST);
        titleRow.add(searchBox, BorderLayout.EAST);

        JPanel filterRow = new JPanel(new BorderLayout(10, 0));
        filterRow.setOpaque(false);
        filterRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        filterRow.setBorder(new EmptyBorder(8, 0, 2, 0));

        JPanel chipsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        chipsPanel.setOpaque(false);
        for (ScheduleFilter filter : ScheduleFilter.values()) {
            FilterChip chip = new FilterChip(filter.label);
            chip.setSelectedState(filter == activeFilter);
            chip.addActionListener(e -> selectFilter(filter));
            filterChips.put(filter, chip);
            chipsPanel.add(chip);
        }

        filterRow.add(chipsPanel, BorderLayout.WEST);
        filterRow.add(scheduleActionHint, BorderLayout.EAST);

        topArea.add(titleRow);
        topArea.add(filterRow);

        JScrollPane scroll = new JScrollPane(scheduleTable);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER));
        scroll.getViewport().setBackground(Color.WHITE);

        card.add(topArea, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel createCountBadgeWrapper() {
        JPanel badge = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2)) {
            @Override
            protected void paintComponent(Graphics g) {
                if (scheduleCountBadge.getText().isBlank()) return;
                Graphics2D g2 = smooth(g);
                g2.setColor(TEAL_TINT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setOpaque(false);
        badge.add(scheduleCountBadge);
        return badge;
    }

    private void selectFilter(ScheduleFilter filter) {
        if (activeFilter == filter) return;
        activeFilter = filter;
        filterChips.forEach((f, chip) -> chip.setSelectedState(f == activeFilter));
        applyFilter();
    }

    private void alignStatusColumn() {
        TableCellRenderer baseHeader = scheduleTable.getTableHeader().getDefaultRenderer();
        scheduleTable.getColumnModel().getColumn(3).setHeaderRenderer(
                (table, value, selected, focused, row, column) -> {
                    Component c = baseHeader.getTableCellRendererComponent(
                            table, value, selected, focused, row, column);
                    if (c instanceof JLabel heading) {
                        heading.setHorizontalAlignment(SwingConstants.CENTER);
                    }
                    return c;
                });
        scheduleTable.getColumnModel().getColumn(3).setCellRenderer(new StatusRenderer());
    }

    // ================= TABLE ROW ACTIONS =================

    private void showMenu(MouseEvent e) {
        if (!e.isPopupTrigger()) return;
        openMenuAtRow(scheduleTable.rowAtPoint(e.getPoint()), e.getX(), e.getY());
    }

    private void openMenuAtRow(int viewRow, int x, int y) {
        if (statusHandler == null || viewRow < 0) return;
        int modelRow = scheduleTable.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= shown.size()) return;

        scheduleTable.setRowSelectionInterval(viewRow, viewRow);
        Appointment appointment = shown.get(modelRow);
        String[] names = {"Check in", "Complete", "Cancel appointment"};
        JPopupMenu menu = new JPopupMenu();
        for (AppointmentAction action : AppointmentAction.values()) {
            JMenuItem item = new JMenuItem(names[action.ordinal()]);
            item.setFont(font(Font.PLAIN, 13));
            item.addActionListener(ev -> {
                if (action == AppointmentAction.CANCEL && JOptionPane.showConfirmDialog(this,
                        "Cancel this appointment?", "Confirm cancellation",
                        JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE)
                        != JOptionPane.YES_OPTION) {
                    return;
                }
                try {
                    statusHandler.accept(appointment, action);
                    refreshDashboard();
                } catch (RuntimeException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(),
                            "Could not update", JOptionPane.ERROR_MESSAGE);
                }
            });
            menu.add(item);
        }
        menu.show(scheduleTable, x, y);
    }

    // ================= REFRESH =================

    public final void refreshDashboard() {
        selectedDate = LocalDate.now().plusDays(dayOffset);
        boolean isToday = dayOffset == 0;

        scheduleTitle.setText(isToday ? "Today's Schedule"
                : "Schedule for " + selectedDate.format(SHORT_DATE_FORMAT));
        dateLabel.setText(selectedDate.format(DATE_FORMAT));
        dateNavigator.setDate(selectedDate);
        backToTodayBtn.setVisible(!isToday);
        dayScopeBtn.setText(isToday ? "Today" : "Selected Day");

        statusLabel.setForeground(MUTED);
        statusLabel.setText("Last updated: "
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("hh:mm:ss a")));

        refreshDirectoryCaches();
        cachedTotals = null;

        safely("Metrics", () -> {
            latestDaySummary = facade.getDashboardMetrics(selectedDate);
            if (metricsScope == MetricsScope.TOTAL) {
                cachedTotals = fetchTotalSnapshot();
            }
            renderMetricsCards(latestDaySummary);
        });
        safely("Chart", () -> renderWeeklyAppointmentsChart(selectedDate.minusDays(6)));
        safely("Schedule", () -> renderTodaySchedule(facade.getAppointmentsByDate(selectedDate)));
    }

    private void refreshDirectoryCaches() {
        patientNameCache.clear();
        doctorNameCache.clear();
        try {
            List<Patient> patients = facade.getAllPatients();
            if (patients != null) {
                for (Patient p : patients) {
                    if (p != null) patientNameCache.put(p.getId(), p.getFullName());
                }
            }
        } catch (RuntimeException ignored) {
        }
        try {
            List<Doctor> doctors = facade.getAllDoctors();
            if (doctors != null) {
                for (Doctor d : doctors) {
                    if (d != null) doctorNameCache.put(d.getId(), d.getFullName());
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    private void safely(String section, Runnable task) {
        try {
            task.run();
        } catch (RuntimeException ex) {
            statusLabel.setForeground(RED);
            statusLabel.setText(section + " error: " + ex.getMessage());
        }
    }

    // ================= METRIC CARDS (DAY & ALL-TIME) =================

    public void renderMetricsCards(DashboardSummary s) {
        this.latestDaySummary = s;
        List<String> lowStockList = resolveLowStockNames();

        if (metricsScope == MetricsScope.TOTAL) {
            renderTotalMetricCards(s, lowStockList);
        } else {
            renderDayMetricCards(s, lowStockList);
        }
    }

    private void renderDayMetricCards(DashboardSummary s, List<String> lowStockList) {
        boolean today = dayOffset == 0;
        metricsSectionTitle.setText(today ? "Today's Snapshot"
                : "Snapshot \u00B7 " + selectedDate.format(SHORT_DATE_FORMAT));

        String patients = "\u2014", appointments = "\u2014", revenue = "\u2014";
        Delta patientsDelta = Delta.empty();
        Delta appointmentsDelta = Delta.empty();
        Delta revenueDelta = Delta.empty();

        if (s != null) {
            patients = String.valueOf(s.getPatientsToday());
            appointments = String.valueOf(s.getAppointmentsToday());
            revenue = money(s.getRevenueToday());

            liveStatsHint.setText(String.format("Waiting: %d  \u00B7  Completed: %d  \u00B7  Cancelled: %d",
                    s.getWaitingQueueCount(), s.getCompletedConsultations(), s.getCancelledCount()));

            DashboardSummary before = null;
            try {
                before = facade.getDashboardMetrics(selectedDate.minusDays(1));
            } catch (RuntimeException ignored) {
            }
            if (before != null) {
                patientsDelta = formatDelta(s.getPatientsToday(), before.getPatientsToday(), false);
                appointmentsDelta = formatDelta(s.getAppointmentsToday(), before.getAppointmentsToday(), false);
                revenueDelta = formatDelta(s.getRevenueToday(), before.getRevenueToday(), true);
            }
        } else {
            liveStatsHint.setText("");
        }

        metricsPanel.removeAll();
        metricsPanel.add(createMetricCard(today ? "Patients Today" : "Patients",
                patients, patientsDelta.text, BLUE, INK, patientsDelta.color));
        metricsPanel.add(createMetricCard(today ? "Appointments Today" : "Appointments",
                appointments, appointmentsDelta.text, TEAL, INK, appointmentsDelta.color));
        metricsPanel.add(createMetricCard(today ? "Today's Revenue" : "Revenue",
                revenue, revenueDelta.text, GREEN, INK, revenueDelta.color));
        metricsPanel.add(createLowStockCard(s, lowStockList));
        metricsPanel.revalidate();
        metricsPanel.repaint();
    }

    private void renderTotalMetricCards(DashboardSummary dayFallback, List<String> lowStockList) {
        metricsSectionTitle.setText("All-Time Totals");
        liveStatsHint.setText("Hospital-wide cumulative figures");

        TotalSnapshot snap = cachedTotals != null ? cachedTotals : fetchTotalSnapshot();
        cachedTotals = snap;

        String patients = snap.totalPatients == null ? "\u2014"
                : String.format(Locale.US, "%,d", snap.totalPatients);
        String patientsSub = snap.totalPatients == null ? "Restricted for current role" : "Registered patients";

        String appointments = snap.totalAppointments == null ? "\u2014"
                : String.format(Locale.US, "%,d", snap.totalAppointments);
        String appointmentsSub = snap.totalAppointments == null
                ? "Restricted for current role"
                : snap.hasBreakdown
                        ? String.format(Locale.US, "%d completed \u00B7 %d cancelled",
                                snap.completedAppointments, snap.cancelledAppointments)
                        : "All-time recorded";

        String revenue = snap.totalRevenue == null ? "\u2014" : money(snap.totalRevenue);
        String revenueSub = snap.totalRevenue == null
                ? "Restricted for current role"
                : snap.invoiceCount == 0
                        ? "No invoices recorded"
                        : snap.totalOutstanding > 0.005
                                ? "Unpaid: " + money(snap.totalOutstanding)
                                : String.format(Locale.US, "All %,d invoices settled", snap.invoiceCount);

        metricsPanel.removeAll();
        metricsPanel.add(createMetricCard("Total Patients", patients, patientsSub, BLUE, INK, MUTED));
        metricsPanel.add(createMetricCard("Total Appointments", appointments, appointmentsSub, TEAL, INK, MUTED));
        metricsPanel.add(createMetricCard("Total Revenue", revenue, revenueSub, GREEN, INK, MUTED));
        metricsPanel.add(createLowStockCard(dayFallback, lowStockList));
        metricsPanel.revalidate();
        metricsPanel.repaint();
    }

    private JPanel createLowStockCard(DashboardSummary s, List<String> lowStockList) {
        int count = -1;
        if (lowStockList != null) {
            count = lowStockList.size();
        } else if (s != null) {
            count = s.getLowStockCount();
        }

        boolean hasAlert = count > 0 || (count < 0 && s != null && s.hasLowStockAlert());
        String value = count >= 0 ? String.valueOf(count) : (s == null ? "\u2014" : hasAlert ? "Yes" : "No");
        Color accent = (count < 0 && s == null) ? MUTED : hasAlert ? RED : GREEN;
        boolean clickable = lowStockList != null && !lowStockList.isEmpty();
        String note = clickable ? "View low-stock list \u203A"
                : hasAlert ? "Medication stock warnings"
                : "All medications stocked";

        JPanel stockCard = createMetricCard("Low Stock Alerts", value, note, accent, accent,
                clickable ? TEAL : MUTED);
        if (clickable) {
            stockCard.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            stockCard.setToolTipText("Click to inspect low-stock medications");
            stockCard.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    JOptionPane.showMessageDialog(OverviewPanel.this,
                            String.join("\n", lowStockList),
                            "Low Stock Medications (" + lowStockList.size() + ")",
                            JOptionPane.WARNING_MESSAGE);
                }
            });
        }
        return stockCard;
    }

    private JPanel createMetricCard(String title, String value, String subtitle,
                                    Color accent, Color valueColor, Color subtitleColor) {
        JPanel card = new Card(accent);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel titleLbl = label(title, Font.BOLD, 12, MUTED);
        JLabel valueLbl = label(value, Font.BOLD, 26, valueColor);
        JLabel subLbl = label(subtitle == null ? "" : subtitle, Font.PLAIN, 11,
                subtitleColor == null ? MUTED : subtitleColor);

        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        valueLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        subLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(titleLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(valueLbl);
        card.add(Box.createVerticalGlue());
        card.add(Box.createVerticalStrut(4));
        card.add(subLbl);
        return card;
    }

    private TotalSnapshot fetchTotalSnapshot() {
        TotalSnapshot snap = new TotalSnapshot();
        if (totalSummarySource != null) {
            DashboardSummary custom = totalSummarySource.get();
            if (custom != null) {
                snap.totalPatients = custom.getPatientsToday();
                snap.totalAppointments = custom.getAppointmentsToday();
                snap.totalRevenue = custom.getRevenueToday();
                return snap;
            }
        }

        try {
            List<Patient> patients = facade.getAllPatients();
            if (patients != null) {
                snap.totalPatients = patients.size();
                int apptCount = 0;
                int completed = 0;
                int cancelled = 0;
                boolean apptOk = true;
                for (Patient p : patients) {
                    if (p == null) continue;
                    try {
                        List<Appointment> appts = facade.getAppointmentsByPatient(p.getId());
                        if (appts != null) {
                            for (Appointment a : appts) {
                                if (a == null) continue;
                                apptCount++;
                                if (has(a, "COMPLETE")) completed++;
                                else if (has(a, "CANCEL") || has(a, "NO_SHOW")) cancelled++;
                            }
                        }
                    } catch (RuntimeException ex) {
                        apptOk = false;
                        break;
                    }
                }
                if (apptOk) {
                    snap.totalAppointments = apptCount;
                    snap.completedAppointments = completed;
                    snap.cancelledAppointments = cancelled;
                    snap.hasBreakdown = true;
                }
            }
        } catch (RuntimeException ignored) {
        }

        try {
            List<Invoice> invoices = facade.getAllInvoices();
            if (invoices != null) {
                double paidSum = 0.0;
                double outstandingSum = 0.0;
                for (Invoice inv : invoices) {
                    if (inv != null) {
                        paidSum += inv.getPaidAmount();
                        outstandingSum += Math.max(0.0, inv.getRemainingBalance());
                    }
                }
                snap.totalRevenue = paidSum;
                snap.totalOutstanding = outstandingSum;
                snap.invoiceCount = invoices.size();
            }
        } catch (RuntimeException ignored) {
        }

        return snap;
    }

    private List<String> resolveLowStockNames() {
        if (lowStockSource != null) {
            return lowStockSource.get();
        }
        try {
            List<Medication> meds = facade.getLowStockMedications();
            if (meds == null) return null;
            List<String> lines = new ArrayList<>();
            for (Medication m : meds) {
                if (m != null) lines.add(formatMedicationLine(m));
            }
            return lines;
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static String formatMedicationLine(Medication med) {
        String name = (med.getName() != null && !med.getName().isBlank())
                ? med.getName()
                : med.getMedicationId();
        return name + " \u2014 " + med.getStockQuantity()
                + " in stock (min " + med.getReorderLevel() + ")";
    }

    private static Delta formatDelta(double now, double before, boolean currency) {
        double diff = now - before;
        if (Math.abs(diff) < 0.005) {
            return new Delta("\u2022 Same as previous day", MUTED);
        }
        boolean positive = diff > 0;
        String arrow = positive ? "\u25B2 " : "\u25BC ";
        String formatted = currency
                ? String.format(Locale.US, "%+,.0f EGP vs previous day", diff)
                : String.format(Locale.US, "%+,.0f vs previous day", diff);
        return new Delta(arrow + formatted, positive ? GREEN : RED);
    }

    private static boolean has(Appointment a, String status) {
        return a != null && a.getStatus() != null && a.getStatus().name().contains(status);
    }

    // ================= WEEKLY CHART =================

    public void renderWeeklyAppointmentsChart(LocalDate startDate) {
        List<Integer> counts = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        List<LocalDate> dates = new ArrayList<>();

        for (int i = 0; i < 7; i++) {
            LocalDate day = startDate.plusDays(i);
            dates.add(day);
            List<Appointment> list = facade.getAppointmentsByDate(day);
            int count = list == null ? 0
                    : (int) list.stream().filter(a -> a != null && !has(a, "CANCEL")).count();
            counts.add(count);
            String dow = day.getDayOfWeek().name();
            String shortDow = dow.charAt(0) + dow.substring(1, 3).toLowerCase(Locale.ROOT);
            labels.add(shortDow + " " + day.getDayOfMonth());
        }

        JPanel chartHeader = new JPanel(new BorderLayout());
        chartHeader.setOpaque(false);
        String title = dayOffset == 0
                ? "Appointments \u00B7 Last 7 Days"
                : "Appointments \u00B7 7 Days Ending " + startDate.plusDays(6).format(SHORT_DATE_FORMAT);
        chartHeader.add(label(title, Font.BOLD, 15, INK), BorderLayout.WEST);
        chartHeader.add(label("Click any bar to jump to that day", Font.PLAIN, 11, MUTED), BorderLayout.EAST);

        chartPanel.removeAll();
        chartPanel.add(chartHeader, BorderLayout.NORTH);
        chartPanel.add(new WeeklyChart(counts, labels, dates, this::goToDate), BorderLayout.CENTER);
        chartPanel.revalidate();
        chartPanel.repaint();
    }

    // ================= SCHEDULE TABLE =================

    public void renderTodaySchedule(List<Appointment> appointments) {
        dayAppointments = new ArrayList<>();
        if (appointments != null) {
            for (Appointment a : appointments) {
                if (a != null) dayAppointments.add(a);
            }
        }
        dayAppointments.sort(Comparator.comparing(Appointment::getDateTime));
        applyFilter();
    }

    private void applyFilter() {
        scheduleModel.setRowCount(0);
        shown.clear();
        scheduleTable.putClientProperty("next", null);

        if (dayAppointments.isEmpty()) {
            scheduleCountBadge.setText("0 appointments");
            scheduleModel.addRow(new Object[]{"\u2014", "No appointments scheduled on this date", "\u2014", "\u2014"});
            return;
        }

        if (patientNameCache.isEmpty() && doctorNameCache.isEmpty()) {
            refreshDirectoryCaches();
        }

        String query = searchBox.getText().trim().toLowerCase(Locale.ROOT);
        LocalDateTime now = LocalDateTime.now();

        for (Appointment a : dayAppointments) {
            boolean awaitingArrival = has(a, "BOOKED") || has(a, "SCHEDULED")
                    || has(a, "CONFIRMED") || has(a, "PENDING");
            boolean activeFlow = awaitingArrival || has(a, "CHECKED_IN") || has(a, "IN_PROGRESS");
            boolean past = a.getDateTime().isBefore(now);
            boolean overdue = awaitingArrival && past;

            String status = overdue ? "OVERDUE" : a.getStatus().name();
            if (!matchesFilter(activeFilter, status, activeFlow, overdue)) {
                continue;
            }

            String patient = patientNameCache.getOrDefault(a.getPatientId(), a.getPatientId());
            String doctor = doctorNameCache.getOrDefault(a.getDoctorId(), a.getDoctorId());
            String searchable = (patient + " " + doctor + " " + status).toLowerCase(Locale.ROOT);
            if (!query.isEmpty() && !searchable.contains(query)) {
                continue;
            }

            if (dayOffset == 0 && activeFlow && !overdue && scheduleTable.getClientProperty("next") == null) {
                scheduleTable.putClientProperty("next", shown.size());
            }
            shown.add(a);
            scheduleModel.addRow(new Object[]{
                    a.getDateTime().format(TIME_FORMAT), patient, doctor, status});
        }

        int total = dayAppointments.size();
        if (shown.size() == total) {
            scheduleCountBadge.setText(total + (total == 1 ? " appointment" : " appointments"));
        } else {
            scheduleCountBadge.setText(shown.size() + " of " + total + " shown");
        }

        if (shown.isEmpty()) {
            scheduleModel.addRow(new Object[]{"\u2014", "No matching appointments", "\u2014", "\u2014"});
        }
    }

    private static boolean matchesFilter(ScheduleFilter filter, String status, boolean activeFlow, boolean overdue) {
        return switch (filter) {
            case ALL -> true;
            case UPCOMING -> activeFlow && !overdue;
            case OVERDUE -> overdue;
            case COMPLETED -> status.contains("COMPLETE");
            case CANCELLED -> status.contains("CANCEL") || status.contains("NO_SHOW");
        };
    }

    // ================= OBSERVER =================

    @Override
    public void onHospitalEvent(HospitalEvent event) {
        if (event != null) {
            SwingUtilities.invokeLater(() -> {
                refreshDashboard();
                for (Map.Entry<NavSection, JPanel> entry : loadedPanels.entrySet()) {
                    if (entry.getKey() != NavSection.OVERVIEW
                            && entry.getValue() instanceof HospitalEventListener listener) {
                        listener.onHospitalEvent(event);
                    }
                }
            });
        }
    }

    // ================= HELPER TYPES =================

    private record Delta(String text, Color color) {
        static Delta empty() {
            return new Delta("", MUTED);
        }
    }

    private static final class TotalSnapshot {
        Integer totalPatients;
        Integer totalAppointments;
        int completedAppointments;
        int cancelledAppointments;
        boolean hasBreakdown;
        Double totalRevenue;
        double totalOutstanding;
        int invoiceCount;
    }

    // ================= CUSTOM UI COMPONENTS =================

    private final class DateNavigator extends JPanel {
        private final JButton prevBtn = createArrowButton("\u2039", "Previous day (Alt + \u2190)");
        private final JButton dateBtn = createDateButton();
        private final JButton nextBtn = createArrowButton("\u203A", "Next day (Alt + \u2192)");
        private final CalendarPopup calendarPopup = new CalendarPopup();

        DateNavigator() {
            setLayout(new BorderLayout());
            setOpaque(false);
            setBorder(new EmptyBorder(2, 2, 2, 2));

            prevBtn.addActionListener(e -> goToOffset(dayOffset - 1));
            nextBtn.addActionListener(e -> goToOffset(dayOffset + 1));
            dateBtn.addActionListener(e -> calendarPopup.open(dateBtn, selectedDate));

            add(prevBtn, BorderLayout.WEST);
            add(dateBtn, BorderLayout.CENTER);
            add(nextBtn, BorderLayout.EAST);
        }

        void setDate(LocalDate date) {
            dateBtn.setText(date.format(PILL_DATE_FORMAT) + "  \u25BE");
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            int leftDiv = prevBtn.getWidth() + 2;
            int rightDiv = getWidth() - nextBtn.getWidth() - 3;
            g2.drawLine(leftDiv, 7, leftDiv, getHeight() - 8);
            g2.drawLine(rightDiv, 7, rightDiv, getHeight() - 8);
            g2.dispose();
            super.paintComponent(g);
        }

        private JButton createArrowButton(String symbol, String tooltip) {
            JButton btn = new JButton(symbol) {
                @Override
                protected void paintComponent(Graphics g) {
                    if (getModel().isRollover() || getModel().isPressed()) {
                        Graphics2D g2 = smooth(g);
                        g2.setColor(getModel().isPressed() ? TEAL_TINT : STRIPE);
                        g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 8, 8);
                        g2.dispose();
                    }
                    super.paintComponent(g);
                }
            };
            btn.setFont(font(Font.BOLD, 16));
            btn.setForeground(INK);
            btn.setToolTipText(tooltip);
            btn.setBorder(new EmptyBorder(4, 11, 6, 11));
            btn.setContentAreaFilled(false);
            btn.setFocusPainted(false);
            btn.setRolloverEnabled(true);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            return btn;
        }

        private JButton createDateButton() {
            JButton btn = new JButton("") {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = smooth(g);
                    if (getModel().isRollover() || getModel().isPressed()) {
                        g2.setColor(getModel().isPressed() ? TEAL_TINT : STRIPE);
                        g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 8, 8);
                    }
                    int ix = 12;
                    int iy = (getHeight() - 13) / 2;
                    g2.setColor(TEAL);
                    g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawRoundRect(ix, iy + 2, 12, 10, 3, 3);
                    g2.drawLine(ix, iy + 5, ix + 12, iy + 5);
                    g2.drawLine(ix + 3, iy, ix + 3, iy + 3);
                    g2.drawLine(ix + 9, iy, ix + 9, iy + 3);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            btn.setFont(font(Font.BOLD, 13));
            btn.setForeground(INK);
            btn.setToolTipText("Pick a date from calendar");
            btn.setBorder(new EmptyBorder(7, 32, 7, 12));
            btn.setContentAreaFilled(false);
            btn.setFocusPainted(false);
            btn.setRolloverEnabled(true);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            return btn;
        }
    }

    private final class CalendarPopup extends JPopupMenu {
        private YearMonth displayedMonth = YearMonth.now();
        private final JLabel monthLabel = label("", Font.BOLD, 13, INK);
        private final JPanel daysGrid = new JPanel(new GridLayout(6, 7, 3, 3));

        CalendarPopup() {
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER, 1, true),
                    new EmptyBorder(12, 12, 10, 12)));

            JPanel container = new JPanel(new BorderLayout(0, 10));
            container.setOpaque(false);
            container.setPreferredSize(new Dimension(268, 286));

            JPanel topBar = new JPanel(new BorderLayout());
            topBar.setOpaque(false);
            monthLabel.setHorizontalAlignment(SwingConstants.CENTER);
            topBar.add(miniNavBtn("\u2039", () -> shiftMonth(-1)), BorderLayout.WEST);
            topBar.add(monthLabel, BorderLayout.CENTER);
            topBar.add(miniNavBtn("\u203A", () -> shiftMonth(1)), BorderLayout.EAST);

            JPanel center = new JPanel(new BorderLayout(0, 6));
            center.setOpaque(false);
            JPanel weekdays = new JPanel(new GridLayout(1, 7, 3, 0));
            weekdays.setOpaque(false);
            for (String day : new String[]{"Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"}) {
                JLabel lbl = label(day, Font.BOLD, 11, MUTED);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                weekdays.add(lbl);
            }
            daysGrid.setOpaque(false);
            center.add(weekdays, BorderLayout.NORTH);
            center.add(daysGrid, BorderLayout.CENTER);

            JPanel footer = new JPanel(new GridLayout(1, 3, 6, 0));
            footer.setOpaque(false);
            footer.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER),
                    new EmptyBorder(8, 0, 0, 0)));
            footer.add(quickJumpBtn("Yesterday", () -> pickDate(LocalDate.now().minusDays(1))));
            footer.add(quickJumpBtn("Today", () -> pickDate(LocalDate.now())));
            footer.add(quickJumpBtn("Tomorrow", () -> pickDate(LocalDate.now().plusDays(1))));

            container.add(topBar, BorderLayout.NORTH);
            container.add(center, BorderLayout.CENTER);
            container.add(footer, BorderLayout.SOUTH);
            add(container);
        }

        void open(Component anchor, LocalDate initialDate) {
            displayedMonth = YearMonth.from(initialDate != null ? initialDate : LocalDate.now());
            rebuildDays();
            show(anchor, -30, anchor.getHeight() + 6);
        }

        private void shiftMonth(int delta) {
            displayedMonth = displayedMonth.plusMonths(delta);
            rebuildDays();
        }

        private void pickDate(LocalDate date) {
            setVisible(false);
            goToDate(date);
        }

        private void rebuildDays() {
            monthLabel.setText(displayedMonth.format(MONTH_YEAR_FORMAT));
            daysGrid.removeAll();

            LocalDate firstOfMonth = displayedMonth.atDay(1);
            int leadDays = firstOfMonth.getDayOfWeek().getValue() % 7;
            LocalDate startCell = firstOfMonth.minusDays(leadDays);
            LocalDate today = LocalDate.now();

            for (int i = 0; i < 42; i++) {
                LocalDate cellDate = startCell.plusDays(i);
                boolean inMonth = YearMonth.from(cellDate).equals(displayedMonth);
                boolean isSelected = cellDate.equals(selectedDate);
                boolean isToday = cellDate.equals(today);
                daysGrid.add(createDayCell(cellDate, inMonth, isSelected, isToday));
            }
            daysGrid.revalidate();
            daysGrid.repaint();
        }

        private JButton createDayCell(LocalDate date, boolean inMonth, boolean isSelected, boolean isToday) {
            JButton btn = new JButton(String.valueOf(date.getDayOfMonth())) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = smooth(g);
                    if (isSelected) {
                        g2.setColor(TEAL);
                        g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 8, 8);
                    } else if (isToday) {
                        g2.setColor(getModel().isRollover() ? new Color(205, 236, 234) : TEAL_TINT);
                        g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 8, 8);
                        g2.setColor(TEAL);
                        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 8, 8);
                    } else if (getModel().isRollover()) {
                        g2.setColor(STRIPE);
                        g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 8, 8);
                    }
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            btn.setFont(font(isSelected || isToday ? Font.BOLD : Font.PLAIN, 12));
            btn.setForeground(isSelected ? Color.WHITE
                    : isToday ? TEAL
                    : inMonth ? INK : new Color(180, 192, 196));
            btn.setMargin(new Insets(0, 0, 0, 0));
            btn.setBorder(null);
            btn.setContentAreaFilled(false);
            btn.setFocusPainted(false);
            btn.setRolloverEnabled(true);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> pickDate(date));
            return btn;
        }

        private JButton miniNavBtn(String text, Runnable action) {
            JButton btn = new JButton(text) {
                @Override
                protected void paintComponent(Graphics g) {
                    if (getModel().isRollover()) {
                        Graphics2D g2 = smooth(g);
                        g2.setColor(STRIPE);
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                        g2.dispose();
                    }
                    super.paintComponent(g);
                }
            };
            btn.setFont(font(Font.BOLD, 16));
            btn.setForeground(INK);
            btn.setBorder(new EmptyBorder(2, 10, 4, 10));
            btn.setContentAreaFilled(false);
            btn.setFocusPainted(false);
            btn.setRolloverEnabled(true);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> action.run());
            return btn;
        }

        private JButton quickJumpBtn(String text, Runnable action) {
            JButton btn = new JButton(text) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = smooth(g);
                    g2.setColor(getModel().isRollover() ? TEAL_TINT : STRIPE);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            btn.setFont(font(Font.BOLD, 11));
            btn.setForeground(TEAL);
            btn.setBorder(new EmptyBorder(6, 6, 6, 6));
            btn.setContentAreaFilled(false);
            btn.setFocusPainted(false);
            btn.setRolloverEnabled(true);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> action.run());
            return btn;
        }
    }

    private static final class ScopeToggleButton extends JButton {
        private boolean active;

        ScopeToggleButton(String text) {
            super(text);
            setFont(font(Font.BOLD, 12));
            setBorder(new EmptyBorder(5, 14, 5, 14));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setForeground(MUTED);
        }

        void setSelectedState(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : MUTED);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            if (active) {
                g2.setColor(TEAL);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 7, 7);
            } else if (getModel().isRollover()) {
                g2.setColor(STRIPE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 7, 7);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class FilterChip extends JButton {
        private boolean active;

        FilterChip(String text) {
            super(text);
            setFont(font(Font.BOLD, 11));
            setBorder(new EmptyBorder(5, 11, 5, 11));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setForeground(MUTED);
        }

        void setSelectedState(boolean active) {
            this.active = active;
            setForeground(active ? TEAL : MUTED);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            if (active) {
                g2.setColor(TEAL_TINT);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(TEAL_LIGHT);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            } else {
                g2.setColor(getModel().isRollover() ? STRIPE : Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class SearchBox extends JPanel {
        private final JTextField field;
        private final JButton clearBtn;
        private boolean focused;

        SearchBox(String placeholder) {
            super(new BorderLayout(4, 0));
            setOpaque(false);
            setBorder(new EmptyBorder(4, 28, 4, 6));
            setPreferredSize(new Dimension(250, 34));

            field = new JTextField(16) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    if (getText().isEmpty()) {
                        Graphics2D g2 = smooth(g);
                        g2.setColor(MUTED);
                        g2.setFont(font(Font.PLAIN, 12));
                        FontMetrics fm = g2.getFontMetrics();
                        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                        g2.drawString(placeholder, 2, y);
                        g2.dispose();
                    }
                }
            };
            field.setFont(font(Font.PLAIN, 13));
            field.setForeground(INK);
            field.setCaretColor(TEAL);
            field.setSelectionColor(TEAL_TINT);
            field.setSelectedTextColor(INK);
            field.setOpaque(false);
            field.setBorder(null);
            field.addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                @Override public void focusLost(FocusEvent e) { focused = false; repaint(); }
            });

            clearBtn = new JButton("\u00D7");
            clearBtn.setFont(font(Font.BOLD, 14));
            clearBtn.setForeground(MUTED);
            clearBtn.setBorder(new EmptyBorder(0, 6, 1, 6));
            clearBtn.setContentAreaFilled(false);
            clearBtn.setFocusPainted(false);
            clearBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            clearBtn.setVisible(false);
            clearBtn.setToolTipText("Clear search");
            clearBtn.addActionListener(e -> {
                field.setText("");
                field.requestFocusInWindow();
            });

            add(field, BorderLayout.CENTER);
            add(clearBtn, BorderLayout.EAST);
        }

        String getText() {
            return field.getText();
        }

        void addChangeListener(Runnable onChange) {
            field.getDocument().addDocumentListener(new DocumentListener() {
                private void update() {
                    clearBtn.setVisible(!field.getText().isEmpty());
                    onChange.run();
                }
                @Override public void insertUpdate(DocumentEvent e) { update(); }
                @Override public void removeUpdate(DocumentEvent e) { update(); }
                @Override public void changedUpdate(DocumentEvent e) { update(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.setColor(focused ? TEAL : BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            int cx = 10;
            int cy = (getHeight() - 12) / 2;
            g2.setColor(focused ? TEAL : MUTED);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawOval(cx, cy, 8, 8);
            g2.drawLine(cx + 7, cy + 7, cx + 11, cy + 11);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class InitialsAvatar extends JComponent {
        private String initials = "CF";

        InitialsAvatar() {
            setPreferredSize(new Dimension(36, 36));
            setMinimumSize(new Dimension(36, 36));
            setMaximumSize(new Dimension(36, 36));
        }

        void setInitials(String initials) {
            this.initials = initials == null || initials.isBlank() ? "CF" : initials;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            int d = Math.min(getWidth(), getHeight()) - 2;
            g2.setColor(TEAL_TINT);
            g2.fillOval(1, 1, d, d);
            g2.setColor(TEAL_LIGHT);
            g2.drawOval(1, 1, d, d);
            g2.setColor(TEAL);
            g2.setFont(font(Font.BOLD, 13));
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(initials)) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(initials, x, y);
            g2.dispose();
        }
    }

    private static final class NavButton extends JButton {
        private final NavSection section;
        private boolean active;

        NavButton(NavSection section) {
            super(section.getLabel());
            this.section = section;
            setFont(font(Font.BOLD, 13));
            setForeground(MUTED);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new EmptyBorder(10, 38, 10, 14));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        }

        void setActive(boolean active) {
            this.active = active;
            setForeground(active ? TEAL : MUTED);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            if (active) {
                g2.setColor(TEAL_TINT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(TEAL);
                g2.fillRoundRect(0, 8, 4, getHeight() - 16, 4, 4);
            } else if (getModel().isRollover()) {
                g2.setColor(STRIPE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            paintNavIcon(g2, section, 14, (getHeight() - 14) / 2, active ? TEAL : MUTED);
            g2.dispose();
            super.paintComponent(g);
        }

        private static void paintNavIcon(Graphics2D g2, NavSection section, int x, int y, Color color) {
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (section) {
                case OVERVIEW -> {
                    g2.drawRoundRect(x, y, 5, 5, 2, 2);
                    g2.drawRoundRect(x + 8, y, 5, 5, 2, 2);
                    g2.drawRoundRect(x, y + 8, 5, 5, 2, 2);
                    g2.drawRoundRect(x + 8, y + 8, 5, 5, 2, 2);
                }
                case PATIENTS -> {
                    g2.drawOval(x + 4, y + 1, 5, 5);
                    g2.drawArc(x + 1, y + 8, 11, 8, 0, 180);
                }
                case DOCTORS_DEPARTMENTS -> {
                    g2.drawRoundRect(x + 1, y + 1, 12, 12, 3, 3);
                    g2.drawLine(x + 7, y + 4, x + 7, y + 10);
                    g2.drawLine(x + 4, y + 7, x + 10, y + 7);
                }
                case APPOINTMENTS -> {
                    g2.drawRoundRect(x + 1, y + 3, 12, 10, 3, 3);
                    g2.drawLine(x + 1, y + 6, x + 13, y + 6);
                    g2.drawLine(x + 4, y + 1, x + 4, y + 3);
                    g2.drawLine(x + 10, y + 1, x + 10, y + 3);
                }
                case LIVE_QUEUE -> {
                    g2.drawLine(x + 4, y + 3, x + 13, y + 3);
                    g2.drawLine(x + 4, y + 7, x + 13, y + 7);
                    g2.drawLine(x + 4, y + 11, x + 13, y + 11);
                    g2.fillOval(x, y + 2, 2, 2);
                    g2.fillOval(x, y + 6, 2, 2);
                    g2.fillOval(x, y + 10, 2, 2);
                }
                case CONSULTATIONS -> {
                    g2.drawRoundRect(x + 2, y + 2, 10, 11, 2, 2);
                    g2.drawLine(x + 5, y + 1, x + 9, y + 1);
                    g2.drawLine(x + 5, y + 6, x + 9, y + 6);
                    g2.drawLine(x + 5, y + 9, x + 9, y + 9);
                }
                case PHARMACY -> {
                    g2.drawRoundRect(x + 2, y + 3, 10, 8, 8, 8);
                    g2.drawLine(x + 7, y + 3, x + 7, y + 11);
                }
                case BILLING -> {
                    g2.drawRoundRect(x + 1, y + 3, 12, 9, 2, 2);
                    g2.drawLine(x + 1, y + 6, x + 13, y + 6);
                    g2.drawLine(x + 4, y + 9, x + 7, y + 9);
                }
                case REPORTS -> {
                    g2.drawLine(x + 2, y + 12, x + 13, y + 12);
                    g2.drawLine(x + 4, y + 12, x + 4, y + 8);
                    g2.drawLine(x + 7, y + 12, x + 7, y + 4);
                    g2.drawLine(x + 11, y + 12, x + 11, y + 6);
                }
                case USERS -> {
                    g2.drawOval(x + 2, y + 2, 4, 4);
                    g2.drawArc(x, y + 8, 8, 6, 0, 180);
                    g2.drawOval(x + 8, y + 3, 4, 4);
                    g2.drawArc(x + 7, y + 8, 7, 6, 0, 180);
                }
            }
        }
    }

    private static final class WeeklyChart extends JPanel {
        private static final int LEFT_PAD = 34;
        private static final int RIGHT_PAD = 10;
        private static final int TOP_PAD = 22;
        private static final int BOTTOM_PAD = 28;

        private final List<Integer> values;
        private final List<String> labels;
        private final List<LocalDate> dates;
        private int hoveredIndex = -1;

        WeeklyChart(List<Integer> values, List<String> labels, List<LocalDate> dates, Consumer<LocalDate> onSelectDay) {
            this.values = new ArrayList<>(values);
            this.labels = new ArrayList<>(labels);
            this.dates = new ArrayList<>(dates);
            setOpaque(false);
            setPreferredSize(new Dimension(420, 195));

            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int idx = indexAt(e.getX(), e.getY());
                    if (idx != hoveredIndex) {
                        hoveredIndex = idx;
                        setCursor(idx >= 0 ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
                        if (idx >= 0) {
                            int count = WeeklyChart.this.values.get(idx);
                            String dayText = WeeklyChart.this.dates.get(idx).format(DATE_FORMAT);
                            setToolTipText(dayText + " \u2014 " + count
                                    + (count == 1 ? " appointment" : " appointments") + " (Click to view)");
                        } else {
                            setToolTipText(null);
                        }
                        repaint();
                    }
                }
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    if (hoveredIndex != -1) {
                        hoveredIndex = -1;
                        setCursor(Cursor.getDefaultCursor());
                        repaint();
                    }
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    int idx = indexAt(e.getX(), e.getY());
                    if (idx >= 0 && onSelectDay != null) {
                        onSelectDay.accept(WeeklyChart.this.dates.get(idx));
                    }
                }
            });
        }

        private int indexAt(int mx, int my) {
            if (values.isEmpty()) return -1;
            int width = Math.max(1, getWidth() - LEFT_PAD - RIGHT_PAD);
            int height = Math.max(1, getHeight() - TOP_PAD - BOTTOM_PAD);
            if (mx < LEFT_PAD || mx > LEFT_PAD + width || my < TOP_PAD || my > TOP_PAD + height + 24) {
                return -1;
            }
            int slot = width / values.size();
            if (slot <= 0) return -1;
            int idx = (mx - LEFT_PAD) / slot;
            return (idx >= 0 && idx < values.size()) ? idx : -1;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = smooth(graphics);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            int width = Math.max(1, getWidth() - LEFT_PAD - RIGHT_PAD);
            int height = Math.max(1, getHeight() - TOP_PAD - BOTTOM_PAD);
            int max = 1;
            for (int v : values) {
                max = Math.max(max, v);
            }
            int scaleMax = max <= 4 ? Math.max(4, max) : ((max + 3) / 4) * 4;

            g.setFont(font(Font.PLAIN, 10));
            for (int i = 0; i <= 4; i++) {
                int y = TOP_PAD + height * i / 4;
                g.setColor(BORDER);
                g.drawLine(LEFT_PAD, y, LEFT_PAD + width, y);

                int tickVal = scaleMax * (4 - i) / 4;
                g.setColor(MUTED);
                String tick = String.valueOf(tickVal);
                int tw = g.getFontMetrics().stringWidth(tick);
                g.drawString(tick, LEFT_PAD - tw - 8, y + 4);
            }

            int slot = width / Math.max(1, values.size());
            int barWidth = Math.max(16, Math.min(40, slot / 2));

            for (int i = 0; i < values.size(); i++) {
                int value = values.get(i);
                boolean selected = i == values.size() - 1;
                boolean hovered = i == hoveredIndex;
                int slotX = LEFT_PAD + i * slot;
                int x = slotX + (slot - barWidth) / 2;
                int barHeight = (int) Math.round((double) value / scaleMax * height);
                int y = TOP_PAD + height - barHeight;

                if (hovered) {
                    g.setColor(STRIPE);
                    g.fillRoundRect(slotX + 6, TOP_PAD, Math.max(8, slot - 12), height, 8, 8);
                }

                if (value > 0) {
                    Color barColor = selected ? TEAL : hovered ? new Color(92, 176, 170) : TEAL_LIGHT;
                    g.setColor(barColor);
                    int effectiveHeight = Math.max(6, barHeight);
                    int drawY = TOP_PAD + height - effectiveHeight;
                    g.fillRoundRect(x, drawY, barWidth, effectiveHeight, 10, 10);
                    g.fillRect(x, drawY + effectiveHeight - Math.min(5, effectiveHeight),
                            barWidth, Math.min(5, effectiveHeight));
                    y = drawY;
                } else {
                    g.setColor(BORDER);
                    g.fillRoundRect(x, TOP_PAD + height - 3, barWidth, 3, 3, 3);
                    y = TOP_PAD + height - 3;
                }

                g.setFont(font(selected || hovered ? Font.BOLD : Font.PLAIN, 11));
                g.setColor(selected ? TEAL : hovered ? INK : MUTED);
                drawCentered(g, labels.get(i), x + barWidth / 2, TOP_PAD + height + 18);

                g.setFont(font(selected || hovered ? Font.BOLD : Font.PLAIN, 11));
                g.setColor(value > 0 ? INK : MUTED);
                drawCentered(g, String.valueOf(value), x + barWidth / 2, y - 6);
            }
            g.dispose();
        }

        private void drawCentered(Graphics2D g, String text, int centerX, int y) {
            g.drawString(text, centerX - g.getFontMetrics().stringWidth(text) / 2, y);
        }
    }
}