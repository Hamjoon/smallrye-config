package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Iterator;

/**
 * Tests the {@code PropertiesConfigSourceProvider.resource(String, ClassLoader)} factory method.
 */
public class PropertiesConfigSourceProvider_resource_5_STest {

    @Test
    public void testResource() throws Exception {
        // --- arrange ---------------------------------------------------------
        // a simple properties file content
        final String props = "my.key=myvalue\nanother=123";

        // mock a ClassLoader that returns the above stream for the given location
        ClassLoader mockCl = Mockito.mock(ClassLoader.class);
        // stub getResourceAsStream – used by the provider when it finally reads the file
        Mockito.when(mockCl.getResourceAsStream("test.properties"))
               .thenReturn(new ByteArrayInputStream(props.getBytes(StandardCharsets.UTF_8)));

        // stub getResources – the provider first asks the class‑loader for an Enumeration<URL>
        URL fakeUrl = new URL("file", null, -1, "test.properties", new URLStreamHandler() {
            @Override
            protected URLConnection openConnection(URL u) {
                return new URLConnection(u) {
                    @Override
                    public void connect() { /* no‑op */ }

                    @Override
                    public InputStream getInputStream() {
                        return new ByteArrayInputStream(props.getBytes(StandardCharsets.UTF_8));
                    }
                };
            }
        });
        Enumeration<URL> resources = Collections.enumeration(Collections.singleton(fakeUrl));
        Mockito.when(mockCl.getResources("test.properties")).thenReturn(resources);

        // --- act -------------------------------------------------------------
        // obtain the provider using the static factory method
        PropertiesConfigSourceProvider provider =
                PropertiesConfigSourceProvider.resource("test.properties", mockCl);

        // --- assert ----------------------------------------------------------
        assertNotNull("The provider must not be null", provider);

        // ask the provider for its ConfigSources
        Iterable<ConfigSource> sources = provider.getConfigSources(mockCl);
        assertNotNull("ConfigSources iterable must not be null", sources);

        // locate the ConfigSource that contains our key
        ConfigSource found = null;
        Iterator<ConfigSource> it = sources.iterator();
        while (it.hasNext()) {
            ConfigSource cs = it.next();
            if (cs.getValue("my.key") != null) {
                found = cs;
                break;
            }
        }

        assertNotNull("A ConfigSource containing 'my.key' should be present", found);
        assertThat("The property value must be read correctly",
                found.getValue("my.key"), Matchers.equalTo("myvalue"));
        assertThat("The second property must also be present",
                found.getValue("another"), Matchers.equalTo("123"));
    }
}
