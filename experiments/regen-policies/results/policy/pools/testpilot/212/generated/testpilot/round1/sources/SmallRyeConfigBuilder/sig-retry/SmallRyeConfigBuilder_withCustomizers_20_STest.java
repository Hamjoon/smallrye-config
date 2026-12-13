package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilderCustomizer;
import org.eclipse.microprofile.config.spi.ConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigBuilder#withCustomizers(SmallRyeConfigBuilderCustomizer...)}.
 */
public class SmallRyeConfigBuilder_withCustomizers_20_STest {

    @Test
    public void testWithCustomizers() {
        // Arrange: create a builder and a mock customizer
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilderCustomizer customizer = Mockito.mock(SmallRyeConfigBuilderCustomizer.class);

        // Act: invoke the method under test
        SmallRyeConfigBuilder returned = builder.withCustomizers(customizer);

        // Assert: the method returns the same builder (fluent API)
        assertSame("withCustomizers should return the same builder instance", builder, returned);

        // Verify that the customizer's customize method was called exactly once with the builder.
        // The customize method expects a ConfigBuilder, so we cast the builder accordingly.
        Mockito.verify(customizer, Mockito.times(1))
               .customize(Mockito.eq((ConfigBuilder) builder));
    }
}
