import java.time.LocalDateTime;
import java.util.*;

// ------------------- MAIN CLASS -------------------
public class ECommerceSystemDemo {
    public static void main(String[] args) {
        // Create products
        Product laptop = Product.createElectronics("Laptop", 1500.0, 2.5, Map.of("CPU", "i7", "RAM", "16GB"), new String[]{"Touchscreen", "Backlit Keyboard"});
        Product tshirt = Product.createClothing("T-Shirt", 25.0, 0.2, Map.of("Material", "Cotton"), new String[]{"Red", "XL"});

        // Create customer
        Customer customer = new Customer("john@example.com", "John Doe", "1234567890", "EN");

        // Create shopping cart
        ShoppingCart cart = new ShoppingCart(customer.getCustomerId());
        cart.addItem(laptop, 1);
        cart.addItem(tshirt, 3);

        System.out.println(cart.getCartSummary());

        // Create order
        Order order = new Order(cart);
        ECommerceSystem.processOrder(order, customer);
    }
}

// ------------------- PRODUCT (Immutable) -------------------
final class Product {
    private final String productId;
    private final String name;
    private final String category;
    private final String manufacturer;
    private final double basePrice;
    private final double weight;
    private final String[] features;
    private final Map<String, String> specifications;

    // Private constructor
    private Product(String name, String category, double basePrice, double weight, Map<String, String> specifications, String[] features) {
        this.productId = UUID.randomUUID().toString();
        this.name = name;
        this.category = category;
        this.manufacturer = "Default Manufacturer";
        this.basePrice = basePrice;
        this.weight = weight;
        this.specifications = new HashMap<>(specifications);
        this.features = features.clone();
    }

    // Factory methods
    public static Product createElectronics(String name, double price, double weight, Map<String, String> specs, String[] features) {
        return new Product(name, "Electronics", price, weight, specs, features);
    }

    public static Product createClothing(String name, double price, double weight, Map<String, String> specs, String[] features) {
        return new Product(name, "Clothing", price, weight, specs, features);
    }

    public static Product createBooks(String name, double price, double weight, Map<String, String> specs, String[] features) {
        return new Product(name, "Books", price, weight, specs, features);
    }

    // Getters
    public String getProductId() { return productId; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getManufacturer() { return manufacturer; }
    public double getBasePrice() { return basePrice; }
    public double getWeight() { return weight; }
    public String[] getFeatures() { return features.clone(); }
    public Map<String, String> getSpecifications() { return new HashMap<>(specifications); }

    // Final method to calculate tax
    public final double calculateTax(String region) {
        double rate = 0.1; // 10% default tax
        return basePrice * rate;
    }

    @Override
    public String toString() {
        return "Product{" + name + ", Category=" + category + ", Price=" + basePrice + '}';
    }
}

// ------------------- CUSTOMER CLASS -------------------
class Customer {
    private final String customerId;
    private final String email;
    private String name;
    private String phoneNumber;
    private String preferredLanguage;
    private final String accountCreationDate;

    static int counter = 1000;

    // Guest checkout
    public Customer(String email) {
        this.customerId = "CUST" + (++counter);
        this.email = email;
        this.accountCreationDate = LocalDateTime.now().toString();
    }

    // Registered customer
    public Customer(String email, String name, String phoneNumber, String preferredLanguage) {
        this.customerId = "CUST" + (++counter);
        this.email = email;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.preferredLanguage = preferredLanguage;
        this.accountCreationDate = LocalDateTime.now().toString();
    }

    // Getters and setters
    public String getCustomerId() { return customerId; }
    public String getEmail() { return email; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getPreferredLanguage() { return preferredLanguage; }
    public void setPreferredLanguage(String preferredLanguage) { this.preferredLanguage = preferredLanguage; }
    public String getAccountCreationDate() { return accountCreationDate; }

    // Package-private credit rating
    int getCreditRating() { return 700; } // Simplified example

    // Public safe info
    public String getPublicProfile() {
        return "Customer: " + name + ", Email: " + email;
    }

    @Override
    public String toString() {
        return "Customer{" + name + ", Email=" + email + ", ID=" + customerId + '}';
    }
}

// ------------------- SHOPPING CART -------------------
class ShoppingCart {
    private final String cartId;
    private final String customerId;
    private List<Object> items = new ArrayList<>();
    private double totalAmount;
    private int itemCount;

    static int counter = 500;

    public ShoppingCart(String customerId) {
        this.cartId = "CART" + (++counter);
        this.customerId = customerId;
        this.totalAmount = 0.0;
        this.itemCount = 0;
    }

    public boolean addItem(Object product, int quantity) {
        if (product instanceof Product p && quantity > 0) {
            for (int i = 0; i < quantity; i++) items.add(p);
            totalAmount += p.getBasePrice() * quantity - calculateDiscount();
            itemCount += quantity;
            return true;
        }
        return false;
    }

    private double calculateDiscount() {
        return 0.0; // Simplified, can implement rules
    }

    // Package-private summary
    String getCartSummary() {
        return "Cart " + cartId + " for Customer " + customerId +
                " has " + itemCount + " items, Total: $" + totalAmount;
    }
}

// ------------------- ORDER CLASS -------------------
class Order {
    private final String orderId;
    private final LocalDateTime orderTime;
    private final ShoppingCart cart;

    static int counter = 1000;

    public Order(ShoppingCart cart) {
        this.orderId = "ORD" + (++counter);
        this.orderTime = LocalDateTime.now();
        this.cart = cart;
    }

    public String getOrderId() { return orderId; }
    public LocalDateTime getOrderTime() { return orderTime; }
    public ShoppingCart getCart() { return cart; }

    @Override
    public String toString() {
        return "Order{" + orderId + ", Time=" + orderTime + ", Cart=" + cart.getCartSummary() + '}';
    }
}

// ------------------- PAYMENT PROCESSOR -------------------
class PaymentProcessor {
    private final String processorId;
    private final String securityKey;

    public PaymentProcessor(String processorId, String securityKey) {
        this.processorId = processorId;
        this.securityKey = securityKey;
    }

    public String getProcessorId() { return processorId; }
    public String getSecurityKey() { return securityKey; }
}

// ------------------- SHIPPING CALCULATOR -------------------
class ShippingCalculator {
    private final Map<String, Double> shippingRates;

    public ShippingCalculator(Map<String, Double> shippingRates) {
        this.shippingRates = new HashMap<>(shippingRates);
    }

    public double calculateShipping(String region, double weight) {
        return shippingRates.getOrDefault(region, 10.0) * weight;
    }
}

// ------------------- E-COMMERCE SYSTEM -------------------
final class ECommerceSystem {
    private static final Map<String, Object> productCatalog = new HashMap<>();

    public static boolean processOrder(Object order, Object customer) {
        if (order instanceof Order o && customer instanceof Customer c) {
            System.out.println("Processing order " + o.getOrderId() + " for customer " + c.getName());
            return true;
        }
        return false;
    }

    public static void addProduct(Product product) {
        productCatalog.put(product.getProductId(), product);
    }

    public static Product getProduct(String productId) {
        return (Product) productCatalog.get(productId);
    }
}
