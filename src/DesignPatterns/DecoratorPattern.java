package DesignPatterns;

public class DecoratorPattern {
    
}
// Component interface
public interface Coffee {
    double getCost();
    String getDescription();
}

// Concrete component
public class SimpleCoffee implements Coffee {
    @Override
    public double getCost() {
        return 2.0;
    }
    
    @Override
    public String getDescription() {
        return "Simple coffee";
    }
}

// Decorator base class
public abstract class CoffeeDecorator implements Coffee {
    protected Coffee coffee;
    
    public CoffeeDecorator(Coffee coffee) {
        this.coffee = coffee;
    }
    
    // Delegates to wrapped component by default
    @Override
    public double getCost() {
        return coffee.getCost();
    }
    
    @Override
    public String getDescription() {
        return coffee.getDescription();
    }
}

// Concrete decorators
public class MilkDecorator extends CoffeeDecorator {
    public MilkDecorator(Coffee coffee) {
        super(coffee);
    }
    
    @Override
    public double getCost() {
        return coffee.getCost() + 0.5;  // Add milk cost
    }
    
    @Override
    public String getDescription() {
        return coffee.getDescription() + ", milk";
    }
}

public class SugarDecorator extends CoffeeDecorator {
    public SugarDecorator(Coffee coffee) {
        super(coffee);
    }
    
    @Override
    public double getCost() {
        return coffee.getCost() + 0.25;
    }
    
    @Override
    public String getDescription() {
        return coffee.getDescription() + ", sugar";
    }
}

public class CaramelDecorator extends CoffeeDecorator {
    public CaramelDecorator(Coffee coffee) {
        super(coffee);
    }
    
    @Override
    public double getCost() {
        return coffee.getCost() + 0.75;
    }
    
    @Override
    public String getDescription() {
        return coffee.getDescription() + ", caramel";
    }
}

public class WhippedCreamDecorator extends CoffeeDecorator {
    public WhippedCreamDecorator(Coffee coffee) {
        super(coffee);
    }
    
    @Override
    public double getCost() {
        return coffee.getCost() + 0.6;
    }
    
    @Override
    public String getDescription() {
        return coffee.getDescription() + ", whipped cream";
    }
}

// Usage
public class CoffeeShop {
    public static void main(String[] args) {
        // Build a coffee with multiple toppings at runtime
        Coffee coffee = new SimpleCoffee();
        System.out.println("Order 1: " + coffee.getDescription() + " - $" + coffee.getCost());
        
        // Add milk
        coffee = new MilkDecorator(coffee);
        System.out.println("Order 2: " + coffee.getDescription() + " - $" + coffee.getCost());
        
        // Add sugar
        coffee = new SugarDecorator(coffee);
        System.out.println("Order 3: " + coffee.getDescription() + " - $" + coffee.getCost());
        
        // Add caramel
        coffee = new CaramelDecorator(coffee);
        System.out.println("Order 4: " + coffee.getDescription() + " - $" + coffee.getCost());
        
        // Add whipped cream
        coffee = new WhippedCreamDecorator(coffee);
        System.out.println("Order 5: " + coffee.getDescription() + " - $" + coffee.getCost());
        
        // Different order: sugar and whipped cream only
        Coffee coffee2 = new SimpleCoffee();
        coffee2 = new SugarDecorator(coffee2);
        coffee2 = new WhippedCreamDecorator(coffee2);
        System.out.println("\nOrder 6: " + coffee2.getDescription() + " - $" + coffee2.getCost());
    }
}



--------------------------------------------------------------------------

public class CoffeeBuilder {
    private Coffee coffee;
    
    public CoffeeBuilder(String type) {
        if ("espresso".equals(type)) {
            coffee = new EspressoCoffee();
        } else {
            coffee = new SimpleCoffee();
        }
    }
    
    public CoffeeBuilder withMilk() {
        coffee = new MilkDecorator(coffee);
        return this;
    }
    
    public CoffeeBuilder withSugar() {
        coffee = new SugarDecorator(coffee);
        return this;
    }
    
    public CoffeeBuilder withCaramel() {
        coffee = new CaramelDecorator(coffee);
        return this;
    }
    
    public CoffeeBuilder withWhippedCream() {
        coffee = new WhippedCreamDecorator(coffee);
        return this;
    }
    
    public Coffee build() {
        return coffee;
    }
}

// Usage: cleaner, more readable
Coffee order = new CoffeeBuilder("espresso")
    .withMilk()
    .withSugar()
    .withCaramel()
    .build();


    ------------------------------------------------------------------------------------------

    // Service interface
public interface PaymentService {
    void processPayment(double amount);
}

// Base implementation
@Service
public class PaymentServiceImpl implements PaymentService {
    @Override
    public void processPayment(double amount) {
        System.out.println("Processing payment of $" + amount);
    }
}

// Aspect as a decorator (adds cross-cutting concerns)
@Aspect
@Component
public class PaymentAspect {
    
    @Before("execution(* PaymentService.*(..))")
    public void logBefore(JoinPoint jp) {
        System.out.println("[LOG] Before payment: " + jp.getSignature());
    }
    
    @After("execution(* PaymentService.*(..))")
    public void logAfter(JoinPoint jp) {
        System.out.println("[LOG] After payment: " + jp.getSignature());
    }
    
    @Around("execution(* PaymentService.*(..))")
    public Object timeExecution(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = pjp.proceed();
        long elapsed = System.currentTimeMillis() - start;
        System.out.println("[TIMING] Execution took " + elapsed + "ms");
        return result;
    }
}

// Usage: the service is automatically decorated
@Autowired
private PaymentService paymentService;

public void checkout() {
    paymentService.processPayment(99.99);
    // Outputs:
    // [LOG] Before payment: void processPayment(double)
    // Processing payment of $99.99
    // [LOG] After payment: void processPayment(double)
    // [TIMING] Execution took 5ms
}



/*
Q: How do you prevent decorator chains from becoming too deep?
A: Use a builder pattern to hide the composition, document the maximum recommended depth, and consider adding a depth() method to detect excessive nesting at runtime.
Q: What if decorators need to communicate with each other?
A: Use a shared context object or event bus. Pass it through the constructor or as a parameter. Alternatively, keep decorators independent and let the client orchestrate—this is the whole point of Decorator.
Q: How do you handle decorator state?
A: If a decorator needs mutable state (e.g., buffer accumulation), store it in the decorator instance. If the state needs to persist across multiple wrapped objects, use an external cache or holder object.
Q: When would you use Decorator over Composition in a regular class?
A: Decorator is for runtime flexibility and stacking multiple behaviors. Composition is simpler if the behavior set is fixed and known at compile time. Decorator shines when you want user-configurable or plugin-based behavior.



*/