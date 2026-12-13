package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.junit.Test;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_withSources_24_SBTest {

    @Test
    public void testWithSources() {
        // ----- first mock factory -------------------------------------------------
        ConfigSource source1 = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("key1", "value1");
            }

            @Override
            public String getValue(String propertyName) {
                return "value1".equals(propertyName) ? "value1" : null;
            }

            @Override
            public String getName() {
                return "source1";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        ConfigSourceFactory factory1 = new ConfigSourceFactory() {
            @Override
            public Iterable<ConfigSource> getConfigSources(ClassLoader classLoader, ConfigSourceContext context) {
                return Collections.singleton(source1);
            }
        };

        // ----- second mock factory ------------------------------------------------
        ConfigSource source2 = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("key2", "value2");
            }

            @Override
            public String getValue(String propertyName) {
                return "value2".equals(propertyName) ? "value2" : null;
            }

            @Override
            public String getName() {
                return "source2";
            }

            @Override
            public int getOrdinal() {
                return 200;
            }
        };

        ConfigSourceFactory factory2 = new ConfigSourceFactory() {
            @Override
            public Iterable<ConfigSource> getConfigSources(ClassLoader classLoader, ConfigSourceContext context) {
                return Collections.singleton(source2);
            }
        };

        // ----- build the configuration using the two factories --------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(factory1, factory2)
                .build();

        // ----- collect the config sources that the builder produced ----------------
        List<ConfigSource> collected = new ArrayList<>();
        for (Iterator<ConfigSource> it = config.getConfigSources().iterator(); it.hasNext(); ) {
            collected.add(it.next());
        }

        // ----- assertions ---------------------------------------------------------
        // we expect both sources to be present (order is not guaranteed)
        assertThat(collected, hasSize(greaterThanOrEqualTo(2)));
        assertThat(collected, hasItem(hasProperty("name", equalTo("source1"))));
        assertThat(collected, hasItem(hasProperty("name", equalTo("source2"))));

        // also verify that the values can be read through the config
        assertEquals("value1", config.getValue("key1", String.class));
        assertEquals("value2", config.getValue("key2", String.class));
    }
}
