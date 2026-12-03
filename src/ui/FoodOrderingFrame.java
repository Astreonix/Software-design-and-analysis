package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import model.CartItem;
import model.Customer;
import model.FoodItem;
import model.Order;
import model.Restaurant;
import model.User;
import service.OrderService;
import service.PaymentMethod;

public class FoodOrderingFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final Restaurant[] restaurants;
    private final Customer customer;
    private final OrderService orderService;
    private final User[] users;
    private final DefaultTableModel menuModel;
    private final DefaultTableModel cartModel;
    private final DefaultTableModel ordersModel;
    private final JTextField itemIdField;
    private final JTextField quantityField;
    private final JTextField primaryPaymentField;
    private final JTextField secondaryPaymentField;
    private final JTextField trackOrderIdField;
    private final JLabel primaryPaymentLabel;
    private final JLabel secondaryPaymentLabel;
    private final JLabel cartTotalLabel;
    private final JLabel trackingResultLabel;
    private final JComboBox<PaymentMethod> paymentMethodCombo;

    public FoodOrderingFrame(Restaurant[] restaurants, Customer customer,
                             OrderService orderService, PaymentMethod[] paymentMethods,
                             User[] users) {
        super("Food Ordering System");
        this.restaurants = restaurants;
        this.customer = customer;
        this.orderService = orderService;
        this.users = users.clone();
        this.menuModel = createTableModel("Item ID", "Food", "Restaurant", "Price (Rs.)");
        this.cartModel = createTableModel("Item ID", "Food", "Quantity", "Subtotal (Rs.)");
        this.ordersModel = createTableModel("Order ID", "Status", "Total (Rs.)", "Delivery address");
        this.itemIdField = new JTextField(7);
        this.quantityField = new JTextField("1", 5);
        this.primaryPaymentField = new JTextField(18);
        this.secondaryPaymentField = new JTextField(18);
        this.trackOrderIdField = new JTextField(8);
        this.primaryPaymentLabel = new JLabel();
        this.secondaryPaymentLabel = new JLabel();
        this.cartTotalLabel = new JLabel("Total: Rs. 0.00");
        this.trackingResultLabel = new JLabel("Enter an order ID to view its status.");
        this.paymentMethodCombo = new JComboBox<>(paymentMethods);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setContentPane(createTabs());
        updatePaymentFields();
        refreshMenu();
        refreshCart();
        refreshOrders();
    }

    private JTabbedPane createTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Browse menu", createMenuPanel());
        tabs.addTab("Cart & checkout", createCheckoutPanel());
        tabs.addTab("Orders & tracking", createOrdersPanel());
        return tabs;
    }

    private JPanel createMenuPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.add(new JLabel("Restaurants and available menu items | "
                + users[0].viewDashboard()), BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(menuModel)), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(new JLabel("Item ID:"));
        actions.add(itemIdField);
        actions.add(new JLabel("Quantity:"));
        actions.add(quantityField);
        JButton addButton = new JButton("Add to cart");
        addButton.addActionListener(event -> addSelectedItem());
        actions.add(addButton);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createCheckoutPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.add(new JLabel("Review your cart and choose a payment method"), BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(cartModel)), BorderLayout.CENTER);

        JPanel checkout = new JPanel(new GridLayout(0, 1, 5, 5));
        JPanel totalRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        totalRow.add(cartTotalLabel);
        checkout.add(totalRow);

        JPanel paymentRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        paymentRow.add(new JLabel("Payment method:"));
        paymentRow.add(paymentMethodCombo);
        checkout.add(paymentRow);

        JPanel primaryRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        primaryRow.add(primaryPaymentLabel);
        primaryRow.add(primaryPaymentField);
        checkout.add(primaryRow);

        JPanel secondaryRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        secondaryRow.add(secondaryPaymentLabel);
        secondaryRow.add(secondaryPaymentField);
        checkout.add(secondaryRow);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton placeOrderButton = new JButton("Place order");
        placeOrderButton.addActionListener(event -> placeOrder());
        JButton clearCartButton = new JButton("Clear cart");
        clearCartButton.addActionListener(event -> {
            customer.getCart().clear();
            refreshCart();
        });
        buttons.add(placeOrderButton);
        buttons.add(clearCartButton);
        checkout.add(buttons);

        paymentMethodCombo.addActionListener(event -> updatePaymentFields());
        panel.add(checkout, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.add(new JLabel("Your placed orders"), BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(ordersModel)), BorderLayout.CENTER);

        JPanel tracking = new JPanel(new GridLayout(0, 1, 5, 5));
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchRow.add(new JLabel("Order ID:"));
        searchRow.add(trackOrderIdField);
        JButton trackButton = new JButton("Track order");
        trackButton.addActionListener(event -> trackOrder());
        searchRow.add(trackButton);
        tracking.add(searchRow);
        tracking.add(trackingResultLabel);
        panel.add(tracking, BorderLayout.SOUTH);
        return panel;
    }

    private void addSelectedItem() {
        try {
            int itemId = Integer.parseInt(itemIdField.getText().trim());
            int quantity = Integer.parseInt(quantityField.getText().trim());
            double total = orderService.addToCart(customer, itemId, quantity);
            refreshCart();
            cartTotalLabel.setText(String.format("Total: Rs. %.2f", total));
            JOptionPane.showMessageDialog(this, "Item added to your cart.");
        } catch (NumberFormatException exception) {
            showError("Item ID and quantity must be whole numbers.");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void placeOrder() {
        PaymentMethod method = (PaymentMethod) paymentMethodCombo.getSelectedItem();
        if (method == null) {
            showError("Choose a payment method.");
            return;
        }

        try {
            Order order = orderService.placeOrder(customer, method,
                    primaryPaymentField.getText().trim(), secondaryPaymentField.getText().trim());
            refreshCart();
            refreshOrders();
            trackingResultLabel.setText(order.trackStatus());
            primaryPaymentField.setText("");
            secondaryPaymentField.setText("");
            JOptionPane.showMessageDialog(this, "Order placed successfully.\n" + order.getDetails());
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void trackOrder() {
        try {
            int orderId = Integer.parseInt(trackOrderIdField.getText().trim());
            Order order = orderService.findOrder(orderId);
            if (order == null) {
                showError("No order was found with that ID.");
                return;
            }
            trackingResultLabel.setText(order.trackStatus());
        } catch (NumberFormatException exception) {
            showError("Order ID must be a whole number.");
        }
    }

    private void updatePaymentFields() {
        PaymentMethod method = (PaymentMethod) paymentMethodCombo.getSelectedItem();
        if (method == null) {
            return;
        }
        boolean hasPrimaryInput = !method.getPrimaryInputLabel().isEmpty();
        boolean hasSecondaryInput = !method.getSecondaryInputLabel().isEmpty();
        primaryPaymentLabel.setText(method.getPrimaryInputLabel());
        secondaryPaymentLabel.setText(method.getSecondaryInputLabel());
        primaryPaymentLabel.setVisible(hasPrimaryInput);
        primaryPaymentField.setVisible(hasPrimaryInput);
        secondaryPaymentLabel.setVisible(hasSecondaryInput);
        secondaryPaymentField.setVisible(hasSecondaryInput);
        primaryPaymentField.setText("");
        secondaryPaymentField.setText("");
        revalidate();
        repaint();
    }

    private void refreshMenu() {
        menuModel.setRowCount(0);
        for (Restaurant restaurant : restaurants) {
            if (restaurant != null && restaurant.isOpen()) {
                for (FoodItem item : restaurant.getMenu().getAvailableItems()) {
                    menuModel.addRow(new Object[] {
                        item.getItemId(), item.getName(), restaurant.getName(),
                        String.format("%.2f", item.getPrice())
                    });
                }
            }
        }
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        for (CartItem item : customer.getCart().getItems()) {
            cartModel.addRow(new Object[] {
                item.getFoodItem().getItemId(), item.getFoodItem().getName(),
                item.getQuantity(), String.format("%.2f", item.getSubtotal())
            });
        }
        cartTotalLabel.setText(String.format(
                "Total: Rs. %.2f", customer.getCart().getTotalAmount()));
    }

    private void refreshOrders() {
        ordersModel.setRowCount(0);
        for (Order order : orderService.getOrders()) {
            ordersModel.addRow(new Object[] {
                order.getOrderId(), order.getStatus(),
                String.format("%.2f", order.getTotalAmount()), order.getDeliveryAddress()
            });
        }
    }

    private static DefaultTableModel createTableModel(String... columnNames) {
        return new DefaultTableModel(columnNames, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Please check your input",
                JOptionPane.ERROR_MESSAGE);
    }
}
