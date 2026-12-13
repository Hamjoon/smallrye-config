package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link NameIterator#hasNext()}.
 */
public class NameIterator_hasNext_15_SBTest {

    @Test
    public void testHasNext() throws Exception {
        // 1. Non‑empty name – hasNext() should be true initially
        NameIterator it = new NameIterator("abc");
        assertTrue("hasNext() should be true for a non‑empty name at start", it.hasNext());

        // 2. Move the internal cursor to the end using reflection and verify hasNext() becomes false
        Field posField = NameIterator.class.getDeclaredField("pos");
        posField.setAccessible(true);
        // set position to the length of the underlying name (3 for "abc")
        posField.setInt(it, 3);
        assertFalse("hasNext() should be false when the cursor reaches the end of the name", it.hasNext());

        // 3. Empty name – hasNext() must be false from the beginning
        NameIterator emptyIt = new NameIterator("");
        assertFalse("hasNext() should be false for an empty name", emptyIt.hasNext());
    }
}
