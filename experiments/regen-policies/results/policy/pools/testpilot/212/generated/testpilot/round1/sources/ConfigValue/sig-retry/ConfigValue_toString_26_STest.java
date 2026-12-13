package io.smallrye.config;

import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigValue_toString_26_STest {

    @Test
    public void testToString() {
        // Build a ConfigValue instance with known data using the provided builder API
        ConfigValue configValue = ConfigValue.builder()
                .name("my.name")          // name
                .value("my.value")        // value
                .sourceName("mySource")   // source name
                .sourceOrdinal(123)      // source ordinal
                .rawValue("myRaw")        // raw value
                .expression(true)        // expression flag
                .build();

        // Obtain the string representation
        String result = configValue.toString();

        // Verify that the string contains all the supplied fields and the class name
        assertThat(result, allOf(
                startsWith("ConfigValue"),
                containsString("my.name"),
                containsString("my.value"),
                containsString("mySource"),
                containsString("123"),
                containsString("myRaw"),
                containsString("true")
        ));
    }
}
