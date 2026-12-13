package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilderCustomizer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SmallRyeConfigBuilder_withCustomizers_17_STest {

    @Test
    public void testWithCustomizers() {
        // Arrange: create a builder and a mock customizer
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilderCustomizer customizer = mock(SmallRyeConfigBuilderCustomizer.class);

        // Act: invoke withCustomizers
        SmallRyeConfigBuilder returned = builder.withCustomizers(customizer);

        // Assert: the method returns the same builder (fluent API)
        assertSame("withCustomizers should return the same builder instance", builder, returned);

        // Verify that the customizer's customize method was called exactly once with the builder
        verify(customizer, times(1)).customize(builder);
        // No other interactions should have occurred
        verifyNoMoreInteractions(customizer);
    }
}
