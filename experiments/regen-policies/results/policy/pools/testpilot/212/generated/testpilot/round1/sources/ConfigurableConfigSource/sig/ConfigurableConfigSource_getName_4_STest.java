package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

public class ConfigurableConfigSource_getName_4_STest {

    @Test
    public void testGetName() {
        final String expectedName = "my-config-source";

        ConfigurableConfigSource source = new ConfigurableConfigSource() {
            @Override
            public String getName() {
                return expectedName;
            }

            @Override
            public int getOrdinal() {
                return 0;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }
        };

        assertEquals("The ConfigurableConfigSource should return the name it was given",
                expectedName, source.getName());
    }
}
