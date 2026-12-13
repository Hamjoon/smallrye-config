package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

public class SysPropConfigSource_getValue_3_SBTest {

    @Test
    public void testGetValue() {
        final String existingKey = "sysprop.test.key";
        final String existingValue = "syspropTestValue";

        // set a system property that we will query
        System.setProperty(existingKey, existingValue);
        try {
            SysPropConfigSource source = new SysPropConfigSource();

            // the value for an existing property should be returned
            assertEquals(existingValue, source.getValue(existingKey));

            // a non‑existent property should yield null
            assertNull(source.getValue("sysprop.non.existent"));
        } finally {
            // clean up the system property to avoid side‑effects for other tests
            System.clearProperty(existingKey);
        }
    }
}
