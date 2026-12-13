package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.Collections;
import org.mockito.Mockito;

/**
 * Tests the protected {@code loadConfigSources(String, int, ClassLoader)} method of
 * {@link AbstractLocationConfigSourceLoader}. The test verifies that the method correctly
 * forwards the supplied {@code location} argument (including the {@code null} case) to the
 * {@code loadConfigSources(String[], int, ClassLoader)} overload and that the ordinal and
 * class‑loader are passed unchanged.
 */
public class AbstractLocationConfigSourceLoader_loadConfigSources_3_SBTest {

    @Test
    public void testLoadConfigSources() {
        // a dummy ConfigSource that will be returned by the overridden method
        final ConfigSource dummy = Mockito.mock(ConfigSource.class);

        // concrete subclass exposing the protected overload for verification
        class TestLoader extends AbstractLocationConfigSourceLoader {
            String[] receivedLocations;
            int receivedOrdinal;
            ClassLoader receivedClassLoader;

            @Override
            protected List<ConfigSource> loadConfigSources(String[] locations,
                                                            int ordinal,
                                                            ClassLoader classLoader) {
                this.receivedLocations = locations;
                this.receivedOrdinal = ordinal;
                this.receivedClassLoader = classLoader;
                return Collections.singletonList(dummy);
            }
        }

        // ---------- non‑null location ----------
        TestLoader loader = new TestLoader();
        String location = "test.properties";
        int ordinal = 123;
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        List<ConfigSource> result = loader.loadConfigSources(location, ordinal, cl);

        // verify the returned list
        assertEquals(1, result.size());
        assertSame(dummy, result.get(0));

        // verify that the overload received the correct arguments
        assertArrayEquals(new String[] { location }, loader.receivedLocations);
        assertEquals(ordinal, loader.receivedOrdinal);
        assertSame(cl, loader.receivedClassLoader);

        // ---------- null location ----------
        loader = new TestLoader(); // fresh instance to capture new arguments
        result = loader.loadConfigSources(null, ordinal, cl);

        // verify the returned list again
        assertEquals(1, result.size());
        assertSame(dummy, result.get(0));

        // when location is null the overload should receive a null array
        assertNull(loader.receivedLocations);
        assertEquals(ordinal, loader.receivedOrdinal);
        assertSame(cl, loader.receivedClassLoader);
    }
}
