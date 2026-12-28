import java.util.*;

public class Planner {
    public record Tanker(String id, double capacity, double perKm, double dayCost) {}
    public record Trip(Tanker tanker, List<String> stops, double load, double km) {}

    public static Map<String,Double> dijkstra(Map<String,Map<String,Double>> g, String from) {
        Map<String,Double> d = new HashMap<>();
        d.put(from, 0.0);
        PriorityQueue<Map.Entry<String,Double>> q = new PriorityQueue<>(Map.Entry.comparingByValue());
        q.add(Map.entry(from, 0.0));
        while (!q.isEmpty()) {
            var c = q.poll();
            if (c.getValue() > d.get(c.getKey())) continue;
            for (var n : g.getOrDefault(c.getKey(), Map.of()).entrySet()) {
                double v = c.getValue() + n.getValue();
                if (v < d.getOrDefault(n.getKey(), Double.MAX_VALUE)) {
                    d.put(n.getKey(), v);
                    q.add(Map.entry(n.getKey(), v));
                }
            }
        }
        return d;
    }
    public static List<Trip> plan(Map<String,Map<String,Double>> g, String plant,
                                  Map<String,Double> milk, List<Tanker> tankers) {
        Map<String,Double> left = new TreeMap<>(milk);
        List<Trip> trips = new ArrayList<>();
        int turn = 0, empty = 0;
        while (!left.isEmpty() && empty < tankers.size()) {
            Tanker t = tankers.get(turn++ % tankers.size());
            String at = plant;
            double load = 0, km = 0;
            List<String> stops = new ArrayList<>();
            while (true) {
                var d = dijkstra(g, at);
                String next = null;
                double best = Double.MAX_VALUE;
                for (var c : left.entrySet()) {
                    double dist = d.getOrDefault(c.getKey(), Double.MAX_VALUE);
                    if (load + c.getValue() <= t.capacity() && dist < best) {
                        next = c.getKey();
                        best = dist;
                    }
                }
                if (next == null) break;
                load += left.remove(next);
                km += best;
                stops.add(next);
                at = next;
            }
            if (stops.isEmpty()) { empty++; continue; }
            empty = 0;
            km += dijkstra(g, at).get(plant);
            trips.add(new Trip(t, stops, load, km));
        }
        return trips;
    }
    public static double cost(List<Trip> trips) {
        double sum = 0;
        Set<String> used = new HashSet<>();
        for (Trip t : trips) {
            sum += t.km() * t.tanker().perKm();
            if (used.add(t.tanker().id())) sum += t.tanker().dayCost();
        }
        return sum;
    }
}