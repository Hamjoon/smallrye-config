package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;

/**
 * Tests for {@link NameIterator#goToEnd()}.
 */
public class NameIterator_goToEnd_1_STest {

    @Test
    public void testGoToEnd() {
        // Create an iterator over a dotted name
        NameIterator iterator = new NameIterator("foo.bar.baz");

        // Sanity‑check the iterator before moving it
        assertTrue("Iterator should have elements before goToEnd()", iterator.hasNext());

        // Move the iterator to the end of the name
        iterator.goToEnd();

        // After goToEnd() there must be no remaining elements
        assertFalse("Iterator should report no more elements after goToEnd()", iterator.hasNext());

        // The remaining part of the name should be an empty string, if the API provides it.
        // Use reflection so the test works regardless of the exact method name/version.
        try {
            java.lang.reflect.Method getRemaining = iterator.getClass().getMethod("getRemaining");
            Object remaining = getRemaining.invoke(iterator);
            assertEquals("Remaining name should be empty after goToEnd()", "", remaining);
        } catch (NoSuchMethodException ignored) {
            // The method does not exist in this version of NameIterator – nothing to assert.
        } catch (Exception e) {
            fail("Unexpected exception while invoking getRemaining(): " + e);
        }

        // Calling next() now must throw NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() after goToEnd() should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected behaviour
        }
    }
}
