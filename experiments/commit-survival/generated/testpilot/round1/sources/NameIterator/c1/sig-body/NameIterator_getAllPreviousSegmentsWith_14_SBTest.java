package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NameIterator#getAllPreviousSegmentsWith(String)}.
 */
public class NameIterator_getAllPreviousSegmentsWith_14_SBTest {

    @Test
    public void testGetAllPreviousSegmentsWith() {
        // Create a real NameIterator instance – the constructor argument is the full name.
        NameIterator iterator = new NameIterator("foo.bar");

        // -----------------------------------------------------------------
        // Scenario 1: getPosition() returns -1 (no previous segment)
        // -----------------------------------------------------------------
        // Spy the instance so we can stub getPosition() while keeping the real
        // implementation of getAllPreviousSegmentsWith().
        NameIterator spy = Mockito.spy(iterator);
        Mockito.doReturn(-1).when(spy).getPosition();

        String suffix = "mySuffix";
        String result = spy.getAllPreviousSegmentsWith(suffix);
        // When position is -1 the method should return the suffix unchanged.
        assertEquals("When position is -1 the suffix should be returned unchanged",
                suffix, result);

        // -----------------------------------------------------------------
        // Scenario 2: getPosition() returns a valid index (previous segment exists)
        // -----------------------------------------------------------------
        // For the name "foo.bar", the index of the dot is 3.
        // The expected result is "foo" + "." + suffix -> "foo.mySuffix".
        Mockito.doReturn(3).when(spy).getPosition();

        String expected = "foo." + suffix;
        String actual = spy.getAllPreviousSegmentsWith(suffix);
        assertEquals("When position is 3 the method should prepend the substring before the dot",
                expected, actual);
    }
}
