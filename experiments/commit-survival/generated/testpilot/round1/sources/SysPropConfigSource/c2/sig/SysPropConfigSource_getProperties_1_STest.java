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
        final String key = "my.test.prop";
        final String value = "myValue";

        // set a system property that we can later verify
        System.setProperty(key, value);
        try {
            SysPropConfigSource source = new SysPropConfigSource();
            Map<String, String> props = source.getProperties();

            // the map must contain the property we just set
            assertNotNull("Properties map should not be null", props);
            assertThat("Properties map should contain the system property",
                       props, Matchers.hasEntry(key, value));

            // the returned map should be unmodifiable
            try {
                props.put("another.key", "anotherValue");
                fail("The properties map should be unmodifiable and throw UnsupportedOperationException");
            } catch (UnsupportedOperationException expected) {
                // expected behaviour
            }
        } finally {
            // clean up the system property to avoid side‑effects for other tests
            System.clearProperty(key);
        }
    }
}
