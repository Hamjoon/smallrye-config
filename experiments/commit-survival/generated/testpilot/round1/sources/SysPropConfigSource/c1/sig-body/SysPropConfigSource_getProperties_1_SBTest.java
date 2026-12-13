package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

public class SysPropConfigSource_getProperties_1_SBTest {

    @Test
    public void testGetProperties() {
        final String testKey = "sysprop.test.key";
        final String testValue = "syspropTestValue";

        // Preserve any existing value for the test key
        final String originalValue = System.getProperty(testKey);
        System.setProperty(testKey, testValue);

        try {
            SysPropConfigSource source = new SysPropConfigSource();
            Map<String, String> props = source.getProperties();

            // Basic sanity checks
            assertNotNull("Returned properties map must not be null", props);
            assertThat("Properties map must contain the test entry",
                    props, Matchers.hasEntry(testKey, testValue));

            // Verify that the size matches the current system properties size
            int expectedSize = System.getProperties().size();
            assertEquals("Properties map size should match System.getProperties() size",
                    expectedSize, props.size());
        } finally {
            // Restore the original system property state
            if (originalValue != null) {
                System.setProperty(testKey, originalValue);
            } else {
                System.clearProperty(testKey);
            }
        }
    }
}
