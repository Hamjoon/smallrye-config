package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Optional;

/**
 * Tests for {@link DotEnvConfigSourceProvider#dotEnvSources(String, ClassLoader)}.
 */
public class DotEnvConfigSourceProvider_dotEnvSources_5_STest {

    @Test
    public void testDotEnvSources() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a temporary .env file with a few entries and a comment.
        // -----------------------------------------------------------------
        File tempEnv = File.createTempFile("test", ".env");
        tempEnv.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempEnv)) {
            writer.write("# this is a comment line\n");
            writer.write("FOO=bar\n");
            writer.write("BAZ=qux\n");
        }

        // ---------------------------------------------------------------
        // 2. Mock a ClassLoader that returns the URL of the temporary file
        //    when getResources("my-test.env") is invoked.
        // ---------------------------------------------------------------
        ClassLoader mockCl = Mockito.mock(ClassLoader.class);
        URL envUrl = tempEnv.toURI().toURL();
        Enumeration<URL> urls = Collections.enumeration(Collections.singletonList(envUrl));
        Mockito.when(mockCl.getResources("my-test.env")).thenReturn(urls);

        // ---------------------------------------------------------------
        // 3. Call the method under test.
        // ---------------------------------------------------------------
        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources("my-test.env", mockCl);

        // ---------------------------------------------------------------
        // 4. Verify the result.
        // ---------------------------------------------------------------
        assertNotNull("Resulting list must not be null", sources);
        // The provider may also add a default .env source, so we only require at least one.
        assertThat("At least one ConfigSource should be produced", sources, hasSize(greaterThanOrEqualTo(1)));

        // Find the ConfigSource that actually contains the properties we wrote.
        Optional<ConfigSource> maybeCs = sources.stream()
                .filter(cs -> cs.getValue("FOO") != null || cs.getValue("BAZ") != null)
                .findFirst();

        ConfigSource cs = maybeCs.orElseThrow(() -> new AssertionError("No ConfigSource contains the expected properties"));

        // The name usually contains the location; we only assert it is non‑empty.
        assertThat("ConfigSource name should be non‑empty", cs.getName(), not(isEmptyOrNullString()));

        // Verify that the properties from the .env file are present.
        assertEquals("bar", cs.getValue("FOO"));
        assertEquals("qux", cs.getValue("BAZ"));
        // Comment lines must be ignored – the key should be absent.
        assertNull("Comment lines must not become properties", cs.getValue("# this is a comment line"));
    }
}
