package cafemanagementsystem;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class CafeGUI extends JFrame {
    private static final long serialVersionUID = 1L;
    private CafeService service;
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JLabel pageTitle;
    private JLabel pageSubtitle;
    private JLabel statusLabel;
    private List<JButton> navButtons;

    private JPanel salesStatCard;
    private JPanel pendingStatCard;
    private JPanel completedStatCard;
    private JPanel menuStatCard;
    private JPanel customerStatCard;
    private DefaultTableModel dashboardQueueModel;
    private DefaultTableModel dashboardPopularModel;
    private DefaultListModel<String> dashboardActionsModel;
    private JButton demoOrdersButton;

    private JTextField menuSearchField;
    private JComboBox<String> categoryCombo;
    private DefaultTableModel menuModel;
    private JTable menuTable;
    private JLabel menuCountLabel;

    private JTextField customerSearchField;
    private DefaultTableModel customerModel;
    private JTable customerTable;
    private JLabel customerDetailsLabel;
    private DefaultTableModel customerOrdersModel;

    private JComboBox<CustomerChoice> orderCustomerCombo;
    private JTextField orderMenuSearchField;
    private JComboBox<String> orderCategoryCombo;
    private JLabel orderMenuCountLabel;
    private DefaultTableModel orderMenuModel;
    private JTable orderMenuTable;
    private JSpinner quantitySpinner;
    private DefaultTableModel cartModel;
    private JTable cartTable;
    private JLabel cartTotalLabel;
    private List<OrderedItem> cartItems;

    private JComboBox<String> orderFilterCombo;
    private DefaultTableModel ordersModel;
    private JTable ordersTable;
    private JTextArea orderDetailsArea;

    private JPanel reportSalesCard;
    private JPanel reportCompletedCard;
    private JPanel reportPendingCard;
    private JPanel reportAverageCard;
    private JLabel bestSellerLabel;
    private JLabel pendingValueLabel;
    private JLabel cancelledOrdersLabel;
    private DefaultTableModel completedOrdersModel;
    private DefaultTableModel categorySalesModel;

    private DefaultListModel<String> activityModel;
    private JButton undoButton;

    private static class CustomerChoice {
        private Customer customer;

        CustomerChoice(Customer customer) {
            this.customer = customer;
        }

        @Override
        public String toString() {
            return customer.getCustomerID() + " - " + customer.getCustomerName();
        }
    }

    public CafeGUI() {
        service = new CafeService();
        navButtons = new ArrayList<JButton>();
        cartItems = new ArrayList<OrderedItem>();

        setTitle("Cafe Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 820);
        setMinimumSize(new Dimension(1080, 700));
        setLocationRelativeTo(null);
        getContentPane().setBackground(GuiTheme.BACKGROUND);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(GuiTheme.BACKGROUND);
        mainPanel.add(createHeader(), BorderLayout.NORTH);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(GuiTheme.BACKGROUND);
        contentPanel.setBorder(new EmptyBorder(4, 24, 18, 24));
        contentPanel.add(createDashboardPage(), "dashboard");
        contentPanel.add(createMenuPage(), "menu");
        contentPanel.add(createCustomersPage(), "customers");
        contentPanel.add(createNewOrderPage(), "newOrder");
        contentPanel.add(createOrdersPage(), "orders");
        contentPanel.add(createSalesPage(), "sales");
        contentPanel.add(createActivityPage(), "activity");
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(createStatusBar(), BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);
        refreshAll();
        showPage("dashboard", "Dashboard",
                "Overview of cafe sales, pending orders, and recent activity");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(GuiTheme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(235, 10));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(28, 20, 24, 20));

        JLabel logo = new JLabel("CAFE");
        logo.setFont(new Font("SansSerif", Font.BOLD, 34));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(logo);

        JLabel logoSubtitle = new JLabel("Management System");
        logoSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        logoSubtitle.setForeground(new Color(224, 202, 180));
        logoSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(logoSubtitle);
        sidebar.add(Box.createVerticalStrut(34));

        sidebar.add(createNavButton("Dashboard", "dashboard",
                "Overview of cafe sales, pending orders, and recent activity"));
        sidebar.add(createNavButton("Menu", "menu",
                "Add, update, and delete menu items"));
        sidebar.add(createNavButton("Customers", "customers",
                "Manage customer records and their orders"));
        sidebar.add(createNavButton("New Order", "newOrder",
                "Select a customer and build a new cafe order"));
        sidebar.add(createNavButton("Orders", "orders",
                "Process pending orders and generate bills"));
        sidebar.add(createNavButton("Sales Report", "sales",
                "View sales, completed orders, and best-selling items"));
        sidebar.add(createNavButton("Activity / Undo", "activity",
                "View recent actions and undo the latest one"));

        sidebar.add(Box.createVerticalGlue());

        return sidebar;
    }

    private JButton createNavButton(String text, final String page,
                                    final String subtitle) {
        JButton button = new JButton(text);
        button.setName("nav-" + page);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setForeground(new Color(238, 226, 211));
        button.setBackground(GuiTheme.SIDEBAR);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(true);
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(12, 14, 12, 14));
        button.setMaximumSize(new Dimension(195, 46));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.putClientProperty("page", page);
        button.addActionListener(event -> showPage(page, text, subtitle));
        navButtons.add(button);
        return button;
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(GuiTheme.BACKGROUND);
        header.setBorder(new EmptyBorder(24, 24, 14, 24));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        pageTitle = new JLabel("Dashboard");
        pageTitle.setFont(GuiTheme.TITLE_FONT);
        pageTitle.setForeground(GuiTheme.TEXT);
        pageSubtitle = new JLabel("Overview of cafe sales and orders");
        pageSubtitle.setFont(GuiTheme.SUBTITLE_FONT);
        pageSubtitle.setForeground(GuiTheme.MUTED);
        titlePanel.add(pageTitle);
        titlePanel.add(Box.createVerticalStrut(3));
        titlePanel.add(pageSubtitle);
        header.add(titlePanel, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        actions.setOpaque(false);
        JButton undoHeaderButton = GuiTheme.secondaryButton("Undo Last Action");
        undoHeaderButton.setName("header-undo");
        undoHeaderButton.addActionListener(event -> undoLastAction());
        JButton processButton = GuiTheme.successButton("Process Next Order");
        processButton.setName("header-process-next");
        processButton.addActionListener(event -> processNextOrder());
        actions.add(undoHeaderButton);
        actions.add(processButton);
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(243, 235, 224));
        statusBar.setBorder(new EmptyBorder(8, 24, 8, 24));
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(GuiTheme.SMALL_FONT);
        statusLabel.setForeground(GuiTheme.MUTED);
        statusBar.add(statusLabel, BorderLayout.WEST);
        JLabel studentLabel = new JLabel("Shanza Khan - BSSE-25F-0132");
        studentLabel.setFont(GuiTheme.SMALL_FONT);
        studentLabel.setForeground(GuiTheme.MUTED);
        statusBar.add(studentLabel, BorderLayout.EAST);
        return statusBar;
    }

    private void showPage(String page, String title, String subtitle) {
        cardLayout.show(contentPanel, page);
        pageTitle.setText(title);
        pageSubtitle.setText(subtitle);
        for (JButton button : navButtons) {
            boolean active = page.equals(button.getClientProperty("page"));
            button.setBackground(active ? GuiTheme.ACCENT : GuiTheme.SIDEBAR);
            button.setForeground(active ? Color.WHITE : new Color(238, 226, 211));
        }
    }

    private JPanel createDashboardPage() {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setOpaque(false);

        JPanel stats = new JPanel(new GridLayout(1, 5, 14, 0));
        stats.setOpaque(false);
        salesStatCard = GuiTheme.statCard("Total Sales", "PKR 0", GuiTheme.SUCCESS);
        pendingStatCard = GuiTheme.statCard("Pending Orders", "0", GuiTheme.ACCENT);
        completedStatCard = GuiTheme.statCard("Completed Orders", "0", new Color(65, 105, 160));
        menuStatCard = GuiTheme.statCard("Menu Items", "0", new Color(128, 84, 160));
        customerStatCard = GuiTheme.statCard("Customers", "0", new Color(35, 125, 82));
        stats.add(salesStatCard);
        stats.add(pendingStatCard);
        stats.add(completedStatCard);
        stats.add(menuStatCard);
        stats.add(customerStatCard);
        page.add(stats, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 3, 16, 0));
        center.setOpaque(false);

        JPanel queueCard = GuiTheme.card();
        JPanel queueHeader = new JPanel(new BorderLayout());
        queueHeader.setOpaque(false);
        queueHeader.add(GuiTheme.sectionTitle("Pending Orders"), BorderLayout.WEST);
        queueCard.add(queueHeader, BorderLayout.NORTH);
        dashboardQueueModel = createTableModel(
                new String[]{"Order", "Customer", "Total (PKR)"});
        JTable queueTable = new JTable(dashboardQueueModel);
        GuiTheme.styleTable(queueTable);
        queueTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        queueTable.getColumnModel().getColumn(1).setPreferredWidth(130);
        queueTable.getColumnModel().getColumn(2).setPreferredWidth(95);
        queueCard.add(new JScrollPane(queueTable), BorderLayout.CENTER);
        center.add(queueCard);

        JPanel activityCard = GuiTheme.card();
        activityCard.add(GuiTheme.sectionTitle("Recent Activity"), BorderLayout.NORTH);
        dashboardActionsModel = new DefaultListModel<String>();
        JList<String> actionsList = new JList<String>(dashboardActionsModel);
        actionsList.setFont(GuiTheme.BODY_FONT);
        actionsList.setForeground(GuiTheme.TEXT);
        actionsList.setBackground(Color.WHITE);
        actionsList.setFixedCellHeight(30);
        activityCard.add(new JScrollPane(actionsList), BorderLayout.CENTER);
        center.add(activityCard);

        JPanel popularCard = GuiTheme.card();
        JPanel popularHeader = new JPanel(new BorderLayout());
        popularHeader.setOpaque(false);
        popularHeader.add(GuiTheme.sectionTitle("Popular Pakistani Menu"), BorderLayout.WEST);
        popularHeader.add(GuiTheme.mutedLabel("Prices in PKR"), BorderLayout.EAST);
        popularCard.add(popularHeader, BorderLayout.NORTH);
        dashboardPopularModel = createTableModel(
                new String[]{"Item", "Category", "Price (PKR)"});
        JTable popularTable = new JTable(dashboardPopularModel);
        GuiTheme.styleTable(popularTable);
        popularTable.getColumnModel().getColumn(0).setPreferredWidth(115);
        popularTable.getColumnModel().getColumn(1).setPreferredWidth(95);
        popularTable.getColumnModel().getColumn(2).setPreferredWidth(79);
        popularCard.add(new JScrollPane(popularTable), BorderLayout.CENTER);
        center.add(popularCard);

        page.add(center, BorderLayout.CENTER);

        JPanel quickActions = GuiTheme.card();
        JPanel quickHeader = new JPanel(new BorderLayout());
        quickHeader.setOpaque(false);
        quickHeader.add(GuiTheme.sectionTitle("Quick Actions"), BorderLayout.WEST);
        demoOrdersButton = GuiTheme.secondaryButton("Load Demo Orders");
        demoOrdersButton.setName("load-demo-orders");
        demoOrdersButton.addActionListener(event -> loadDemoOrders());
        quickHeader.add(demoOrdersButton, BorderLayout.EAST);
        quickActions.add(quickHeader, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        buttons.setOpaque(false);
        JButton newOrderButton = GuiTheme.primaryButton("Place New Order");
        newOrderButton.addActionListener(event -> showPage("newOrder", "New Order",
                "Select a customer and build a new cafe order"));
        JButton processButton = GuiTheme.successButton("Process Next Order");
        processButton.addActionListener(event -> processNextOrder());
        JButton addItemButton = GuiTheme.secondaryButton("Add Menu Item");
        addItemButton.addActionListener(event -> showFoodItemDialog(null));
        JButton addCustomerButton = GuiTheme.secondaryButton("Add Customer");
        addCustomerButton.addActionListener(event -> showCustomerDialog());
        buttons.add(newOrderButton);
        buttons.add(processButton);
        buttons.add(addItemButton);
        buttons.add(addCustomerButton);
        quickActions.add(buttons, BorderLayout.CENTER);
        page.add(quickActions, BorderLayout.SOUTH);

        return page;
    }

    private JPanel createMenuPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);

        JPanel toolbar = GuiTheme.card();
        JPanel toolbarContent = new JPanel(new BorderLayout(12, 0));
        toolbarContent.setOpaque(false);
        menuSearchField = GuiTheme.textField("Search by ID, name, or category");
        menuSearchField.setName("menu-search");
        menuSearchField.setPreferredSize(new Dimension(300, 42));
        addSearchListener(menuSearchField, this::refreshMenuTable);
        toolbarContent.add(menuSearchField, BorderLayout.WEST);

        JPanel toolbarButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 9, 0));
        toolbarButtons.setOpaque(false);
        categoryCombo = new JComboBox<String>();
        categoryCombo.setFont(GuiTheme.BODY_FONT);
        categoryCombo.setPreferredSize(new Dimension(155, 42));
        categoryCombo.addActionListener(event -> refreshMenuTable());
        JButton sortLowButton = GuiTheme.secondaryButton("Price Low > High");
        sortLowButton.addActionListener(event -> sortMenu(true));
        JButton sortHighButton = GuiTheme.secondaryButton("Price High > Low");
        sortHighButton.addActionListener(event -> sortMenu(false));
        JButton addButton = GuiTheme.primaryButton("Add Item");
        addButton.setName("add-menu-item");
        addButton.addActionListener(event -> showFoodItemDialog(null));
        toolbarButtons.add(categoryCombo);
        toolbarButtons.add(sortLowButton);
        toolbarButtons.add(sortHighButton);
        toolbarButtons.add(addButton);
        toolbarContent.add(toolbarButtons, BorderLayout.EAST);
        toolbar.add(toolbarContent, BorderLayout.CENTER);
        page.add(toolbar, BorderLayout.NORTH);

        JPanel tableCard = GuiTheme.card();
        JPanel menuHeader = new JPanel(new BorderLayout());
        menuHeader.setOpaque(false);
        menuHeader.add(GuiTheme.sectionTitle("Pakistani Cafe Menu"), BorderLayout.WEST);
        menuCountLabel = GuiTheme.mutedLabel("40 items - Prices in Pakistani Rupees (PKR)");
        menuHeader.add(menuCountLabel, BorderLayout.EAST);
        tableCard.add(menuHeader, BorderLayout.NORTH);
        menuModel = createTableModel(
                new String[]{"ID", "Item Name", "Category", "Price (PKR)", "Status"});
        menuTable = new JTable(menuModel);
        menuTable.setName("menu-table");
        menuTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        GuiTheme.styleTable(menuTable);
        menuTable.getColumnModel().getColumn(0).setPreferredWidth(70);
        menuTable.getColumnModel().getColumn(1).setPreferredWidth(260);
        menuTable.getColumnModel().getColumn(2).setPreferredWidth(170);
        menuTable.getColumnModel().getColumn(3).setPreferredWidth(130);
        menuTable.getColumnModel().getColumn(4).setPreferredWidth(130);
        menuTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2) {
                    editSelectedMenuItem();
                }
            }
        });
        tableCard.add(new JScrollPane(menuTable), BorderLayout.CENTER);

        JPanel bottomButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottomButtons.setOpaque(false);
        JButton editButton = GuiTheme.secondaryButton("Edit Selected");
        editButton.addActionListener(event -> editSelectedMenuItem());
        JButton deleteButton = GuiTheme.dangerButton("Delete Selected");
        deleteButton.addActionListener(event -> deleteSelectedMenuItem());
        bottomButtons.add(editButton);
        bottomButtons.add(deleteButton);
        tableCard.add(bottomButtons, BorderLayout.SOUTH);
        page.add(tableCard, BorderLayout.CENTER);
        return page;
    }

    private JPanel createCustomersPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);

        JPanel toolbar = GuiTheme.card();
        JPanel toolbarContent = new JPanel(new BorderLayout(12, 0));
        toolbarContent.setOpaque(false);
        customerSearchField = GuiTheme.textField("Search by ID, name, or contact");
        customerSearchField.setPreferredSize(new Dimension(320, 42));
        addSearchListener(customerSearchField, this::refreshCustomerTable);
        toolbarContent.add(customerSearchField, BorderLayout.WEST);
        JButton addButton = GuiTheme.primaryButton("Add Customer");
        addButton.setName("add-customer");
        addButton.addActionListener(event -> showCustomerDialog());
        toolbarContent.add(addButton, BorderLayout.EAST);
        toolbar.add(toolbarContent, BorderLayout.CENTER);
        page.add(toolbar, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 18, 0));
        center.setOpaque(false);

        JPanel tableCard = GuiTheme.card();
        tableCard.add(GuiTheme.sectionTitle("Customers"), BorderLayout.NORTH);
        customerModel = createTableModel(
                new String[]{"Customer ID", "Customer Name", "Contact Number"});
        customerTable = new JTable(customerModel);
        customerTable.setName("customer-table");
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        GuiTheme.styleTable(customerTable);
        customerTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                refreshCustomerDetails();
            }
        });
        tableCard.add(new JScrollPane(customerTable), BorderLayout.CENTER);
        center.add(tableCard);

        JPanel detailsCard = GuiTheme.card();
        JPanel detailsHeader = new JPanel();
        detailsHeader.setOpaque(false);
        detailsHeader.setLayout(new BoxLayout(detailsHeader, BoxLayout.Y_AXIS));
        detailsHeader.add(GuiTheme.sectionTitle("Customer Details and Orders"));
        detailsHeader.add(Box.createVerticalStrut(8));
        customerDetailsLabel = new JLabel("Select a customer to view details.");
        customerDetailsLabel.setFont(GuiTheme.BODY_FONT);
        customerDetailsLabel.setForeground(GuiTheme.TEXT);
        detailsHeader.add(customerDetailsLabel);
        detailsCard.add(detailsHeader, BorderLayout.NORTH);
        customerOrdersModel = createTableModel(
                new String[]{"Order", "Status", "Items", "Total (PKR)"});
        JTable customerOrdersTable = new JTable(customerOrdersModel);
        GuiTheme.styleTable(customerOrdersTable);
        detailsCard.add(new JScrollPane(customerOrdersTable), BorderLayout.CENTER);
        center.add(detailsCard);

        page.add(center, BorderLayout.CENTER);
        return page;
    }

    private JPanel createNewOrderPage() {
        JPanel page = new JPanel(new GridLayout(1, 2, 18, 0));
        page.setOpaque(false);

        JPanel leftCard = GuiTheme.card();
        JPanel leftTop = new JPanel();
        leftTop.setOpaque(false);
        leftTop.setLayout(new BoxLayout(leftTop, BoxLayout.Y_AXIS));
        JLabel selectTitle = GuiTheme.sectionTitle("Select Customer and Items");
        selectTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftTop.add(selectTitle);
        leftTop.add(Box.createVerticalStrut(14));

        JPanel customerRow = new JPanel(new BorderLayout(10, 0));
        customerRow.setOpaque(false);
        orderCustomerCombo = new JComboBox<CustomerChoice>();
        orderCustomerCombo.setName("order-customer");
        orderCustomerCombo.setFont(GuiTheme.BODY_FONT);
        orderCustomerCombo.setPreferredSize(new Dimension(320, 42));
        JButton addCustomerButton = GuiTheme.secondaryButton("Add Customer");
        addCustomerButton.addActionListener(event -> showCustomerDialog());
        customerRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        customerRow.add(orderCustomerCombo, BorderLayout.CENTER);
        customerRow.add(addCustomerButton, BorderLayout.EAST);
        leftTop.add(customerRow);
        leftTop.add(Box.createVerticalStrut(12));

        JPanel orderFilterRow = new JPanel(new BorderLayout(10, 0));
        orderFilterRow.setOpaque(false);
        orderFilterRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        orderMenuSearchField = GuiTheme.textField("Search Pakistani menu items");
        orderMenuSearchField.setPreferredSize(new Dimension(260, 42));
        addSearchListener(orderMenuSearchField, this::refreshOrderMenuTable);
        orderCategoryCombo = new JComboBox<String>();
        orderCategoryCombo.setFont(GuiTheme.BODY_FONT);
        orderCategoryCombo.setPreferredSize(new Dimension(155, 42));
        orderCategoryCombo.addActionListener(event -> refreshOrderMenuTable());
        orderFilterRow.add(orderMenuSearchField, BorderLayout.CENTER);
        orderFilterRow.add(orderCategoryCombo, BorderLayout.EAST);
        leftTop.add(orderFilterRow);
        leftTop.add(Box.createVerticalStrut(8));
        orderMenuCountLabel = GuiTheme.mutedLabel("40 available items - Prices in PKR");
        orderMenuCountLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftTop.add(orderMenuCountLabel);
        leftCard.add(leftTop, BorderLayout.NORTH);

        orderMenuModel = createTableModel(
                new String[]{"ID", "Item", "Category", "Price (PKR)"});
        orderMenuTable = new JTable(orderMenuModel);
        orderMenuTable.setName("order-menu-table");
        orderMenuTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        GuiTheme.styleTable(orderMenuTable);
        orderMenuTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2) {
                    addSelectedItemToCart();
                }
            }
        });
        leftCard.add(new JScrollPane(orderMenuTable), BorderLayout.CENTER);

        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        addRow.setOpaque(false);
        addRow.add(new JLabel("Quantity:"));
        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        quantitySpinner.setPreferredSize(new Dimension(75, 40));
        quantitySpinner.setFont(GuiTheme.BODY_FONT);
        JButton addToCartButton = GuiTheme.primaryButton("Add to Cart");
        addToCartButton.setName("add-to-cart");
        addToCartButton.addActionListener(event -> addSelectedItemToCart());
        addRow.add(quantitySpinner);
        addRow.add(addToCartButton);
        leftCard.add(addRow, BorderLayout.SOUTH);
        page.add(leftCard);

        JPanel cartCard = GuiTheme.card();
        cartCard.add(GuiTheme.sectionTitle("Order Cart"), BorderLayout.NORTH);
        cartModel = createTableModel(
                new String[]{"Item", "Qty", "Price (PKR)", "Subtotal (PKR)"});
        cartTable = new JTable(cartModel);
        cartTable.setName("cart-table");
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        GuiTheme.styleTable(cartTable);
        cartCard.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel cartBottom = new JPanel();
        cartBottom.setOpaque(false);
        cartBottom.setLayout(new BoxLayout(cartBottom, BoxLayout.Y_AXIS));
        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        JLabel totalLabel = new JLabel("Total Amount");
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        totalLabel.setForeground(GuiTheme.MUTED);
        cartTotalLabel = new JLabel("PKR 0");
        cartTotalLabel.setName("cart-total");
        cartTotalLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        cartTotalLabel.setForeground(GuiTheme.ACCENT_DARK);
        totalRow.add(totalLabel, BorderLayout.WEST);
        totalRow.add(cartTotalLabel, BorderLayout.EAST);
        cartBottom.add(totalRow);
        cartBottom.add(Box.createVerticalStrut(14));

        JPanel cartButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        cartButtons.setOpaque(false);
        JButton removeButton = GuiTheme.secondaryButton("Remove Selected");
        removeButton.addActionListener(event -> removeSelectedCartItem());
        JButton clearButton = GuiTheme.secondaryButton("Clear Cart");
        clearButton.addActionListener(event -> clearCart());
        JButton placeOrderButton = GuiTheme.successButton("Place Order");
        placeOrderButton.setName("place-order");
        placeOrderButton.addActionListener(event -> placeOrder());
        cartButtons.add(removeButton);
        cartButtons.add(clearButton);
        cartButtons.add(placeOrderButton);
        cartBottom.add(cartButtons);
        cartCard.add(cartBottom, BorderLayout.SOUTH);
        page.add(cartCard);

        return page;
    }

    private JPanel createOrdersPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);

        JPanel toolbar = GuiTheme.card();
        JPanel toolbarContent = new JPanel(new BorderLayout(12, 0));
        toolbarContent.setOpaque(false);
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterPanel.setOpaque(false);
        filterPanel.add(new JLabel("Show:"));
        orderFilterCombo = new JComboBox<String>(
                new String[]{"Pending", "Completed", "Cancelled", "All Orders"});
        orderFilterCombo.setFont(GuiTheme.BODY_FONT);
        orderFilterCombo.setPreferredSize(new Dimension(170, 42));
        orderFilterCombo.addActionListener(event -> refreshOrdersTable());
        filterPanel.add(orderFilterCombo);
        toolbarContent.add(filterPanel, BorderLayout.WEST);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        JButton processButton = GuiTheme.successButton("Process Next Order");
        processButton.addActionListener(event -> processNextOrder());
        JButton cancelButton = GuiTheme.dangerButton("Cancel Selected");
        cancelButton.addActionListener(event -> cancelSelectedOrder());
        JButton billButton = GuiTheme.primaryButton("View Bill");
        billButton.addActionListener(event -> viewSelectedBill());
        buttons.add(processButton);
        buttons.add(cancelButton);
        buttons.add(billButton);
        toolbarContent.add(buttons, BorderLayout.EAST);
        toolbar.add(toolbarContent, BorderLayout.CENTER);
        page.add(toolbar, BorderLayout.NORTH);

        JPanel tableCard = GuiTheme.card();
        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        tableHeader.add(GuiTheme.sectionTitle("Orders"), BorderLayout.WEST);
        tableHeader.add(GuiTheme.mutedLabel("Double-click an order to view its bill"),
                BorderLayout.EAST);
        tableCard.add(tableHeader, BorderLayout.NORTH);
        ordersModel = createTableModel(new String[]{
                "Order ID", "Customer", "Contact", "Items", "Status", "Total (PKR)"});
        ordersTable = new JTable(ordersModel);
        ordersTable.setName("orders-table");
        ordersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        GuiTheme.styleTable(ordersTable);
        ordersTable.getColumnModel().getColumn(0).setPreferredWidth(62);
        ordersTable.getColumnModel().getColumn(1).setPreferredWidth(92);
        ordersTable.getColumnModel().getColumn(2).setPreferredWidth(112);
        ordersTable.getColumnModel().getColumn(3).setPreferredWidth(42);
        ordersTable.getColumnModel().getColumn(4).setPreferredWidth(72);
        ordersTable.getColumnModel().getColumn(5).setPreferredWidth(88);
        ordersTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2) {
                    viewSelectedBill();
                }
            }
        });
        ordersTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                refreshOrderDetails();
            }
        });
        tableCard.add(new JScrollPane(ordersTable), BorderLayout.CENTER);

        JPanel center = new JPanel(new GridLayout(1, 2, 18, 0));
        center.setOpaque(false);
        center.add(tableCard);

        JPanel detailsCard = GuiTheme.card();
        detailsCard.add(GuiTheme.sectionTitle("Selected Order Details"), BorderLayout.NORTH);
        orderDetailsArea = new JTextArea("Select an order to view its complete bill.");
        orderDetailsArea.setEditable(false);
        orderDetailsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        orderDetailsArea.setForeground(GuiTheme.TEXT);
        orderDetailsArea.setBackground(Color.WHITE);
        orderDetailsArea.setBorder(new EmptyBorder(14, 14, 14, 14));
        detailsCard.add(new JScrollPane(orderDetailsArea), BorderLayout.CENTER);
        center.add(detailsCard);

        page.add(center, BorderLayout.CENTER);
        return page;
    }

    private JPanel createSalesPage() {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setOpaque(false);

        JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
        stats.setOpaque(false);
        reportSalesCard = GuiTheme.statCard("Total Sales", "PKR 0", GuiTheme.SUCCESS);
        reportCompletedCard = GuiTheme.statCard("Completed", "0", new Color(65, 105, 160));
        reportPendingCard = GuiTheme.statCard("Pending", "0", GuiTheme.ACCENT);
        reportAverageCard = GuiTheme.statCard("Average Order", "PKR 0",
                new Color(128, 84, 160));
        stats.add(reportSalesCard);
        stats.add(reportCompletedCard);
        stats.add(reportPendingCard);
        stats.add(reportAverageCard);
        page.add(stats, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 18, 0));
        center.setOpaque(false);

        JPanel summaryCard = GuiTheme.card();
        summaryCard.add(GuiTheme.sectionTitle("Sales Summary"), BorderLayout.NORTH);
        JPanel summary = new JPanel();
        summary.setOpaque(false);
        summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));
        bestSellerLabel = createSummaryLabel("Best-selling item: Not available yet");
        pendingValueLabel = createSummaryLabel("Pending order value: PKR 0");
        cancelledOrdersLabel = createSummaryLabel("Cancelled orders: 0");
        summary.add(bestSellerLabel);
        summary.add(Box.createVerticalStrut(18));
        summary.add(pendingValueLabel);
        summary.add(Box.createVerticalStrut(18));
        summary.add(cancelledOrdersLabel);
        summary.add(Box.createVerticalStrut(24));
        JLabel note = new JLabel("<html>Total sales increases only when an order "
                + "is processed.</html>");
        note.setFont(GuiTheme.BODY_FONT);
        note.setForeground(GuiTheme.MUTED);
        summary.add(note);
        summaryCard.add(summary, BorderLayout.CENTER);
        center.add(summaryCard);

        JPanel completedCard = GuiTheme.card();
        completedCard.add(GuiTheme.sectionTitle("Completed Orders"), BorderLayout.NORTH);
        completedOrdersModel = createTableModel(
                new String[]{"Order", "Customer", "Items", "Total (PKR)"});
        JTable completedTable = new JTable(completedOrdersModel);
        GuiTheme.styleTable(completedTable);
        completedCard.add(new JScrollPane(completedTable), BorderLayout.CENTER);
        center.add(completedCard);

        page.add(center, BorderLayout.CENTER);

        JPanel categoryCard = GuiTheme.card();
        categoryCard.setPreferredSize(new Dimension(10, 205));
        JPanel categoryHeader = new JPanel(new BorderLayout());
        categoryHeader.setOpaque(false);
        categoryHeader.add(GuiTheme.sectionTitle("Sales by Menu Category"), BorderLayout.WEST);
        categoryHeader.add(GuiTheme.mutedLabel("Completed orders only - PKR"), BorderLayout.EAST);
        categoryCard.add(categoryHeader, BorderLayout.NORTH);
        categorySalesModel = createTableModel(
                new String[]{"Category", "Items Sold", "Revenue (PKR)"});
        JTable categorySalesTable = new JTable(categorySalesModel);
        GuiTheme.styleTable(categorySalesTable);
        categoryCard.add(new JScrollPane(categorySalesTable), BorderLayout.CENTER);
        page.add(categoryCard, BorderLayout.SOUTH);
        return page;
    }

    private JLabel createSummaryLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 16));
        label.setForeground(GuiTheme.TEXT);
        return label;
    }

    private JPanel createActivityPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);

        JPanel explanation = GuiTheme.card();
        JPanel explanationContent = new JPanel(new BorderLayout(16, 0));
        explanationContent.setOpaque(false);
        JLabel text = new JLabel("<html><b>Undo</b><br>"
                + "Undo removes and reverses the latest action first.</html>");
        text.setFont(GuiTheme.BODY_FONT);
        text.setForeground(GuiTheme.TEXT);
        explanationContent.add(text, BorderLayout.CENTER);
        undoButton = GuiTheme.primaryButton("Undo Last Action");
        undoButton.setName("activity-undo");
        undoButton.addActionListener(event -> undoLastAction());
        explanationContent.add(undoButton, BorderLayout.EAST);
        explanation.add(explanationContent, BorderLayout.CENTER);
        page.add(explanation, BorderLayout.NORTH);

        JPanel listCard = GuiTheme.card();
        listCard.add(GuiTheme.sectionTitle("Recent Actions - Latest First"),
                BorderLayout.NORTH);
        activityModel = new DefaultListModel<String>();
        JList<String> activityList = new JList<String>(activityModel);
        activityList.setFont(GuiTheme.BODY_FONT);
        activityList.setForeground(GuiTheme.TEXT);
        activityList.setFixedCellHeight(34);
        listCard.add(new JScrollPane(activityList), BorderLayout.CENTER);
        page.add(listCard, BorderLayout.CENTER);

        return page;
    }

    private DefaultTableModel createTableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void addSearchListener(JTextField field, final Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                action.run();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                action.run();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                action.run();
            }
        });
    }

    private void refreshAll() {
        refreshDashboard();
        refreshCategoryCombo();
        refreshMenuTable();
        refreshCustomerTable();
        refreshCustomerDetails();
        refreshOrderCustomers();
        refreshOrderMenuTable();
        refreshCartTable();
        refreshOrdersTable();
        refreshOrderDetails();
        refreshSalesPage();
        refreshActivity();
    }

    private void refreshDashboard() {
        GuiTheme.setStatValue(salesStatCard, money(service.getSalesTotal()));
        GuiTheme.setStatValue(pendingStatCard,
                String.valueOf(service.getPendingOrderCount()));
        GuiTheme.setStatValue(completedStatCard,
                String.valueOf(service.getCompletedOrderCount()));
        GuiTheme.setStatValue(menuStatCard,
                String.valueOf(service.getMenuItemCount()));
        GuiTheme.setStatValue(customerStatCard,
                String.valueOf(service.getCustomerCount()));

        dashboardQueueModel.setRowCount(0);
        for (Order order : service.getPendingOrders()) {
            dashboardQueueModel.addRow(new Object[]{
                    order.getOrderID(),
                    order.getCustomer().getCustomerName(),
                    money(order.getTotalAmount())
            });
        }
        if (dashboardQueueModel.getRowCount() == 0) {
            dashboardQueueModel.addRow(new Object[]{"-", "No pending orders", "-"});
        }

        dashboardActionsModel.clear();
        Action[] actions = service.getRecentActions();
        if (actions.length == 0) {
            dashboardActionsModel.addElement("No recent activity yet");
        } else {
            for (int i = 0; i < Math.min(actions.length, 8); i++) {
                dashboardActionsModel.addElement((i + 1) + ". "
                        + actions[i].getDescription());
            }
        }
        dashboardPopularModel.setRowCount(0);
        int[] popularIDs = new int[]{203, 401, 201, 302, 501, 701, 801, 902};
        for (int itemID : popularIDs) {
            FoodItem item = service.findFoodItem(itemID);
            if (item != null) {
                dashboardPopularModel.addRow(new Object[]{
                        item.getItemName(), item.getCategory(), money(item.getPrice())
                });
            }
        }
        demoOrdersButton.setEnabled(service.getTotalOrderCount() == 0);
    }

    private void refreshCategoryCombo() {
        List<String> categories = new ArrayList<String>();
        for (FoodItem item : service.getMenuItems()) {
            if (!categories.contains(item.getCategory())) {
                categories.add(item.getCategory());
            }
        }
        refreshOneCategoryCombo(categoryCombo, categories);
        refreshOneCategoryCombo(orderCategoryCombo, categories);
    }

    private void refreshOneCategoryCombo(JComboBox<String> combo,
                                         List<String> categories) {
        if (combo == null) {
            return;
        }
        String selected = (String) combo.getSelectedItem();
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<String>();
        model.addElement("All Categories");
        for (String category : categories) {
            model.addElement(category);
        }
        combo.setModel(model);
        if (selected != null) {
            combo.setSelectedItem(selected);
        }
    }

    private void refreshMenuTable() {
        if (menuModel == null) {
            return;
        }
        String keyword = menuSearchField == null ? ""
                : menuSearchField.getText().trim().toLowerCase(Locale.ROOT);
        String category = categoryCombo == null ? "All Categories"
                : (String) categoryCombo.getSelectedItem();

        menuModel.setRowCount(0);
        for (FoodItem item : service.getMenuItems()) {
            boolean matchesKeyword = keyword.isEmpty()
                    || String.valueOf(item.getItemID()).contains(keyword)
                    || item.getItemName().toLowerCase(Locale.ROOT).contains(keyword)
                    || item.getCategory().toLowerCase(Locale.ROOT).contains(keyword);
            boolean matchesCategory = category == null
                    || category.equals("All Categories")
                    || category.equals(item.getCategory());
            if (matchesKeyword && matchesCategory) {
                menuModel.addRow(new Object[]{
                        item.getItemID(),
                        item.getItemName(),
                        item.getCategory(),
                        money(item.getPrice()),
                        item.isAvailable() ? "Available" : "Unavailable"
                });
            }
        }
        if (menuCountLabel != null) {
            menuCountLabel.setText(menuModel.getRowCount() + " of "
                    + service.getMenuItemCount()
                    + " items - Prices in Pakistani Rupees (PKR)");
        }
    }

    private void refreshCustomerTable() {
        if (customerModel == null) {
            return;
        }
        String keyword = customerSearchField == null ? ""
                : customerSearchField.getText().trim().toLowerCase(Locale.ROOT);
        customerModel.setRowCount(0);
        for (Customer customer : service.getCustomers()) {
            boolean matches = keyword.isEmpty()
                    || String.valueOf(customer.getCustomerID()).contains(keyword)
                    || customer.getCustomerName().toLowerCase(Locale.ROOT).contains(keyword)
                    || customer.getContactNumber().toLowerCase(Locale.ROOT).contains(keyword);
            if (matches) {
                customerModel.addRow(new Object[]{
                        customer.getCustomerID(),
                        customer.getCustomerName(),
                        customer.getContactNumber()
                });
            }
        }
    }

    private void refreshCustomerDetails() {
        if (customerDetailsLabel == null || customerOrdersModel == null) {
            return;
        }
        customerOrdersModel.setRowCount(0);
        int row = customerTable == null ? -1 : customerTable.getSelectedRow();
        if (row < 0) {
            customerDetailsLabel.setText("Select a customer to view details.");
            return;
        }
        int customerID = (Integer) customerModel.getValueAt(row, 0);
        Customer customer = service.findCustomer(customerID);
        if (customer == null) {
            customerDetailsLabel.setText("Customer not found.");
            return;
        }
        int orderCount = 0;
        int pendingCount = 0;
        double completedSpent = 0.0;
        for (Order order : service.getAllOrders()) {
            if (order.getCustomer().getCustomerID() == customerID) {
                orderCount++;
                if ("Pending".equals(order.getOrderStatus())) {
                    pendingCount++;
                }
                if ("Completed".equals(order.getOrderStatus())) {
                    completedSpent += order.getTotalAmount();
                }
                customerOrdersModel.addRow(new Object[]{
                        order.getOrderID(), order.getOrderStatus(),
                        order.getOrderedItemCount(), money(order.getTotalAmount())
                });
            }
        }
        customerDetailsLabel.setText("<html><b>" + customer.getCustomerName()
                + "</b> (ID " + customer.getCustomerID() + ")<br>"
                + customer.getContactNumber() + "<br>Orders: " + orderCount
                + " | Pending: " + pendingCount + " | Completed spent: "
                + money(completedSpent) + "</html>");
    }

    private void refreshOrderCustomers() {
        CustomerChoice selected = (CustomerChoice) orderCustomerCombo.getSelectedItem();
        Integer selectedID = selected == null ? null
                : selected.customer.getCustomerID();
        DefaultComboBoxModel<CustomerChoice> model =
                new DefaultComboBoxModel<CustomerChoice>();
        for (Customer customer : service.getCustomers()) {
            model.addElement(new CustomerChoice(customer));
        }
        orderCustomerCombo.setModel(model);
        if (selectedID != null) {
            for (int i = 0; i < model.getSize(); i++) {
                if (model.getElementAt(i).customer.getCustomerID() == selectedID) {
                    orderCustomerCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void refreshOrderMenuTable() {
        if (orderMenuModel == null) {
            return;
        }
        String keyword = orderMenuSearchField == null ? ""
                : orderMenuSearchField.getText().trim().toLowerCase(Locale.ROOT);
        String category = orderCategoryCombo == null ? "All Categories"
                : (String) orderCategoryCombo.getSelectedItem();
        orderMenuModel.setRowCount(0);
        for (FoodItem item : service.getMenuItems()) {
            boolean matches = keyword.isEmpty()
                    || String.valueOf(item.getItemID()).contains(keyword)
                    || item.getItemName().toLowerCase(Locale.ROOT).contains(keyword)
                    || item.getCategory().toLowerCase(Locale.ROOT).contains(keyword);
            boolean matchesCategory = category == null
                    || category.equals("All Categories")
                    || category.equals(item.getCategory());
            if (item.isAvailable() && matches && matchesCategory) {
                orderMenuModel.addRow(new Object[]{
                        item.getItemID(),
                        item.getItemName(),
                        item.getCategory(),
                        money(item.getPrice())
                });
            }
        }
        if (orderMenuCountLabel != null) {
            orderMenuCountLabel.setText(orderMenuModel.getRowCount()
                    + " available items - Prices in PKR");
        }
    }

    private void refreshCartTable() {
        cartModel.setRowCount(0);
        double total = 0.0;
        for (OrderedItem item : cartItems) {
            cartModel.addRow(new Object[]{
                    item.getItem().getItemName(),
                    item.getQuantity(),
                    money(item.getItem().getPrice()),
                    money(item.subtotal())
            });
            total += item.subtotal();
        }
        cartTotalLabel.setText(money(total));
    }

    private void refreshOrdersTable() {
        if (ordersModel == null) {
            return;
        }
        String filter = orderFilterCombo == null ? "Pending"
                : (String) orderFilterCombo.getSelectedItem();
        ordersModel.setRowCount(0);

        Order[] orders = "Pending".equals(filter)
                ? service.getPendingOrders() : service.getAllOrders();
        for (Order order : orders) {
            boolean matches = "All Orders".equals(filter)
                    || order.getOrderStatus().equals(filter);
            if (matches) {
                ordersModel.addRow(new Object[]{
                        order.getOrderID(),
                        order.getCustomer().getCustomerName(),
                        order.getCustomer().getContactNumber(),
                        order.getOrderedItemCount(),
                        order.getOrderStatus(),
                        money(order.getTotalAmount())
                });
            }
        }
    }

    private void refreshOrderDetails() {
        if (orderDetailsArea == null) {
            return;
        }
        int row = ordersTable == null ? -1 : ordersTable.getSelectedRow();
        if (row < 0) {
            orderDetailsArea.setText("Select an order to view its complete bill.");
            return;
        }
        int orderID = (Integer) ordersModel.getValueAt(row, 0);
        Order order = service.findOrder(orderID);
        orderDetailsArea.setText(order == null
                ? "Order not found." : service.billText(order));
        orderDetailsArea.setCaretPosition(0);
    }

    private void refreshSalesPage() {
        GuiTheme.setStatValue(reportSalesCard, money(service.getSalesTotal()));
        GuiTheme.setStatValue(reportCompletedCard,
                String.valueOf(service.getCompletedOrderCount()));
        GuiTheme.setStatValue(reportPendingCard,
                String.valueOf(service.getPendingOrderCount()));
        GuiTheme.setStatValue(reportAverageCard,
                money(service.getAverageCompletedOrder()));
        bestSellerLabel.setText("Best-selling item: " + service.getBestSellerText());
        pendingValueLabel.setText("Pending order value: "
                + money(service.getPendingOrderValue()));
        cancelledOrdersLabel.setText("Cancelled orders: "
                + service.getCancelledOrderCount());

        completedOrdersModel.setRowCount(0);
        for (Order order : service.getAllOrders()) {
            if ("Completed".equals(order.getOrderStatus())) {
                completedOrdersModel.addRow(new Object[]{
                        order.getOrderID(),
                        order.getCustomer().getCustomerName(),
                        order.getOrderedItemCount(),
                        money(order.getTotalAmount())
                });
            }
        }
        categorySalesModel.setRowCount(0);
        List<String> categories = new ArrayList<String>();
        List<Integer> quantities = new ArrayList<Integer>();
        List<Double> revenues = new ArrayList<Double>();
        for (Order order : service.getAllOrders()) {
            if (!"Completed".equals(order.getOrderStatus())) {
                continue;
            }
            for (int i = 0; i < order.getOrderedItemCount(); i++) {
                OrderedItem orderedItem = order.getOrderedItem(i);
                String category = orderedItem.getItem().getCategory();
                int index = categories.indexOf(category);
                if (index < 0) {
                    categories.add(category);
                    quantities.add(0);
                    revenues.add(0.0);
                    index = categories.size() - 1;
                }
                quantities.set(index, quantities.get(index) + orderedItem.getQuantity());
                revenues.set(index, revenues.get(index) + orderedItem.subtotal());
            }
        }
        if (categories.isEmpty()) {
            categorySalesModel.addRow(new Object[]{
                    "No completed sales yet", 0, money(0.0)
            });
        } else {
            for (int i = 0; i < categories.size(); i++) {
                categorySalesModel.addRow(new Object[]{
                        categories.get(i), quantities.get(i), money(revenues.get(i))
                });
            }
        }
    }

    private void refreshActivity() {
        activityModel.clear();
        Action[] actions = service.getRecentActions();
        if (actions.length == 0) {
            activityModel.addElement("No recent actions");
        } else {
            for (int i = 0; i < actions.length; i++) {
                activityModel.addElement((i + 1) + ". "
                        + actions[i].getDescription());
            }
        }
        undoButton.setEnabled(actions.length > 0);
    }

    private String money(double amount) {
        if (Math.abs(amount - Math.round(amount)) < 0.005) {
            return String.format(Locale.US, "PKR %,.0f", amount);
        }
        return String.format(Locale.US, "PKR %,.2f", amount);
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    private void showError(Exception exception) {
        JOptionPane.showMessageDialog(this, exception.getMessage(),
                "Please check", JOptionPane.WARNING_MESSAGE);
        setStatus(exception.getMessage());
    }

    private void showSuccess(String message) {
        setStatus(message);
        JOptionPane.showMessageDialog(this, message,
                "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private Integer selectedMenuItemID() {
        int row = menuTable.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return (Integer) menuModel.getValueAt(row, 0);
    }

    private void editSelectedMenuItem() {
        Integer itemID = selectedMenuItemID();
        if (itemID == null) {
            JOptionPane.showMessageDialog(this, "Please select a menu item first.",
                    "No item selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        showFoodItemDialog(service.findFoodItem(itemID));
    }

    private void deleteSelectedMenuItem() {
        Integer itemID = selectedMenuItemID();
        if (itemID == null) {
            JOptionPane.showMessageDialog(this, "Please select a menu item first.",
                    "No item selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        FoodItem item = service.findFoodItem(itemID);
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete " + item.getItemName() + " from the menu?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.deleteFoodItem(itemID);
            refreshAll();
            setStatus("Deleted menu item " + item.getItemName());
        } catch (Exception exception) {
            showError(exception);
        }
    }

    private void sortMenu(boolean ascending) {
        service.sortMenu(ascending);
        refreshAll();
        setStatus(ascending ? "Menu sorted by price: low to high"
                : "Menu sorted by price: high to low");
    }

    private void addSelectedItemToCart() {
        int row = orderMenuTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a menu item first.",
                    "No item selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int itemID = (Integer) orderMenuModel.getValueAt(row, 0);
        FoodItem item = service.findFoodItem(itemID);
        int quantity = (Integer) quantitySpinner.getValue();

        for (OrderedItem cartItem : cartItems) {
            if (cartItem.getItem().getItemID() == itemID) {
                cartItem.increaseQuantity(quantity);
                refreshCartTable();
                setStatus("Updated cart quantity for " + item.getItemName());
                return;
            }
        }
        cartItems.add(new OrderedItem(item, quantity));
        refreshCartTable();
        setStatus("Added " + quantity + " x " + item.getItemName() + " to cart");
    }

    private void removeSelectedCartItem() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a cart item first.",
                    "No item selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        OrderedItem removed = cartItems.remove(row);
        refreshCartTable();
        setStatus("Removed " + removed.getItem().getItemName() + " from cart");
    }

    private void clearCart() {
        cartItems.clear();
        refreshCartTable();
        setStatus("Cart cleared");
    }

    private void placeOrder() {
        CustomerChoice selected = (CustomerChoice) orderCustomerCombo.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a customer.",
                    "Customer required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Order order = service.placeOrder(selected.customer,
                    cartItems.toArray(new OrderedItem[cartItems.size()]));
            cartItems.clear();
            refreshAll();
            setStatus("Order " + order.getOrderID() + " placed successfully");
            showBillDialog(order, "Order Placed Successfully");
            showPage("orders", "Orders",
                    "Process pending orders and generate bills");
        } catch (Exception exception) {
            showError(exception);
        }
    }

    private Integer selectedOrderID() {
        int row = ordersTable.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return (Integer) ordersModel.getValueAt(row, 0);
    }

    private void cancelSelectedOrder() {
        Integer orderID = selectedOrderID();
        if (orderID == null) {
            JOptionPane.showMessageDialog(this, "Please select an order first.",
                    "No order selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Cancel pending order " + orderID + "?",
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.cancelOrder(orderID);
            refreshAll();
            setStatus("Order " + orderID + " cancelled");
        } catch (Exception exception) {
            showError(exception);
        }
    }

    private void processNextOrder() {
        Order order = service.processNextOrder();
        if (order == null) {
            JOptionPane.showMessageDialog(this, "No pending orders.",
                    "No Pending Orders", JOptionPane.INFORMATION_MESSAGE);
            setStatus("No pending orders");
            return;
        }
        refreshAll();
        setStatus("Order " + order.getOrderID() + " processed successfully");
        showBillDialog(order, "Order Processed Successfully");
    }

    private void viewSelectedBill() {
        Integer orderID = selectedOrderID();
        if (orderID == null) {
            JOptionPane.showMessageDialog(this, "Please select an order first.",
                    "No order selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Order order = service.findOrder(orderID);
        if (order != null) {
            showBillDialog(order, "Customer Bill");
        }
    }

    private void undoLastAction() {
        try {
            String description = service.undoLastAction();
            if (description == null) {
                JOptionPane.showMessageDialog(this, "There is no action to undo.",
                        "Undo", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            refreshAll();
            setStatus("Undo successful: " + description);
        } catch (Exception exception) {
            showError(exception);
        }
    }

    private void loadDemoOrders() {
        try {
            Customer ahmed = service.findCustomer(1);
            Customer fatima = service.findCustomer(2);
            Customer ali = service.findCustomer(3);

            Order first = service.placeOrder(ahmed, new OrderedItem[]{
                    new OrderedItem(service.findFoodItem(401), 2),
                    new OrderedItem(service.findFoodItem(703), 1)
            });
            service.placeOrder(fatima, new OrderedItem[]{
                    new OrderedItem(service.findFoodItem(503), 1),
                    new OrderedItem(service.findFoodItem(801), 2)
            });
            service.placeOrder(ali, new OrderedItem[]{
                    new OrderedItem(service.findFoodItem(403), 1),
                    new OrderedItem(service.findFoodItem(705), 1)
            });
            service.processNextOrder();
            refreshAll();
            setStatus("Demo orders loaded. Order " + first.getOrderID()
                    + " completed; two orders are pending.");
        } catch (Exception exception) {
            showError(exception);
        }
    }

    private void showFoodItemDialog(final FoodItem existingItem) {
        final boolean editing = existingItem != null;
        final JDialog dialog = new JDialog(this,
                editing ? "Edit Menu Item" : "Add Menu Item", true);
        dialog.setSize(440, 470);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(GuiTheme.BACKGROUND);

        JPanel form = new JPanel(new GridLayout(0, 2, 12, 14));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(24, 24, 12, 24));

        final JTextField idField = GuiTheme.textField("Item ID");
        idField.setName("food-id");
        if (editing) {
            idField.setText(String.valueOf(existingItem.getItemID()));
            idField.setEditable(false);
        } else {
            idField.setText(String.valueOf(nextSuggestedItemID()));
        }

        final JTextField nameField = GuiTheme.textField("Item name");
        nameField.setName("food-name");
        if (editing) {
            nameField.setText(existingItem.getItemName());
        }

        final JComboBox<String> categoryField = new JComboBox<String>(
                new String[]{"Breakfast", "Desi Food", "BBQ", "Fast Food",
                        "Pizza and Pasta", "Snacks", "Tea and Coffee",
                        "Cold Drinks", "Desserts"});
        categoryField.setEditable(true);
        categoryField.setFont(GuiTheme.BODY_FONT);
        if (editing) {
            categoryField.setSelectedItem(existingItem.getCategory());
        }

        final JTextField priceField = GuiTheme.textField("Price in PKR");
        priceField.setName("food-price");
        if (editing) {
            priceField.setText(String.format(Locale.US, "%.2f",
                    existingItem.getPrice()));
        }

        final JComboBox<String> availableField = new JComboBox<String>(
                new String[]{"Available", "Unavailable"});
        availableField.setFont(GuiTheme.BODY_FONT);
        if (editing && !existingItem.isAvailable()) {
            availableField.setSelectedItem("Unavailable");
        }

        form.add(formLabel("Item ID"));
        form.add(idField);
        form.add(formLabel("Item Name"));
        form.add(nameField);
        form.add(formLabel("Category"));
        form.add(categoryField);
        form.add(formLabel("Price (PKR)"));
        form.add(priceField);
        form.add(formLabel("Status"));
        form.add(availableField);
        dialog.add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        buttons.setOpaque(false);
        JButton cancelButton = GuiTheme.secondaryButton("Cancel");
        cancelButton.addActionListener(event -> dialog.dispose());
        JButton saveButton = GuiTheme.primaryButton(editing ? "Save Changes" : "Add Item");
        saveButton.setName("save-food-item");
        saveButton.addActionListener(event -> {
            try {
                int itemID = Integer.parseInt(idField.getText().trim());
                String name = nameField.getText().trim();
                Object categoryObject = categoryField.getSelectedItem();
                String category = categoryObject == null ? ""
                        : categoryObject.toString().trim();
                double price = Double.parseDouble(priceField.getText().trim());
                boolean available = "Available".equals(
                        availableField.getSelectedItem());

                if (editing) {
                    service.updateFoodItem(itemID, name, category, price, available);
                    setStatus("Updated menu item " + name);
                } else {
                    service.addFoodItem(new FoodItem(
                            itemID, name, category, price, available));
                    setStatus("Added menu item " + name);
                }
                dialog.dispose();
                refreshAll();
            } catch (NumberFormatException exception) {
                JOptionPane.showMessageDialog(dialog,
                        "Item ID must be a whole number and price must be a valid number.",
                        "Invalid Input", JOptionPane.WARNING_MESSAGE);
            } catch (Exception exception) {
                JOptionPane.showMessageDialog(dialog, exception.getMessage(),
                        "Please check", JOptionPane.WARNING_MESSAGE);
            }
        });
        buttons.add(cancelButton);
        buttons.add(saveButton);
        dialog.add(buttons, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private int nextSuggestedItemID() {
        int maximum = 100;
        for (FoodItem item : service.getMenuItems()) {
            maximum = Math.max(maximum, item.getItemID());
        }
        return maximum + 1;
    }

    private JLabel formLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(GuiTheme.TEXT);
        return label;
    }

    private Customer showCustomerDialog() {
        final JDialog dialog = new JDialog(this, "Add Customer", true);
        dialog.setSize(440, 330);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(GuiTheme.BACKGROUND);

        JPanel form = new JPanel(new GridLayout(0, 2, 12, 14));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(24, 24, 12, 24));
        final JTextField nameField = GuiTheme.textField("Customer name");
        nameField.setName("customer-name");
        final JTextField contactField = GuiTheme.textField("Contact number");
        contactField.setName("customer-contact");
        form.add(formLabel("Customer Name"));
        form.add(nameField);
        form.add(formLabel("Contact Number"));
        form.add(contactField);
        dialog.add(form, BorderLayout.CENTER);

        final Customer[] createdCustomer = new Customer[1];
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        buttons.setOpaque(false);
        JButton cancelButton = GuiTheme.secondaryButton("Cancel");
        cancelButton.addActionListener(event -> dialog.dispose());
        JButton saveButton = GuiTheme.primaryButton("Add Customer");
        saveButton.setName("save-customer");
        saveButton.addActionListener(event -> {
            try {
                createdCustomer[0] = service.addCustomer(
                        nameField.getText(), contactField.getText());
                dialog.dispose();
                refreshAll();
                selectOrderCustomer(createdCustomer[0].getCustomerID());
                setStatus("Added customer " + createdCustomer[0].getCustomerName());
            } catch (Exception exception) {
                JOptionPane.showMessageDialog(dialog, exception.getMessage(),
                        "Please check", JOptionPane.WARNING_MESSAGE);
            }
        });
        buttons.add(cancelButton);
        buttons.add(saveButton);
        dialog.add(buttons, BorderLayout.SOUTH);
        dialog.setVisible(true);
        return createdCustomer[0];
    }

    private void selectOrderCustomer(int customerID) {
        for (int i = 0; i < orderCustomerCombo.getItemCount(); i++) {
            CustomerChoice choice = orderCustomerCombo.getItemAt(i);
            if (choice.customer.getCustomerID() == customerID) {
                orderCustomerCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void showBillDialog(Order order, String title) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(560, 560);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(0, 12));
        dialog.getContentPane().setBackground(GuiTheme.BACKGROUND);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(20, 20, 8, 20));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("SansSerif", Font.BOLD, 20));
        heading.setForeground(GuiTheme.TEXT);
        content.add(heading, BorderLayout.NORTH);

        JTextArea billArea = new JTextArea(service.billText(order));
        billArea.setName("bill-text");
        billArea.setEditable(false);
        billArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        billArea.setForeground(GuiTheme.TEXT);
        billArea.setBackground(Color.WHITE);
        billArea.setBorder(new EmptyBorder(16, 16, 16, 16));
        content.add(new JScrollPane(billArea), BorderLayout.CENTER);
        dialog.add(content, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        buttons.setOpaque(false);
        JButton printButton = GuiTheme.secondaryButton("Print Bill");
        printButton.addActionListener(event -> {
            try {
                billArea.print();
            } catch (Exception exception) {
                showError(exception);
            }
        });
        JButton closeButton = GuiTheme.primaryButton("Close");
        closeButton.addActionListener(event -> dialog.dispose());
        buttons.add(printButton);
        buttons.add(closeButton);
        dialog.add(buttons, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    public CafeService getService() {
        return service;
    }
}
