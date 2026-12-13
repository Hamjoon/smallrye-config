package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class SmallRyeConfig_convertValue_16_STest {

    @Test
    public void testConvertValue() {
        // Arrange – create a SmallRyeConfig instance (no special sources needed for this test)
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // Mock a ConfigValue that returns a simple String representation of an integer
        ConfigValue configValue = mock(ConfigValue.class);
        when(configValue.getValue()).thenReturn("42");

        // Define a Converter that turns the String into an Integer
        Converter<Integer> intConverter = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };

        // Act – invoke the method under test
        Integer result = config.convertValue(configValue, intConverter);

        // Assert – the conversion should yield the expected Integer
        assertEquals(Integer.valueOf(42), result);
    }
}
