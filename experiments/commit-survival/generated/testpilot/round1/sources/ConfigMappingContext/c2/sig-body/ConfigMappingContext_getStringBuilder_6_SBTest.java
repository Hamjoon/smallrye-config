package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link ConfigMappingContext#getStringBuilder()}.
 */
public class ConfigMappingContext_getStringBuilder_6_SBTest {

    @Test
    public void testGetStringBuilder() {
        // Arrange: create the collaborators required by the builder
        Config config = Mockito.mock(Config.class);
        ConfigMapping mapping = Mockito.mock(ConfigMapping.class);
        StringBuilder expected = new StringBuilder("initial");

        // Build a ConfigMappingContext that uses the supplied StringBuilder
        ConfigMappingContext context = ConfigMappingContext.builder()
                .withConfig(config)
                .withMapping(mapping)
                .withStringBuilder(expected)
                .build();

        // Act: retrieve the StringBuilder from the context
        StringBuilder actual = context.getStringBuilder();

        // Assert: the returned instance is the same one that was supplied
        assertSame("The StringBuilder returned by getStringBuilder() should be the exact instance supplied to the builder",
                expected, actual);
    }
}
