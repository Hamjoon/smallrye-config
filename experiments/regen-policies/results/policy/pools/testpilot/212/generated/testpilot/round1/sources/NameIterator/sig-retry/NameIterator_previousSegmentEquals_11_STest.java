package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previousSegmentEquals_11_STest {

    @Test
    public void testPreviousSegmentEquals() {
        // Simple name with three segments
        NameIterator it = new NameIterator("alpha.beta.gamma");

        // At the very beginning there is no previous segment
        assertFalse("No previous segment should be reported at start",
                it.previousSegmentEquals("alpha", 0, 5));

        // Move to first segment ("alpha")
        String first = it.next(); // NameIterator implements Iterator<String>
        assertEquals("alpha", first);
        // Now the previous segment is "alpha"
        assertTrue("Previous segment should match 'alpha'",
                it.previousSegmentEquals("alpha", 0, 5));
        // Different string should not match
        assertFalse("Previous segment should not match 'beta'",
                it.previousSegmentEquals("beta", 0, 4));

        // Move to second segment ("beta")
        String second = it.next();
        assertEquals("beta", second);
        // Previous segment is still "alpha"
        assertTrue("Previous segment should still be 'alpha'",
                it.previousSegmentEquals("alpha", 0, 5));
        // Verify that a substring of a longer string also works
        String longer = "xxalphaYY";
        assertTrue("Substring 'alpha' inside longer string should match",
                it.previousSegmentEquals(longer, 2, 5));
        // Wrong substring should not match
        assertFalse("Wrong substring should not match",
                it.previousSegmentEquals(longer, 0, 2)); // "xx"

        // Move to third segment ("gamma")
        String third = it.next();
        assertEquals("gamma", third);
        // Now the previous segment is "beta"
        assertTrue("Previous segment should be 'beta'",
                it.previousSegmentEquals("beta", 0, 4));
        // Ensure case sensitivity
        assertFalse("Case‑sensitive mismatch should be false",
                it.previousSegmentEquals("Beta", 0, 4));
    }
}
