package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingContext#getNameBuilder()}.
 */
public class ConfigMappingContext_getNameBuilder_8_SBTest {

    @Test
    public void testGetNameBuilder() throws Exception {
        // Mock the collaborators required by the public constructor of ConfigMappingContext
        ConfigMapping mockMapping = Mockito.mock(ConfigMapping.class);
        Config mockConfig = Mockito.mock(Config.class);
        ConfigMappingLoader mockLoader = Mockito.mock(ConfigMappingLoader.class);
        NamingStrategy mockNamingStrategy = Mockito.mock(NamingStrategy.class);

        // Create the context instance using the public constructor
        ConfigMappingContext context = new ConfigMappingContext(
                mockMapping,
                mockConfig,
                mockLoader,
                mockNamingStrategy
        );

        // Use reflection to inject a known StringBuilder into the private field 'nameBuilder'
        Field nameBuilderField = ConfigMappingContext.class.getDeclaredField("nameBuilder");
        nameBuilderField.setAccessible(true);
        StringBuilder injectedBuilder = new StringBuilder("initial");
        nameBuilderField.set(context, injectedBuilder);

        // Verify that getNameBuilder returns the same instance we injected
        StringBuilder returnedBuilder = context.getNameBuilder();
        assertSame("The returned StringBuilder should be the same instance that was injected",
                injectedBuilder, returnedBuilder);

        // Verify that modifications to the returned builder affect the injected one
        returnedBuilder.append("-modified");
        assertEquals("initial-modified", injectedBuilder.toString());
    }
}
