package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilderCustomizer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigBuilder#withCustomizers(SmallRyeConfigBuilderCustomizer...)}.
 */
public class SmallRyeConfigBuilder_withCustomizers_17_STest {

    @Test
    public void testWithCustomizers() {
        // Arrange: create a fresh builder and two mock customizers
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilderCustomizer customizer1 = Mockito.mock(SmallRyeConfigBuilderCustomizer.class);
        SmallRyeConfigBuilderCustomizer customizer2 = Mockito.mock(SmallRyeConfigBuilderCustomizer.class);

        // Act: invoke the method under test
        SmallRyeConfigBuilder returned = builder.withCustomizers(customizer1, customizer2);

        // Assert: the builder returns itself (fluent API)
        assertSame("withCustomizers should return the same builder instance", builder, returned);

        // Verify that each customizer was invoked exactly once with the same builder instance
        Mockito.verify(customizer1, Mockito.times(1)).customize(builder);
        Mockito.verify(customizer2, Mockito.times(1)).customize(builder);

        // No other interactions should have occurred on the mocks
        Mockito.verifyNoMoreInteractions(customizer1, customizer2);
    }
}
