package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilderCustomizer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests the {@link SmallRyeConfigBuilder#build()} method.
 *
 * The test verifies two things:
 * <ul>
 *   <li>The method returns a non‑null {@link SmallRyeConfig} instance.</li>
 *   <li>All registered {@link SmallRyeConfigBuilderCustomizer}s are invoked (their {@code configBuilder}
 *       method is called with the builder instance).</li>
 * </ul>
 */
public class SmallRyeConfigBuilder_build_71_SBTest {

    @Test
    public void testBuild() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Create a mock customizer and make it return a priority (required for sorting)
        SmallRyeConfigBuilderCustomizer mockCustomizer = Mockito.mock(SmallRyeConfigBuilderCustomizer.class);
        Mockito.when(mockCustomizer.priority()).thenReturn(0);

        // Inject the mock into the builder's private 'customizers' list via reflection
        Field customizersField = SmallRyeConfigBuilder.class.getDeclaredField("customizers");
        customizersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SmallRyeConfigBuilderCustomizer> customizers = (List<SmallRyeConfigBuilderCustomizer>) customizersField.get(builder);
        customizers.add(mockCustomizer);

        // Build the configuration
        SmallRyeConfig config = builder.build();

        // Verify that the builder returned a non‑null SmallRyeConfig instance
        assertNotNull("build() should return a non‑null SmallRyeConfig", config);
        assertTrue("Returned object should be an instance of SmallRyeConfig", config instanceof SmallRyeConfig);

        // Verify that the mock customizer's configBuilder method was invoked exactly once with the builder
        Mockito.verify(mockCustomizer, Mockito.times(1)).configBuilder(builder);
    }
}
