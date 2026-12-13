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
import java.nio.charset.StandardCharsets;
import java.util.Iterator;

/**
 * Tests the {@code PropertiesConfigSourceProvider.resource(String, ClassLoader)} factory method.
 */
public class PropertiesConfigSourceProvider_resource_5_STest {

    @Test
    public void testResource() {
        // --- arrange ---------------------------------------------------------
        // a simple properties file content
        final String props = "my.key=myvalue\nanother=123";
        final InputStream stream = new ByteArrayInputStream(props.getBytes(StandardCharsets.UTF_8));

        // mock a ClassLoader that returns the above stream for the given location
        ClassLoader mockCl = Mockito.mock(ClassLoader.class);
        Mockito.when(mockCl.getResourceAsStream("test.properties")).thenReturn(stream);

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
