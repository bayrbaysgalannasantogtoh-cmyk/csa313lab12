package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

class ExplorerTest {

    static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final int[] STARTS = {0, 1, 3};
    static final int MAX_DEPTH = 5;

    static void apply(GumballMachine m, int e) {
        switch (e) {
            case 0 -> m.insertCoin();
            case 1 -> m.ejectCoin();
            case 2 -> m.turnCrank();
            default -> m.refill(2);
        }
    }

    
    static String check(GumballMachine m) {
        if (m.getGumballs() < 0) return "I1 (gumballs >= 0)";
        if ((m.getState() == State.SOLD_OUT) != (m.getGumballs() == 0)) return "I2 (SOLD_OUT <=> gumballs == 0)";
        if (m.hasCoin() != (m.getState() == State.READY)) return "I3 (hasCoin <=> READY)";
        return null;
    }

    @Test
    void invariantsHoldForAllSequencesUpToDepth5() {
        int total = 0;
        int violations = 0;
        String shortest = null;

        
        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            int count = (int) Math.pow(EVENTS.length, depth);
            for (int start : STARTS) {
                for (int code = 0; code < count; code++) {
                    int[] seq = new int[depth];
                    int c = code;
                    for (int i = depth - 1; i >= 0; i--) {
                        seq[i] = c % EVENTS.length;
                        c /= EVENTS.length;
                    }

                    GumballMachine m = new GumballMachine(start);
                    StringBuilder path = new StringBuilder();
                    for (int e : seq) {
                        apply(m, e);
                        path.append(path.length() == 0 ? "" : ", ").append(EVENTS[e]);
                    }
                    total++;

                    String broken = check(m);
                    if (broken != null) {
                        violations++;
                        if (shortest == null) {
                            shortest = "ehnii bohi=" + start + ", daraalal=[" + path + "], zorchigdsun=" + broken
                                    + ", ets-iin tuluv=" + m.getState() + ", hasCoin=" + m.hasCoin()
                                    + ", gumballs=" + m.getGumballs();
                        }
                    }
                }
            }
        }

        System.out.println("Shalgasan daraaliin niit too (hooson daraaliig oruulaad): " + total);
        System.out.println("Zorchiltei daraaliin too: " + violations);
        System.out.println("Hamgiin bogino sorog jishee: " + (shortest == null ? "oldsongui" : shortest));

        assertEquals(0, violations, "Invariant zorchigdloo. Hamgiin bogino sorog jishee: " + shortest);
    }
}
