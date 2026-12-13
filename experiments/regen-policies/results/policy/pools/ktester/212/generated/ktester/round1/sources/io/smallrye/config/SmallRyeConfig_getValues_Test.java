package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValues_Test {

    /**
     * Helper method that creates a simple {@link ConfigSource} containing a single
     * property. This replaces the missing {@code config(String, String)} utility that
     * the original test expected.
     */
    private static ConfigSource config(String key, String value) {
        Map<String, String> map = new HashMap<>();
        map.put(key, value);
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return map;
            }

            @Override
            public String getValue(String propertyName) {
                return map.get(propertyName);
            }

            @Override
            public String getName() {
                return "TestConfigSource";
            }

            @Override
            public int getOrdinal() {
                // Use a high ordinal so it overrides any default sources.
                return 500;
            }

            // Required for the ConfigSource interface in this version of the API
            @Override
            public Set<String> getPropertyNames() {
                return map.keySet();
            }
        };
    }

    @Test
    void getValues_returnsListOfIntegers() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.numbers", "10,20,30")).build();
        List<Integer> values = config.getValues("my.numbers", Integer.class);
        assertEquals(List.of(10, 20, 30), values);
    }

    @Test
    void getValues_returnsListOfStrings() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.strings", "alpha,beta,gamma")).build();
        List<String> values = config.getValues("my.strings", String.class);
        assertEquals(List.of("alpha", "beta", "gamma"), values);
    }

    @Test
    void getValues_returnsArrayListImplementation() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list", "a,b")).build();
        List<String> values = config.getValues("my.list", String.class);
        assertInstanceOf(ArrayList.class, values, "The default collection factory should produce an ArrayList");
    }

    @Test
    void getValues_missingProperty_throwsNoSuchElementException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NoSuchElementException.class, () -> config.getValues("non.existent", String.class), "When a property is not defined, getValues must throw NoSuchElementException");
    }
}
