package io.smallrye.config;

import io.smallrye.config.ConfigMappingProvider;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMappingObject;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests {@link ConfigMappingProvider#mapConfiguration(SmallRyeConfig)}.
 */
public class ConfigMappingProvider_mapConfiguration_2_STest {

    // a dummy config‑mapping class – the actual annotation is not required for the test
    interface DummyConfig {}

    @Test
    public void testMapConfiguration() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare the mocks that the provider will interact with
        // -----------------------------------------------------------------
        // a) SmallRyeConfig mock – it must return a ConfigMappingLoader
        SmallRyeConfig config = mock(SmallRyeConfig.class);
        ConfigMappingLoader loader = mock(ConfigMappingLoader.class);
        when(config.getConfigMappingLoader()).thenReturn(loader);

        // b) ConfigMappings mock – it must expose the config classes it knows about
        ConfigMappings mappings = mock(ConfigMappings.class);
        Set<Class<?>> configClasses = Collections.singleton(DummyConfig.class);
        when(mappings.getConfigClasses()).thenReturn(configClasses);

        // c) The ConfigClassWithPrefix instance that describes the dummy mapping
        ConfigClassWithPrefix classWithPrefix = new ConfigClassWithPrefix("dummy.prefix", DummyConfig.class);
        when(mappings.getConfigClassWithPrefix(DummyConfig.class)).thenReturn(classWithPrefix);

        // d) Loader returns the prepared ConfigMappings
        when(loader.loadMappings(config)).thenReturn(mappings);

        // -----------------------------------------------------------------
        // 2. Invoke the method under test
        // -----------------------------------------------------------------
        ConfigMappingProvider provider = new ConfigMappingProvider();
        Map<Class<?>, Map<String, ConfigMappingObject>> result = provider.mapConfiguration(config);

        // -----------------------------------------------------------------
        // 3. Verify the result
        // -----------------------------------------------------------------
        assertNotNull("Result map must not be null", result);
        assertTrue("Result must contain the DummyConfig key", result.containsKey(DummyConfig.class));

        Map<String, ConfigMappingObject> inner = result.get(DummyConfig.class);
        assertNotNull("Inner map for DummyConfig must not be null", inner);
        assertTrue("Inner map must contain the expected prefix", inner.containsKey("dummy.prefix"));

        ConfigMappingObject mappingObject = inner.get("dummy.prefix");
        assertNotNull("Mapping object for the prefix must not be null", mappingObject);
        // The concrete type of ConfigMappingObject is internal; we only assert that it is an instance.
        assertTrue("Mapping object must be a ConfigMappingObject", mappingObject instanceof ConfigMappingObject);
    }
}
