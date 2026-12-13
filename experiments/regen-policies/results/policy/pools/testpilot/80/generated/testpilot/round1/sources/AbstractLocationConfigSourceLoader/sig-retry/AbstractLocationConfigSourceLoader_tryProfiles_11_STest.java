package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_tryProfiles_11_STest {

    /**
     * A minimal concrete implementation of {@link AbstractLocationConfigSourceLoader}
     * that only overrides the abstract {@code loadConfigSources(URI)} method.
     * The overridden method pretends to load a profile‑specific config source
     * when the supplied {@code URI} contains the string {@code "profile1"}.
     *
     * The other abstract method {@code loadConfigSource(URL,int)} is also
     * implemented (returning {@code null}) because it is required by the
     * abstract base class but is not used by this particular test.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected List<ConfigSource> loadConfigSources(URI uri) {
            // Simulate a successful load only for a URI that contains "profile1"
            if (uri.toString().contains("profile1")) {
                ConfigSource cs = new ConfigSource() {
                    @Override
                    public Map<String, String> getProperties() {
                        return Collections.emptyMap();
                    }

                    @Override
                    public String getValue(String propertyName) {
                        return null;
                    }

                    @Override
                    public String getName() {
                        return "TestProfileConfigSource[profile1]";
                    }

                    @Override
                    public int getOrdinal() {
                        return 100;
                    }

                    @Override
                    public Set<String> getPropertyNames() {
                        return Collections.emptySet();
                    }
                };
                return Collections.singletonList(cs);
            }
            // No config source for any other URI
            return Collections.emptyList();
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // This method is not needed for the current test scenario.
            // Returning null signals that no ConfigSource could be loaded from the URL.
            return null;
        }
    }

    @Test
    public void testTryProfiles() throws Exception {
        // Mock the main ConfigSource to return a comma‑separated list of profiles.
        ConfigSource mainSource = Mockito.mock(ConfigSource.class);
        Mockito.when(mainSource.getValue("smallrye.config.profile"))
               .thenReturn("profile1,profile2");

        // Base URI that would normally point to the default configuration file.
        URI baseUri = new URI("file:/tmp/application.properties");

        // Use the concrete TestLoader to invoke the protected tryProfiles method.
        TestLoader loader = new TestLoader();

        // The method under test is protected, but we are in the same package,
        // so we can call it directly.
        List<ConfigSource> profiles = loader.tryProfiles(baseUri, mainSource);

        // Verify that only the profile that our TestLoader knows how to load
        // (profile1) is present in the result.
        assertNotNull("Resulting list must not be null", profiles);
        assertEquals("Exactly one profile ConfigSource should be loaded", 1, profiles.size());

        ConfigSource loaded = profiles.get(0);
        assertTrue("Loaded ConfigSource name should contain the profile identifier",
                loaded.getName().contains("profile1"));
    }
}
