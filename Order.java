

import java.io.*;
import java.util.*;

public class Order {

    private FoodItem[] foods = Menu.getFoods();

    private LinkedHashMap<String, Integer> cart =
            new LinkedHashMap<>();

    private double subtotal = 0;

    private int receiptNo = 1;

    public FoodItem findFood(String name) {

        for (FoodItem food : foods) {

            if (food.getName().equals(name)) {
                return food;
            }
        }

        return null;
    }

    public FoodItem[] getFoods() {
        return foods;
    }

    public void add(String name, int quantity) {

        cart.put(
                name,
                cart.getOrDefault(name, 0) + quantity
        );

        calculate();
    }

    public void remove(String name, int quantity) {

        if (!cart.containsKey(name))
            return;

        int current = cart.get(name);

        if (quantity >= current) {
            cart.remove(name);
        } else {
            cart.put(name, current - quantity);
        }

        calculate();
    }

    public void removeAll(String name) {

        cart.remove(name);

        calculate();
    }

    private void calculate() {

        subtotal = 0;

        for (String name : cart.keySet()) {

            FoodItem food = findFood(name);

            subtotal += food.getAmount(
                    cart.get(name)
            );
        }
    }

    public LinkedHashMap<String, Integer> getCart() {
        return cart;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getTax() {
        return subtotal * 0.08;
    }

    public double getTotal() {
        return subtotal + getTax();
    }

    public void reset() {

        cart.clear();

        subtotal = 0;
    }

    public String makeReceipt() {

        StringBuilder s = new StringBuilder();

        s.append("================================\n");
        s.append("     SHAKIB HOTEL & RESTAURANT\n");
        s.append("================================\n");

        s.append("Order No: ")
                .append(receiptNo)
                .append("\n");

        s.append("--------------------------------\n");

        for (String name : cart.keySet()) {

            FoodItem food = findFood(name);

            int quantity = cart.get(name);

            double amount =
                    food.getAmount(quantity);

            s.append(
                    String.format(
                            "%-15s x %d = Tk %.2f\n",
                            name,
                            quantity,
                            amount
                    )
            );
        }

        s.append("--------------------------------\n");

        s.append(
                String.format(
                        "Subtotal : Tk %.2f\n",
                        subtotal
                )
        );

        s.append(
                String.format(
                        "Tax (8%%): Tk %.2f\n",
                        getTax()
                )
        );

        s.append(
                String.format(
                        "TOTAL    : Tk %.2f\n",
                        getTotal()
                )
        );

        s.append("================================\n");
        s.append("          Thank You!\n");
        s.append("================================");

        return s.toString();
    }

    public void saveReceipt() throws IOException {

        FileWriter writer =
                new FileWriter("receipt.txt");

        writer.write(makeReceipt());

        writer.close();

        receiptNo++;
    }

    public String readReceipt() throws IOException {

        File file = new File("receipt.txt");

        if (!file.exists())
            return null;

        Scanner scanner =
                new Scanner(file);

        StringBuilder s =
                new StringBuilder();

        while (scanner.hasNextLine()) {

            s.append(
                    scanner.nextLine()
            );

            s.append("\n");
        }

        scanner.close();

        return s.toString();
    }
}