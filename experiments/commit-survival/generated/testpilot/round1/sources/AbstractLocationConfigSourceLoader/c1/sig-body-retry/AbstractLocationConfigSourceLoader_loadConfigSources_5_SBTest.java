package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_loadConfigSources_5_SBTest {

    /**
     * Tests the protected {@code loadConfigSources} method with a mixture of location strings.
     * <p>
     * The test verifies that:
     * <ul>
     *   <li>locations without a scheme trigger both {@code tryFileSystem} and {@code tryClassPath}</li>
     *   <li>locations with the {@code file} scheme trigger only {@code tryFileSystem}</li>
     *   <li>locations with the {@code jar} scheme trigger only {@code tryJar}</li>
     *   <li>the combined list of {@link ConfigSource}s is returned in the order the delegate methods are called</li>
     *   <li>an unsupported scheme results in the expected {@link ConfigMessages.ConfigException}</li>
     * </ul>
     */
    @Test
    public void testLoadConfigSources() {
        // -----------------------------------------------------------------
        // Arrange – a concrete loader that records which delegate methods are
        // invoked and returns a mock ConfigSource for each call.
        // -----------------------------------------------------------------
        class TestLoader extends AbstractLocationConfigSourceLoader {
            final List<String> callLog = new ArrayList<>();

            @Override
            protected List<ConfigSource> tryFileSystem(URI uri, int ordinal) {
                callLog.add("fileSystem:" + uri);
                ConfigSource cs = Mockito.mock(ConfigSource.class);
                Mockito.when(cs.getName()).thenReturn("fs:" + uri);
                return Collections.singletonList(cs);
            }

            @Override
            protected List<ConfigSource> tryClassPath(URI uri, int ordinal, ClassLoader classLoader) {
                callLog.add("classPath:" + uri);
                ConfigSource cs = Mockito.mock(ConfigSource.class);
                Mockito.when(cs.getName()).thenReturn("cp:" + uri);
                return Collections.singletonList(cs);
            }

            @Override
            protected List<ConfigSource> tryJar(URI uri, int ordinal) {
                callLog.add("jar:" + uri);
                ConfigSource cs = Mockito.mock(ConfigSource.class);
                Mockito.when(cs.getName()).thenReturn("jar:" + uri);
                return Collections.singletonList(cs);
            }

            @Override
            protected List<ConfigSource> tryHttpResource(URI uri, int ordinal) {
                callLog.add("http:" + uri);
                ConfigSource cs = Mockito.mock(ConfigSource.class);
                Mockito.when(cs.getName()).thenReturn("http:" + uri);
                return Collections.singletonList(cs);
            }
        }

        TestLoader loader = new TestLoader();

        // -----------------------------------------------------------------
        // Act – invoke the method with a mixture of location strings.
        // -----------------------------------------------------------------
        String[] locations = new String[] {
                "some/path.properties",                                 // no scheme → fileSystem + classPath
                "file:/tmp/config.properties",                           // file scheme → fileSystem only
                "jar:file:/tmp/app.jar!/config.properties"               // jar scheme → jar only
        };
        int ordinal = 100;
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        List<ConfigSource> result = loader.loadConfigSources(locations, ordinal, cl);

        // -----------------------------------------------------------------
        // Assert – verify the delegate call order and the returned sources.
        // -----------------------------------------------------------------
        List<String> expectedCalls = new ArrayList<>();
        // first location (no scheme)
        expectedCalls.add("fileSystem:" + URI.create("some/path.properties"));
        expectedCalls.add("classPath:" + URI.create("some/path.properties"));
        // second location (file scheme)
        expectedCalls.add("fileSystem:" + URI.create("file:/tmp/config.properties"));
        // third location (jar scheme)
        expectedCalls.add("jar:" + URI.create("jar:file:/tmp/app.jar!/config.properties"));

        assertEquals("Delegate methods were not called in the expected order", expectedCalls, loader.callLog);
        assertEquals("Unexpected number of ConfigSource objects returned", 4, result.size());

        // Verify that each ConfigSource carries the name we set in the mock.
        assertEquals("fs:" + URI.create("some/path.properties"), result.get(0).getName());
        assertEquals("cp:" + URI.create("some/path.properties"), result.get(1).getName());
        assertEquals("fs:" + URI.create("file:/tmp/config.properties"), result.get(2).getName());
        assertEquals("jar:" + URI.create("jar:file:/tmp/app.jar!/config.properties"), result.get(3).getName());

        // -----------------------------------------------------------------
        // Additional check – unsupported scheme should raise the proper exception.
        // -----------------------------------------------------------------
        String[] badLocation = new String[] { "ftp://example.com/config.properties" };
        try {
            loader.loadConfigSources(badLocation, ordinal, cl);
            fail("Expected ConfigMessages.ConfigException for unsupported scheme");
        } catch (ConfigMessages.ConfigException expected) {
            // expected path – verify the message mentions the unsupported scheme
            assertTrue(expected.getMessage().contains("ftp"));
        }
    }
}
