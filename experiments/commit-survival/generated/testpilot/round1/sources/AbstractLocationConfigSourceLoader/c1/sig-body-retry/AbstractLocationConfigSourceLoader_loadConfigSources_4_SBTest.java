package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the protected {@code loadConfigSources(String[],int)} method of
 * {@link AbstractLocationConfigSourceLoader}. The test creates a concrete
 * subclass that overrides the three‑argument variant and verifies that the
 * two‑argument variant delegates to it with the same arguments and returns
 * the list produced by the override.
 */
public class AbstractLocationConfigSourceLoader_loadConfigSources_4_SBTest {

    /**
     * Concrete loader used only for the test – it records the received arguments
     * and returns a list of mock {@link ConfigSource}s, one per supplied location.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal,
                                                      ClassLoader classLoader) {
            // verify that the class loader is not null (the default implementation supplies it)
            assertNotNull("ClassLoader must be supplied", classLoader);
            List<ConfigSource> result = new ArrayList<>();
            for (String loc : locations) {
                ConfigSource cs = Mockito.mock(ConfigSource.class);
                Mockito.when(cs.getName()).thenReturn(loc);
                Mockito.when(cs.getOrdinal()).thenReturn(ordinal);
                result.add(cs);
            }
            return result;
        }
    }

    @Test
    public void testLoadConfigSources() throws Exception {
        // arrange
        String[] locations = new String[] { "first-location", "second-location" };
        int ordinal = 123;
        TestLoader loader = new TestLoader();

        // act – invoke the protected two‑argument method via reflection
        Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("loadConfigSources", String[].class, int.class);
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ConfigSource> sources = (List<ConfigSource>) m.invoke(loader, locations, ordinal);

        // assert – the returned list must contain a mock ConfigSource for each location
        assertThat(sources, Matchers.hasSize(locations.length));
        for (int i = 0; i < locations.length; i++) {
            ConfigSource cs = sources.get(i);
            assertThat(cs.getName(), Matchers.is(locations[i]));
            assertThat(cs.getOrdinal(), Matchers.is(ordinal));
        }
    }
}
