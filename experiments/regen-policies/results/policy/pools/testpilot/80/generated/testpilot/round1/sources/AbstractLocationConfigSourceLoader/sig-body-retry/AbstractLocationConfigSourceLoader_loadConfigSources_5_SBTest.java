package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractLocationConfigSourceLoader_loadConfigSources_5_SBTest {

    /**
     * Concrete loader that records which {@code try*} method is invoked and returns a
     * {@link ConfigSource} whose name uniquely identifies the call.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        private ConfigSource source(String prefix, URI uri) {
            ConfigSource mock = Mockito.mock(ConfigSource.class);
            Mockito.when(mock.getName()).thenReturn(prefix + ":" + uri.toString());
            return mock;
        }

        @Override
        protected List<ConfigSource> tryFileSystem(URI uri, int ordinal) {
            return Collections.singletonList(source("fs", uri));
        }

        @Override
        protected List<ConfigSource> tryClassPath(URI uri, int ordinal, ClassLoader classLoader) {
            return Collections.singletonList(source("cp", uri));
        }

        @Override
        protected List<ConfigSource> tryJar(URI uri, int ordinal) {
            return Collections.singletonList(source("jar", uri));
        }

        @Override
        protected List<ConfigSource> tryHttpResource(URI uri, int ordinal) {
            return Collections.singletonList(source("http", uri));
        }

        /**
         * The abstract method from {@link AbstractLocationConfigSourceLoader} that is not
         * used by the tests.  We simply return an empty list.
         */
        @Override
        protected List<ConfigSource> loadConfigSource(URL url, int ordinal) {
            return Collections.emptyList();
        }

        /**
         * Helper that forwards to the {@code loadConfigSources(String[],int,ClassLoader)}
         * method of the superclass.  This removes the ambiguity that the compiler sees
         * between the single‑String and array overloads.
         */
        List<ConfigSource> loadConfigSourcesArray(String[] locations, int ordinal, ClassLoader cl) {
            return super.loadConfigSources(locations, ordinal, cl);
        }
    }

    @Test
    public void testLoadConfigSources() {
        TestLoader loader = new TestLoader();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        // 1. null locations → empty list
        List<ConfigSource> result = loader.loadConfigSourcesArray(null, 100, cl);
        assertTrue("Result should be empty for null locations", result.isEmpty());

        // 2. empty array → empty list
        result = loader.loadConfigSourcesArray(new String[0], 100, cl);
        assertTrue("Result should be empty for empty locations", result.isEmpty());

        // 3. location without scheme → file system + class‑path
        String noScheme = "some/path.properties";
        result = loader.loadConfigSourcesArray(new String[]{noScheme}, 200, cl);
        assertThat(result, hasSize(2));
        assertThat(result.get(0).getName(), is("fs:" + URI.create(noScheme).toString()));
        assertThat(result.get(1).getName(), is("cp:" + URI.create(noScheme).toString()));

        // 4. file scheme → only file system
        String fileScheme = "file:/tmp/config.properties";
        result = loader.loadConfigSourcesArray(new String[]{fileScheme}, 300, cl);
        assertThat(result, hasSize(1));
        assertThat(result.get(0).getName(), is("fs:" + URI.create(fileScheme).toString()));

        // 5. jar scheme → only jar
        String jarScheme = "jar:file:/tmp/app.jar!/config.properties";
        result = loader.loadConfigSourcesArray(new String[]{jarScheme}, 400, cl);
        assertThat(result, hasSize(1));
        assertThat(result.get(0).getName(), is("jar:" + URI.create(jarScheme).toString()));

        // 6. http scheme → only http
        String httpScheme = "http://example.com/config.properties";
        result = loader.loadConfigSourcesArray(new String[]{httpScheme}, 500, cl);
        assertThat(result, hasSize(1));
        assertThat(result.get(0).getName(), is("http:" + URI.create(httpScheme).toString()));

        // 7. unsupported scheme → ConfigMessages.msg.schemeNotSupported exception
        String badScheme = "ftp://example.com/config.properties";
        try {
            loader.loadConfigSourcesArray(new String[]{badScheme}, 600, cl);
            fail("Expected an exception for unsupported scheme");
        } catch (RuntimeException e) {
            // ConfigMessages.msg.schemeNotSupported returns a ConfigException (runtime)
            assertThat(e.getMessage(), containsString("scheme not supported"));
        }
    }
}
