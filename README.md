# Food Ordering System

**Software Design & Analysis — Assignment 5**

| Detail | Value |
|---|---|
| Student | Mehr Ali |
| Registration number | 24P-0500 |
| Program / section | BS (CS), 9A |
| Semester | Fall 2026 |
| Project | Food Ordering System |
| GitHub repository | [Astreonix/Software-design-and-analysis](https://github.com/Astreonix/Software-design-and-analysis) |
| Demo video | **Pending:** record and upload the required 1–2 minute video, then add a shareable link here and to page 1 of the report. |

This is the continuation of the Food Ordering System from Assignments 1–4. Assignment 5 replaces the console menu with a Java Swing GUI and refactors the order/payment workflow around SOLID principles.

## Project overview

Customers can:

- Browse restaurants, menus, prices, and item availability.
- Add food items and quantities to a cart and review the total.
- Place an order using card, wallet, cash on delivery, or bank transfer.
- View placed orders and track their status by order ID.

The application starts with **3 restaurants and 5 menu items**. Data is kept in memory for the demo. Invalid numbers, unavailable food items, missing/invalid payment details, and unknown order IDs are handled with clear messages instead of crashing.

## GUI screens and operations

The main window has three tabs. Buttons use Swing action listeners; the UI gathers input and displays results, while `service.OrderService` performs cart and order operations.

### 1. Browse menu

View restaurant menu items, enter an item ID and quantity, and add an available item to the cart.

![Browse menu tab: restaurants, foods, prices, and add-to-cart inputs](screenshots/browse-menu.png)

### 2. Cart and checkout

Review cart items and the total, select a payment method, enter the required details, and place or clear the cart.

![Cart and checkout tab](screenshots/usecase-1-cart-checkout.png)

### 3. Orders and tracking

View placed orders in a table and search for an order by ID.

![Orders and tracking tab](screenshots/usecase-2-orders.png)

### Working GUI use cases

**Use case 1 — Browse and add an item to cart**

1. Browse the menu and choose item ID `11`.
2. Enter a quantity and select **Add to cart**.
3. Confirm the success message and review the cart subtotal.

![Use case 1: item added confirmation](screenshots/usecase-1-item-added.png)

![Use case 1: item shown in checkout cart](screenshots/usecase-1-cart-checkout.png)

**Use case 2 — Place an order and track it**

1. Choose **Cash on delivery** on the checkout tab and select **Place order**.
2. Review the confirmation, including the order ID and status.
3. Open **Orders & tracking**, enter the ID, and select **Track order**.

![Use case 2: order confirmation](screenshots/usecase-2-order-confirmation.png)

![Use case 2: order tracking result](screenshots/usecase-2-tracking.png)

**Input validation:** submitting an empty item ID displays an error dialog.

![GUI validation error for an empty item ID](screenshots/validation-error.png)

## UML and architecture diagrams

### Use-case diagram

The original Assignment 4 use-case diagram is retained as a project artifact. It shows customer browsing/cart/order/tracking and staff order processing.

![Food Ordering System use-case diagram](diagrams/use-case-diagram.svg)

### Place-order activity diagram

![Place-order activity diagram](diagrams/place-order-activity.svg)

### Updated Assignment 5 class and package diagram

This final-design diagram includes the retained model, the Swing UI and service packages, the injected payment processor, the provider interface, and `BankTransferPayment`.

![Assignment 5 updated class and package diagram](diagrams/class-diagram-assignment5.png)

### Component and dependency flow

```mermaid
flowchart LR
    Main[main.Main] -->|creates sample data and wires dependencies| UI[ui.FoodOrderingFrame]
    UI -->|collects input and displays results| Service[service.OrderService]
    Service -->|constructor-injected interface| Processor[PaymentProcessor]
    Processor -. implemented by .-> Default[DefaultPaymentProcessor]
    Default -->|polymorphic process| Payment[model.Payment]
    Payment <|-- Card[CardPayment]
    Payment <|-- Wallet[WalletPayment]
    Payment <|-- COD[CashOnDeliveryPayment]
    Payment <|-- Bank[BankTransferPayment]
    Main -->|ServiceLoader discovers| ProviderFile[META-INF/services/service.PaymentMethod]
    ProviderFile --> Methods[PaymentMethod providers]
    Service --> Model[Customer, Cart, Restaurant, Menu, FoodItem, Order]
```

## SOLID refactoring

The applied principles are **SRP, OCP, and DIP**. LSP and ISP were reviewed and are not claimed as refactorings because no specific violation requiring a code change was identified.

| Principle | Applied | Classes/files | Assignment 4 problem | Change / reason |
|---|---|---|---|---|
| Single Responsibility (SRP) | Yes | `Main`, `Customer`, `OrderService`, `FoodOrderingFrame` | `Main` mixed console interaction with use-case orchestration. `Customer.placeOrder(Payment)` processed payment, created/stored the order, and cleared the cart. | `FoodOrderingFrame` handles Swing input/display, `OrderService` owns cart and checkout workflows, and `Customer.recordOrder` stores order history. |
| Open/Closed (OCP) | Yes | `PaymentMethod` providers, `BankTransferPayment`, `src/META-INF/services/service.PaymentMethod` | `Main` selected Card, Wallet, or COD with a `paymentChoice` if/else chain. Adding another payment required extending that branch. | `ServiceLoader` discovers payment providers. `BankTransferPayment` extends `Payment`; its provider is declared in the service metadata. The order workflow and existing payment classes need no payment-type branch. |
| Liskov Substitution (LSP) | No | `User` and `Payment` hierarchies reviewed | No specific child class was identified as breaking its parent contract. | No artificial behavior change was made; existing children are used through their abstract parent contracts. |
| Interface Segregation (ISP) | No | `Trackable` reviewed | `Trackable` is already small (`trackStatus`, `markRead`); both `Customer` and `Order` implement both methods. No unused operation was identified. | Splitting it would not fix a demonstrated client burden, so it remains focused and unchanged. |
| Dependency Inversion (DIP) | Yes | `OrderService`, `PaymentProcessor`, `DefaultPaymentProcessor`, `Main` | Assignment 4 had no injectable payment-processing dependency in order orchestration; checkout was delegated to `Customer`. | `OrderService` receives the `PaymentProcessor` abstraction through its constructor. `Main` supplies `DefaultPaymentProcessor` at the composition root. |

### SRP evidence

Before, `Customer.placeOrder` performed multiple checkout responsibilities. After, the UI delegates business work to `OrderService`, and `Customer.recordOrder` stores an order.

![SRP before-and-after code evidence](screenshots/solid-srp-before-after.png)

### OCP evidence

The old payment selection branch is shown beside the new `BankTransferPayment` implementation. `Main` loads providers with `ServiceLoader`; the registration file is data/configuration, not an added payment-type branch.

![OCP before-and-after code evidence](screenshots/solid-ocp-before-after.png)

### DIP evidence

`OrderService` receives `PaymentProcessor` through its constructor and calls the interface. `Main` chooses the default implementation.

```java
OrderService orderService = new OrderService(
        new DefaultPaymentProcessor(), restaurants);
```

![DIP before-and-after code evidence](screenshots/solid-dip-before-after.png)

## Code structure

### Packages and classes

| Package | Classes | Responsibility |
|---|---|---|
| `main` | `Main` | Seeds sample data, loads payment providers, wires dependencies, starts the GUI. |
| `model` | `User`, `Customer`, `RestaurantStaff`, `DeliveryStaff` | User roles and customer order history. |
| `model` | `Restaurant`, `Menu`, `FoodItem`, `Cart`, `CartItem` | Restaurant/menu data and cart composition. |
| `model` | `Order`, `Delivery`, `Notification`, `Trackable` | Order/delivery state, notifications, and tracking contract. |
| `model` | `Payment`, `CardPayment`, `WalletPayment`, `CashOnDeliveryPayment`, `BankTransferPayment` | Abstract payment behavior and concrete payment types. |
| `service` | `OrderService`, `PaymentProcessor`, `DefaultPaymentProcessor` | Cart and order workflows; injectable payment processing. |
| `service` | `PaymentMethod`, `CardPaymentMethod`, `WalletPaymentMethod`, `CashOnDeliveryPaymentMethod`, `BankTransferPaymentMethod` | Payment input validation and creation of polymorphic payment objects. |
| `ui` | `FoodOrderingFrame` | Three Swing tabs, input collection, tables, dialogs, and calls to services. |

The project also retains the Assignment 4 requirements and examples: constructors (including overloaded constructors), encapsulated model state and accessors, composition, arrays, inheritance with `super`, abstract classes, interfaces, overriding, overloading, and runtime polymorphism. `Main` creates multiple `User` subtypes; payment processing uses `Payment` references and overridden `process` methods.

## Run the GUI

Requires **JDK 17 or later**. From the repository root in Windows PowerShell:

```powershell
javac -Xlint:all -d bin (Get-ChildItem -Recurse -Filter *.java -Path src | ForEach-Object { $_.FullName })
Copy-Item -Recurse -Force src\META-INF bin\META-INF
java -cp bin main.Main
```

The copy step is required so Java's `ServiceLoader` can read `src\META-INF\services\service.PaymentMethod` at runtime. In Eclipse, `src` should be a source folder so that this service resource is copied to the output folder.

## Design changes from Assignments 3 and 4

1. Replaced the console menu and `Scanner` flow with a Swing `JFrame` and three tabs.
2. Added `service` and `ui` packages to separate use-case operations from UI interaction.
3. Moved checkout coordination from console `Main` and `Customer.placeOrder` into `OrderService`; `Customer` now exposes order-history recording.
4. Added the `PaymentProcessor` abstraction and constructor injection.
5. Replaced the payment-choice conditional with `PaymentMethod` implementations and JDK `ServiceLoader` discovery.
6. Added `BankTransferPayment` as a new payment subtype and added a provider declaration.
7. Added a third sample restaurant; the app now starts with three restaurants and five food items.
8. Retained the original user, restaurant, menu, cart, payment, order, and tracking concepts.

## Verification performed

- Compiled all Java sources with `javac -Xlint:all` without warnings.
- Verified `ServiceLoader` discovers all four payment-method providers, including Bank transfer.
- Exercised cart validation, payment failure handling, cash-on-delivery order creation, order tracking, and the added bank-transfer implementation.
- Captured GUI evidence for all three tabs, two end-to-end customer use cases, and an input-validation error.



**Reflection:** Applying SRP keeps Swing input/display separate from the checkout workflow: `FoodOrderingFrame` delegates to `OrderService`. Constructor injection allows the payment processor to be replaced for testing or a future gateway without changing order coordination. Bank transfer demonstrates payment extension through `Payment` and `ServiceLoader` rather than another payment-type conditional. Reviewing LSP and ISP also helped avoid unnecessary changes where no concrete problem was found. These boundaries make related changes more local and the order flow easier to test.



