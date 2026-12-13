package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

public class SysPropConfigSource_getProperties_1_STest {

    @Test
    public void testGetProperties() {
        final String key = "sysprop.test.key";
        final String value = "syspropTestValue";

        // Preserve any existing value for the key so we can restore it later
        final String original = System.getProperty(key);
        System.setProperty(key, value);

        try {
            SysPropConfigSource source = new SysPropConfigSource();
            Map<String, String> props = source.getProperties();

            // The map must not be null
            assertNotNull("Properties map should not be null", props);

            // It must contain the property we just set
            assertThat("Properties map should contain the test key/value",
                       props, Matchers.hasEntry(key, value));

            // The returned map should be unmodifiable – attempting to modify it must fail
            try {
                props.put("should.fail", "value");
                fail("Returned properties map should be unmodifiable");
            } catch (UnsupportedOperationException expected) {
                // expected behaviour
            }
        } finally {
            // Restore the original system property state
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
