import java.util.LinkedList;
import java.util.Queue;
import java.util.Stack;

/**
 *
 * @author KŠ
 * 21.10.2025 15:32
 */

public class Test {

    // psvm
    public static void main(String[] args) {

        // Zasobnik LIFO

        Stack<String> zasobnik = new Stack<>();
        zasobnik.push("Google");    // 1. navstivena stranka
        zasobnik.push("YouTube");   // 2. navstivena stranka
        zasobnik.push("Wikipedia"); // 3. navstivena stranka

        while(!zasobnik.isEmpty()) {
            System.out.println("Navstivene stranky: " + zasobnik.pop());
        }

        // Fronta FIFO

        Queue<String> frontaLidi = new LinkedList<>();
        frontaLidi.add("Pouzivatel 1");
        frontaLidi.add("Pouzivatel 2");
        frontaLidi.add("Pouzivatel 3");
        frontaLidi.add("Pouzivatel 4");

        while(!frontaLidi.isEmpty()) {
            System.out.println("Vybavujem: " + frontaLidi.poll());
        }


    }

}
