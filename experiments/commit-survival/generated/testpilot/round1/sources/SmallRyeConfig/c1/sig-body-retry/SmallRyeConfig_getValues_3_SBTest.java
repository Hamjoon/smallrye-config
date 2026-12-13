package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link SmallRyeConfig#getValues(String, io.smallrye.config.Converter, java.util.function.IntFunction)}.
 */
public class SmallRyeConfig_getValues_3_SBTest {

    @Test
    public void testGetValues() {
        // -----------------------------------------------------------------
        // 1. Comma‑separated value case – the primary path of getValues()
        // -----------------------------------------------------------------
        System.setProperty("test.values", "1,2,3");
        SmallRyeConfig commaConfig = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .build();

        List<Integer> commaResult = commaConfig.getValues(
                "test.values",
                Converters.integer(),
                ArrayList::new);

        assertEquals("Expected three elements from comma‑separated property", 3, commaResult.size());
        assertThat(commaResult, Matchers.contains(1, 2, 3));

        // Clean up the first property so it does not interfere with the indexed test
        System.clearProperty("test.values");

        // -----------------------------------------------------------------
        // 2. Indexed values case – the fallback path of getValues()
        // -----------------------------------------------------------------
        System.setProperty("test.values[0]", "10");
        System.setProperty("test.values[1]", "20");
        System.setProperty("test.values[2]", "30");

        SmallRyeConfig indexedConfig = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .build();

        List<Integer> indexedResult = indexedConfig.getValues(
                "test.values",
                Converters.integer(),
                ArrayList::new);

        assertEquals("Expected three elements from indexed properties", 3, indexedResult.size());
        assertThat(indexedResult, Matchers.contains(10, 20, 30));

        // -----------------------------------------------------------------
        // Clean up system properties used for the test
        // -----------------------------------------------------------------
        System.clearProperty("test.values[0]");
        System.clearProperty("test.values[1]");
        System.clearProperty("test.values[2]");
    }
}
