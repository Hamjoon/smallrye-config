package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilderCustomizer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests the {@link SmallRyeConfigBuilder#build()} method.
 *
 * The test verifies that:
 * <ul>
 *   <li>A {@link SmallRyeConfig} instance is returned.</li>
 *   <li>Any customizer added to the builder is invoked exactly once.</li>
 *   <li>The customizer receives the same builder instance that is used for the build.</li>
 * </ul>
 */
public class SmallRyeConfigBuilder_build_66_SBTest {

    @Test
    public void testBuild() {
        // Arrange ------------------------------------------------------------
        // Create a builder. We do not call addDiscoveredCustomizers() so that no
        // automatically discovered customizers interfere with the test.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // A flag that the customizer will set when its configBuilder method is called.
        AtomicBoolean customizerInvoked = new AtomicBoolean(false);

        // Mock a customizer.
        SmallRyeConfigBuilderCustomizer customizer = mock(SmallRyeConfigBuilderCustomizer.class);
        // The priority is used for sorting; any value works.
        when(customizer.priority()).thenReturn(10);
        // When configBuilder is called, set the flag and assert the builder instance is the same.
        doAnswer(invocation -> {
            SmallRyeConfigBuilder passedBuilder = invocation.getArgument(0);
            assertSame("Customizer should receive the same builder instance", builder, passedBuilder);
            customizerInvoked.set(true);
            return null;
        }).when(customizer).configBuilder(any(SmallRyeConfigBuilder.class));

        // Register the mock customizer with the builder.
        builder.withCustomizers(customizer);

        // Act ----------------------------------------------------------------
        SmallRyeConfig config = builder.build();

        // Assert -------------------------------------------------------------
        // The build method must return a non‑null SmallRyeConfig.
        assertNotNull("build() should return a SmallRyeConfig instance", config);
        assertTrue("Returned object should be an instance of SmallRyeConfig", config instanceof SmallRyeConfig);

        // The customizer must have been invoked exactly once.
        assertTrue("Customizer's configBuilder method should have been called", customizerInvoked.get());
        verify(customizer, times(1)).configBuilder(builder);
        verify(customizer, times(1)).priority();
    }
}
