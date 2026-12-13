package io.smallrye.config;

import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigValue_toString_26_STest {

    @Test
    public void testToString() {
        // Create a ConfigValue instance with known data
        ConfigValue configValue = new ConfigValue(
                "my.name",          // name
                "my.value",         // value
                "mySource",         // sourceName
                123,                // sourceOrdinal
                "myRaw",            // rawValue
                true                // expression flag
        );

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
