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
public class SmallRyeConfigBuilder_withSources_21_STest {

    @Test
    public void testWithSources() {
        // ----- arrange -------------------------------------------------------
        // first mock source
        ConfigSource source1 = Mockito.mock(ConfigSource.class);
        Map<String, String> props1 = Collections.singletonMap("key1", "value1");
        Mockito.when(source1.getName()).thenReturn("source1");
        Mockito.when(source1.getOrdinal()).thenReturn(100);
        Mockito.when(source1.getProperties()).thenReturn(props1);
        Mockito.when(source1.getValue("key1")).thenReturn("value1");
        Mockito.when(source1.getValue(Mockito.anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return props1.get(key);
        });

        // second mock source
        ConfigSource source2 = Mockito.mock(ConfigSource.class);
        Map<String, String> props2 = Collections.singletonMap("key2", "value2");
        Mockito.when(source2.getName()).thenReturn("source2");
        Mockito.when(source2.getOrdinal()).thenReturn(200);
        Mockito.when(source2.getProperties()).thenReturn(props2);
        Mockito.when(source2.getValue("key2")).thenReturn("value2");
        Mockito.when(source2.getValue(Mockito.anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return props2.get(key);
        });

        // ----- act -----------------------------------------------------------
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(source1, source2);
        SmallRyeConfig config = builder.build();

        // ----- assert ---------------------------------------------------------
        // values from both sources are visible
        assertEquals("value1", config.getValue("key1", String.class));
        assertEquals("value2", config.getValue("key2", String.class));

        // the config contains both sources (order is not important for this test)
        assertThat(config.getConfigSources(), hasItems(source1, source2));

        // the builder method is fluent (returns the same builder instance)
        SmallRyeConfigBuilder returned = new SmallRyeConfigBuilder().withSources(source1);
        assertSame(returned, returned.withSources(source2));
    }
}
