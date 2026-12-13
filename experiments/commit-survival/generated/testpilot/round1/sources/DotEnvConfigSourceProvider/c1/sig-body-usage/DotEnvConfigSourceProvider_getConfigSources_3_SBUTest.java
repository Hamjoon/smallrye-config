package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DotEnvConfigSourceProvider_getConfigSources_3_SBUTest {

    @Test
    public void testGetConfigSources() {
        // ----- arrange -------------------------------------------------------
        // a fake .env content
        String envContent = "FOO=bar\nBAZ=qux\n# comment line\nEMPTY=\n";
        // mock a ClassLoader that will return the above content for the given resource name
        ClassLoader mockCl = Mockito.mock(ClassLoader.class);
        // the provider looks for the resource name we give it; we use "test.env"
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
