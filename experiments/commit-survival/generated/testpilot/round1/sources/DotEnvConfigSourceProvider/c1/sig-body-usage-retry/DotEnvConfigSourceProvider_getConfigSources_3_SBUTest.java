package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DotEnvConfigSourceProvider_getConfigSources_3_SBUTest {

    @Test
    public void testGetConfigSources() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a fake .env content
        final String envContent = "FOO=bar\nBAZ=qux\n# comment line\nEMPTY=\n";

        // mock a ClassLoader
        ClassLoader mockCl = Mockito.mock(ClassLoader.class);

        // create a dummy URL that returns the envContent when opened
        URL dummyUrl = new URL(null, "memory:test.env", new URLStreamHandler() {
            @Override
            protected URLConnection openConnection(URL u) {
                return new URLConnection(u) {
                    @Override
                    public void connect() {
                        // no‑op
                    }

                    @Override
                    public InputStream getInputStream() {
                        return new ByteArrayInputStream(envContent.getBytes());
                    }
                };
            }
        });

        // the provider asks for resources, so we return an enumeration containing the dummy URL
        Enumeration<URL> resources = Collections.enumeration(Collections.singletonList(dummyUrl));
        Mockito.when(mockCl.getResources("test.env")).thenReturn(resources);

        // also stub getResourceAsStream for completeness (some implementations may call it)
        Mockito.when(mockCl.getResourceAsStream("test.env"))
               .thenReturn(new ByteArrayInputStream(envContent.getBytes()));

        // create the provider with the explicit location "test.env"
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider("test.env");

        // ----- act -----------------------------------------------------------
        List<ConfigSource> sources = provider.getConfigSources(mockCl);

        // ----- assert ---------------------------------------------------------
        // we expect exactly one ConfigSource (the .env file)
        assertNotNull(sources);
        assertThat(sources, hasSize(1));

        ConfigSource cs = sources.get(0);
        // the name should contain the location we gave
        assertThat(cs.getName(), containsString("test.env"));
        // the ordinal should be the default for .env (295 as used in the source)
        assertEquals(295, cs.getOrdinal());

        // verify that the properties are correctly parsed
        assertEquals("bar", cs.getValue("FOO"));
        assertEquals("qux", cs.getValue("BAZ"));
        // empty value should be present as an empty string
        assertEquals("", cs.getValue("EMPTY"));
        // comment lines must be ignored
        assertNull(cs.getValue("# comment line"));
        // a non‑existent key must return null
        assertNull(cs.getValue("UNKNOWN"));
    }
}
