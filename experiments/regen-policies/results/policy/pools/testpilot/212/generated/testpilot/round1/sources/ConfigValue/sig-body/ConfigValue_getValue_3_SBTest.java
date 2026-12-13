package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getValue_3_SBTest {

    @Test
    public void testGetValue() {
        // Arrange – create a ConfigValue instance with a known value
        ConfigValue configValue = new ConfigValue(
                "my.property",          // name
                "expectedValue",        // value
                "rawValue",             // raw value (not used in this test)
                "mySource",             // source name
                100                     // source ordinal
        );

        // Act – retrieve the value via the getter
        String actual = configValue.getValue();

        // Assert – the returned value must match the one supplied to the constructor
        assertEquals("The getValue() method should return the value supplied at construction",
                     "expectedValue", actual);
    }
}
