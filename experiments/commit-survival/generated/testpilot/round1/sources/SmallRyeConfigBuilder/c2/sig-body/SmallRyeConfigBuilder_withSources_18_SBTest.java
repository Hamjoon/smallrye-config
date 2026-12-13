package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withSources_18_SBTest {

    @Test
    public void testWithSources() {
        // ----- arrange -------------------------------------------------------
        // First config source providing property a=1
        ConfigSource source1 = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("a", "1");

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
                return "source1";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Second config source providing property b=2
        ConfigSource source2 = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("b", "2");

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
                return "source2";
            }

            @Override
            public int getOrdinal() {
                return 200;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // ----- act -----------------------------------------------------------
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withSources(source1, source2);

        // Verify fluent API returns the same builder instance
        assertSame("withSources should return the same builder instance", builder, returned);

        SmallRyeConfig config = builder.build();

        // ----- assert ---------------------------------------------------------
        // Values from both sources must be available
        assertEquals("1", config.getValue("a", String.class));
        assertEquals("2", config.getValue("b", String.class));

        // Ensure that a non‑existent key returns null (MicroProfile spec)
        assertNull(config.getOptionalValue("nonexistent", String.class).orElse(null));
    }
}
