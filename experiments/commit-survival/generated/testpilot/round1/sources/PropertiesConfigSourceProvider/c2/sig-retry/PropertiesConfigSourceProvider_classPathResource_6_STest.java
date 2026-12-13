package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Iterator;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertiesConfigSourceProvider_classPathResource_6_STest {

    @Test
    public void testClassPathResource() throws Exception {
        // -------------------------------------------------
        // 1. Happy path – a properties file is found on the class‑path
        // -------------------------------------------------
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);
        String location = "test.properties";
        String content = "my.key=myValue\nanother=123";

        // Mock a URL that will return the desired InputStream when opened
        URL mockUrl = Mockito.mock(URL.class);
        Mockito.when(mockUrl.openStream())
               .thenReturn(new ByteArrayInputStream(content.getBytes()));

        // The provider uses ClassLoader#getResources, not getResourceAsStream,
        // so we must mock that call to return an enumeration containing our mock URL
        Enumeration<URL> resources = Collections.enumeration(Collections.singletonList(mockUrl));
        Mockito.when(mockLoader.getResources(location)).thenReturn(resources);

        // Create the provider and obtain the ConfigSource(s)
        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.classPathResource(location, mockLoader);
        Iterable<ConfigSource> sources = provider.getConfigSources(mockLoader);

        // there must be exactly one ConfigSource
        Iterator<ConfigSource> it = sources.iterator();
        assertTrue("Expected a ConfigSource to be present", it.hasNext());
        ConfigSource cs = it.next();
        assertFalse("Only one ConfigSource should be present", it.hasNext());

        // the ConfigSource should expose the properties we supplied
        assertThat(cs.getValue("my.key"), is("myValue"));
        assertThat(cs.getValue("another"), is("123"));
        // the name should contain the location we asked for (implementation detail, but commonly true)
        assertThat(cs.getName(), containsString(location));

        // -------------------------------------------------
        // 2. Negative path – the resource does not exist
        // -------------------------------------------------
        String missingLocation = "missing.properties";

        // Return an empty enumeration to simulate “resource not found”
        Enumeration<URL> emptyResources = Collections.emptyEnumeration();
        Mockito.when(mockLoader.getResources(missingLocation)).thenReturn(emptyResources);

        PropertiesConfigSourceProvider missingProvider = PropertiesConfigSourceProvider.classPathResource(missingLocation, mockLoader);
        Iterable<ConfigSource> missingSources = missingProvider.getConfigSources(mockLoader);

        // No ConfigSource should be produced when the resource cannot be found
        assertFalse("No ConfigSource should be returned for a missing resource", missingSources.iterator().hasNext());
    }
}
