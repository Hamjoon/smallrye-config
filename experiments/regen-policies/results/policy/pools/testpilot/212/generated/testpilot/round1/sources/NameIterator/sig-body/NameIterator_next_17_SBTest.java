package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the {@code NameIterator#next()} method.
 *
 * The test verifies that the internal cursor (the private {@code pos} field)
 * is advanced to the value returned by the private {@code getNextEnd()} method.
 * It checks the behaviour for a name that contains a separator and for a name
 * that does not contain any separator.
 */
public class NameIterator_next_17_SBTest {

    @Test
    public void testNext() throws Exception {
        // --------------------------------------------------------------------
        // 1) Name that contains a separator (e.g. "foo.bar")
        // --------------------------------------------------------------------
        NameIterator iteratorWithSep = new NameIterator("foo.bar");

        // Access the private 'pos' field
        Field posField = NameIterator.class.getDeclaredField("pos");
        posField.setAccessible(true);
        int initialPos = (int) posField.get(iteratorWithSep);

        // Access the private 'getNextEnd' method
        Method getNextEnd = NameIterator.class.getDeclaredMethod("getNextEnd");
        getNextEnd.setAccessible(true);
        int expectedPos = (int) getNextEnd.invoke(iteratorWithSep);

        // Invoke the method under test
        iteratorWithSep.next();

        int afterPos = (int) posField.get(iteratorWithSep);
        assertEquals("The position after next() should match getNextEnd()", expectedPos, afterPos);
        assertTrue("The position should have moved forward", afterPos > initialPos);

        // --------------------------------------------------------------------
        // 2) Name that does NOT contain a separator (e.g. "foobar")
        // --------------------------------------------------------------------
        NameIterator iteratorNoSep = new NameIterator("foobar");

        int initialPosNoSep = (int) posField.get(iteratorNoSep);
        int expectedPosNoSep = (int) getNextEnd.invoke(iteratorNoSep);

        iteratorNoSep.next();

        int afterPosNoSep = (int) posField.get(iteratorNoSep);
        assertEquals("For a name without separators, next() should move to the end",
                expectedPosNoSep, afterPosNoSep);
        assertTrue("The position should have moved forward", afterPosNoSep > initialPosNoSep);
    }
}
