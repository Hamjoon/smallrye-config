package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMapping;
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
        ConfigMapping mapping = Mockito.mock(ConfigMapping.class);
        ConfigMappingLoader loader = Mockito.mock(ConfigMappingLoader.class);
        ConfigMappingContext context = new ConfigMappingContext(mapping, loader, null);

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
