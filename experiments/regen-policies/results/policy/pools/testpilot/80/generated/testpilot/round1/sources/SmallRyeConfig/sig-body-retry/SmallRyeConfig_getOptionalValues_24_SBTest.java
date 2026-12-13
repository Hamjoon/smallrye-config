package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_24_SBTest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a config source that contains both a comma‑separated value and indexed values
        Map<String, String> props = new HashMap<>();
        props.put("numbers", "10,20,30");               // single property, comma‑separated
        props.put("letters[0]", "a");                  // indexed properties
        props.put("letters[1]", "b");
        props.put("letters[2]", "c");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // New method required by the ConfigSource interface in recent MP Config versions
            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // ---- Test the fast path: a single property that can be converted to a collection ----
        Converter<Integer> intConverter = config.getConverter(Integer.class);
        IntFunction<ArrayList<Integer>> intListFactory = ArrayList::new;

        Optional<ArrayList<Integer>> numbersOpt = config.getOptionalValues("numbers", intConverter, intListFactory);
        assertTrue("Optional should be present for 'numbers'", numbersOpt.isPresent());
        ArrayList<Integer> numbers = numbersOpt.get();
        assertEquals("Expected three numbers", 3, numbers.size());
        assertEquals(Integer.valueOf(10), numbers.get(0));
        assertEquals(Integer.valueOf(20), numbers.get(1));
        assertEquals(Integer.valueOf(30), numbers.get(2));

        // ---- Test the fallback path: no single property, but indexed properties exist ----
        Converter<String> stringConverter = config.getConverter(String.class);
        IntFunction<ArrayList<String>> stringListFactory = ArrayList::new;

        Optional<ArrayList<String>> lettersOpt = config.getOptionalValues("letters", stringConverter, stringListFactory);
        assertTrue("Optional should be present for 'letters'", lettersOpt.isPresent());
        ArrayList<String> letters = lettersOpt.get();
        assertEquals("Expected three letters", 3, letters.size());
        assertEquals("a", letters.get(0));
        assertEquals("b", letters.get(1));
        assertEquals("c", letters.get(2));

        // ---- Test that a missing key yields an empty Optional ----
        Optional<ArrayList<String>> missingOpt = config.getOptionalValues("missing", stringConverter, stringListFactory);
        assertFalse("Optional should be empty for a missing key", missingOpt.isPresent());
    }
}
