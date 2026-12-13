package io.smallrye.config;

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
            // PropertyName has a public constructor that accepts the original string.
            PropertyName propertyName = new PropertyName(input);
            // The contract of toString() is to return the original string representation
            assertEquals("toString() should return the original input string", input, propertyName.toString());
        }
    }
}
