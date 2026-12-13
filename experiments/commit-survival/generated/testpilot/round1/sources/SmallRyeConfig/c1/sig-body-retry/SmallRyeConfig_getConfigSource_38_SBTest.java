package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigSource_38_SBTest {

    @Test
    public void testGetConfigSource() {
        // ----- arrange -------------------------------------------------------
        // a simple ConfigSource with a known name
        ConfigSource mySource = new ConfigSource() {
            @Override
            public String getName() {
                return "mySource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public java.util.Map<String, String> getProperties() {
                return Collections.emptyMap();
            }

            @Override
            public String getValue(String key) {
                return null;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        };

        // build a SmallRyeConfig that contains the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mySource)   // <-- use the correct builder method
                .build();

        // ----- act -----------------------------------------------------------
        Optional<ConfigSource> found = config.getConfigSource("mySource");
        Optional<ConfigSource> notFound = config.getConfigSource("unknownSource");

        // ----- assert --------------------------------------------------------
        // the known source must be present and have the correct name
        assertTrue("Expected config source 'mySource' to be present", found.isPresent());
        assertEquals("mySource", found.get().getName());

        // a non‑existent name must yield an empty Optional
        assertFalse("Expected config source 'unknownSource' to be absent", notFound.isPresent());
    }
}
