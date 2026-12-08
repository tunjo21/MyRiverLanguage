
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

//PURPOSE:
//stores the names and current flow values of rivers.

//CHAPTER 8 - STATEMENTS AND STATE:
//It stores values using a HashMap and allows the interpreter to retrieve or update them.
//

class Environment {

    //stores each river name and its current flow
    private final Map<String, Double> rivers = new LinkedHashMap<>();//LinkedHashMap preserves the order of insertion, which is useful for displaying results in the order they were defined.
    //stores each catchment area name and its value
    private final Map<String, Double> catchmentAreas = new HashMap<>();
    //store a river and its flow value
    
    
    public void define(String name, double flow) {

        if (rivers.containsKey(name)) {
            throw new RuntimeException(
                "River already declared: " + name
            );
        }

        if (!Double.isFinite(flow) || flow < 0) {
            throw new RuntimeException(
                "Initial river flow cannot be negative or non-finite: "
                + name
            );
        }

        rivers.put(name, flow);
    }



    // Retrieve the current flow of a river
    public double get(String name) {

        if (!rivers.containsKey(name)) {
            throw new RuntimeException(
                "Undefined river: " + name
            );
        }

        return rivers.get(name);
    }

    //update an existing river's flow
    public void assign(String name, double flow) {
        if (!rivers.containsKey(name)) {
            throw new RuntimeException(
                "Undefined river: " + name
            );
        }

        rivers.put(name, flow);
    }

    // Adds additional flow to an existing river.
    public void addFlow(String name, double additionalFlow) {

        if (!rivers.containsKey(name)) { //check if the river exists
            throw new RuntimeException("Undefined river: " + name);
        }

        double currentFlow = rivers.get(name);//get the current flow of the river
        rivers.put(name, currentFlow + additionalFlow);
    }

    // Store the catchment area of a river.
    public void setCatchment(String name, double area) {

        // Validate that the river exists and the area is positive
        if (!rivers.containsKey(name)) {
            throw new RuntimeException("Undefined river: " + name);
        } 

        //validate that the catchment area is positive
        if (area <= 0) {
            throw new RuntimeException("Catchment area must be positive.");
        }

        catchmentAreas.put(name, area);
    }

    // Retrieve the catchment area of a river.
    public double getCatchment(String name) {

        if (!catchmentAreas.containsKey(name)) {
            throw new RuntimeException(
                "Catchment area not defined for river: " + name
            );
        }

        return catchmentAreas.get(name);
    }

    // Returns all rivers and their current flow values
    public Map<String, Double> getAllRivers() {
    return java.util.Collections.unmodifiableMap(rivers);
    }

}
