package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources;
import io.smallrye.config.ConfigSourceWithPriority;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

public class SmallRyeConfigSources_negative_3_SBTest {

    @Test
    public void testNegative() throws Exception {
        // Create an instance using the required constructor.
        // An empty list of ConfigSourceWithPriority and any boolean value (false) are sufficient.
        List<ConfigSourceWithPriority> emptySources = Collections.emptyList();
        SmallRyeConfigSources source = new SmallRyeConfigSources(emptySources, false);

        // Access the private 'negative' field via reflection.
        Field negativeField = SmallRyeConfigSources.class.getDeclaredField("negative");
        negativeField.setAccessible(true);

        // Verify that the getter reflects a true value.
        negativeField.setBoolean(source, true);
        assertTrue("negative() should return true when the field is set to true", source.negative());

        // Verify that the getter reflects a false value.
        negativeField.setBoolean(source, false);
        assertFalse("negative() should return false when the field is set to false", source.negative());
    }
}
