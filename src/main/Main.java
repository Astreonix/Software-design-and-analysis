package main;

import java.util.ServiceLoader;

import javax.swing.SwingUtilities;

import model.Customer;
import model.DeliveryStaff;
import model.FoodItem;
import model.Restaurant;
import model.RestaurantStaff;
import model.User;
import service.DefaultPaymentProcessor;
import service.OrderService;
import service.PaymentMethod;
import ui.FoodOrderingFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Restaurant[] restaurants = createRestaurants();
            Customer customer = new Customer(101, "Mehr Ali", "mehr@example.com",
                    "1234", "0300-0000000", "House 10, Lahore");
            RestaurantStaff staff = new RestaurantStaff(201, "Ali Raza", "staff@example.com",
                    "1234", "RS-1", "Manager");
            DeliveryStaff deliveryStaff = new DeliveryStaff(301, "Usman", "delivery@example.com",
                    "1234", "Bike", "Lahore");

            User[] users = {customer, staff, deliveryStaff};
            PaymentMethod[] paymentMethods = ServiceLoader.load(PaymentMethod.class)
                    .stream()
                    .map(ServiceLoader.Provider::get)
                    .toArray(PaymentMethod[]::new);
            OrderService orderService = new OrderService(
                    new DefaultPaymentProcessor(), restaurants);

            new FoodOrderingFrame(restaurants, customer, orderService, paymentMethods, users)
                    .setVisible(true);
        });
    }

    private static Restaurant[] createRestaurants() {
        Restaurant[] restaurants = new Restaurant[3];

        restaurants[0] = new Restaurant(1, "Pizza Point", "Main Boulevard");
        restaurants[0].getMenu().addItem(
                new FoodItem(11, "Chicken Pizza", "Large pizza", 1200.0, true));
        restaurants[0].getMenu().addItem(new FoodItem(12, "Garlic Bread", 350.0));

        restaurants[1] = new Restaurant(2, "Burger Hub", "Gulberg");
        restaurants[1].getMenu().addItem(
                new FoodItem(21, "Zinger Burger", "Spicy chicken burger", 550.0, true));
        restaurants[1].getMenu().addItem(new FoodItem(22, "Cold Drink", 180.0));

        restaurants[2] = new Restaurant(3, "Pasta Garden", "Model Town");
        restaurants[2].getMenu().addItem(
                new FoodItem(31, "Alfredo Pasta", "Creamy chicken pasta", 850.0, true));

        return restaurants;
    }
}
