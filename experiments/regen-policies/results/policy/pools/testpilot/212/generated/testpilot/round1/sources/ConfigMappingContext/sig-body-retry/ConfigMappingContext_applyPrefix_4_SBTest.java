package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigMappingContext#applyPrefix(String)}.
 */
public class ConfigMappingContext_applyPrefix_4_SBTest {

    @Test
    public void testApplyPrefix() throws Exception {
        // Arrange – create a context with mocked collaborators
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        SmallRyeConfigBuilder.MappingBuilder mappingBuilder = Mockito.mock(SmallRyeConfigBuilder.MappingBuilder.class);
        ConfigMappingContext context = new ConfigMappingContext(config, mappingBuilder);

        // Act – apply a first prefix
        context.applyPrefix("first.prefix");

        // Assert – the internal nameBuilder now contains the first prefix
        Field nameBuilderField = ConfigMappingContext.class.getDeclaredField("nameBuilder");
        nameBuilderField.setAccessible(true);
        StringBuilder sb = (StringBuilder) nameBuilderField.get(context);
        assertEquals("first.prefix", sb.toString());

        // Act – apply a second prefix, which should replace the previous content
        context.applyPrefix("second.prefix");

        // Assert – the internal nameBuilder now contains the second prefix only
        assertEquals("second.prefix", sb.toString());
    }
}
