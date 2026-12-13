package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.junit.Test;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.List;
import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_fallbackToUnknownProtocol_9_STest {

    /**
     * Verifies that {@code fallbackToUnknownProtocol} returns an empty list when the supplied URI
     * uses an unknown protocol. The method is protected, therefore we invoke it via reflection on a
     * minimal concrete subclass of {@link AbstractLocationConfigSourceLoader}.
     */
    @Test
    public void testFallbackToUnknownProtocol() throws Exception {
        // ----------------------------------------------------------------------
        // Arrange – a concrete loader (the abstract class cannot be instantiated)
        // ----------------------------------------------------------------------
        AbstractLocationConfigSourceLoader loader = new AbstractLocationConfigSourceLoader() {
            // The abstract method is not used for this test.
            @Override
            public Iterable<io.smallrye.config.ConfigSource> loadConfigSources(
                    io.smallrye.config.ConfigSourceContext context) {
                return null;
            }
        };

        // An URI with a scheme that the loader does not recognise.
        URI unknownUri = new URI("unknown://some/path/to/resource");
        int ordinal = 100;
        ClassLoader cl = getClass().getClassLoader();

        // ----------------------------------------------------------------------
        // Act – invoke the protected method via reflection
        // ----------------------------------------------------------------------
        Method fallbackMethod = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("fallbackToUnknownProtocol", URI.class, int.class, ClassLoader.class);
        fallbackMethod.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<io.smallrye.config.ConfigSource> result =
                (List<io.smallrye.config.ConfigSource>) fallbackMethod.invoke(loader, unknownUri, ordinal, cl);

        // ----------------------------------------------------------------------
        // Assert – the method should return an empty list (no ConfigSource found)
        // ----------------------------------------------------------------------
        assertNotNull("Resulting list must not be null", result);
        assertTrue("Resulting list must be empty for an unknown protocol", result.isEmpty());
    }
}
