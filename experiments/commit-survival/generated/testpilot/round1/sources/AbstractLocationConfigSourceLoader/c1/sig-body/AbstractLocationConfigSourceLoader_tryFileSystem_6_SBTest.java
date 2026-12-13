package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.FileNotFoundException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractLocationConfigSourceLoader_tryFileSystem_6_SBTest {

    /**
     * Concrete loader used only for the test. All abstract behaviour is stubbed so that we can
     * focus on the {@code tryFileSystem} implementation.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected boolean validExtension(Path path) {
            // accept every file – the test does not care about extensions
            return true;
        }

        @Override
        protected void addConfigSource(URI uri, int ordinal, List<ConfigSource> list) {
            // create a simple mock ConfigSource whose name is the URI string
            ConfigSource cs = Mockito.mock(ConfigSource.class);
            Mockito.when(cs.getName()).thenReturn(uri.toString());
            list.add(cs);
        }

        @Override
        protected void consumeAsPath(URL url, ConfigSourcePathConsumer consumer) {
            // not exercised by the test (directory case only)
        }

        @Override
        protected URL toURL(URI uri) {
            try {
                return uri.toURL();
            } catch (MalformedURLException e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        protected boolean failOnMissingFile() {
            // we want the missing‑file branch to be taken
            return true;
        }
    }

    @Test
    public void testTryFileSystem() throws Exception {
        TestLoader loader = new TestLoader();

        // -------------------------------------------------
        // 1. Directory case – two regular files should be turned into ConfigSources
        // -------------------------------------------------
        Path tempDir = Files.createTempDirectory("cfgtestDir");
        Path file1 = Files.createTempFile(tempDir, "a", ".properties");
        Path file2 = Files.createTempFile(tempDir, "b", ".properties");

        List<ConfigSource> dirSources = loader.tryFileSystem(tempDir.toUri(), 123);
        assertEquals("Two config sources must be discovered", 2, dirSources.size());

        // the order is not guaranteed – just check that both URIs appear
        assertThat(dirSources.get(0).getName(),
                isOneOf(file1.toUri().toString(), file2.toUri().toString()));
        assertThat(dirSources.get(1).getName(),
                isOneOf(file1.toUri().toString(), file2.toUri().toString()));

        // -------------------------------------------------
        // 2. Missing‑file case – should raise the ConfigMessages exception
        // -------------------------------------------------
        Path missing = tempDir.resolve("nonexistent.properties");
        try {
            loader.tryFileSystem(missing.toUri(), 123);
            fail("Expected an exception because the file does not exist and failOnMissingFile() is true");
        } catch (RuntimeException e) {
            // The message produced by ConfigMessages contains the URI string
            assertThat(e.getMessage(), containsString(missing.toString()));
        } finally {
            // clean up temporary files
            Files.deleteIfExists(file1);
            Files.deleteIfExists(file2);
            Files.deleteIfExists(tempDir);
        }
    }
}
