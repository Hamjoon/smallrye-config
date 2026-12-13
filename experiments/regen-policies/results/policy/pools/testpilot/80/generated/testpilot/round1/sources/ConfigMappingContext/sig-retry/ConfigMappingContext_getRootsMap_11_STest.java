package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingObject;
import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ConfigMappingContext#getRootsMap()}.
 */
public class ConfigMappingContext_getRootsMap_11_STest {

    // Simple config‑mapping interface used only for the test
    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String hello();
    }

    @Test
    public void testGetRootsMap() {
        // -----------------------------------------------------------------
        // Arrange – create a mock Config that returns a value for the
        // property that will be mapped by MyConfig.  The actual value is
        // irrelevant for the purpose of this test; we only need a Config
        // instance so that the builder can be invoked.
        // -----------------------------------------------------------------
        Config mockConfig = mock(Config.class);
        when(mockConfig.getValue("my.hello", String.class)).thenReturn("world");

        // -----------------------------------------------------------------
        // Act – build a ConfigMappingContext that knows about MyConfig.
        // -----------------------------------------------------------------
        // In the version of SmallRye Config used for the kata the builder
        // is obtained via ConfigMappingContext.builder(Config) rather than a
        // no‑arg builder().
        ConfigMappingContext context = ConfigMappingContext.builder(mockConfig)
                .withMappingInterface(MyConfig.class)
                .build();

        // -----------------------------------------------------------------
        // Assert – the roots map must contain an entry for MyConfig and the
        // inner map must contain the root ConfigMappingObject (key = "").
        // -----------------------------------------------------------------
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = context.getRootsMap();

        // The outer map must contain exactly one entry for MyConfig
        assertTrue("Roots map should contain MyConfig class", rootsMap.containsKey(MyConfig.class));

        Map<String, ConfigMappingObject> innerMap = rootsMap.get(MyConfig.class);
        assertNotNull("Inner map for MyConfig must not be null", innerMap);

        // The root object is stored under the empty string key
        assertTrue("Inner map must contain the root key \"\"", innerMap.containsKey(""));

        ConfigMappingObject rootObject = innerMap.get("");
        assertNotNull("Root ConfigMappingObject must not be null", rootObject);

        // The root object should be associated with the MyConfig interface
        // In the current API the method is called getInterface()
        assertEquals("Root object should be linked to MyConfig interface",
                MyConfig.class, rootObject.getInterface());
    }
}
