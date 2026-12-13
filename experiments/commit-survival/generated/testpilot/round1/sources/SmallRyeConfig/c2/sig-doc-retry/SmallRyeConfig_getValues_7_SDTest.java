package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getValues_7_SDTest {

    @Test
    public void testGetValues() {
        /* -------------------------------------------------
         *  1. Successful conversion of direct sub‑properties
         * ------------------------------------------------- */
        Map<String, String> goodProps = new HashMap<>();
        goodProps.put("my.map.key1", "10");
        goodProps.put("my.map.key2", "20");

        ConfigSource goodSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return goodProps;
            }

            @Override
            public String getValue(String key) {
                return goodProps.get(key);
            }

            @Override
            public String getName() {
                return "goodSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return goodProps.keySet();
            }
        };

        SmallRyeConfig goodConfig = new SmallRyeConfigBuilder()
                .withSources(goodSource)
                .build();

        Map<String, Integer> result = goodConfig.getValues("my.map", String.class, Integer.class);
        assertNotNull(result);
        assertThat(result, aMapWithSize(2));
        assertThat(result, hasEntry("key1", 10));
        assertThat(result, hasEntry("key2", 20));

        /* -------------------------------------------------
         *  2. IllegalArgumentException when a value cannot be converted
         * ------------------------------------------------- */
        Map<String, String> badProps = new HashMap<>(goodProps);
        badProps.put("my.map.bad", "notAnInt");

        ConfigSource badSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return badProps;
            }

            @Override
            public String getValue(String key) {
                return badProps.get(key);
            }

            @Override
            public String getName() {
                return "badSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return badProps.keySet();
            }
        };

        SmallRyeConfig badConfig = new SmallRyeConfigBuilder()
                .withSources(badSource)
                .build();

        try {
            badConfig.getValues("my.map", String.class, Integer.class);
            fail("Expected IllegalArgumentException because value 'notAnInt' cannot be converted to Integer");
        } catch (IllegalArgumentException expected) {
            // expected – verify the message mentions the offending key
            assertThat(expected.getMessage(), containsString("bad"));
        }

        /* -------------------------------------------------
         *  3. NoSuchElementException when no direct sub‑properties exist
         * ------------------------------------------------- */
        ConfigSource emptySource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return new HashMap<>();
            }

            @Override
            public String getValue(String key) {
                return null;
            }

            @Override
            public String getName() {
                return "emptySource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Set.of();
            }
        };

        SmallRyeConfig emptyConfig = new SmallRyeConfigBuilder()
                .withSources(emptySource)
                .build();

        try {
            emptyConfig.getValues("non.existing", String.class, String.class);
            fail("Expected NoSuchElementException because there are no direct sub‑properties for the given name");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }
}
