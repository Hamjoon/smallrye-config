package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilderCustomizer;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigBuilder#withCustomizers(SmallRyeConfigBuilderCustomizer[])}.
 */
public class SmallRyeConfigBuilder_withCustomizers_20_SBTest {

    @Test
    public void testWithCustomizers() {
        // Create a mock customizer that adds a default property to the builder when invoked
        SmallRyeConfigBuilderCustomizer customizer = Mockito.mock(SmallRyeConfigBuilderCustomizer.class);
        Mockito.doAnswer(invocation -> {
            SmallRyeConfigBuilder builder = invocation.getArgument(0);
            // The builder API provides a withDefaultValue method; we use it to inject a property
            builder.withDefaultValue("custom.key", "customValue");
            return null;
        }).when(customizer).customize(Mockito.any(SmallRyeConfigBuilder.class));

        // Build the configuration using the customizer
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withCustomizers(customizer);
        SmallRyeConfig config = builder.build();

        // Verify that the customizer was actually called
        Mockito.verify(customizer).customize(builder);

        // Verify that the property added by the customizer is present in the resulting config
        assertEquals("customValue", config.getValue("custom.key", String.class));
    }
}
