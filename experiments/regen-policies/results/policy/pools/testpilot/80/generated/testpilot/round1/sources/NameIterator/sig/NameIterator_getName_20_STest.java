package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link NameIterator#getName()}.
 */
public class NameIterator_getName_20_STest {

    @Test
    public void testGetName() {
        // Arrange: create a NameIterator with a complex property name
        String originalName = "my.service[0].config-value";
        NameIterator iterator = new NameIterator(originalName);

        // Act & Assert: getName() should return the exact string supplied to the constructor
        assertThat("The iterator should return the original name", iterator.getName(),
                Matchers.equalTo(originalName));

        // Additionally, after advancing the iterator, getName() must still return the original name
        if (iterator.hasNext()) {
            iterator.next(); // advance to first segment
        }
        assertThat("After iteration, getName() must still return the original name",
                iterator.getName(), Matchers.equalTo(originalName));
    }
}
