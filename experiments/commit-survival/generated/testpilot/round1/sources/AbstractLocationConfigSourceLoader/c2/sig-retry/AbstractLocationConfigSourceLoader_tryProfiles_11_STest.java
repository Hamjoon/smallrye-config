package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link AbstractLocationConfigSourceLoader#tryProfiles(URI, ConfigSource)}.
 */
public class AbstractLocationConfigSourceLoader_tryProfiles_11_STest {

    /**
     * A minimal concrete implementation of {@link AbstractLocationConfigSourceLoader}
     * that knows how to load a dummy {@link ConfigSource} for a profile‑specific URI.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String getExtension() {
            // The extension used by the loader – the concrete value is irrelevant for the test.
            return "properties";
        }

        @Override
        protected List<ConfigSource> loadConfigSources(URI uri) {
            // Return a dummy ConfigSource only when the URI contains the profile name “dev”.
            if (uri.toString().contains("-dev.")) {
                ConfigSource devSource = Mockito.mock(ConfigSource.class);
                Mockito.when(devSource.getName()).thenReturn("devSource");
                return Collections.singletonList(devSource);
            }
            return Collections.emptyList();
        }

        /**
         * This method is required by {@link AbstractLocationConfigSourceLoader} but is not used
         * by the {@code tryProfiles} logic exercised in this test.  Returning {@code null}
         * (or throwing {@link UnsupportedOperationException}) is sufficient.
         */
        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // Not needed for the current test scenario.
            return null;
        }
    }

    @Test
    public void testTryProfiles() {
        // Mock the main ConfigSource to declare a single profile named “dev”.
        ConfigSource mainSource = Mockito.mock(ConfigSource.class);
        // The loader looks for a property that holds the profile name; we accept any key.
        Mockito.when(mainSource.getValue(Mockito.anyString())).thenReturn("dev");

        // Base URI that would normally point to the “application.properties” file.
        URI baseUri = URI.create("classpath:/application.properties");

        // Use the concrete TestLoader to invoke the protected tryProfiles method.
        TestLoader loader = new TestLoader();
        List<ConfigSource> profileSources = loader.tryProfiles(baseUri, mainSource);

        // Verify that a single profile ConfigSource was loaded and that it is the expected mock.
        assertThat(profileSources, hasSize(1));
        assertEquals("devSource", profileSources.get(0).getName());
    }
}
