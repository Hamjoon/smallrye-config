package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfig_unwrap_43_STest {

    @Test
    public void testUnwrap() {
        // Build a minimal SmallRyeConfig instance
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // Unwrap to the concrete SmallRyeConfig class – should return the same instance
        SmallRyeConfig unwrapped = config.unwrap(SmallRyeConfig.class);
        assertSame("unwrap(SmallRyeConfig.class) should return the original instance", config, unwrapped);

        // Attempt to unwrap to an unrelated type – should throw IllegalArgumentException
        try {
            config.unwrap(String.class);
            fail("Expected IllegalArgumentException when unwrapping to an unsupported type");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions that the type is not supported for unwrapping
            assertThat(e.getMessage(),
                       Matchers.containsString("not supported for unwrapping"));
        }
    }
}
