import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.Collator;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Smart Cargo and Courier: one window with two roles.
 *   Manager: chooses the route mode, adds packages (with importance) and dispatches them.
 *   Driver:  sees the dispatched deliveries with route, distance and price for both modes.
 * Run from the folder that contains map.csv:  java CargoApp
 */
public class CargoApp extends JFrame {

    // ---- look ----
    private static final Color ACCENT = new Color(0x1F5FBF);
    private static final Color BG = new Color(0xF4F6FA);
    private static final Color CARD = Color.WHITE;
    private static final Color LINE = new Color(0xDDE3EC);
    private static final Color URGENT = new Color(0xC0392B);
    private static final Color STANDARD = new Color(0x5D6D7E);
    private static final Color OK = new Color(0x1E8449);
    private static final Color MUTED = new Color(0x6B7788);

    // ---- data ----
    /** What the window remembers about a package (id and priority for display). */
    private static class Meta {
        final String id, origin, destination;
        final Priority priority;

        Meta(String id, String origin, String destination, Priority priority) {
            this.id = id;
            this.origin = origin;
            this.destination = destination;
            this.priority = priority;
        }

        String priorityLabel() {
            return priority == Priority.URGENT ? "Urgent" : "Standard";
        }
    }

    /** A package that the manager has sent to the driver. */
    private static class Delivery {
        final Meta meta;
        final Mode modeUsed;
        final Route shortest, cheapest;
        boolean delivered;

        Delivery(Meta meta, Mode modeUsed, Route shortest, Route cheapest) {
            this.meta = meta;
            this.modeUsed = modeUsed;
            this.shortest = shortest;
            this.cheapest = cheapest;
        }

        Route chosen() {
            return modeUsed == Mode.SHORTEST ? shortest : cheapest;
        }
    }

    private final GraphRoutePlanner planner;
    private final DispatchQueue queue = new DispatchQueue();
    private final Map<Package, Meta> metaByPackage = new IdentityHashMap<>();
    private final List<Delivery> deliveries = new ArrayList<>();
    private final List<String> locations;
    private Mode mode = Mode.SHORTEST;
    private int nextId = 1;

