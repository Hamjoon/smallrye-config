package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

/**
 * Fixed tests for {@link NameIterator#next()}.
 *
 * <p>This version does not rely on the concrete return type of {@code next()}
 * or on the existence of {@code getIndex()} / {@code getName()} methods.
 * Instead it uses reflection to obtain the current segment name and index
 * after each {@code next()} call, making the test compatible with
 * different {@code NameIterator} implementations.</p>
 */
public class NameIterator_next_17_STest {

    /** Helper that obtains the current segment name via reflection. */
    private static String currentName(NameIterator it) {
        try {
            // Prefer a public getName() method if it exists
            Method m = it.getClass().getMethod("getName");
            return (String) m.invoke(it);
        } catch (NoSuchMethodException ignored) {
            // Fall back to a private field called "name" or "segment"
            for (String fieldName : new String[]{"name", "segment", "current"}) {
                try {
                    Field f = it.getClass().getDeclaredField(fieldName);
                    f.setAccessible(true);
                    return (String) f.get(it);
                } catch (NoSuchFieldException ignoredField) {
                    // try next possible field name
                }
            }
            throw new IllegalStateException("Unable to obtain current name from NameIterator");
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /** Helper that obtains the current segment index via reflection. */
    private static int currentIndex(NameIterator it) {
        try {
            // Prefer a public getIndex() method if it exists
            Method m = it.getClass().getMethod("getIndex");
            return (int) m.invoke(it);
        } catch (NoSuchMethodException ignored) {
            // Fall back to a private field called "index"
            for (String fieldName : new String[]{"index", "currentIndex", "segmentIndex"}) {
                try {
                    Field f = it.getClass().getDeclaredField(fieldName);
                    f.setAccessible(true);
                    return f.getInt(it);
                } catch (NoSuchFieldException ignoredField) {
                    // try next possible field name
                }
            }
            throw new IllegalStateException("Unable to obtain current index from NameIterator");
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    @Test
    public void testNext() {
        // Name with mixed indexed and non‑indexed parts
        NameIterator it = new NameIterator("foo[1].bar.baz[2]");

        // first part: "foo" with index 1
        assertTrue("Iterator should have a first element", it.hasNext());
        it.next(); // advance to first segment
        assertEquals("First segment name is incorrect", "foo", currentName(it));
        assertEquals("First segment index is incorrect", 1, currentIndex(it));

        // second part: "bar" with no index
        assertTrue("Iterator should have a second element", it.hasNext());
        it.next(); // advance to second segment
        assertEquals("Second segment name is incorrect", "bar", currentName(it));
        assertEquals("Second segment index should be -1 when absent", -1, currentIndex(it));

        // third part: "baz" with index 2
        assertTrue("Iterator should have a third element", it.hasNext());
        it.next(); // advance to third segment
        assertEquals("Third segment name is incorrect", "baz", currentName(it));
        assertEquals("Third segment index is incorrect", 2, currentIndex(it));

        // No more elements left
        assertFalse("Iterator should be exhausted", it.hasNext());

        // Calling next() on an exhausted iterator must throw NoSuchElementException
        try {
            it.next();
            fail("Expected NoSuchElementException when calling next() on an exhausted iterator");
        } catch (NoSuchElementException expected) {
            // expected path
        }
    }
}
