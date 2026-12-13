package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSourceProvider;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfigBuilder#withConverters(Converter[])}.
 */
public class SmallRyeConfigBuilder_withConverters_39_SBTest {

    @Test
    public void testWithConverters() {
        // Prepare a simple property source
        Map<String, String> props = new HashMap<>();
        props.put("my.int", "123");
        PropertiesConfigSourceProvider sourceProvider = new PropertiesConfigSourceProvider(Collections.singletonMap("my.int", "123"));

        // Create a mock converter for Integer that always returns 999
        @SuppressWarnings("unchecked")
        Converter<Integer> mockConverter = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("123")).thenReturn(999);

        // Build the config with the mock converter
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(sourceProvider)
                .withConverters(new Converter<?>[]{mockConverter})
                .build();

        // Retrieve the value – it should be the result of the mock converter, not the default Integer converter
        Integer value = config.getValue("my.int", Integer.class);
        assertThat("Converted value should come from the custom converter", value, is(999));

        // Verify that the mock converter was actually invoked
        Mockito.verify(mockConverter).convert("123");
    }
}
