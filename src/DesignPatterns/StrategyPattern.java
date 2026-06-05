package DesignPatterns;


// Strategy interface
public interface PaymentStrategy {
    void pay(double amount);
}

// Concrete strategies
public class CreditCardPayment implements PaymentStrategy {
    private String cardNumber;
    private String cvv;
    
    public CreditCardPayment(String cardNumber, String cvv) {
        this.cardNumber = cardNumber;
        this.cvv = cvv;
    }
    
    @Override
    public void pay(double amount) {
        System.out.println("Charging " + amount + " to card " + cardNumber);
        validateCard();
        processTransaction(amount);
    }
    
    private void validateCard() { /* Luhn check, expiry, etc */ }
    private void processTransaction(double amount) { /* Call payment gateway */ }
}

public class PayPalPayment implements PaymentStrategy {
    private String email;
    
    public PayPalPayment(String email) {
        this.email = email;
    }
    
    @Override
    public void pay(double amount) {
        System.out.println("Charging " + amount + " via PayPal to " + email);
        authenticatePayPal();
        redirectToPayPalFlow(amount);
    }
    
    private void authenticatePayPal() { /* OAuth flow */ }
    private void redirectToPayPalFlow(double amount) { /* Call PayPal API */ }
}

public class CryptocurrencyPayment implements PaymentStrategy {
    private String walletAddress;
    
    public CryptocurrencyPayment(String walletAddress) {
        this.walletAddress = walletAddress;
    }
    
    @Override
    public void pay(double amount) {
        System.out.println("Sending " + amount + " BTC to " + walletAddress);
        validateBlockchain();
        broadcastTransaction(amount);
    }
    
    private void validateBlockchain() { /* Check network */ }
    private void broadcastTransaction(double amount) { /* Submit to blockchain */ }
}

// Context class
public class ShoppingCart {
    private List<Item> items;
    private PaymentStrategy strategy;
    
    public ShoppingCart(PaymentStrategy strategy) {
        this.items = new ArrayList<>();
        this.strategy = strategy;
    }
    
    public void setPaymentStrategy(PaymentStrategy strategy) {
        this.strategy = strategy;
    }
    
    public void checkout() {
        double total = calculateTotal();
        strategy.pay(total);  // Delegates to the chosen strategy
    }
    
    private double calculateTotal() {
        return items.stream().mapToDouble(Item::getPrice).sum();
    }
    
    public void addItem(Item item) {
        items.add(item);
    }
}

// Usage
public class StrategyPattern {
    public static void main(String[] args) {
        ShoppingCart cart = new ShoppingCart(new CreditCardPayment("1234-5678", "123"));
        cart.addItem(new Item("Laptop", 999.99));
        cart.checkout();  // Pays with credit card
        
        // Switch payment method at runtime
        cart.setPaymentStrategy(new PayPalPayment("user@example.com"));
        cart.addItem(new Item("Mouse", 29.99));
        cart.checkout();  // Pays with PayPal
    }
}

/*
Interview Follow-ups
Q: How would you handle strategy initialization or configuration?
A: Use a Factory pattern alongside Strategy. The factory receives configuration parameters and returns the appropriate strategy instance.
Q: What if strategies are expensive to instantiate?
A: Use the Flyweight pattern—cache and reuse strategy instances. Since strategies are typically stateless, they're good candidates for sharing.
Q: How do you test strategies?
A: Unit test each strategy independently, mocking external dependencies (payment gateways, APIs). Then test the Context with mock strategies to verify delegation works correctly.
Q: When would you use Strategy over inheritance?
A: Strategy is preferable when you have parallel families of algorithms that shouldn't form a hierarchy. Inheritance creates tight coupling; composition (via Strategy) is more flexible.
*/