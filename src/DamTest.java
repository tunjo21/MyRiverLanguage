
public class DamTest {

    public static void main(String[] args) {

        // Create a dam with:
        // Capacity = 1000 litres
        // Maximum daily release = 200 litres

        Dam dam = new Dam(1000, 200);

        // TEST 1: Normal water processing
        System.out.println("TEST 1: Normal processing");

        double downstream = dam.processDay(300, 100, 25);

        System.out.println("Water level: " + dam.getWaterLevel());
        System.out.println("Released: " + dam.getLastReleased());
        System.out.println("Evaporated: " + dam.getLastEvaporated());
        System.out.println("Overflow: " + dam.getLastOverflow());
        System.out.println("Downstream: " + downstream);


        // TEST 2: Hot weather
        System.out.println("\nTEST 2: Hot weather");

        downstream = dam.processDay(100, 50, 35);

        System.out.println("Water level: " + dam.getWaterLevel());
        System.out.println("Evaporated: " + dam.getLastEvaporated());


        // TEST 3: Overflow
        System.out.println("\nTEST 3: Overflow");

        downstream = dam.processDay(1000, 0, 15);

        System.out.println("Water level: " + dam.getWaterLevel());
        System.out.println("Overflow: " + dam.getLastOverflow());
        System.out.println("Downstream: " + downstream);
    }
}
