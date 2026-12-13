package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests the {@code tryProfiles(URI, ConfigSource)} method of {@link AbstractLocationConfigSourceLoader}.
 * The test creates a concrete loader that records calls to {@code addProfileConfigSource} and then
 * invokes the generated {@code ProfileConfigSourceFactory} to verify that the correct URLs and
 * ordinals are produced for a given list of profiles.
 */
public class AbstractLocationConfigSourceLoader_tryProfiles_11_SBTest {

    /** Simple holder for the arguments passed to {@code addProfileConfigSource}. */
    private static final class Invocation {
        final URL url;
        final int ordinal;
        final List<ConfigSource> profileSources;

        Invocation(URL url, int ordinal, List<ConfigSource> profileSources) {
            this.url = url;
            this.ordinal = ordinal;
            this.profileSources = profileSources;
        }
    }

    /** Minimal concrete loader that records the invocations of {@code addProfileConfigSource}. */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        final List<Invocation> recorded = new ArrayList<>();

        @Override
        protected List<String> getFileExtensions() {
            // Only one extension is needed for the test.
            return Arrays.asList("properties");
        }

        @Override
        protected void addProfileConfigSource(URL url, int ordinal, List<ConfigSource> profileSources) {
            recorded.add(new Invocation(url, ordinal, profileSources));
        }
    }

    @Test
    public void testTryProfiles() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        TestLoader loader = new TestLoader();

        // Mock the main ConfigSource – only its ordinal is used.
        ConfigSource mainSource = Mockito.mock(ConfigSource.class);
        Mockito.when(mainSource.getOrdinal()).thenReturn(100);

        // Base URI used by the loader.
        URI baseUri = new URI("file:/config/application.properties");

        // -----------------------------------------------------------------
        // Act – call the method under test
        // -----------------------------------------------------------------
        List<ConfigSource> result = loader.tryProfiles(baseUri, mainSource);

        // -----------------------------------------------------------------
        // Assert – the method must return a single ConfigurableConfigSource
        // -----------------------------------------------------------------
        assertThat("Result list size", result, hasSize(1));
        ConfigSource configurable = result.get(0);
        assertNotNull("Configurable config source must not be null", configurable);

        // -----------------------------------------------------------------
        // Use reflection to obtain the anonymous ProfileConfigSourceFactory that
        // was passed to the ConfigurableConfigSource.
        // -----------------------------------------------------------------
        Field factoryField = configurable.getClass().getDeclaredField("factory");
        factoryField.setAccessible(true);
        Object factory = factoryField.get(configurable);
        assertNotNull("Factory inside ConfigurableConfigSource must not be null", factory);

        // -----------------------------------------------------------------
        // Invoke the factory with a list of profiles.
        // -----------------------------------------------------------------
        Method getProfileConfigSources = factory.getClass()
                .getMethod("getProfileConfigSources", List.class);
        List<String> profiles = Arrays.asList("dev", "test");
        @SuppressWarnings("unchecked")
        List<ConfigSource> profileSources = (List<ConfigSource>) getProfileConfigSources.invoke(factory, profiles);

        // The factory should have populated the supplied list via our overridden
        // addProfileConfigSource method.
        assertThat("Profile sources returned by the factory", profileSources, is(empty()));

        // -----------------------------------------------------------------
        // Verify that addProfileConfigSource was called the expected number of times
        // and with the correct ordinals and URLs.
        // -----------------------------------------------------------------
        // For two profiles and a single file extension we expect two invocations.
        assertThat("Number of recorded invocations", loader.recorded, hasSize(2));

        // Expected ordinals: mainOrdinal + profiles.size() - i (i goes from last to first)
        // profiles = ["dev","test"]; size = 2
        // i = 1 (profile "test") -> ordinal = 100 + 2 - 1 = 101
        // i = 0 (profile "dev")  -> ordinal = 100 + 2 - 0 = 102
        List<Integer> actualOrdinals = new ArrayList<>();
        for (Invocation inv : loader.recorded) {
            actualOrdinals.add(inv.ordinal);
        }
        assertThat("Ordinals used for profile config sources",
                actualOrdinals, containsInAnyOrder(101, 102));

        // Verify that the URLs contain the profile name before the extension.
        for (Invocation inv : loader.recorded) {
            String urlPath = inv.url.getPath();
            // The URL should end with "application-<profile>.properties"
            assertThat("URL path should contain a profile name",
                    urlPath, matchesPattern(".*application-(dev|test)\\.properties$"));
        }

        // -----------------------------------------------------------------
        // Finally, ensure that the profileSources list supplied to the factory
        // is the same list that the loader passed to addProfileConfigSource.
        // -----------------------------------------------------------------
        for (Invocation inv : loader.recorded) {
            assertSame("The list instance passed to addProfileConfigSource must be the same "
                            + "instance returned by the factory",
                    profileSources, inv.profileSources);
        }
    }
}
