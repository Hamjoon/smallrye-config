package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_loadConfigSources_2_SBTest {

    /**
     * Concrete subclass that records the arguments passed to the
     * {@code loadConfigSources(String[], int)} method and returns a dummy {@link ConfigSource}
     * list. It also exposes the protected {@code loadConfigSources(String, int)} method
     * via a public wrapper so the test can invoke it directly.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {
        final List<String[]> receivedLocations = new ArrayList<>();
        final List<Integer> receivedOrdinals = new ArrayList<>();

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            // Record the parameters for later verification
            receivedLocations.add(locations);
            receivedOrdinals.add(ordinal);
            // Return a single mock ConfigSource so the caller gets a non‑empty list
            ConfigSource mock = Mockito.mock(ConfigSource.class);
            return Collections.singletonList(mock);
        }

        /** Public wrapper to call the protected method under test. */
        public List<ConfigSource> exposeLoadConfigSources(String location, int ordinal) {
            return super.loadConfigSources(location, ordinal);
        }
    }

    @Test
    public void testLoadConfigSources() {
        TestLoader loader = new TestLoader();

        // ---- Non‑null location -------------------------------------------------
        List<ConfigSource> resultNonNull = loader.exposeLoadConfigSources("myLocation", 123);
        // Verify that a list with a single mock ConfigSource is returned
        assertThat(resultNonNull, hasSize(1));
        assertNotNull(resultNonNull.get(0));

        // Verify that the protected method delegated correctly
        assertThat(loader.receivedLocations, hasSize(1));
        assertArrayEquals(new String[] { "myLocation" }, loader.receivedLocations.get(0));
        assertThat(loader.receivedOrdinals, contains(123));

        // ---- Null location ----------------------------------------------------
        List<ConfigSource> resultNull = loader.exposeLoadConfigSources(null, 456);
        // Again a single mock ConfigSource should be returned
        assertThat(resultNull, hasSize(1));
        assertNotNull(resultNull.get(0));

        // Verify that a null array was passed to the abstract implementation
        assertThat(loader.receivedLocations, hasSize(2));
        assertNull(loader.receivedLocations.get(1));
        assertThat(loader.receivedOrdinals, contains(123, 456));
    }
}
