package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfigBuilder#withSources(ConfigSource...)}.
 */
public class SmallRyeConfigBuilder_withSources_18_SBTest {

    @Test
    public void testWithSources() {
        // Prepare two distinct ConfigSource instances
        Map<String, String> props1 = Collections.singletonMap("test.prop1", "value1");
        ConfigSource source1 = Mockito.mock(ConfigSource.class);
        Mockito.when(source1.getName()).thenReturn("source1");
        Mockito.when(source1.getOrdinal()).thenReturn(100);
        Mockito.when(source1.getProperties()).thenReturn(props1);
        Mockito.when(source1.getValue("test.prop1")).thenAnswer(invocation -> props1.get("test.prop1"));

        Map<String, String> props2 = Collections.singletonMap("test.prop2", "value2");
        ConfigSource source2 = Mockito.mock(ConfigSource.class);
        Mockito.when(source2.getName()).thenReturn("source2");
        Mockito.when(source2.getOrdinal()).thenReturn(200);
        Mockito.when(source2.getProperties()).thenReturn(props2);
        Mockito.when(source2.getValue("test.prop2")).thenAnswer(invocation -> props2.get("test.prop2"));

        // Build the configuration using the builder's withSources method
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source1, source2)
                .build();

        // Verify that values from both sources are visible in the resulting config
        assertThat(config.getValue("test.prop1", String.class), is("value1"));
        assertThat(config.getValue("test.prop2", String.class), is("value2"));

        // Verify that a non‑existent key is not present
        assertFalse(config.getOptionalValue("non.existent", String.class).isPresent());
    }
}
