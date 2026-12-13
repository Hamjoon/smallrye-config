package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.function.IntFunction;
import java.util.function.Function;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_9_SDTest {

    @Test
    public void testGetValues() {
        /* -------------------------------------------------
         *  1. Successful conversion of direct sub‑properties
         * ------------------------------------------------- */
        Map<String, String> goodProps = new HashMap<>();
        goodProps.put("my.map.1", "true");
        goodProps.put("my.map.2", "false");

        SmallRyeConfig goodConfig = new SmallRyeConfigBuilder()
                .withSources(new ConfigSource() {
                    @Override
                    public Map<String, String> getProperties() {
                        return goodProps;
                    }

                    @Override
                    public int getOrdinal() {
                        return 100;
                    }

                    @Override
                    public String getName() {
                        return "good-test-source";
                    }

                    @Override
                    public String getValue(String key) {
                        return goodProps.get(key);
                    }
                })
                .build();

        // mapFactory: size -> new HashMap<>(size)
        IntFunction<Map<Integer, Boolean>> mapFactory = size -> new HashMap<>(size);

        // Use simple lambdas instead of Converters static methods
        Function<String, Integer> keyConverter = Integer::valueOf;
        Function<String, Boolean> valueConverter = Boolean::valueOf;

        Map<Integer, Boolean> result = goodConfig.getValues(
                "my.map",
                keyConverter,
                valueConverter,
                mapFactory);

        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertTrue("Key 1 should map to true", result.get(1));
        assertFalse("Key 2 should map to false", result.get(2));

        /* -------------------------------------------------
         *  2. IllegalArgumentException when a key/value cannot be converted
         * ------------------------------------------------- */
        Map<String, String> badProps = new HashMap<>(goodProps);
        // introduce a value that cannot be converted to Boolean
        badProps.put("my.map.bad", "notABoolean");

        SmallRyeConfig badConfig = new SmallRyeConfigBuilder()
                .withSources(new ConfigSource() {
                    @Override
                    public Map<String, String> getProperties() {
                        return badProps;
                    }

                    @Override
                    public int getOrdinal() {
                        return 100;
                    }

                    @Override
                    public String getName() {
                        return "bad-test-source";
                    }

                    @Override
                    public String getValue(String key) {
                        return badProps.get(key);
                    }
                })
                .build();

        try {
            badConfig.getValues(
                    "my.map",
                    keyConverter,
                    valueConverter,
                    mapFactory);
            fail("Expected IllegalArgumentException because the value \"notABoolean\" cannot be converted to Boolean");
        } catch (IllegalArgumentException expected) {
            // expected path – nothing to do
        }
    }
}
