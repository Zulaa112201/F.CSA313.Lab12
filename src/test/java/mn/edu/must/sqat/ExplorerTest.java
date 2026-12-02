package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

/**
 * Хэсэг C: Мини bounded model checker.
 * Гүн 0..5 хүртэлх БҮХ event-дарааллыг (iterative deepening) эхний бохь 0, 1, 3 дээр
 * гүйцэтгэж, гүйцэтгэл бүрийн дараа I1–I3 инвариантыг шалгана.
 */
class ExplorerTest {

    private static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    private static final int[] INITIAL = {0, 1, 3};
    private static final int MAX_DEPTH = 5;

    private static void apply(GumballMachine m, int e) {
        switch (e) {
            case 0 -> m.insertCoin();
            case 1 -> m.ejectCoin();
            case 2 -> m.turnCrank();
            default -> m.refill(2);
        }
    }

    /** Зөрчигдсөн инвариантын нэр, эсвэл null. */
    private static String violated(GumballMachine m) {
        if (!(m.getGumballs() >= 0)) return "I1: gumballs >= 0";
        if ((m.getState() == State.SOLD_OUT) != (m.getGumballs() == 0)) return "I2: SOLD_OUT <=> gumballs == 0";
        if (m.hasCoin() != (m.getState() == State.READY)) return "I3: hasCoin <=> READY";
        return null;
    }

    private static String describe(int initial, int[] seq) {
        List<String> names = new ArrayList<>();
        for (int e : seq) names.add(EVENTS[e]);
        return "new GumballMachine(" + initial + ") -> " + names;
    }

    @Test
    void allSequencesUpToDepth5_satisfyInvariants() {
        long total = 0, violations = 0;
        String shortest = null;

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {          // iterative deepening
            int count = (int) Math.pow(EVENTS.length, depth);
            for (int initial : INITIAL) {
                for (int code = 0; code < count; code++) {           // code -> base-4 дараалал
                    int[] seq = new int[depth];
                    for (int i = depth - 1, c = code; i >= 0; i--, c /= EVENTS.length) seq[i] = c % EVENTS.length;

                    GumballMachine m = new GumballMachine(initial);
                    for (int e : seq) apply(m, e);
                    total++;

                    String v = violated(m);
                    if (v != null) {
                        violations++;
                        if (shortest == null) {
                            shortest = describe(initial, seq) + "  violates " + v
                                    + "  [state=" + m.getState() + ", hasCoin=" + m.hasCoin()
                                    + ", gumballs=" + m.getGumballs() + "]";
                        }
                    }
                }
            }
        }

        System.out.println("=== Bounded model checker (depth 0.." + MAX_DEPTH + ", initial gumballs 0/1/3) ===");
        System.out.println("Checked sequences (executions): " + total);
        System.out.println("Violating sequences: " + violations);
        System.out.println("Shortest counterexample: " + (shortest == null ? "none" : shortest));

        assertEquals(4095, total, "all sequences must be checked");
        assertEquals(0, violations, "Invariant violated. Shortest counterexample: " + shortest);
    }
}
