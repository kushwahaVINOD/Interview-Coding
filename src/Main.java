import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

//author Vinod Kushwaha vinodcseiitb@gmail.com
class FoodItem{
    String name;
    int price;
    FoodItem(String name, int price){
        this.name = name;
        this.price = price;
    }
}

class Restaurant{
    String name;
    Map<String, Integer> menu;
    int capacity;
    int maxCapacity;

    Restaurant(String name, List<FoodItem> items, int capacity){
        this.name = name;
        this.capacity = capacity;
        this.maxCapacity = capacity;
        this.menu = new HashMap<>();
        for(FoodItem foodItem : items){
            menu.put(foodItem.name, foodItem.price);
        }
    }

    public int getItemPrice(String item){
        return menu.get(item);
    }

    public  void assignOrder(){ //synchronised
        capacity--;
    }

    public synchronized boolean hasCapacityAndItem(String item){
        return this.capacity>0 && menu.containsKey(item);
    }
    public synchronized void fulfillOrder(){
        capacity++;
        if(capacity > maxCapacity)
            capacity = maxCapacity;
    }
}

class FoodOrderApp{
    AtomicInteger count = new AtomicInteger(1);
    List<Restaurant> restaurants = new ArrayList<>();
    Map<Integer, List<Restaurant>> order = new ConcurrentHashMap<>();

    public void addRestaurant(String name, List<String> items, int capacity){
        List<FoodItem> foodItems = new ArrayList<>();
        for(String st : items)
            foodItems.add(parserFoodItem(st));
        restaurants.add(new Restaurant(name, foodItems,capacity));
    }

    FoodItem parserFoodItem(String item){
        String[] parts = item.split(" ");
        String name = parts[0];
        String price = parts[2].substring(0, parts[2].length()-2);
        return new FoodItem(name, Integer.parseInt(price));
    }

    Restaurant selectRestaurant( String item){
        Restaurant rest = null;
        int minPrice = Integer.MAX_VALUE;
        for(Restaurant r : restaurants){
            if(r.hasCapacityAndItem(item)){
                int price = r.getItemPrice(item);
                if(price < minPrice){
                    minPrice = price;
                    rest = r;
                }
            }
        }
        return rest;
    }

    public void placeOrder(List<String> items, String strategy){
        int orderNumber = count.getAndIncrement();
        order.put(orderNumber, new ArrayList<>());
        String output = "Order Id#" + orderNumber + " from \"";
        for(String item : items){
            Restaurant selected = selectRestaurant(item);
            if(selected != null){
                selected.assignOrder();
                output += selected.name +"\" & \"";
                order.get(orderNumber).add(selected);
            }else{
                output = "Item can not be served.";
                return;
            }
        }
        System.out.println(output.substring(0, output.lastIndexOf("&")));
    }

    public void fulFillOrder(int orderNumber){
        if(order.containsKey(orderNumber)){
            for(Restaurant r : order.get(orderNumber)){
                r.fulfillOrder();
            }
        }
    }

    public void printStats(){
        for(Restaurant r : restaurants){
            System.out.println(r.name + ":" + r.capacity);
        }
    }
}

public class Main{
    public static void main(String[] args){
        FoodOrderApp foodOrderApp = new FoodOrderApp();
        foodOrderApp.addRestaurant("A2B", Arrays.asList("Idly for 40RS", "Vada for 50RS", "Paper-Plain-Dosa for 50RS"), 4);
        foodOrderApp.addRestaurant("Rasaganga", Arrays.asList("Idly for 45RS", "Poori for 25RS", "Set-Dosa for 60RS"), 4);
        foodOrderApp.addRestaurant("Eat Fit", Arrays.asList("Idly for 30RS", "Vada for 40RS"), 2);
        foodOrderApp.placeOrder(Arrays.asList("Idly", "Vada"),"lowest_price_strategy");
        foodOrderApp.placeOrder(Arrays.asList("Idly", "Poori"),"lowest_price_strategy");
        foodOrderApp.placeOrder(Arrays.asList("Idly"),"lowest_price_strategy");
        foodOrderApp.printStats();
        foodOrderApp.fulFillOrder(1);
        foodOrderApp.fulFillOrder(2);
        foodOrderApp.placeOrder(Arrays.asList("Idly"),"lowest_price_strategy");
        foodOrderApp.printStats();
        foodOrderApp.fulFillOrder(3);
        foodOrderApp.printStats();
    }
}

