package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link ConfigurableConfigSource#getProperties()}.
 */
public class ConfigurableConfigSource_getProperties_1_STest {

    @Test
    public void testGetProperties() {
        // Prepare a map that the ConfigurableConfigSource will expose
        Map<String, String> expected = new HashMap<>();
        expected.put("host", "localhost");
        expected.put("port", "8080");

        // Minimal concrete implementation of ConfigurableConfigSource for the test
        ConfigurableConfigSource source = new ConfigurableConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return expected;
            }

            @Override
            public String getValue(String key) {
                return expected.get(key);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // Invoke the method under test
        Map<String, String> actual = source.getProperties();

        // Verify that the returned map contains the expected entries
        assertThat(actual, Matchers.is(expected));
        // Verify that the returned map is the same instance (as per this simple implementation)
        assertSame("The returned map should be the same instance supplied by the source", expected, actual);
    }
}
