package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_loadConfigSources_3_SBTest {

    @Test
    public void testLoadConfigSources() {
        // Concrete subclass that records the parameters it receives and returns a known ConfigSource
        class TestLoader extends AbstractLocationConfigSourceLoader {
            // a mock ConfigSource that will be returned from the overridden method
            final ConfigSource mockSource = Mockito.mock(ConfigSource.class);

            @Override
            protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal, ClassLoader classLoader) {
                // verify that the parameters are what we expect
                if (locations != null) {
                    assertEquals("Expected exactly one location element", 1, locations.length);
                    assertEquals("myLocation", locations[0]);
                } else {
                    assertNull("Locations array should be null when location argument is null", locations);
                }
                assertEquals(123, ordinal);
                assertEquals(Thread.currentThread().getContextClassLoader(), classLoader);
                // return a list containing the mock ConfigSource
                return Collections.singletonList(mockSource);
            }

            // AbstractLocationConfigSourceLoader requires a file‑extension implementation;
            // for the purpose of this test the value is irrelevant.
            @Override
            protected String[] getFileExtensions() {
                return new String[0];
            }

            // expose the protected method for the test
            public List<ConfigSource> expose(String location, int ordinal, ClassLoader cl) {
                return super.loadConfigSources(location, ordinal, cl);
            }
        }

        TestLoader loader = new TestLoader();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        // ---- Test with a non‑null location ----
        List<ConfigSource> result = loader.expose("myLocation", 123, cl);
        assertNotNull("Result list must not be null", result);
        assertEquals("Result list must contain exactly one element", 1, result.size());
        assertSame("The returned ConfigSource must be the mock created in the subclass",
                loader.mockSource, result.get(0));

        // ---- Test with a null location (should pass a null array to the overloaded method) ----
        List<ConfigSource> resultNull = loader.expose(null, 123, cl);
        assertNotNull("Result list must not be null when location is null", resultNull);
        assertEquals("Result list must still contain exactly one element", 1, resultNull.size());
        assertSame("The returned ConfigSource must be the same mock even for null location",
                loader.mockSource, resultNull.get(0));
    }
}
