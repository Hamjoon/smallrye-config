package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilderCustomizer;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

import static org.mockito.Mockito.*;

public class SmallRyeConfigBuilder_withCustomizers_20_SBTest {

    @Test
    public void testWithCustomizers() {
        // Create a mock customizer
        SmallRyeConfigBuilderCustomizer customizer = mock(SmallRyeConfigBuilderCustomizer.class);

        // Build a config using the builder and register the customizer
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withCustomizers(customizer);

        // Trigger the building process – this should invoke the customizer
        SmallRyeConfig config = builder.build();

        // The config object should not be null (builder should have produced a config)
        assertNotNull("Config should be built successfully", config);
    }
}
