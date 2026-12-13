package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.ConfigMapping;   // <-- fixed import
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigMapping_31_STest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();

        int timeout();
    }

    // Not a @ConfigMapping – should cause an IllegalArgumentException
    public interface NotMapping {
        String whatever();
    }

    @Test
    public void testGetConfigMapping() {
        // -----------------------------------------------------------------
        // 1️⃣ Prepare a simple ConfigSource that supplies the required keys
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("my.name", "testName");
        props.put("my.timeout", "30");

        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // High enough to win over defaults
                return 500;
            }
        };

        // ---------------------------------------------------------------
        // 2️⃣ Build a SmallRyeConfig that contains the test ConfigSource
        // ---------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(testSource)
                .build();

        // ---------------------------------------------------------------
        // 3️⃣ Retrieve the mapping and verify the values are bound correctly
        // ---------------------------------------------------------------
        MyConfig mapping = config.getConfigMapping(MyConfig.class);
        assertNotNull("Mapping instance must not be null", mapping);
        assertEquals("testName", mapping.name());
        assertEquals(30, mapping.timeout());

        // ---------------------------------------------------------------
        // 4️⃣ Verify that a non‑@ConfigMapping type triggers an exception
        // ---------------------------------------------------------------
        try {
            config.getConfigMapping(NotMapping.class);
            fail("Expected IllegalArgumentException for a type that is not a @ConfigMapping");
        } catch (IllegalArgumentException expected) {
            // expected – nothing to do
        }
    }
}
