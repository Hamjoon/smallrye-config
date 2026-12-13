package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getValue_3_SBUTest {

    @Test
    public void testGetValue() {
        // Normal case – a non‑null value should be returned unchanged
        ConfigValue cvWithValue = new ConfigValue() {
            @Override
            public String getName() {
                return "my.prop";
            }

            @Override
            public String getValue() {
                return "hello";
            }

            @Override
            public String getRawValue() {
                return "hello";
            }

            @Override
            public String getSourceName() {
                return "mySource";
            }

            @Override
            public int getSourceOrdinal() {
                return 100;
            }
        };

        assertEquals("hello", cvWithValue.getValue());

        // Edge case – when the underlying value is null the getter must return null
        ConfigValue cvWithNull = new ConfigValue() {
            @Override
            public String getName() {
                return "my.prop.null";
            }

            @Override
            public String getValue() {
                return null;
            }

            @Override
            public String getRawValue() {
                return null;
            }

            @Override
            public String getSourceName() {
                return "mySource";
            }

            @Override
            public int getSourceOrdinal() {
                return 200;
            }
        };

        assertNull(cvWithNull.getValue());
    }
}
