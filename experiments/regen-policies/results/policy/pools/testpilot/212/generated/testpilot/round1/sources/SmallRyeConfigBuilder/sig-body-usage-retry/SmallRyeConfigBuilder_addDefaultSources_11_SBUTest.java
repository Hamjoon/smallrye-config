package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import java.util.stream.StreamSupport;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDefaultSources_11_SBUTest {

    @Test
    public void testAddDefaultSources() {
        final String key = "test.add.default.sources";
        final String expected = "expectedValue";

        // set a system property that should be picked up by the default sources
        System.setProperty(key, expected);
        try {
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()
                    .build();

            assertNotNull("Config should not be null", config);
            // the value must be resolved from the system properties source
            String actual = config.getValue(key, String.class);
            assertEquals("The value should be read from the default system properties source", expected, actual);

            // verify that a system‑properties config source is present
            boolean hasSystemSource = StreamSupport.stream(config.getConfigSources().spliterator(), false)
                    .anyMatch(cs -> cs.getName().toLowerCase().contains("system"));
            assertTrue("System properties config source should be present", hasSystemSource);
        } finally {
            // clean up the system property to avoid side effects on other tests
            System.clearProperty(key);
        }
    }
}
