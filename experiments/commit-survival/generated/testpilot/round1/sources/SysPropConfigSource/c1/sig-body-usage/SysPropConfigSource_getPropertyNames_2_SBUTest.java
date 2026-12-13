package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests for {@link SysPropConfigSource#getPropertyNames()}.
 */
public class SysPropConfigSource_getPropertyNames_2_SBUTest {

    @Test
    public void testGetPropertyNames() {
        final String key = "syspropconfigsource.test.key";
        final String original = System.getProperty(key);
        try {
            // arrange – put a known property into the JVM system properties
            System.setProperty(key, "someValue");

            // act – create the config source and retrieve the property names
            SysPropConfigSource source = new SysPropConfigSource();
            Set<String> names = source.getPropertyNames();

            // assert – the set must contain the key we just added
            assertNotNull("Property names set must not be null", names);
            assertTrue("Property names must contain the test key", names.contains(key));
        } finally {
            // clean‑up – restore the original value (or clear if it was absent)
            if (original == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, original);
            }
        }
    }
}
