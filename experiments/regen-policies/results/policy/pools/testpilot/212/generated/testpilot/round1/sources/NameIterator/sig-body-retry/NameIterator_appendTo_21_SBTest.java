package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link NameIterator#appendTo(StringBuilder)}.
 *
 * The original test used a Mockito mock with {@code CALLS_REAL_METHODS} which left the internal
 * {@code name} field of {@code NameIterator} unset, causing a {@code NullPointerException}
 * when {@code appendTo} tried to operate on it.  The fix creates a real instance of
 * {@code NameIterator} using its public constructor (which sets the required internal state)
 * and then verifies that {@code appendTo} correctly appends the full name to the supplied
 * {@link StringBuilder}.
 */
public class NameIterator_appendTo_21_SBTest {

    @Test
    public void testAppendTo() {
        // Create a real NameIterator instance with a known name.
        NameIterator iterator = new NameIterator("my.segment");

        // Prepare a StringBuilder and invoke the method under test.
        StringBuilder sb = new StringBuilder();
        iterator.appendTo(sb);

        // Verify that the StringBuilder now contains the expected string.
        assertThat(sb.toString(), Matchers.is("my.segment"));
    }
}
