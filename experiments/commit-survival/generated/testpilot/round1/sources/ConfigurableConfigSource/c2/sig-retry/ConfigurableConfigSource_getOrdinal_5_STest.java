package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link ConfigurableConfigSource#getOrdinal()}.
 */
public class ConfigurableConfigSource_getOrdinal_5_STest {

    @Test
    public void testGetOrdinal() {
        // ---- case 1: ordinal defined via the "config_ordinal" property ----
        Map<String, String> withOrdinal = new HashMap<>();
        withOrdinal.put("config_ordinal", "250");
        ConfigurableConfigSource sourceWithOrdinal = new ConfigurableConfigSource(null) {
            @Override
            public Map<String, String> getProperties() {
                return withOrdinal;
            }

            @Override
            public String getValue(String key) {
                return withOrdinal.get(key);
            }

            @Override
            public String getName() {
                return "sourceWithOrdinal";
            }
        };
        assertEquals("Ordinal should be taken from the config_ordinal property", 250, sourceWithOrdinal.getOrdinal());

        // ---- case 2: ordinal not defined – should fall back to the default (100) ----
        Map<String, String> withoutOrdinal = new HashMap<>();
        ConfigurableConfigSource sourceWithoutOrdinal = new ConfigurableConfigSource(null) {
            @Override
            public Map<String, String> getProperties() {
                return withoutOrdinal;
            }

            @Override
            public String getValue(String key) {
                return withoutOrdinal.get(key);
            }

            @Override
            public String getName() {
                return "sourceWithoutOrdinal";
            }
        };
        assertEquals("When config_ordinal is missing, the default ordinal (100) should be used", 100, sourceWithoutOrdinal.getOrdinal());
    }
}
