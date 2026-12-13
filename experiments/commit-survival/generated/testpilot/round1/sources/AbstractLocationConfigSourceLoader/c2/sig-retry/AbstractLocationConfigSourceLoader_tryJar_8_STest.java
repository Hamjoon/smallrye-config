package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractLocationConfigSourceLoader_tryJar_8_STest {

    /**
     * Tests that {@code AbstractLocationConfigSourceLoader#tryJar(URI,int)} correctly iterates over the
     * entries of a JAR file, delegates to {@code loadConfigSource(URL,int)} for each entry and returns
     * the aggregated list of {@link ConfigSource}s.
     *
     * The test creates a temporary JAR containing a single {@code *.properties} file.  The concrete
     * loader implementation returns a dummy {@link ConfigSource} for any URL that ends with
     * {@code ".properties"}.  The test then invokes the protected {@code tryJar} method via reflection
     * and verifies that the resulting list contains exactly one {@link ConfigSource} whose name matches
     * the entry URL.
     */
    @Test
    public void testTryJar() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a temporary JAR file with a single properties entry.
        // -----------------------------------------------------------------
        Path jarPath = Files.createTempFile("test-jar", ".jar");
        File jarFile = jarPath.toFile();
        try (JarOutputStream jos = new JarOutputStream(Files.newOutputStream(jarPath))) {
            JarEntry entry = new JarEntry("test.properties");
            jos.putNextEntry(entry);
            jos.write("key=value".getBytes(StandardCharsets.UTF_8));
            jos.closeEntry();
        }

        // -----------------------------------------------------------------
        // 2. Build a "jar:" URI that points to the temporary JAR.
        //    The format is: jar:file:/absolute/path/to/jar!/
        // -----------------------------------------------------------------
        URI jarUri = new URI("jar", jarFile.toURI().toString() + "!/", null);

        // -----------------------------------------------------------------
        // 3. Provide a concrete loader that creates a dummy ConfigSource for
        //    any URL ending with ".properties".
        // -----------------------------------------------------------------
        AbstractLocationConfigSourceLoader loader = new AbstractLocationConfigSourceLoader() {
            @Override
            protected ConfigSource loadConfigSource(URL url, int ordinal) {
                // Simple rule: only handle ".properties" entries.
                if (url.getPath().endsWith(".properties")) {
                    return new ConfigSource() {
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
                            return url.toString();
                        }

                        @Override
                        public int getOrdinal() {
                            return ordinal;
                        }

                        @Override
                        public Set<String> getPropertyNames() {
                            return Collections.emptySet();
                        }
                    };
                }
                return null;
            }
        };

        // -----------------------------------------------------------------
        // 4. Invoke the protected tryJar method via reflection.
        // -----------------------------------------------------------------
        Method tryJarMethod = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("tryJar", URI.class, int.class);
        tryJarMethod.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ConfigSource> result = (List<ConfigSource>) tryJarMethod.invoke(loader, jarUri, 200);

        // -----------------------------------------------------------------
        // 5. Verify the outcome.
        // -----------------------------------------------------------------
        assertThat("Resulting list must contain exactly one ConfigSource", result, hasSize(1));
        ConfigSource cs = result.get(0);
        assertThat("ConfigSource name must contain the entry name", cs.getName(),
                containsString("test.properties"));
        assertEquals("Ordinal must be the one supplied to tryJar", 200, cs.getOrdinal());

        // -----------------------------------------------------------------
        // 6. Clean up the temporary JAR file.
        // -----------------------------------------------------------------
        Files.deleteIfExists(jarPath);
    }
}
