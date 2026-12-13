package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Tests for {@link AbstractLocationConfigSourceLoader#loadConfigSources(String[], int, ClassLoader)}.
 */
public class AbstractLocationConfigSourceLoader_loadConfigSources_5_STest {

    /**
     * A concrete loader that simply creates a {@link ConfigSource} whose name is the URL string
     * and whose ordinal is the supplied ordinal.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            return new ConfigSource() {
                @Override
                public String getName() {
                    return url.toString();
                }

                @Override
                public int getOrdinal() {
                    return ordinal;
                }

                @Override
                public java.util.Map<String, String> getProperties() {
                    return Collections.emptyMap();
                }

                @Override
                public String getValue(String propertyName) {
                    return null;
                }

                // SmallRye's ConfigSource adds this method; return an empty set for the test.
                @Override
                public Set<String> getPropertyNames() {
                    return Collections.emptySet();
                }
            };
        }

        // AbstractLocationConfigSourceLoader requires this method – we do not need any extensions for the test.
        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }
    }

    @Test
    public void testLoadConfigSources() throws Exception {
        // Arrange – two distinct locations
        String[] locations = new String[] { "location1", "location2" };
        int expectedOrdinal = 42;

        // Mock ClassLoader to return a single URL per location
        ClassLoader mockCl = Mockito.mock(ClassLoader.class);
        URL url1 = new URL("file:/tmp/fake1.properties");
        URL url2 = new URL("file:/tmp/fake2.properties");

        // Helper to create an Enumeration containing a single element
        @SuppressWarnings("unchecked")
        Enumeration<URL> enum1 = Collections.enumeration(Collections.singletonList(url1));
        @SuppressWarnings("unchecked")
        Enumeration<URL> enum2 = Collections.enumeration(Collections.singletonList(url2));

        Mockito.when(mockCl.getResources("location1")).thenReturn(enum1);
        Mockito.when(mockCl.getResources("location2")).thenReturn(enum2);

        TestLoader loader = new TestLoader();

        // Act
        List<ConfigSource> result = loader.loadConfigSources(locations, expectedOrdinal, mockCl);

        // Assert – we should have exactly two ConfigSources, one per location
        assertNotNull(result);
        assertThat(result, Matchers.hasSize(2));

        // Verify that each ConfigSource reflects the URL and ordinal we supplied
        List<String> names = new ArrayList<>();
        List<Integer> ordinals = new ArrayList<>();
        for (ConfigSource cs : result) {
            names.add(cs.getName());
            ordinals.add(cs.getOrdinal());
        }

        assertThat(names, Matchers.containsInAnyOrder(url1.toString(), url2.toString()));
        assertThat(ordinals, Matchers.everyItem(Matchers.is(expectedOrdinal)));

        // Verify that the ClassLoader was asked for each location exactly once
        Mockito.verify(mockCl, Mockito.times(1)).getResources("location1");
        Mockito.verify(mockCl, Mockito.times(1)).getResources("location2");
        Mockito.verifyNoMoreInteractions(mockCl);
    }
}
