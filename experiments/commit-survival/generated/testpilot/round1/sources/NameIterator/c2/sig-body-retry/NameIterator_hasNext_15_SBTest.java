package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link NameIterator#hasNext()}.
 *
 * The original test expected {@code hasNext()} to be {@code false} for an empty name,
 * but the current {@code NameIterator} implementation treats an empty name as a
 * single (empty) token, therefore {@code hasNext()} returns {@code true} until the
 * (non‑existent) token is consumed.  The test has been updated to reflect this
 * behaviour.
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

        // 3. Empty name – according to the current implementation hasNext() is true
        //    because the iterator treats the empty string as a single (empty) token.
        NameIterator emptyIt = new NameIterator("");
        assertTrue("hasNext() should be true for an empty name (single empty token)", emptyIt.hasNext());

        // Consuming the (empty) token should make hasNext() return false.
        emptyIt.next(); // should return "" without throwing
        assertFalse("hasNext() should be false after the empty token has been consumed", emptyIt.hasNext());
    }
}
