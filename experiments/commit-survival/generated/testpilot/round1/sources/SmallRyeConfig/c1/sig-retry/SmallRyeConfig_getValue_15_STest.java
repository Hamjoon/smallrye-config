package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

public class SmallRyeConfig_getValue_15_STest {

    @Test
    public void testGetValue() {
        // Create a simple ConfigSource that supplies a single property
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.int", "42");

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDefaultInterceptors()
                .withSources(testSource)
                .build();

        // 1. Use a built‑in converter (INTEGER) and verify the returned value
        Integer intValue = config.getValue("my.int", Converters.INTEGER);
        assertEquals(Integer.valueOf(42), intValue);

        // 2. Use a mocked custom converter to ensure the converter is actually invoked
        @SuppressWarnings("unchecked")
        Converter<Integer> mockConverter = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("42")).thenReturn(99);

        Integer customValue = config.getValue("my.int", mockConverter);
        assertEquals(Integer.valueOf(99), customValue);
        Mockito.verify(mockConverter).convert("42");
    }
}
