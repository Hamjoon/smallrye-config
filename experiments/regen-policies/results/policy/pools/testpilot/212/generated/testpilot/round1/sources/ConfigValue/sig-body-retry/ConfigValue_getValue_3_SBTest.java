package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getValue_3_SBTest {

    @Test
    public void testGetValue() {
        // Arrange – create a ConfigValue instance using its builder
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.property")      // name
                .withValue("expectedValue")   // value
                .withRawValue("rawValue")     // raw value (not used in this test)
                .withSourceName("mySource")   // source name
                .withSourceOrdinal(100)       // source ordinal
                .build();

        // Act – retrieve the value via the getter
        String actual = configValue.getValue();

        // Assert – the returned value must match the one supplied to the builder
        assertEquals(
                "The getValue() method should return the value supplied at construction",
                "expectedValue",
                actual
        );
    }
}
