package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.OutputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_tryJar_8_STest {

    /**
     * Minimal concrete implementation of {@link AbstractLocationConfigSourceLoader}
     * that records whether {@code tryJar(JarFile, int)} is invoked.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {
        boolean jarInvoked = false;

        @Override
        protected String getFileExtension() {
            // not used in this test
            return "test";
        }

        @Override
        protected List<ConfigSource> tryFile(URI uri, int ordinal) {
            return Collections.emptyList();
        }

        @Override
        protected List<ConfigSource> tryClassPath(URI uri, int ordinal) {
            return Collections.emptyList();
        }

        @Override
        protected List<ConfigSource> tryJar(java.util.jar.JarFile jarFile, int ordinal) {
            jarInvoked = true;
            // For the purpose of the test we simply return an empty list.
            return Collections.emptyList();
        }

        /** Exposes the protected {@code tryJar(URI,int)} for testing. */
        public List<ConfigSource> invokeTryJar(URI uri, int ordinal) {
            return super.tryJar(uri, ordinal);
        }
    }

    @Test
    public void testTryJar() throws Exception {
        // ------------------------------------------------------------
        // 1. Create a temporary JAR file containing a single dummy entry.
        // ------------------------------------------------------------
        Path jarPath = Files.createTempFile("test", ".jar");
        try (OutputStream os = Files.newOutputStream(jarPath);
             JarOutputStream jos = new JarOutputStream(os)) {
            JarEntry entry = new JarEntry("dummy.txt");
            jos.putNextEntry(entry);
            jos.write("hello".getBytes());
            jos.closeEntry();
        }

        // ------------------------------------------------------------
        // 2. Invoke the protected tryJar(URI,int) via the concrete subclass.
        // ------------------------------------------------------------
        TestLoader loader = new TestLoader();
        URI jarUri = jarPath.toUri();

        List<ConfigSource> result = loader.invokeTryJar(jarUri, 200);

        // ------------------------------------------------------------
        // 3. Verify behaviour.
        // ------------------------------------------------------------
        assertTrue("tryJar(JarFile, int) should have been called", loader.jarInvoked);
        assertNotNull("Result list must not be null", result);
        assertTrue("Result list should be empty as per the test implementation", result.isEmpty());

        // ------------------------------------------------------------
        // 4. Clean up temporary file.
        // ------------------------------------------------------------
        Files.deleteIfExists(jarPath);
    }
}
