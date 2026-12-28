import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.Test;

class PlannerTest {
    Map<String,Map<String,Double>> g = Map.of(
        "P", Map.of("A", 2.0, "B", 9.0),
        "A", Map.of("P", 2.0, "B", 3.0),
        "B", Map.of("P", 9.0, "A", 3.0));
    List<Planner.Trip> trips = Planner.plan(g, "P", Map.of("A", 60.0, "B", 60.0),
        List.of(new Planner.Tanker("T1", 100, 10, 500)));

    @Test void noTankerIsTooFull() {
        assertTrue(trips.stream().allMatch(t -> t.load() <= t.tanker().capacity()));
    }
    @Test void eachCentreIsVisitedOnce() {
        assertEquals(List.of("A", "B"), trips.stream().flatMap(t -> t.stops().stream()).sorted().toList());
    }
    @Test void shortestWayIsUsed() {
        assertEquals(5.0, Planner.dijkstra(g, "P").get("B"));
    }
}