package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

/**
 * Tests for {@link AbstractLocationConfigSourceFactory#getConfigSources(ConfigSourceContext)}.
 */
public class AbstractLocationConfigSourceFactory_getConfigSources_2_STest {

    /**
     * Verifies that the factory reads the {@code config.locations} property,
     * splits it correctly and delegates to the concrete {@code getConfigSources(String, int)}
     * implementation for each location.
     *
     * The test covers two situations in a single method:
     * <ul>
     *   <li>When {@code config.locations} contains two comma‑separated locations.</li>
     *   <li>When the property is {@code null}, expecting an empty result.</li>
     * </ul>
     */
    @Test
    public void testGetConfigSources() {
        // -----------------------------------------------------------------
        // 1. Prepare a concrete factory that returns a dummy ConfigSource per location
        // -----------------------------------------------------------------
        class DummyFactory extends AbstractLocationConfigSourceFactory {
            @Override
            protected Iterable<ConfigSource> getConfigSources(String location, int ordinal) {
                ConfigSource cs = new ConfigSource() {
                    @Override public Map<String, String> getProperties() {
                        return Collections.singletonMap("dummyKey", location);
                    }
                    @Override public String getValue(String propertyName) {
                        return location;
                    }
                    @Override public String getName() {
                        return "CS-" + location;
                    }
                    @Override public int getOrdinal() {
                        return ordinal;
                    }
                };
                return Collections.singletonList(cs);
            }
        }

        DummyFactory factory = new DummyFactory();

        // -----------------------------------------------------------------
        // 2. Mock ConfigSourceContext to return a ConfigValue with two locations
        // -----------------------------------------------------------------
        ConfigSourceContext ctxWithLocations = Mockito.mock(ConfigSourceContext.class);
        ConfigValue cv = Mockito.mock(ConfigValue.class);
        Mockito.when(ctxWithLocations.getValue("config.locations")).thenReturn(cv);
        Mockito.when(cv.getValue()).thenReturn("locA,locB");

        // -----------------------------------------------------------------
        // 3. Invoke the method under test
        // -----------------------------------------------------------------
        Iterable<ConfigSource> result = factory.getConfigSources(ctxWithLocations);
        List<ConfigSource> list = new ArrayList<>();
        result.forEach(list::add);

        // -----------------------------------------------------------------
        // 4. Assertions for the first scenario (two locations)
        // -----------------------------------------------------------------
        assertThat("Two ConfigSources should be produced", list, hasSize(2));
        // Names must reflect the supplied locations
        assertThat(list, containsInAnyOrder(
                hasProperty("name", equalTo("CS-locA")),
                hasProperty("name", equalTo("CS-locB"))
        ));

        // -----------------------------------------------------------------
        // 5. Now test the behaviour when the property is missing (null)
        // -----------------------------------------------------------------
        ConfigSourceContext ctxWithoutLocations = Mockito.mock(ConfigSourceContext.class);
        ConfigValue cvNull = Mockito.mock(ConfigValue.class);
        Mockito.when(ctxWithoutLocations.getValue("config.locations")).thenReturn(cvNull);
        Mockito.when(cvNull.getValue()).thenReturn(null);

        Iterable<ConfigSource> emptyResult = factory.getConfigSources(ctxWithoutLocations);
        // Convert to a list for easy size checking
        List<ConfigSource> emptyList = new ArrayList<>();
        emptyResult.forEach(emptyList::add);

        assertThat("Result should be empty when config.locations is null", emptyList, is(empty()));
    }
}
