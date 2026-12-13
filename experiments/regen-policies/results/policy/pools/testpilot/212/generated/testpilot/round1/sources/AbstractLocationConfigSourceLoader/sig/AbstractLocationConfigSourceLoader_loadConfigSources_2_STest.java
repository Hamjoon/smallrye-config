package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link AbstractLocationConfigSourceLoader#loadConfigSources(String, int)}.
 */
public class AbstractLocationConfigSourceLoader_loadConfigSources_2_STest {

    /**
     * Concrete loader that records the arguments passed to {@code getConfigSources}
     * and returns a single mocked {@link ConfigSource}.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {
        String capturedLocation;
        int capturedOrdinal;

        @Override
        protected List<ConfigSource> getConfigSources(final String location, final int ordinal) {
            this.capturedLocation = location;
            this.capturedOrdinal = ordinal;

            ConfigSource mockSource = Mockito.mock(ConfigSource.class);
            Mockito.when(mockSource.getOrdinal()).thenReturn(ordinal);
            Mockito.when(mockSource.getName()).thenReturn("test-source");
            return Collections.singletonList(mockSource);
        }

        // expose the protected method for the test
        public List<ConfigSource> invokeLoadConfigSources(final String location, final int ordinal) {
            return super.loadConfigSources(location, ordinal);
        }
    }

    @Test
    public void testLoadConfigSources() {
        final String testLocation = "my/test/location";
        final int testOrdinal = 250;

        TestLoader loader = new TestLoader();

        // invoke the method under test
        List<ConfigSource> sources = loader.invokeLoadConfigSources(testLocation, testOrdinal);

        // verify that the loader delegated to getConfigSources with the same arguments
        assertEquals("Location argument should be passed unchanged", testLocation, loader.capturedLocation);
        assertEquals("Ordinal argument should be passed unchanged", testOrdinal, loader.capturedOrdinal);

        // verify the result list
        assertThat("Exactly one ConfigSource should be returned", sources, Matchers.hasSize(1));
        ConfigSource cs = sources.get(0);
        assertEquals("The ConfigSource should expose the supplied ordinal", testOrdinal, cs.getOrdinal());
        assertEquals("The ConfigSource name should be the mocked one", "test-source", cs.getName());
    }
}
