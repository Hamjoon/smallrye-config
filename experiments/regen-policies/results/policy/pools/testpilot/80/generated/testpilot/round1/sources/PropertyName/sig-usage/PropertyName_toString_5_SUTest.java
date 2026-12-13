package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_toString_5_SUTest {

    @Test
    public void testToString() {
        // Various representative property names
        String[] inputs = {
                "my.prop",
                "my-prop",
                "my_prop",
                "my.prop.name",
                "MY_PROP",
                "",
                "a.b.c.d.e"
        };

        for (String input : inputs) {
            // PropertyName provides a static factory method `of` to create an instance
            PropertyName propertyName = PropertyName.of(input);
            // The contract of toString() is to return the original string representation
            assertEquals("toString() should return the original input string", input, propertyName.toString());
        }
    }
}
