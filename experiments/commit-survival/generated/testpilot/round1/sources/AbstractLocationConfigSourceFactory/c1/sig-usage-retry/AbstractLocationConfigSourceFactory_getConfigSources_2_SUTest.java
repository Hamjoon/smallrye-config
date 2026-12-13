package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractLocationConfigSourceFactory_getConfigSources_2_SUTest {

    /**
     * Tests {@link AbstractLocationConfigSourceFactory#getConfigSources(ConfigSourceContext)}.
     * <p>
     * The test creates a concrete subclass of {@code AbstractLocationConfigSourceFactory}
     * that looks for a property named {@code my.locations}. The property value is a
     * comma‑separated list of two valid URLs. The factory should return a {@code ConfigSource}
     * for each URL. The test also verifies the behaviour when the location property is
     * missing or its value is {@code null}.
     * </p>
     */
    @Test
    public void testGetConfigSources() {
        // ----- 1. happy path – two locations are supplied -----------------
        ConfigSourceContext happyContext = Mockito.mock(ConfigSourceContext.class);
        ConfigValue happyValue = Mockito.mock(ConfigValue.class);
        Mockito.when(happyContext.getValue("my.locations")).thenReturn(happyValue);
        // two simple file URLs (they do not need to exist for the test)
        String locationString = "file:/tmp/a.properties,file:/tmp/b.properties";
        Mockito.when(happyValue.getValue()).thenReturn(locationString);

        TestFactory factory = new TestFactory();

        Iterable<ConfigSource> happyResult = factory.getConfigSources(happyContext);
        List<ConfigSource> happyList = toList(happyResult);

        assertThat("Two ConfigSources should be created", happyList, hasSize(2));
        // verify that each ConfigSource reports the URL it was created from as its name
        assertThat(happyList.get(0).getName(), is("file:/tmp/a.properties"));
        assertThat(happyList.get(1).getName(), is("file:/tmp/b.properties"));

        // ----- 2. missing property – should return an empty iterable ----------
        ConfigSourceContext missingContext = Mockito.mock(ConfigSourceContext.class);
        Mockito.when(missingContext.getValue("my.locations")).thenReturn(null);

        Iterable<ConfigSource> missingResult = factory.getConfigSources(missingContext);
        List<ConfigSource> missingList = toList(missingResult);
        assertThat("No ConfigSource should be returned when the property is missing", missingList, is(empty()));

        // ----- 3. property present but value is null – also empty ----------
        ConfigSourceContext nullValueContext = Mockito.mock(ConfigSourceContext.class);
        ConfigValue nullValue = Mockito.mock(ConfigValue.class);
        Mockito.when(nullValueContext.getValue("my.locations")).thenReturn(nullValue);
        Mockito.when(nullValue.getValue()).thenReturn(null);

        Iterable<ConfigSource> nullValueResult = factory.getConfigSources(nullValueContext);
        List<ConfigSource> nullValueList = toList(nullValueResult);
        assertThat("No ConfigSource should be returned when the property value is null", nullValueList, is(empty()));
    }

    /** Simple concrete implementation used only for the test. */
    private static class TestFactory extends AbstractLocationConfigSourceFactory {
        @Override
        protected String getLocationPropertyName() {
            return "my.locations";
        }

        /**
         * The current SmallRye version expects a {@code loadConfigSource(URL, int)} method.
         * The {@code int} argument is the ordinal that should be used for the created
         * {@link ConfigSource}. For the purpose of this test we simply return a very
         * small {@link ConfigSource} implementation that reports its name (the URL) and
         * the supplied ordinal.
         */
        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            return new ConfigSource() {
                @Override
                public Map<String, String> getProperties() {
                    return Collections.emptyMap();
                }

                @Override
                public String getValue(String key) {
                    return null;
                }

                @Override
                public String getName() {
                    return url.toString();
                }

                @Override
                public int getOrdinal() {
                    return ordinal;
                }

                @Override
                public Set<String> getPropertyNames() {
                    return Collections.emptySet();
                }
            };
        }

        // The older {@code createConfigSource(URL)} method is kept for backward compatibility,
        // but it simply delegates to {@link #loadConfigSource(URL, int)} with a default ordinal.
        @Override
        protected ConfigSource createConfigSource(URL url) {
            return loadConfigSource(url, 100);
        }
    }

    /** Utility to materialise an {@link Iterable} into a {@link List}. */
    private static <T> List<T> toList(Iterable<T> iterable) {
        if (iterable == null) {
            return Collections.emptyList();
        }
        List<T> list = new ArrayList<>();
        for (T t : iterable) {
            list.add(t);
        }
        return list;
    }
}
