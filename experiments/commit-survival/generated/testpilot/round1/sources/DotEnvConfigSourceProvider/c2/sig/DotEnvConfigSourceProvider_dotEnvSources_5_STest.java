package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.net.URL;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProvider_dotEnvSources_5_STest {

    @Test
    public void testDotEnvSources() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a temporary .env file with a few entries, a comment and a blank line
        // -----------------------------------------------------------------
        File tempEnv = File.createTempFile("test", ".env");
        tempEnv.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempEnv)) {
            writer.write("# this is a comment line\n");
            writer.write("FOO=bar\n");
            writer.write("\n"); // blank line
            writer.write("BAZ=qux\n");
        }

        // -----------------------------------------------------------------
        // 2. Mock a ClassLoader that will return the URL of the temporary file
        //    when getResources("mytest.env") is called.
        // -----------------------------------------------------------------
        ClassLoader mockCl = Mockito.mock(ClassLoader.class);
        URL envUrl = tempEnv.toURI().toURL();
        Mockito.when(mockCl.getResources("mytest.env"))
                .thenReturn(Collections.enumeration(Collections.singletonList(envUrl)));

        // -----------------------------------------------------------------
        // 3. Invoke the method under test
        // -----------------------------------------------------------------
        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources("mytest.env", mockCl);

        // -----------------------------------------------------------------
        // 4. Verify the result
        // -----------------------------------------------------------------
        assertNotNull("Returned list must not be null", sources);
        assertEquals("Exactly one ConfigSource should be created", 1, sources.size());

        ConfigSource cs = sources.get(0);
        // The name of the source is usually the location string; we only check it is non‑null
        assertNotNull("ConfigSource name must not be null", cs.getName());

        // Verify that the properties have been read correctly
        assertEquals("bar", cs.getValue("FOO"));
        assertEquals("qux", cs.getValue("BAZ"));
        // Comment lines and blank lines must be ignored
        assertNull("Comment lines must not become properties", cs.getValue("# this is a comment line"));
        assertNull("Blank lines must not become properties", cs.getValue(""));
        // Unknown key must return null
        assertNull(cs.getValue("UNKNOWN"));
    }
}
