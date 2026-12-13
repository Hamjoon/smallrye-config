package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class NameIterator_hasNext_15_SBTest {

    @Test
    public void testHasNext() throws Exception {
        // Case 1: empty name – hasNext should be true (the iterator reports a single empty token)
        NameIterator emptyIter = new NameIterator("");
        assertTrue("hasNext() should return true for an empty name (single empty token)", emptyIter.hasNext());

        // Case 2: non‑empty name – hasNext should be true at the start
        NameIterator iter = new NameIterator("test");
        assertTrue("hasNext() should return true for a non‑empty name at start", iter.hasNext());

        // Use reflection to move the internal cursor to the end of the string
        Field posField = NameIterator.class.getDeclaredField("pos");
        posField.setAccessible(true);
        // set pos to the length of the underlying name (i.e., 4)
        posField.setInt(iter, "test".length());

        // After moving the cursor past the last character, hasNext must be false
        assertFalse("hasNext() should return false when cursor is at the end of the name", iter.hasNext());
    }
}
