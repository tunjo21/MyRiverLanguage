/* Dam features:
 * 1. Stores incoming water.
 * 2. Releases water according to a requested release amount.
 * 3. Prevents the dam from exceeding its storage capacity.
 * 4. Automatically sends excess water downstream as overflow.
 * 5. Evaporates water depending on the daily temperature.
 /*
 */

public class Dam {

    // Chapter 8:
    
    // The values can change simultaneously

    private double capacity;
    private double waterLevel;
    private double maxReleaseRate;

    // Stores information about the most recently simulated day
    private double lastReleased;
    private double lastEvaporated;
    private double lastOverflow;

    public Dam(double capacity, double maxReleaseRate) {

        if (capacity <= 0 || maxReleaseRate < 0) {
            throw new IllegalArgumentException(
                "Invalid dam capacity or release rate."
            );
        }

        this.capacity = capacity;
        this.maxReleaseRate = maxReleaseRate;

        // A newly created dam starts empty
        this.waterLevel = 0;
        this.lastReleased = 0;
        this.lastEvaporated = 0;
        this.lastOverflow = 0;
    }


   //processDay = the day dam receives water, releases water, and evaporates water. It returns the total amount of water that flows downstream (normal release + overflow). The dam's water level is updated to reflect the day's changes.
    public double processDay(
        double incomingWater,
        double requestedRelease,
        double temperature
    ) {

        //water amounts cannot be negative
        if (incomingWater < 0 || requestedRelease < 0) {
            throw new IllegalArgumentException(
                "Water amounts cannot be negative."
            );
        }

        //reset previous day's results.
        lastReleased = 0;
        lastEvaporated = 0;
        lastOverflow = 0;

       
        double availableWater = waterLevel + incomingWater; //today's incoming water

        // condition for dam(cant):
        // - More than the requested amount.
        // - More than its maximum daily release rate.
        // - More than the water currently available.

        lastReleased = Math.min( //mathmin to track the dam doesnt release or allowed to release more water than it actually has
            requestedRelease,
            Math.min(maxReleaseRate, availableWater)
        );

        availableWater -= lastReleased;


        //evaporation based on temperature.

        double evaporationRate;

        if (temperature < 20) {
            evaporationRate = 2; //If the temperature is below 20°C, evaporate 2 litres of water.
        } else if (temperature <= 30) {
            evaporationRate = 5;//Otherwise, if the temperature is 30°C or below, evaporate 5 litres.
        } else {
            evaporationRate = 10;//If neither of the previous conditions is true, evaporate 10 litres.
        }

        //the dam cannot evaporate more water than it contains.
        lastEvaporated = Math.min(
            evaporationRate,
            availableWater
        );

        availableWater -= lastEvaporated; //availableWater = availableWater - lastEvaporated;

        // if the remaining water exceeds the dam's capacity, the excess water automatically flows downstream.

        if (availableWater > capacity) {
            lastOverflow = availableWater - capacity;
            availableWater = capacity;
        }

        waterLevel = availableWater;// Update the dam's final water level.

         return lastReleased + lastOverflow;// Normal release and overflow enter the downstream river.
    }


    //Chapter 10:

    public double getWaterLevel() {
        return waterLevel;
    }

    public double getCapacity() {
        return capacity;
    }

    public double getMaxReleaseRate() {
        return maxReleaseRate;
    }

    public double getLastReleased() {
        return lastReleased;
    }

    public double getLastEvaporated() {
        return lastEvaporated;
    }

    public double getLastOverflow() {
        return lastOverflow;
    }
}
