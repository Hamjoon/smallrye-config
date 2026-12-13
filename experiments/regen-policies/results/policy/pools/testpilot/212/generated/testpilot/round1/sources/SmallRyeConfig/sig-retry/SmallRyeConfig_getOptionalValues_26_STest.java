package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Optional;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.IntFunction;

public class SmallRyeConfig_getOptionalValues_26_STest {

    @Test
    public void testGetOptionalValues() {
        final String key = "test.list";
        System.setProperty(key, "10,20,30");
        try {
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()
                    .build();

            // Property is present – should return a populated Optional
            Optional<List<Integer>> present = config.getOptionalValues(
                    key,
                    Converters.newConverter(Integer.class),
                    (IntFunction<List<Integer>>) size -> new ArrayList<>(size));

            assertTrue("Optional should be present for existing key", present.isPresent());
            List<Integer> values = present.get();
            assertEquals("List size should match number of CSV entries", 3, values.size());
            assertEquals("List contents should be converted correctly",
                    Arrays.asList(10, 20, 30), values);

            // Property is absent – should return an empty Optional
            Optional<List<Integer>> absent = config.getOptionalValues(
                    "non.existent",
                    Converters.newConverter(Integer.class),
                    (IntFunction<List<Integer>>) size -> new ArrayList<>(size));

            assertFalse("Optional should be empty for missing key", absent.isPresent());
        } finally {
            System.clearProperty(key);
        }
    }
}
