package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config.ConfigSource;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;

/**
 * Tests the protected {@code loadConfigSources(String[],int)} method of
 * {@link AbstractLocationConfigSourceLoader}.
 */
public class AbstractLocationConfigSourceLoader_loadConfigSources_4_STest {

    /**
     * A minimal concrete implementation that returns a mock {@link ConfigSource}
     * for a known location and {@code null} for any other location.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        // expose the protected method for the test
        List<ConfigSource> invokeLoad(String[] locations, int ordinal) {
            return super.loadConfigSources(locations, ordinal);
        }

        @Override
        protected ConfigSource getConfigSource(String location, int ordinal) {
            // only the location "valid" is considered existent
            if ("valid".equals(location)) {
                ConfigSource cs = Mockito.mock(ConfigSource.class);
                Mockito.when(cs.getOrdinal()).thenReturn(ordinal);
                Mockito.when(cs.getName()).thenReturn("validSource");
                return cs;
            }
            // simulate a missing resource
            return null;
        }

        @Override
        protected String getFileExtension() {
            // not used by the test logic, but must be supplied
            return "properties";
        }
    }

    @Test
    public void testLoadConfigSources() {
        TestLoader loader = new TestLoader();

        // Provide a mix of a valid location and an invalid one
        String[] locations = new String[] { "valid", "invalid", "alsoMissing" };
        int ordinal = 123;

        List<ConfigSource> result = loader.invokeLoad(locations, ordinal);

        // Only the "valid" location should have produced a ConfigSource
        assertThat("Exactly one ConfigSource should be loaded", result, Matchers.hasSize(1));

        ConfigSource cs = result.get(0);
        assertEquals("The ConfigSource should have the expected name", "validSource", cs.getName());
        assertEquals("The ConfigSource should carry the supplied ordinal", ordinal, cs.getOrdinal());

        // Verify that getConfigSource was called for each supplied location
        // (Mockito cannot verify calls on the overridden method directly, but we can
        //  ensure the result reflects the expected behaviour for each entry.)
        // No further assertions are needed – the size check already proves that
        // the loader ignored the null returns.
    }
}
