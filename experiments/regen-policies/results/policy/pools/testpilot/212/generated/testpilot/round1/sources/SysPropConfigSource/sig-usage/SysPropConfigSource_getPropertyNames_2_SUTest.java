package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Set;

public class SysPropConfigSource_getPropertyNames_2_SUTest {

    @Test
    public void testGetPropertyNames() {
        final String key = "syspropconfigsource.test.key";
        final String originalValue = System.getProperty(key);
        try {
            // arrange: set a known system property
            System.setProperty(key, "someValue");

            // act: create the config source and retrieve property names
            SysPropConfigSource source = new SysPropConfigSource();
            Set<String> propertyNames = source.getPropertyNames();

            // assert: the set contains the key we just added
            assertNotNull("Property names set should not be null", propertyNames);
            assertThat("Property names should contain the test key", propertyNames, Matchers.hasItem(key));
        } finally {
            // cleanup: restore original value or clear the property
            if (originalValue != null) {
                System.setProperty(key, originalValue);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
