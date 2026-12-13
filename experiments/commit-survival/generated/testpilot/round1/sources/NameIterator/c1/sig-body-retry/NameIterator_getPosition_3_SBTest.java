package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NameIterator_getPosition_3_SBTest {

    @Test
    public void testGetPosition() {
        // Create a NameIterator for a simple dotted name
        NameIterator iterator = new NameIterator("alpha.beta.gamma");

        // Initially the iterator has not moved – position should be 0
        assertThat("Initial position", iterator.getPosition(), is(0));

        // After the first call to next() the position should be > 0
        iterator.next();                                 // move to "alpha"
        String first = iterator.getCurrent();            // retrieve current segment
        assertThat("First segment", first, is("alpha"));
        int posAfterFirst = iterator.getPosition();
        assertThat("Position after first segment", posAfterFirst, greaterThan(0));

        // After the second call to next() the position should increase further
        iterator.next();                                 // move to "beta"
        String second = iterator.getCurrent();
        assertThat("Second segment", second, is("beta"));
        int posAfterSecond = iterator.getPosition();
        assertThat("Position after second segment", posAfterSecond, greaterThan(posAfterFirst));

        // After the third call to next() the iterator should be at the end of the string
        iterator.next();                                 // move to "gamma"
        String third = iterator.getCurrent();
        assertThat("Third segment", third, is("gamma"));
        int posAfterThird = iterator.getPosition();
        assertThat("Position after third segment", posAfterThird, is("alpha.beta.gamma".length()));

        // The iterator should now report no further elements
        assertFalse("No more elements", iterator.hasNext());
    }
}
