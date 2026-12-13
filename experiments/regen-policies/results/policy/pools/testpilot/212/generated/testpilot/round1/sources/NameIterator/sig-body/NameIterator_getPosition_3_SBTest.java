package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class NameIterator_getPosition_3_SBTest {

    @Test
    public void testGetPosition() {
        // Create a NameIterator for a simple dotted name
        NameIterator iterator = new NameIterator("alpha.beta.gamma");

        // Initially the position should be 0 (before any segment is consumed)
        assertThat(iterator.getPosition(), Matchers.is(0));

        // The iterator should have a next segment
        assertTrue(iterator.hasNext());

        // Consume the first segment and verify the position increments to 1
        iterator.next();
        assertThat(iterator.getPosition(), Matchers.is(1));

        // Consume the second segment and verify the position increments to 2
        iterator.next();
        assertThat(iterator.getPosition(), Matchers.is(2));

        // Consume the last segment; after this there is no next segment
        iterator.next();
        assertThat(iterator.getPosition(), Matchers.is(3));

        // After the final segment, hasNext should be false and position stays at the length of the name
        assertFalse(iterator.hasNext());
        assertThat(iterator.getPosition(), Matchers.is(3));
    }
}
