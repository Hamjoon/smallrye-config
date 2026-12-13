package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextSegment_8_STest {

    @Test
    public void testGetNextSegment() {
        // Simple dotted name
        NameIterator simple = new NameIterator("alpha.beta.gamma");
        assertEquals("alpha", simple.getNextSegment());
        assertEquals("beta", simple.getNextSegment());
        assertEquals("gamma", simple.getNextSegment());
        // No more segments – getNextSegment should return null
        assertNull(simple.getNextSegment());

        // Name containing an array index
        NameIterator withArray = new NameIterator("list[2].item");
        assertEquals("list[2]", withArray.getNextSegment());
        assertEquals("item", withArray.getNextSegment());
        assertNull(withArray.getNextSegment());

        // Single‑segment name
        NameIterator single = new NameIterator("singleton");
        assertEquals("singleton", single.getNextSegment());
        assertNull(single.getNextSegment());

        // Empty name – should immediately return null
        NameIterator empty = new NameIterator("");
        assertNull(empty.getNextSegment());
    }
}
