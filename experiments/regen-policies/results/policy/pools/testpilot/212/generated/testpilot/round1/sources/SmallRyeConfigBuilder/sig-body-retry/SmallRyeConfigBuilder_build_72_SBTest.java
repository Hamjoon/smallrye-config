package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilderCustomizer;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.InOrder;
import org.mockito.Mockito;

/**
 * Tests the {@link SmallRyeConfigBuilder#build()} method.
 * The test verifies that:
 * <ul>
 *   <li>A {@link SmallRyeConfig} instance is returned.</li>
 *   <li>Registered {@link SmallRyeConfigBuilderCustomizer}s are invoked in the order
 *       defined by their {@code priority()} (ascending).</li>
 * </ul>
 */
public class SmallRyeConfigBuilder_build_72_SBTest {

    @Test
    public void testBuild() {
        // Create the builder – we do not enable discovery of customizers to keep the test deterministic
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Mock two customizers with different priorities
        SmallRyeConfigBuilderCustomizer lowPriority = Mockito.mock(SmallRyeConfigBuilderCustomizer.class);
        SmallRyeConfigBuilderCustomizer highPriority = Mockito.mock(SmallRyeConfigBuilderCustomizer.class);

        Mockito.when(lowPriority.priority()).thenReturn(5);   // lower number = higher precedence
        Mockito.when(highPriority.priority()).thenReturn(10);

        // Register the customizers (order of registration does not matter).
        // The builder API provides a var‑args method for adding customizers.
        builder.withCustomizers(highPriority, lowPriority);

        // Build the configuration
        SmallRyeConfig config = builder.build();

        // Basic sanity check – a non‑null SmallRyeConfig is produced
        assertNotNull("Config should not be null", config);
        assertThat(config, instanceOf(SmallRyeConfig.class));

        // Verify that the customizers were invoked in priority order (lowPriority first)
        InOrder inOrder = Mockito.inOrder(lowPriority, highPriority);
        inOrder.verify(lowPriority).configBuilder(builder);
        inOrder.verify(highPriority).configBuilder(builder);

        // Ensure no other interactions occurred
        Mockito.verifyNoMoreInteractions(lowPriority, highPriority);
    }
}
