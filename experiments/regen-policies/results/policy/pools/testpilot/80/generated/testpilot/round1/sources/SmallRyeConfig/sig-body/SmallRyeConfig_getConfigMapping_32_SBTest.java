package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigProperties;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigMapping_32_SBTest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String hello();
    }

    @ConfigMapping // no prefix -> empty string
    public interface NoPrefixConfig {
        String hello();
    }

    @ConfigProperties(prefix = "my2")
    public static class MyProps {
        public String hello;

        public String getHello() {
            return hello;
        }
    }

    @Test
    public void testGetConfigMapping() {
        // Prepare a simple ConfigSource backed by a map
        final Map<String, String> values = Map.of(
                "my.hello", "world",
                "hello", "default",
                "my2.hello", "classWorld"
        );

        ConfigSource mapSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return values;
            }

            @Override
            public String getValue(String propertyName) {
                return values.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-map-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return values.keySet();
            }
        };

        // Build the SmallRyeConfig with the map source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSources(mapSource)
                .build();

        // 1. Interface with @ConfigMapping(prefix = "my")
        MyConfig myConfig = config.getConfigMapping(MyConfig.class);
        assertNotNull("MyConfig mapping should not be null", myConfig);
        assertEquals("world", myConfig.hello());

        // 2. Interface with @ConfigMapping but no prefix (empty prefix)
        NoPrefixConfig noPrefixConfig = config.getConfigMapping(NoPrefixConfig.class);
        assertNotNull("NoPrefixConfig mapping should not be null", noPrefixConfig);
        assertEquals("default", noPrefixConfig.hello());

        // 3. Class with @ConfigProperties(prefix = "my2")
        MyProps myProps = config.getConfigMapping(MyProps.class);
        assertNotNull("MyProps mapping should not be null", myProps);
        assertEquals("classWorld", myProps.getHello());
    }
}
