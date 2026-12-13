package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_9_STest {

    @Test
    public void testGetValues() {
        // -----------------------------------------------------------------
        // 1. Prepare a simple ConfigSource with two map entries:
        //    my.map.one=1
        //    my.map.two=2
        // -----------------------------------------------------------------
        Map<String, String> raw = new HashMap<>();
        raw.put("my.map.one", "1");
        raw.put("my.map.two", "2");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return raw;
            }

            @Override
            public String getValue(String key) {
                return raw.get(key);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // New method required by the current ConfigSource contract
            @Override
            public Set<String> getPropertyNames() {
                return raw.keySet();
            }
        };

        // -----------------------------------------------------------------
        // 2. Build the SmallRyeConfig instance using the source above.
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // -----------------------------------------------------------------
        // 3. Capture the size argument passed to the mapFactory to verify that
        //    the implementation uses the supplied IntFunction correctly.
        // -----------------------------------------------------------------
        AtomicInteger capturedSize = new AtomicInteger(-1);
        IntFunction<Map<String, Integer>> mapFactory = size -> {
            capturedSize.set(size);
            return new HashMap<>(size);
        };

        // -----------------------------------------------------------------
        // 4. Invoke getValues with appropriate converters.
        // -----------------------------------------------------------------
        Map<String, Integer> result = config.getValues(
                "my.map",
                // key converter: identity (String -> String)
                (String s) -> s,
                // value converter: String -> Integer
                (String s) -> Integer.valueOf(s),
                mapFactory);

        // -----------------------------------------------------------------
        // 5. Verify the map content.
        // -----------------------------------------------------------------
        assertNotNull("Result map must not be null", result);
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertTrue("Map must contain key 'one'", result.containsKey("one"));
        assertTrue("Map must contain key 'two'", result.containsKey("two"));
        assertEquals(Integer.valueOf(1), result.get("one"));
        assertEquals(Integer.valueOf(2), result.get("two"));

        // -----------------------------------------------------------------
        // 6. Verify that the mapFactory received the correct size argument.
        // -----------------------------------------------------------------
        assertEquals("MapFactory should have been called with size 2", 2, capturedSize.get());
    }
}
