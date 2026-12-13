package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Arrays;
import java.net.URL;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import static org.mockito.Mockito.*;

public class AbstractLocationConfigSourceLoader_loadConfigSources_3_STest {

    /**
     * Concrete loader that delegates to a configurable {@code getConfigSources} implementation.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {
        private final List<ConfigSource> toReturn;

        TestLoader(List<ConfigSource> toReturn) {
            this.toReturn = toReturn;
        }

        @Override
        protected List<ConfigSource> getConfigSources(String location, int ordinal, ClassLoader classLoader) {
            // The test controls the return value via the constructor.
            return toReturn;
        }

        /**
         * The abstract {@code loadConfigSource} method must be implemented, but it is not used by the
         * tests that exercise {@code loadConfigSources}. Returning {@code null} is sufficient.
         */
        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            return null;
        }

        /** Expose the protected method for testing. */
        List<ConfigSource> publicLoad(String location, int ordinal, ClassLoader classLoader) {
            return super.loadConfigSources(location, ordinal, classLoader);
        }
    }

    @Test
    public void testLoadConfigSources() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        // 1. Normal case – non‑null location and a non‑empty list returned by getConfigSources
        ConfigSource mockSource = mock(ConfigSource.class);
        TestLoader loaderWithList = new TestLoader(Arrays.asList(mockSource));
        List<ConfigSource> result = loaderWithList.publicLoad("some/location", 123, cl);
        assertThat(result, is(not(empty())));
        assertThat(result, hasSize(1));
        assertThat(result, contains(mockSource));

        // 2. Null location – should return an empty list regardless of the underlying list
        TestLoader loaderIgnore = new TestLoader(Arrays.asList(mockSource));
        List<ConfigSource> nullLocationResult = loaderIgnore.publicLoad(null, 123, cl);
        assertThat(nullLocationResult, is(empty()));

        // 3. getConfigSources returns null – the loader must also return an empty list
        TestLoader loaderReturningNull = new TestLoader(null);
        List<ConfigSource> nullReturnResult = loaderReturningNull.publicLoad("another/location", 123, cl);
        assertThat(nullReturnResult, is(empty()));
    }
}
