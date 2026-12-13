package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredValidator_62_SBTest {

    @Test
    public void testIsAddDiscoveredValidator() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Capture the default value reported by the getter – we do not make any
        // assumptions about what the default should be, we only need to verify that
        // the getter reflects the actual state of the underlying field.
        boolean defaultValue = builder.isAddDiscoveredValidator();

        // Obtain the private boolean field that backs the getter.
        // The field is expected to be named "addDiscoveredValidator", but we fall back
        // to the first boolean field we can find to make the test robust against
        // implementation‑detail changes.
        Field flagField;
        try {
            flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredValidator");
        } catch (NoSuchFieldException e) {
            flagField = null;
            for (Field f : SmallRyeConfigBuilder.class.getDeclaredFields()) {
                if (f.getType() == boolean.class) {
                    flagField = f;
                    break;
                }
            }
            if (flagField == null) {
                fail("Unable to locate a boolean field in SmallRyeConfigBuilder");
                return; // unreachable, but keeps the compiler happy
            }
        }
        flagField.setAccessible(true);

        // Verify that the field's current value matches the getter's value.
        assertEquals("Getter should reflect the current field value",
                flagField.getBoolean(builder), builder.isAddDiscoveredValidator());

        // Flip the flag to the opposite of the default and verify the getter changes.
        boolean opposite = !defaultValue;
        flagField.setBoolean(builder, opposite);
        assertEquals("Getter should reflect the flipped value", opposite, builder.isAddDiscoveredValidator());

        // Flip it back to the original default and verify again.
        flagField.setBoolean(builder, defaultValue);
        assertEquals("Getter should reflect the restored default value", defaultValue, builder.isAddDiscoveredValidator());
    }
}
