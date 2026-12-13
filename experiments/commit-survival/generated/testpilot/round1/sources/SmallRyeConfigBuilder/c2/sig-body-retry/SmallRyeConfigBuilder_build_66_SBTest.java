package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilderCustomizer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.InOrder;
import org.mockito.Mockito;

/**
 * Tests the {@link SmallRyeConfigBuilder#build()} method.
 *
 * The test verifies that:
 * <ul>
 *   <li>A {@link SmallRyeConfig} instance is returned.</li>
 *   <li>All registered {@link SmallRyeConfigBuilderCustomizer}s are invoked.</li>
 *   <li>Customizers are invoked in the order defined by their {@code priority()} values
 *       (higher priority first, as defined by the current SmallRye Config implementation).</li>
 * </ul>
 */
public class SmallRyeConfigBuilder_build_66_SBTest {

    @Test
    public void testBuild() {
        // Create the builder under test
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Mock two customizers with distinct priorities
        SmallRyeConfigBuilderCustomizer lowPriority = Mockito.mock(SmallRyeConfigBuilderCustomizer.class);
        SmallRyeConfigBuilderCustomizer highPriority = Mockito.mock(SmallRyeConfigBuilderCustomizer.class);

        Mockito.when(lowPriority.priority()).thenReturn(5);
        Mockito.when(highPriority.priority()).thenReturn(10);

        // Register the customizers with the builder.
        // The current SmallRyeConfigBuilder API provides a var‑args method `withCustomizers`.
        builder.withCustomizers(lowPriority, highPriority);

        // Build the configuration
        SmallRyeConfig config = builder.build();

        // Basic sanity check – a non‑null SmallRyeConfig must be returned
        assertNotNull("build() should return a non‑null SmallRyeConfig", config);
        assertTrue("Returned object should be an instance of SmallRyeConfig", config instanceof SmallRyeConfig);

        // Verify that the customizers were invoked in priority order.
        // SmallRyeConfigBuilder sorts customizers by descending priority, so the higher‑priority
        // customizer (priority 10) is invoked before the lower‑priority one (priority 5).
        InOrder inOrder = Mockito.inOrder(highPriority, lowPriority);
        inOrder.verify(highPriority).configBuilder(builder);
        inOrder.verify(lowPriority).configBuilder(builder);

        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(lowPriority, highPriority);
    }
}
