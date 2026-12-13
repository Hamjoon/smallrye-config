package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getBuilder_4_SBTest {

    @Test
    public void testGetBuilder() {
        // Arrange
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Act
        SmallRyeConfigBuilder builder1 = resolver.getBuilder();
        SmallRyeConfigBuilder builder2 = resolver.getBuilder();

        // Assert
        // The builder must not be null
        assertNotNull("The builder returned by getBuilder() must not be null", builder1);
        // It must be an instance of SmallRyeConfigBuilder
        assertTrue("The builder must be an instance of SmallRyeConfigBuilder",
                builder1 instanceof SmallRyeConfigBuilder);
        // Each call must return a new builder instance (no caching)
        assertNotSame("Two successive calls to getBuilder() must return distinct instances",
                builder1, builder2);
    }
}
