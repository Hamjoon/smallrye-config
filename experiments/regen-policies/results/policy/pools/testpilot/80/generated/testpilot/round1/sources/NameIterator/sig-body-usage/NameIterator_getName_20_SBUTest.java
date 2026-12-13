package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class NameIterator_getName_20_SBUTest {

    @Test
    public void testGetName() {
        // Arrange: create a NameIterator with a known name
        String originalName = "my.config.property";
        NameIterator iterator = new NameIterator(originalName);

        // Act & Assert: getName should return the exact name supplied to the constructor
        assertThat("NameIterator#getName() must return the original name",
                iterator.getName(), Matchers.is(originalName));

        // Additional sanity check: calling other methods should not alter the stored name
        // (if the iterator supports iteration; we guard against NoSuchMethodError)
        try {
            if (iterator.hasNext()) {
                iterator.next();
                assertThat("NameIterator#getName() must remain unchanged after iteration",
                        iterator.getName(), Matchers.is(originalName));
            }
        } catch (NoSuchMethodError | UnsupportedOperationException ignored) {
            // The iterator may not expose hasNext/next in this version; the primary
            // contract of getName() is still verified above.
        }
    }
}
