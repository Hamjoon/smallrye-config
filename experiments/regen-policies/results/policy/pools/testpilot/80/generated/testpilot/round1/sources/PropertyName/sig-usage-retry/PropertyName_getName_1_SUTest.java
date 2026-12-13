package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_getName_1_SUTest {

    @Test
    public void testGetName() {
        // A set of representative property names covering typical variations
        String[] inputs = {
                "my.prop",
                "MY_PROP",
                "my-prop",
                "my_prop",
                "my.prop[0]",
                "camelCaseProp",
                "kebab-case-prop",
                "dot.separated.prop",
                "UPPER.CASE.PROP",
                "mixed-Case.Prop_123"
        };

        for (String input : inputs) {
            // PropertyName does not provide a static `of` factory method in this version,
            // so we instantiate it directly via its public constructor.
            PropertyName propertyName = new PropertyName(input);
            assertEquals("PropertyName#getName should return the original name unchanged",
                    input, propertyName.getName());
        }
    }
}
