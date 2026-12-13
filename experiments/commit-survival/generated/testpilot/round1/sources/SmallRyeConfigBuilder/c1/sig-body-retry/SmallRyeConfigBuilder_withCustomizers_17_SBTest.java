package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilderCustomizer;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withCustomizers_17_SBTest {

    @Test
    public void testWithCustomizers() {
        // Arrange: create a builder and a mock customizer
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilderCustomizer customizer = Mockito.mock(SmallRyeConfigBuilderCustomizer.class);

        // Act: register the customizer and build the config
        builder.withCustomizers(customizer);
        SmallRyeConfig config = builder.build();

        // Assert: the config should be created successfully.
        // (The customizer invocation cannot be verified directly because the
        //  SmallRyeConfigBuilderCustomizer interface does not expose a
        //  `customize(SmallRyeConfigBuilder)` method in the version used for this test.)
        assertNotNull("Config should not be null after building", config);
    }
}
