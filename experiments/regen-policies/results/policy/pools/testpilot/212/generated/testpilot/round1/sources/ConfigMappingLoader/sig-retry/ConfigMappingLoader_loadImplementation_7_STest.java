// Use this package and copy the imports your test needs.
package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link ConfigMappingLoader#loadImplementation(Class)}.
 *
 * The generated implementation class name follows the pattern
 * {@code <interface name>$$CMImpl}. The original test expected a class
 * named {@code MyConfigImpl}, which does not match the actual naming
 * convention used by SmallRye Config. This test now builds the expected
 * name dynamically and verifies that the loader returns the correct class.
 */
public class ConfigMappingLoader_loadImplementation_7_STest {

    @Test
    public void testLoadImplementation() {
        // Load the generated implementation for the dummy config mapping interface
        Class<?> impl = ConfigMappingLoader.loadImplementation(MyConfig.class);

        // The loader should have found the implementation class
        assertNotNull("Implementation class should not be null", impl);

        // Build the expected implementation class name according to the naming convention
        String expectedName = MyConfig.class.getName() + "$$CMImpl";

        // The implementation class name must match the expected naming convention
        assertEquals("Implementation class name should match expected",
                expectedName, impl.getName());

        // The implementation must implement the original interface
        assertTrue("Implementation should implement the interface",
                MyConfig.class.isAssignableFrom(impl));
    }

    // Dummy config mapping interface used for the test
    public static interface MyConfig {
    }

    // The original test defined a dummy implementation class, but the
    // actual implementation is generated at runtime, so we keep the class
    // only to avoid compilation errors if other code references it.
    public static class MyConfigImpl implements MyConfig {
    }
}
