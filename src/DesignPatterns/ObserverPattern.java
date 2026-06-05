package DesignPatterns;


// Observer interface
public interface Observer {
    void update(Subject subject);
}

// Subject class
public class StockPrice {
    private String symbol;
    private double price;
    private List<Observer> observers = new ArrayList<>();
    
    public StockPrice(String symbol, double price) {
        this.symbol = symbol;
        this.price = price;
    }
    
    // Register an observer
    public void attach(Observer observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
            System.out.println(observer.getClass().getSimpleName() + " attached to " + symbol);
        }
    }
    
    // Unregister an observer
    public void detach(Observer observer) {
        if (observers.remove(observer)) {
            System.out.println(observer.getClass().getSimpleName() + " detached from " + symbol);
        }
    }
    
    // Notify all observers of state change
    private void notifyObservers() {
        for (Observer observer : observers) {
            observer.update(this);
        }
    }
    
    // Change state and trigger notifications
    public void setPrice(double newPrice) {
        if (newPrice != this.price) {
            System.out.println("\n[" + symbol + "] Price changed from $" + price + " to $" + newPrice);
            this.price = newPrice;
            notifyObservers();
        }
    }
    
    // Getters
    public String getSymbol() { return symbol; }
    public double getPrice() { return price; }
}

// Concrete observers
public class PortfolioManager implements Observer {
    private String name;
    private Map<String, Integer> portfolio = new HashMap<>();
    
    public PortfolioManager(String name) {
        this.name = name;
    }
    
    public void addStock(String symbol, int shares) {
        portfolio.put(symbol, shares);
    }
    
    @Override
    public void update(Subject subject) {
        StockPrice stock = (StockPrice) subject;
        if (portfolio.containsKey(stock.getSymbol())) {
            double totalValue = portfolio.get(stock.getSymbol()) * stock.getPrice();
            System.out.println("  [PortfolioManager: " + name + "] " + 
                stock.getSymbol() + " now worth $" + totalValue);
        }
    }
}

public class TradingAlgorithm implements Observer {
    private String name;
    private double buyThreshold;
    private double sellThreshold;
    
    public TradingAlgorithm(String name, double buyThreshold, double sellThreshold) {
        this.name = name;
        this.buyThreshold = buyThreshold;
        this.sellThreshold = sellThreshold;
    }
    
    @Override
    public void update(Subject subject) {
        StockPrice stock = (StockPrice) subject;
        if (stock.getPrice() < buyThreshold) {
            System.out.println("  [TradingAlgorithm: " + name + "] BUY SIGNAL for " + 
                stock.getSymbol() + " at $" + stock.getPrice());
        } else if (stock.getPrice() > sellThreshold) {
            System.out.println("  [TradingAlgorithm: " + name + "] SELL SIGNAL for " + 
                stock.getSymbol() + " at $" + stock.getPrice());
        }
    }
}

public class AlertService implements Observer {
    @Override
    public void update(Subject subject) {
        StockPrice stock = (StockPrice) subject;
        System.out.println("  [AlertService] ALERT: " + stock.getSymbol() + 
            " moved to $" + stock.getPrice());
    }
}

// Usage
public class ObserverPattern {
    public static void main(String[] args) {
        StockPrice apple = new StockPrice("AAPL", 150.0);
        
        // Attach observers
        PortfolioManager pm = new PortfolioManager("John");
        pm.addStock("AAPL", 100);
        apple.attach(pm);
        
        TradingAlgorithm algo = new TradingAlgorithm("MomentumBot", 145.0, 155.0);
        apple.attach(algo);
        
        AlertService alert = new AlertService();
        apple.attach(alert);
        
        // Price changes trigger automatic notifications
        apple.setPrice(148.0);
        apple.setPrice(160.0);
        apple.setPrice(142.0);
        
        // Detach an observer
        apple.detach(algo);
        System.out.println("\n[Detached TradingAlgorithm]");
        apple.setPrice(147.0);
    }
}
-------------------------------------------------------------------------- 

// Spring uses Observer via ApplicationEvent and ApplicationListener
@Component
public class OrderPlacedEvent extends ApplicationEvent {
    private String orderId;
    
    public OrderPlacedEvent(Object source, String orderId) {
        super(source);
        this.orderId = orderId;
    }
    
    public String getOrderId() { return orderId; }
}

// Multiple listeners subscribe to OrderPlacedEvent
@Component
public class EmailNotificationListener implements ApplicationListener<OrderPlacedEvent> {
    @Override
    public void onApplicationEvent(OrderPlacedEvent event) {
        // Send confirmation email
        System.out.println("Sending email for order: " + event.getOrderId());
    }
}

@Component
public class InventoryListener implements ApplicationListener<OrderPlacedEvent> {
    @Override
    public void onApplicationEvent(OrderPlacedEvent event) {
        // Update inventory
        System.out.println("Updating inventory for order: " + event.getOrderId());
    }
}

// Or using annotations (modern Spring)
@Component
public class LogListener {
    @EventListener
    public void handleOrderPlaced(OrderPlacedEvent event) {
        System.out.println("Logging order: " + event.getOrderId());
    }
}

// Publish the event
@Service
public class OrderService {
    private ApplicationEventPublisher publisher;
    
    public void placeOrder(String orderId) {
        // ... process order ...
        publisher.publishEvent(new OrderPlacedEvent(this, orderId));
    }
}



/*
Q: How do you handle Observer exceptions?
A: Wrap notification in try-catch. If one Observer throws, catch it, log it, and continue notifying others. Otherwise, a single bad Observer breaks the entire notification chain.
javaprivate void notifyObservers() {
    for (Observer observer : observers) {
        try {
            observer.update(this);
        } catch (Exception e) {
            logger.error("Observer update failed: " + observer.getClass().getName(), e);
        }
    }
}
Q: How do you ensure thread-safety?
A: Use CopyOnWriteArrayList for observers if the Subject is accessed from multiple threads. It's slower but avoids concurrent modification exceptions.
javaprivate List<Observer> observers = new CopyOnWriteArrayList<>();
Q: When would you prefer Event Bus over Observer?
A: Event Bus centralizes event routing and decouples Publishers from Subscribers. Use it when you have many events and complex routing, or when you want to decouple timing (process events asynchronously). Observer is better for tight, synchronous coupling.
Q: How do you avoid cascading updates?
A: (1) Make Observers idempotent—calling update() multiple times produces the same result. (2) Use a dirty flag to prevent re-entrancy. (3) Use event sourcing so state changes are immutable records.

*/