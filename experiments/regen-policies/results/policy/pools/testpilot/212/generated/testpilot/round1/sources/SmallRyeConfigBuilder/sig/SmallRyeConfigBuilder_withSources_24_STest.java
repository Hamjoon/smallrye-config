package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigBuilder#withSources(ConfigSourceFactory...)}.
 */
public class SmallRyeConfigBuilder_withSources_24_STest {

    @Test
    public void testWithSources() {
        // ----- arrange -------------------------------------------------------
        // First factory returns a ConfigSource exposing key "first.key"
        ConfigSource firstSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("first.key", "firstValue");

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "firstSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };
        ConfigSourceFactory firstFactory = Mockito.mock(ConfigSourceFactory.class);
        Mockito.when(firstFactory.getConfigSources(Mockito.any(ConfigSourceContext.class)))
                .thenReturn(Collections.singletonList(firstSource));

        // Second factory returns a ConfigSource exposing key "second.key"
        ConfigSource secondSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("second.key", "secondValue");

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "secondSource";
            }

            @Override
            public int getOrdinal() {
                return 200;
            }
        };
        ConfigSourceFactory secondFactory = Mockito.mock(ConfigSourceFactory.class);
        Mockito.when(secondFactory.getConfigSources(Mockito.any(ConfigSourceContext.class)))
                .thenReturn(Collections.singletonList(secondSource));

        // ----- act -----------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(firstFactory, secondFactory)
                .build();

        // ----- assert --------------------------------------------------------
        // Values supplied by the two factories must be present
        assertThat(config.getValue("first.key", String.class), is("firstValue"));
        assertThat(config.getValue("second.key", String.class), is("secondValue"));

        // Verify that each factory was consulted exactly once
        Mockito.verify(firstFactory, Mockito.times(1))
                .getConfigSources(Mockito.any(ConfigSourceContext.class));
        Mockito.verify(secondFactory, Mockito.times(1))
                .getConfigSources(Mockito.any(ConfigSourceContext.class));
    }
}
