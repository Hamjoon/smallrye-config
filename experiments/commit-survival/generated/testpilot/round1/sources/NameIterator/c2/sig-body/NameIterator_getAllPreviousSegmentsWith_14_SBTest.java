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
        // Create a real NameIterator instance with a known name.
        // The constructor signature in SmallRye Config is NameIterator(String name).
        NameIterator real = new NameIterator("foo.bar.baz");

        // Spy the instance so we can stub getPosition() while keeping the real 'name' field.
        NameIterator iterator = Mockito.spy(real);

        // --------------------------------------------------------------------
        // Scenario 1: getPosition() returns -1 → the method should return the suffix unchanged.
        // --------------------------------------------------------------------
        Mockito.doReturn(-1).when(iterator).getPosition();
        String resultWhenMinusOne = iterator.getAllPreviousSegmentsWith("suffix");
        assertEquals("When position is -1 the suffix should be returned unchanged",
                "suffix", resultWhenMinusOne);

        // --------------------------------------------------------------------
        // Scenario 2: getPosition() returns a valid index.
        // For the name "foo.bar.baz", the first dot is at index 3.
        // The method should return the substring up to that index, a dot, then the suffix.
        // Expected: "foo.suffix"
        // --------------------------------------------------------------------
        Mockito.doReturn(3).when(iterator).getPosition();
        String resultWhenValid = iterator.getAllPreviousSegmentsWith("suffix");
        assertEquals("When position is 3 the result should be the prefix up to the dot plus the suffix",
                "foo.suffix", resultWhenValid);
    }
}
