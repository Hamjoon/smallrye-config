package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link Expressions#withoutExpansion(Runnable)}.
 */
public class Expressions_withoutExpansion_2_SBUTest {

    @Test
    public void testWithoutExpansion() {
        // Arrange: create a mock Runnable
        Runnable mockRunnable = Mockito.mock(Runnable.class);

        // Act: invoke the method under test
        Expressions.withoutExpansion(mockRunnable);

        // Assert: the runnable's run() method must have been called exactly once
        Mockito.verify(mockRunnable, Mockito.times(1)).run();
    }
}
