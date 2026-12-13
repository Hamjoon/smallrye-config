package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.Converter;   // <-- fixed import
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_convertValue_17_STest {

    @Test
    public void testConvertValue() {
        // Prepare a simple ConfigSource with a single property
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "123");
        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // Build the SmallRyeConfig using the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .withSources(testSource)
                .build();

        // Retrieve the ConfigValue for the property
        ConfigValue cv = config.getConfigValue("my.prop");
        assertNotNull("ConfigValue should not be null", cv);
        assertEquals("123", cv.getValue());

        // Converter that parses the string into an Integer
        Converter<Integer> intConverter = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };

        // Use convertValue and verify the conversion result
        Integer intResult = config.convertValue(cv, intConverter);
        assertEquals(Integer.valueOf(123), intResult);

        // Converter that always returns null
        Converter<String> nullConverter = new Converter<String>() {
            @Override
            public String convert(String value) {
                return null;
            }
        };

        // Verify that convertValue returns null when the converter returns null
        String nullResult = config.convertValue(cv, nullConverter);
        assertNull(nullResult);
    }
}
