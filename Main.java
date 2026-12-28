import java.nio.file.*;
import java.util.*;

public class Main {
    record Place(String id, String type) {}
    record Road(String from, String to, double km) {}

    static double num(Map<String,String> r, String... names) {
        return Double.parseDouble(Csv.get(r, names));
    }
    static String report() throws Exception {
        List<Place> places = new ArrayList<>();
        for (var r : Csv.read("places.csv"))
            places.add(new Place(Csv.get(r, "place_id", "id"), Csv.get(r, "type", "kind").toLowerCase()));
        Map<String,Map<String,Double>> g = new HashMap<>();
        for (var r : Csv.read("roads.csv")) {
            Road e = new Road(Csv.get(r, "from", "from_id", "from_place"),
                    Csv.get(r, "to", "to_id", "to_place"), num(r, "km", "distance_km"));
            g.computeIfAbsent(e.from(), k -> new HashMap<>()).merge(e.to(), e.km(), Math::min);
            g.computeIfAbsent(e.to(), k -> new HashMap<>()).merge(e.from(), e.km(), Math::min);
        }
        List<Planner.Tanker> tankers = new ArrayList<>();
        for (var r : Csv.read("tankers.csv"))
            tankers.add(new Planner.Tanker(Csv.get(r, "tanker_id", "id"),
                    num(r, "capacity_litres", "capacity_l", "capacity"),
                    num(r, "cost_per_km"), num(r, "day_cost")));
        Map<String,Double> milk = new HashMap<>();
        for (var r : Csv.read("pickups.csv"))
            milk.merge(Csv.get(r, "place_id", "centre_id", "id"), num(r, "litres"), Double::sum);
        String plant = places.stream().filter(p -> p.type().contains("plant"))
                .findFirst().orElseThrow().id();

        StringBuilder out = new StringBuilder("Task 4: Milk Tanker Route Planner\n\nShortest distance from plant\n");
        var d = Planner.dijkstra(g, plant);
        for (Place p : places)
            if (p.type().contains("cent")) out.append(p.id() + ": " + d.get(p.id()) + " km\n");

        for (int rule = 1; rule <= 2; rule++) {
            if (rule == 2) tankers.sort(Comparator.comparingDouble(Planner.Tanker::capacity).reversed());
            var trips = Planner.plan(g, plant, milk, tankers);
            out.append("\nPlan " + rule + (rule == 1 ? " (file order)" : " (largest tanker first)") + "\n");
            for (var t : trips)
                out.append(String.format("%s %s load %.0f, %.1f km%n", t.tanker().id(), t.stops(), t.load(), t.km()));
            int visited = trips.stream().mapToInt(t -> t.stops().size()).sum();
            out.append(String.format("Visited %d of %d, cost %.2f%n", visited, milk.size(), Planner.cost(trips)));
        }
        Files.writeString(Path.of("plan.txt"), out);
        return out.toString();
    }
    public static void main(String[] args) throws Exception {
        System.out.println(report());
        Web.start(Main::report);
    }
}