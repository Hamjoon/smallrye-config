package io.smallrye.config;

import io.smallrye.config.ConfigMappingGenerator;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingGenerator_generate_2_SDTest {

    @Test
    public void testGenerate() {
        // The contract of ConfigMappingGenerator.generate(Class<?>, String) is to reject a null
        // class argument.  Verify that the method throws a NullPointerException (or
        // IllegalArgumentException depending on the implementation) when the first argument is null.
        try {
            ConfigMappingGenerator.generate(null, "io.smallrye.config.GeneratedInterface");
            fail("Expected an exception when class argument is null");
        } catch (NullPointerException | IllegalArgumentException expected) {
            // expected – the method correctly validates its arguments
            assertNotNull("Exception should not be null", expected);
        }
    }
}
