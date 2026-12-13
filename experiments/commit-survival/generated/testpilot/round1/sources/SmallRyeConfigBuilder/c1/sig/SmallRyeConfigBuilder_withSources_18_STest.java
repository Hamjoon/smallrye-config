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
public class SmallRyeConfigBuilder_withSources_18_STest {

    @Test
    public void testWithSources() {
        // Create first mock ConfigSource with lower ordinal
        ConfigSource lowOrdinalSource = Mockito.mock(ConfigSource.class);
        Mockito.when(lowOrdinalSource.getOrdinal()).thenReturn(100);
        Mockito.when(lowOrdinalSource.getName()).thenReturn("low");
        Map<String, String> lowProps = Collections.singletonMap("my.prop", "value1");
        Mockito.when(lowOrdinalSource.getProperties()).thenReturn(lowProps);
        Mockito.when(lowOrdinalSource.getValue("my.prop")).thenReturn("value1");
        Mockito.when(lowOrdinalSource.getKeys()).thenReturn(lowProps.keySet());

        // Create second mock ConfigSource with higher ordinal (should win)
        ConfigSource highOrdinalSource = Mockito.mock(ConfigSource.class);
        Mockito.when(highOrdinalSource.getOrdinal()).thenReturn(200);
        Mockito.when(highOrdinalSource.getName()).thenReturn("high");
        Map<String, String> highProps = Collections.singletonMap("my.prop", "value2");
        Mockito.when(highOrdinalSource.getProperties()).thenReturn(highProps);
        Mockito.when(highOrdinalSource.getValue("my.prop")).thenReturn("value2");
        Mockito.when(highOrdinalSource.getKeys()).thenReturn(highProps.keySet());

        // Build the configuration using withSources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returnedBuilder = builder.withSources(lowOrdinalSource, highOrdinalSource);

        // Verify fluent API returns the same builder instance
        assertSame("withSources should return the same builder instance", builder, returnedBuilder);

        // Build the config
        SmallRyeConfig config = builder.build();

        // The value from the higher‑ordinal source must win
        assertEquals("value2", config.getValue("my.prop"));

        // Ensure both sources are present in the config's source list (order not important)
        boolean lowFound = config.getConfigSources().stream()
                .anyMatch(cs -> cs.getName().equals("low"));
        boolean highFound = config.getConfigSources().stream()
                .anyMatch(cs -> cs.getName().equals("high"));
        assertTrue("Low‑ordinal source should be present", lowFound);
        assertTrue("High‑ordinal source should be present", highFound);
    }
}
