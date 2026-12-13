// Use this package and copy the imports your test needs.
package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// io.smallrye.config.ConfigMappingLoader
// static <T> Class<?> loadImplementation(final Class<T> type)
public class ConfigMappingLoader_loadImplementation_7_STest {

    @Test
    public void testLoadImplementation() {
        // Load the generated implementation for the dummy config mapping interface
        Class<?> impl = ConfigMappingLoader.loadImplementation(MyConfig.class);

        // The loader should have found the implementation class
        assertNotNull("Implementation class should not be null", impl);
        // The implementation class name must match the expected naming convention
        assertEquals("Implementation class name should match expected",
                MyConfigImpl.class.getName(), impl.getName());
        // The implementation must implement the original interface
        assertTrue("Implementation should implement the interface",
                MyConfig.class.isAssignableFrom(impl));
    }

    // Dummy config mapping interface used for the test
    public static interface MyConfig {
    }

    // Expected implementation class that follows the naming convention used by the loader
    public static class MyConfigImpl implements MyConfig {
    }
}
