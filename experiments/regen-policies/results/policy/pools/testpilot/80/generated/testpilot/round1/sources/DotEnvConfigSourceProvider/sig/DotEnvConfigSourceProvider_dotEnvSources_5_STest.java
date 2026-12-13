package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Tests for {@link DotEnvConfigSourceProvider#dotEnvSources(String, ClassLoader)}.
 */
public class DotEnvConfigSourceProvider_dotEnvSources_5_STest {

    @Test
    public void testDotEnvSources() {
        // ----- arrange -------------------------------------------------------
        // Mock a ClassLoader that returns a simple .env content when asked for "test.env"
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        String envContent = "FOO=bar\nBAZ=qux";
        Mockito.when(mockClassLoader.getResourceAsStream("test.env"))
               .thenReturn(new ByteArrayInputStream(envContent.getBytes(StandardCharsets.UTF_8)));

        // ----- act -----------------------------------------------------------
        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources("test.env", mockClassLoader);

        // ----- assert ---------------------------------------------------------
        assertNotNull("The returned list must not be null", sources);
        assertEquals("Exactly one ConfigSource should be created for a valid .env file", 1, sources.size());

        ConfigSource configSource = sources.get(0);
        assertEquals("bar", configSource.getValue("FOO"));
        assertEquals("qux", configSource.getValue("BAZ"));
        assertNull("Unknown keys should return null", configSource.getValue("UNKNOWN"));
    }
}
