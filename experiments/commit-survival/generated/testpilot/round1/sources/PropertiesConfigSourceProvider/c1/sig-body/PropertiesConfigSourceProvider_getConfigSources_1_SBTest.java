package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link PropertiesConfigSourceProvider#getConfigSources(ClassLoader)}.
 */
public class PropertiesConfigSourceProvider_getConfigSources_1_SBTest {

    @Test
    public void testGetConfigSources() {
        // Arrange: create mock ConfigSource instances and a list containing them
        ConfigSource cs1 = Mockito.mock(ConfigSource.class);
        ConfigSource cs2 = Mockito.mock(ConfigSource.class);
        List<ConfigSource> expectedList = new ArrayList<>();
        expectedList.add(cs1);
        expectedList.add(cs2);

        // The provider under test simply returns the list supplied at construction time
        PropertiesConfigSourceProvider provider = new PropertiesConfigSourceProvider(expectedList);

        // Act: invoke the method under test
        List<ConfigSource> actualList = provider.getConfigSources(Thread.currentThread().getContextClassLoader());

        // Assert: the returned list is the same instance and contains the expected elements
        assertThat(actualList, Matchers.sameInstance(expectedList));
        assertEquals(2, actualList.size());
        assertTrue(actualList.contains(cs1));
        assertTrue(actualList.contains(cs2));
    }
}
