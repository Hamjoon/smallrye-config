package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.List;
import java.util.Arrays;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_22_STest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple map‑backed ConfigSource
        final Map<String, String> data = new HashMap<>();
        data.put("my.list", "one,two,three");
        // Build the configuration
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new ConfigSource() {
                    @Override
                    public Map<String, String> getProperties() {
                        return data;
                    }

                    @Override
                    public String getValue(String name) {
                        return data.get(name);
                    }

                    @Override
                    public String getName() {
                        return "test-source";
                    }

                    @Override
                    public int getOrdinal() {
                        return 100;
                    }
                })
                .build();

        // 1. Existing property – should return a populated Optional<List<String>>
        Optional<List<String>> optStrings = config.getOptionalValues("my.list", String.class);
        assertTrue("Optional should be present for existing property", optStrings.isPresent());
        assertEquals("List content does not match expected values",
                Arrays.asList("one", "two", "three"), optStrings.get());

        // 2. Missing property – should return an empty Optional
        Optional<List<Integer>> optMissing = config.getOptionalValues("does.not.exist", Integer.class);
        assertFalse("Optional should be empty for missing property", optMissing.isPresent());
    }
}
