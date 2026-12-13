package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class Expressions_withoutExpansion_2_SBTest {

    @Test
    public void testWithoutExpansion() {
        // Arrange: a flag that will be set when the runnable is executed
        AtomicBoolean ran = new AtomicBoolean(false);

        // Act: invoke the method under test
        Expressions.withoutExpansion(() -> ran.set(true));

        // Assert: the runnable was indeed executed
        assertTrue("The runnable should have been executed inside withoutExpansion", ran.get());
    }
}
