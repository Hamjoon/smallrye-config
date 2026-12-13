package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Map;
import java.util.Collections;

/**
 * Fixed test for {@link ConfigurableConfigSource#getProperties()}.
 *
 * <p>The original test failed with a {@code NullPointerException} because the default
 * implementation of {@code getProperties()} accesses the {@code ConfigSourceFactory}
 * associated with the source. When the source is a Mockito mock the factory is {@code null}
 * unless it is explicitly stubbed. This version stubs {@code getFactory()} to return a
 * mock {@code ConfigSourceFactory} with a non‑null {@code getPriority()} implementation,
 * allowing the default {@code getProperties()} logic to execute correctly.</p>
 */
public class ConfigurableConfigSource_getProperties_1_SBTest {

    @Test
    public void testGetProperties() {
        // Create a mock that uses real default methods for ConfigurableConfigSource
        ConfigurableConfigSource source = Mockito.mock(ConfigurableConfigSource.class, Mockito.CALLS_REAL_METHODS);

        // Stub the abstract methods required by ConfigSource
        Mockito.when(source.getOrdinal()).thenReturn(100);
        Mockito.when(source.getName()).thenReturn("test-source");
        Mockito.when(source.getValue(Mockito.anyString())).thenReturn(null);
        Mockito.when(source.getPropertyNames()).thenReturn(Collections.emptySet());

        // Stub the factory used by the default getProperties implementation
        ConfigSourceFactory factory = Mockito.mock(ConfigSourceFactory.class);
        Mockito.when(factory.getPriority()).thenReturn(0);
        Mockito.when(source.getFactory()).thenReturn(factory);

        // First call – should return a non‑null, empty map
        Map<String, String> props1 = source.getProperties();
        assertNotNull("Properties map should not be null", props1);
        assertTrue("Properties map should be empty", props1.isEmpty());

        // Second call – should return a new map instance (default implementation creates a new HashMap each time)
        Map<String, String> props2 = source.getProperties();
        assertNotSame("Each call to getProperties should return a distinct map instance", props1, props2);

        // Modifying one map must not affect the other
        props1.put("key", "value");
        assertTrue("Modified map should contain the new entry", props1.containsKey("key"));
        assertFalse("The second map should not reflect changes made to the first map", props2.containsKey("key"));
    }
}
