package service;

import model.Customer;
import model.FoodItem;
import model.Order;
import model.Payment;
import model.Restaurant;

public class OrderService {
    private final PaymentProcessor paymentProcessor;
    private final Restaurant[] restaurants;
    private final Order[] orders;
    private int orderCount;
    private int nextPaymentId;

    public OrderService(PaymentProcessor paymentProcessor, Restaurant[] restaurants) {
        if (paymentProcessor == null || restaurants == null) {
            throw new IllegalArgumentException("Payment processor and restaurants are required.");
        }
        // Constructor injection keeps order workflows independent of processor implementations.
        this.paymentProcessor = paymentProcessor;
        this.restaurants = restaurants.clone();
        this.orders = new Order[50];
        this.orderCount = 0;
        this.nextPaymentId = 1000;
    }

    public double addToCart(Customer customer, int itemId, int quantity) {
        if (customer == null || quantity <= 0) {
            throw new IllegalArgumentException("Choose a customer and a quantity greater than zero.");
        }

        FoodItem selected = null;
        for (Restaurant restaurant : restaurants) {
            if (restaurant != null) {
                FoodItem candidate = restaurant.getMenu().findItem(itemId);
                if (candidate != null) {
                    selected = candidate;
                    break;
                }
            }
        }

        if (selected == null || !selected.checkAvailability()) {
            throw new IllegalArgumentException("That food item is not available.");
        }

        int previousItemCount = customer.getCart().getItems().length;
        customer.getCart().addItem(selected, quantity);
        if (customer.getCart().getItems().length == previousItemCount) {
            throw new IllegalArgumentException("The cart is full; remove an item before adding another.");
        }
        return customer.getCart().getTotalAmount();
    }

    public Order placeOrder(Customer customer, PaymentMethod method,
                            String primaryInput, String secondaryInput) {
        if (customer == null || method == null || customer.getCart().isEmpty()) {
            throw new IllegalArgumentException("Add an item to the cart before checking out.");
        }
        if (orderCount >= orders.length || !customer.canRecordOrder()) {
            throw new IllegalArgumentException("The order list is full.");
        }
        if (!method.isInputValid(primaryInput, secondaryInput)) {
            throw new IllegalArgumentException("Enter valid " + method.getName() + " details.");
        }

        double amount = customer.getCart().getTotalAmount();
        Payment payment = method.createPayment(++nextPaymentId, primaryInput, secondaryInput);
        if (!paymentProcessor.process(payment, amount)) {
            throw new IllegalArgumentException("Payment could not be processed. Check the payment details.");
        }

        Order order = new Order(orderCount + 1, amount, customer.getDeliveryAddress());
        order.updateStatus("Preparing");
        if (!customer.recordOrder(order)) {
            throw new IllegalStateException("The customer order history could not be updated.");
        }
        orders[orderCount++] = order;
        customer.getCart().clear();
        return order;
    }

    public Order[] getOrders() {
        Order[] result = new Order[orderCount];
        System.arraycopy(orders, 0, result, 0, orderCount);
        return result;
    }

    public Order findOrder(int orderId) {
        for (int i = 0; i < orderCount; i++) {
            if (orders[i].getOrderId() == orderId) {
                return orders[i];
            }
        }
        return null;
    }
}
