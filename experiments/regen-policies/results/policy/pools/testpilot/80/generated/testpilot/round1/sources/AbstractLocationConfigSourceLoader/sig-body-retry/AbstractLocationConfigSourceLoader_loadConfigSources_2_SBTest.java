package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.net.URL;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests the {@code loadConfigSources(String, int)} method of {@link AbstractLocationConfigSourceLoader}.
 * The test uses a concrete subclass that overrides the array‑based overload to capture the
 * arguments it receives, allowing us to verify the delegation logic.
 */
public class AbstractLocationConfigSourceLoader_loadConfigSources_2_SBTest {

    /**
     * Verifies that {@code loadConfigSources(String, int)} correctly forwards its arguments
     * to the {@code loadConfigSources(String[], int)} overload, handling both {@code null}
     * and non‑null location values.
     */
    @Test
    public void testLoadConfigSources() {
        // -----------------------------------------------------------------
        // Arrange: a concrete loader that records the parameters it receives.
        // -----------------------------------------------------------------
        class TestLoader extends AbstractLocationConfigSourceLoader {
            String[] capturedLocations;
            int capturedOrdinal;

            @Override
            protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
                this.capturedLocations = locations;
                this.capturedOrdinal = ordinal;

                // Return a simple dummy ConfigSource so the caller receives a non‑null list.
                ConfigSource dummy = new ConfigSource() {
                    @Override
                    public String getName() {
                        return "dummy";
                    }

                    @Override
                    public String getValue(String propertyName) {
                        return null;
                    }

                    @Override
                    public int getOrdinal() {
                        return ordinal;
                    }
                };
                return Collections.singletonList(dummy);
            }

            // The abstract single‑URL overload must be implemented, even though it is not used here.
            @Override
            protected ConfigSource loadConfigSource(URL url, int ordinal) {
                return null;
            }
        }

        TestLoader loader = new TestLoader();

        // --------------------------------------------------------------
        // Act & Assert 1: location is null → the array overload should receive null.
        // --------------------------------------------------------------
        List<ConfigSource> resultNull = loader.loadConfigSources((String) null, 123);
        assertNull("When location is null the delegated array should be null", loader.capturedLocations);
        assertEquals("Ordinal should be forwarded unchanged", 123, loader.capturedOrdinal);
        assertNotNull("Result list must not be null", resultNull);
        assertEquals("Result list should contain exactly one ConfigSource", 1, resultNull.size());

        // --------------------------------------------------------------
        // Act & Assert 2: location is a non‑null string → the array overload should receive a single‑element array.
        // --------------------------------------------------------------
        List<ConfigSource> resultNonNull = loader.loadConfigSources("myLocation", 456);
        assertNotNull("When location is non‑null the delegated array must not be null", loader.capturedLocations);
        assertEquals("Delegated array should contain exactly one element", 1, loader.capturedLocations.length);
        assertEquals("Delegated array element must match the supplied location", "myLocation", loader.capturedLocations[0]);
        assertEquals("Ordinal should be forwarded unchanged", 456, loader.capturedOrdinal);
        assertNotNull("Result list must not be null", resultNonNull);
        assertEquals("Result list should contain exactly one ConfigSource", 1, resultNonNull.size());
    }
}