    // ---- manager widgets ----
    private final JTextField idField = new JTextField(12);
    private final JComboBox<String> originBox;
    private final JComboBox<String> destBox;
    private final JRadioButton urgentBtn = new JRadioButton("Urgent", true);
    private final JRadioButton standardBtn = new JRadioButton("Standard");
    private final DefaultTableModel queueModel = new DefaultTableModel(
            new String[]{"#", "Package", "Priority", "From", "To"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };
    private final JTable queueTable = new JTable(queueModel);
    private final JLabel queueCount = new JLabel();
    private final JButton dispatchBtn = new JButton("Dispatch next to driver");

    // ---- driver widgets ----
    private final DefaultListModel<Delivery> listModel = new DefaultListModel<>();
    private final JList<Delivery> deliveryList = new JList<>(listModel);
    private final CardLayout detailCards = new CardLayout();
    private final JPanel detailHolder = new JPanel(detailCards);
    private final JLabel dTitle = new JLabel();
    private final JLabel dBadge = new JLabel();
    private final JLabel dTrip = new JLabel();
    private final JLabel dMode = new JLabel();
    private final JTextArea dRoute = new JTextArea();
    private final JLabel dDistance = new JLabel();
    private final JLabel dPrice = new JLabel();
    private final JLabel dStops = new JLabel();
    private final DefaultTableModel compareModel = new DefaultTableModel(
            new String[]{"Mode", "Route", "Distance", "Price"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };
    private final JTable compareTable = new JTable(compareModel);
    private final JButton deliveredBtn = new JButton("Mark as delivered");

    private final JTabbedPane tabs = new JTabbedPane();
    private final JLabel status = new JLabel(" ");

    public CargoApp(GraphRoutePlanner planner) {
        super("Smart Cargo & Courier - Istanbul");
        this.planner = planner;

        locations = new ArrayList<>(planner.getGraph().cities());
        locations.sort(Collator.getInstance(Locale.forLanguageTag("tr-TR")));
        originBox = new JComboBox<>(locations.toArray(new String[0]));
        destBox = new JComboBox<>(locations.toArray(new String[0]));
        if (locations.size() > 1) destBox.setSelectedIndex(1);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);
        tabs.addTab("Manager", buildManagerTab());
        tabs.addTab("Driver", buildDriverTab());
        tabs.setFont(tabs.getFont().deriveFont(Font.BOLD, 14f));
        add(tabs, BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        idField.setText(autoId());
        refreshQueue();
        setSize(1040, 720);
        setMinimumSize(new Dimension(960, 680));
        setLocationRelativeTo(null);
    }

    // =====================================================================
    //  Building the screens
    // =====================================================================

    private JComponent buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(ACCENT);
        p.setBorder(new EmptyBorder(14, 20, 14, 20));
        JLabel title = new JLabel("Smart Cargo & Courier");
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        JLabel sub = new JLabel("Istanbul delivery planner  |  " + locations.size() + " locations");
        sub.setForeground(new Color(0xD6E4FA));
        p.add(title, BorderLayout.WEST);
        p.add(sub, BorderLayout.EAST);
        return p;
    }

    private JComponent buildStatusBar() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(8, 20, 8, 20));
        status.setForeground(MUTED);
        p.add(status, BorderLayout.CENTER);
        return p;
    }

    private JPanel card(String title, JComponent body) {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(LINE), new EmptyBorder(14, 16, 16, 16)));
        if (title != null) {
            JLabel t = new JLabel(title);
            t.setFont(t.getFont().deriveFont(Font.BOLD, 15f));
            t.setForeground(ACCENT);
            p.add(t, BorderLayout.NORTH);
        }
        body.setOpaque(false);
        p.add(body, BorderLayout.CENTER);
        return p;
    }

    private JComponent buildManagerTab() {
        JPanel root = new JPanel(new BorderLayout(16, 0));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        // --- left column: mode + new package ---
        JPanel left = new JPanel(new GridBagLayout());
        left.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 14, 0);

        // route mode
        JRadioButton shortestBtn = new JRadioButton("Shortest route (fewest km)", true);
        JRadioButton cheapestBtn = new JRadioButton("Cheapest route (lowest price)");
        ButtonGroup modeGroup = new ButtonGroup();
        modeGroup.add(shortestBtn);
        modeGroup.add(cheapestBtn);
        shortestBtn.addActionListener(e -> setMode(Mode.SHORTEST));
        cheapestBtn.addActionListener(e -> setMode(Mode.CHEAPEST));
        JLabel hint = new JLabel("<html>Applies to packages you dispatch from now on.</html>");
        hint.setForeground(MUTED);
        JPanel modeBody = new JPanel(new GridLayout(0, 1, 0, 6));
        modeBody.add(shortestBtn);
        modeBody.add(cheapestBtn);
        modeBody.add(hint);
        shortestBtn.setOpaque(false);
        cheapestBtn.setOpaque(false);
        g.gridy = 0;
        left.add(card("Route mode", modeBody), g);

        // new package form
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints f = new GridBagConstraints();
        f.insets = new Insets(5, 0, 5, 10);
        f.anchor = GridBagConstraints.WEST;

        ButtonGroup prGroup = new ButtonGroup();
        prGroup.add(urgentBtn);
        prGroup.add(standardBtn);
        urgentBtn.setOpaque(false);
        standardBtn.setOpaque(false);
        JPanel prRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        prRow.setOpaque(false);
        prRow.add(urgentBtn);
        prRow.add(standardBtn);

        addRow(form, f, 0, "Package ID", idField);
        addRow(form, f, 1, "From", originBox);
        addRow(form, f, 2, "To", destBox);
        addRow(form, f, 3, "Importance", prRow);

        JButton addBtn = new JButton("Add package");
        addBtn.setFont(addBtn.getFont().deriveFont(Font.BOLD));
        addBtn.addActionListener(e -> onAddClicked());
        idField.addActionListener(e -> onAddClicked());
        JButton demoBtn = new JButton("Add demo packages");
        demoBtn.addActionListener(e -> addDemoPackages());
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setOpaque(false);
        btnRow.add(addBtn);
        btnRow.add(demoBtn);
        f.gridx = 0;
        f.gridy = 4;
        f.gridwidth = 2;
        f.insets = new Insets(12, 0, 0, 0);
        form.add(btnRow, f);

        g.gridy = 1;
        g.insets = new Insets(0, 0, 0, 0);
        left.add(card("New package", form), g);

        // push everything to the top
        g.gridy = 2;
        g.weighty = 1;
        g.fill = GridBagConstraints.BOTH;
        JPanel filler = new JPanel();
        filler.setOpaque(false);
        left.add(filler, g);

        // --- right column: queue ---
        queueTable.setRowHeight(30);
        queueTable.setFillsViewportHeight(true);
        queueTable.getTableHeader().setReorderingAllowed(false);
        queueTable.setShowVerticalLines(false);
        queueTable.getColumnModel().getColumn(0).setMaxWidth(50);
        queueTable.getColumnModel().getColumn(2).setMaxWidth(110);
        DefaultTableCellRenderer base = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean foc, int row, int col) {
                setForeground(null);   // forget the colour set for the previous cell
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                l.setBorder(new EmptyBorder(0, 8, 0, 8));
                l.setFont(l.getFont().deriveFont(row == 0 ? Font.BOLD : Font.PLAIN));
                if (col == 2) {
                    l.setForeground("Urgent".equals(String.valueOf(v)) ? URGENT : STANDARD);
                    l.setFont(l.getFont().deriveFont(Font.BOLD));
                }
                return l;
            }
        };
        queueTable.setDefaultRenderer(Object.class, base);

        dispatchBtn.setFont(dispatchBtn.getFont().deriveFont(Font.BOLD, 14f));
        dispatchBtn.addActionListener(e -> dispatchNext());
        queueCount.setForeground(MUTED);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(queueCount, BorderLayout.WEST);
        bottom.add(dispatchBtn, BorderLayout.EAST);

        JPanel qBody = new JPanel(new BorderLayout(0, 10));
        JScrollPane sp = new JScrollPane(queueTable);
        sp.setBorder(new LineBorder(LINE));
        qBody.add(sp, BorderLayout.CENTER);
        qBody.add(bottom, BorderLayout.SOUTH);

        left.setPreferredSize(new Dimension(380, 100));
        root.add(left, BorderLayout.WEST);
        root.add(card("Dispatch queue  (first row goes next)", qBody), BorderLayout.CENTER);
        return root;
    }

    private void addRow(JPanel form, GridBagConstraints f, int row, String label, JComponent field) {
        f.gridy = row;
        f.gridx = 0;
        f.gridwidth = 1;
        f.weightx = 0;
        f.fill = GridBagConstraints.NONE;
        f.insets = new Insets(5, 0, 5, 10);
        JLabel l = new JLabel(label);
        l.setForeground(MUTED);
        form.add(l, f);
        f.gridx = 1;
        f.weightx = 1;
        f.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, f);
    }

    private JComponent buildDriverTab() {
        JPanel root = new JPanel(new BorderLayout(16, 0));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        // --- left: list of deliveries ---
        deliveryList.setFixedCellHeight(56);
        deliveryList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        deliveryList.setCellRenderer((list, d, index, selected, focus) -> {
            JLabel l = new JLabel();
            l.setOpaque(true);
            l.setBorder(new EmptyBorder(6, 10, 6, 10));
            Color sub = selected ? Color.WHITE : MUTED;
            Color pc = selected ? Color.WHITE : (d.meta.priority == Priority.URGENT ? URGENT : STANDARD);
            String tag = d.delivered ? "Delivered" : d.meta.priorityLabel();
            if (d.delivered && !selected) pc = OK;
            l.setText("<html><b>" + esc(d.meta.id) + "</b> &nbsp;<font color='" + hex(pc) + "'>" + tag
                    + "</font><br><font color='" + hex(sub) + "'>" + esc(d.meta.origin) + " → "
                    + esc(d.meta.destination) + "</font></html>");
            l.setBackground(selected ? ACCENT : CARD);
            l.setForeground(selected ? Color.WHITE : Color.BLACK);
            return l;
        });
        deliveryList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showDelivery(deliveryList.getSelectedValue());
        });
        JScrollPane listScroll = new JScrollPane(deliveryList);
        listScroll.setBorder(new LineBorder(LINE));
        JPanel listCard = card("Deliveries", listScroll);
        listCard.setPreferredSize(new Dimension(320, 100));

        // --- right: details ---
        JLabel empty = new JLabel("<html><div style='text-align:center'>No deliveries yet.<br>"
                + "The manager sends packages here with \"Dispatch next to driver\".</div></html>",
                SwingConstants.CENTER);
        empty.setForeground(MUTED);
        JPanel emptyCard = new JPanel(new BorderLayout());
        emptyCard.setBackground(CARD);
        emptyCard.setBorder(new LineBorder(LINE));
        emptyCard.add(empty, BorderLayout.CENTER);

        detailHolder.setOpaque(false);
        detailHolder.add(emptyCard, "empty");
        detailHolder.add(buildDetailPanel(), "detail");
        detailCards.show(detailHolder, "empty");

        root.add(listCard, BorderLayout.WEST);
        root.add(detailHolder, BorderLayout.CENTER);
        return root;
    }

    private JComponent buildDetailPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 10, 0);

        // header: id, badge, trip, mode
        dTitle.setFont(dTitle.getFont().deriveFont(Font.BOLD, 24f));
        dBadge.setOpaque(true);
        dBadge.setForeground(Color.WHITE);
        dBadge.setBorder(new EmptyBorder(3, 10, 3, 10));
        dBadge.setFont(dBadge.getFont().deriveFont(Font.BOLD, 12f));
        dTrip.setFont(dTrip.getFont().deriveFont(Font.PLAIN, 16f));
        dMode.setForeground(MUTED);
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        titleRow.setOpaque(false);
        titleRow.add(dTitle);
        titleRow.add(dBadge);
        JPanel head = new JPanel(new GridLayout(0, 1, 0, 2));
        head.add(titleRow);
        head.add(dTrip);
        head.add(dMode);
        g.gridy = 0;
        p.add(card(null, head), g);

        // route steps
        dRoute.setEditable(false);
        dRoute.setLineWrap(true);
        dRoute.setWrapStyleWord(true);
        dRoute.setFont(dRoute.getFont().deriveFont(Font.PLAIN, 15f));
        g.gridy = 1;
        p.add(card("Route to follow", dRoute), g);
        // the look-and-feel draws a text-box outline unless we override it after card() runs
        dRoute.setOpaque(true);
        dRoute.setBackground(CARD);
        dRoute.setBorder(new EmptyBorder(0, 0, 0, 0));

        // numbers
        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setOpaque(false);
        stats.add(statBox("Distance", dDistance));
        stats.add(statBox("Price", dPrice));
        stats.add(statBox("Stops", dStops));
        g.gridy = 2;
        p.add(stats, g);

        // comparison table
        compareTable.setRowHeight(44);
        compareTable.setFillsViewportHeight(true);
        compareTable.getTableHeader().setReorderingAllowed(false);
        compareTable.getColumnModel().getColumn(0).setMaxWidth(120);
        compareTable.getColumnModel().getColumn(2).setMaxWidth(100);
        compareTable.getColumnModel().getColumn(3).setMaxWidth(110);
        compareTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean foc, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, "", false, false, row, col);
                Delivery d = deliveryList.getSelectedValue();
                boolean used = d != null && ((row == 0) == (d.modeUsed == Mode.SHORTEST));
                String text = esc(String.valueOf(v));
                l.setText("<html>" + (used ? "<b>" + text + "</b>" : text) + "</html>");
                l.setBorder(new EmptyBorder(0, 8, 0, 8));
                l.setOpaque(true);
                l.setBackground(used ? new Color(0xE6EFFC) : CARD);
                return l;
            }
        });
        JScrollPane cs = new JScrollPane(compareTable);
        cs.setBorder(new LineBorder(LINE));
        cs.setPreferredSize(new Dimension(100, 130));
        g.gridy = 3;
        g.weighty = 1;                       // extra window height goes to this table
        g.fill = GridBagConstraints.BOTH;
        p.add(card("Both modes compared (highlighted = chosen by manager)", cs), g);
        g.weighty = 0;
        g.fill = GridBagConstraints.HORIZONTAL;

        // button
        deliveredBtn.setFont(deliveredBtn.getFont().deriveFont(Font.BOLD, 14f));
        deliveredBtn.addActionListener(e -> markDelivered());
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnRow.setOpaque(false);
        btnRow.add(deliveredBtn);
        g.gridy = 4;
        g.insets = new Insets(0, 0, 0, 0);
        p.add(btnRow, g);
        return p;
    }

    private JPanel statBox(String caption, JLabel value) {
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 2));
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(LINE), new EmptyBorder(8, 16, 8, 16)));
        JLabel c = new JLabel(caption);
        c.setForeground(MUTED);
        value.setFont(value.getFont().deriveFont(Font.BOLD, 24f));
        value.setForeground(ACCENT);
        p.add(c);
        p.add(value);
        return p;
    }

    // =====================================================================
    //  Actions
    // =====================================================================

    private void setMode(Mode m) {
        mode = m;
        setStatus("Route mode set to " + (m == Mode.SHORTEST ? "shortest" : "cheapest")
                + ". It applies to the next dispatch.", false);
    }

    private void onAddClicked() {
        String id = idField.getText().trim();
        String from = (String) originBox.getSelectedItem();
        String to = (String) destBox.getSelectedItem();
        Priority pr = urgentBtn.isSelected() ? Priority.URGENT : Priority.STANDARD;
        if (addPackage(id, from, to, pr)) {
            idField.setText(autoId());
            idField.requestFocusInWindow();
        }
    }

    /** Adds a package to the queue. Returns false (and shows why) if the input is not valid. */
    boolean addPackage(String id, String from, String to, Priority pr) {
        if (id == null || id.isBlank()) {
            setStatus("Please enter a package ID.", true);
            return false;
        }
        for (Meta m : metaByPackage.values()) {
            if (m.id.equalsIgnoreCase(id)) {
                setStatus("Package ID \"" + id + "\" is already used.", true);
                return false;
            }
        }
        if (from == null || to == null) {
            setStatus("Please choose a start and a destination.", true);
            return false;
        }
        if (from.equals(to)) {
            setStatus("Start and destination are the same location.", true);
            return false;
        }
        Package p = new Package(id, from, to, pr);
        queue.add(p);
        metaByPackage.put(p, new Meta(id, from, to, pr));
        refreshQueue();
        setStatus("Added " + id + " (" + (pr == Priority.URGENT ? "urgent" : "standard") + "): "
                + from + " → " + to, false);
        return true;
    }

    void addDemoPackages() {
        String[][] demo = {
                {"Kağıthane", "Kadıköy", "s"},
                {"Bağcılar", "Maltepe", "s"},
                {"Sarıyer", "Bakırköy", "u"},
                {"Şişli", "Üsküdar", "u"},
        };
        int added = 0;
        for (String[] d : demo) {
            if (!locations.contains(d[0]) || !locations.contains(d[1])) continue;
            if (addPackage(autoId(), d[0], d[1], d[2].equals("u") ? Priority.URGENT : Priority.STANDARD)) {
                added++;
            }
        }
        idField.setText(autoId());
        setStatus(added + " demo packages added. Urgent ones are first in the queue.", false);
    }

    void dispatchNext() {
        if (queue.isEmpty()) {
            setStatus("The queue is empty. Add a package first.", true);
            return;
        }
        Package p = queue.dispatchNext();
        Meta m = metaByPackage.get(p);
        if (m == null) {
            m = new Meta(p.toString(), p.getOrigin(), p.getDestination(), Priority.STANDARD);
        }
        Route shortest = planner.shortestPath(m.origin, m.destination, Mode.SHORTEST);
        Route cheapest = planner.shortestPath(m.origin, m.destination, Mode.CHEAPEST);
        Delivery d = new Delivery(m, mode, shortest, cheapest);
        deliveries.add(d);
        listModel.addElement(d);
        deliveryList.setSelectedIndex(listModel.size() - 1);
        refreshQueue();
        tabs.setTitleAt(1, "Driver (" + openCount() + ")");
        Route chosen = d.chosen();
        setStatus("Dispatched " + m.id + " to the driver ("
                + (mode == Mode.SHORTEST ? "shortest" : "cheapest") + " route)"
                + (chosen.isEmpty() ? ": no route found!" : "."), chosen.isEmpty());
    }

    private void markDelivered() {
        Delivery d = deliveryList.getSelectedValue();
        if (d == null || d.delivered) return;
        d.delivered = true;
        deliveryList.repaint();
        showDelivery(d);
        tabs.setTitleAt(1, "Driver (" + openCount() + ")");
        setStatus(d.meta.id + " marked as delivered.", false);
    }

    // =====================================================================
    //  Refreshing what is on screen
    // =====================================================================

    private void refreshQueue() {
        queueModel.setRowCount(0);
        if (!queue.isEmpty()) {
            int n = 1;
            for (Package p : queue.snapshot()) {
                Meta m = metaByPackage.get(p);
                queueModel.addRow(new Object[]{
                        n++,
                        m != null ? m.id : p.toString(),
                        m != null ? m.priorityLabel() : "-",
                        p.getOrigin(),
                        p.getDestination()});
            }
        }
        int count = queueModel.getRowCount();
        queueCount.setText(count == 0 ? "Queue is empty" : count + (count == 1 ? " package waiting" : " packages waiting"));
        dispatchBtn.setEnabled(count > 0);
    }

    private void showDelivery(Delivery d) {
        if (d == null) {
            detailCards.show(detailHolder, "empty");
            return;
        }
        Route r = d.chosen();
        dTitle.setText(d.meta.id);
        if (d.delivered) {
            dBadge.setText("Delivered");
            dBadge.setBackground(OK);
        } else {
            dBadge.setText(d.meta.priorityLabel());
            dBadge.setBackground(d.meta.priority == Priority.URGENT ? URGENT : STANDARD);
        }
        dTrip.setText(d.meta.origin + "  →  " + d.meta.destination);
        dMode.setText("Mode chosen by the manager: " + (d.modeUsed == Mode.SHORTEST ? "Shortest" : "Cheapest"));

        if (r.isEmpty()) {
            dRoute.setText("No route found between these locations.");
            dDistance.setText("-");
            dPrice.setText("-");
            dStops.setText("-");
        } else {
            dRoute.setText(String.join("  →  ", r.path));
            dDistance.setText(km(r.totalDistance));
            dPrice.setText(tl(r.totalCost));
            dStops.setText(String.valueOf(r.path.size()));
        }

        compareModel.setRowCount(0);
        compareModel.addRow(rowFor("Shortest", d.shortest));
        compareModel.addRow(rowFor("Cheapest", d.cheapest));
        deliveredBtn.setEnabled(!d.delivered);
        detailCards.show(detailHolder, "detail");
        detailHolder.repaint();
    }

    private Object[] rowFor(String label, Route r) {
        if (r.isEmpty()) return new Object[]{label, "No route found", "-", "-"};
        return new Object[]{label, String.join(" → ", r.path), km(r.totalDistance), tl(r.totalCost)};
    }

    private void setStatus(String text, boolean error) {
        status.setText(text);
        status.setForeground(error ? URGENT : MUTED);
    }

    // =====================================================================
    //  Small helpers
    // =====================================================================

    private String autoId() {
        while (true) {
            String id = String.format("PKG-%03d", nextId);
            boolean used = false;
            for (Meta m : metaByPackage.values()) {
                if (m.id.equalsIgnoreCase(id)) {
                    used = true;
                    break;
                }
            }
            if (!used) return id;
            nextId++;
        }
    }

    private int openCount() {
        int n = 0;
        for (Delivery d : deliveries) if (!d.delivered) n++;
        return n;
    }

    private static String km(double v) {
        return String.format(Locale.US, "%.1f km", v);
    }

    private static String tl(double v) {
        return String.format(Locale.US, "%.1f TL", v);
    }

    private static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String hex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    // =====================================================================

    public static void main(String[] args) {
        String file = args.length > 0 ? args[0] : "map.csv";
        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ignored) {
                // the default look is fine
            }
            GraphRoutePlanner planner;
            try {
                planner = GraphRoutePlanner.fromFile(file);
            } catch (IllegalStateException e) {
                JOptionPane.showMessageDialog(null,
                        e.getMessage() + "\n\nRun the app from the folder that contains map.csv.",
                        "Map not found", JOptionPane.ERROR_MESSAGE);
                return;
            }
            new CargoApp(planner).setVisible(true);
        });
    }
}
