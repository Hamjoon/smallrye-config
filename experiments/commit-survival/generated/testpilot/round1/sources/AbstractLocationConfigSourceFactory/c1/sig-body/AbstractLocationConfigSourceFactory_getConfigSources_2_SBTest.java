package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Iterator;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.iterableWithSize;

public class AbstractLocationConfigSourceFactory_getConfigSources_2_SBTest {

    @Test
    public void testGetConfigSources() {
        // --------------------------------------------------------------------
        // Mocks for the ConfigSourceContext and ConfigValue
        // --------------------------------------------------------------------
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);
        ConfigValue configValue = Mockito.mock(ConfigValue.class);
        Mockito.when(context.getValue(AbstractLocationConfigSourceFactory.SMALLRYE_CONFIG_LOCATIONS))
               .thenReturn(configValue);

        // --------------------------------------------------------------------
        // A concrete factory that records the parameters passed to
        // loadConfigSources and returns a known ConfigSource list.
        // --------------------------------------------------------------------
        final ConfigSource dummySource = Mockito.mock(ConfigSource.class);
        final Iterable<ConfigSource> dummyResult = Collections.singletonList(dummySource);

        class TestFactory extends AbstractLocationConfigSourceFactory {
            String[] receivedLocations;
            int receivedOrdinal;

            @Override
            protected Iterable<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
                this.receivedLocations = locations;
                this.receivedOrdinal = ordinal;
                return dummyResult;
            }
        }

        TestFactory factory = new TestFactory();

        // --------------------------------------------------------------------
        // 1) When the config value is null → empty iterable is returned.
        // --------------------------------------------------------------------
        Mockito.when(configValue.getValue()).thenReturn(null);
        Iterable<ConfigSource> emptyResult = factory.getConfigSources(context);
        assertThat(emptyResult, iterableWithSize(0));

        // --------------------------------------------------------------------
        // 2) When a non‑null value is supplied → the locations are converted,
        //    loadConfigSources is invoked and its result is returned.
        // --------------------------------------------------------------------
        Mockito.reset(configValue);
        Mockito.when(configValue.getValue()).thenReturn("alpha,beta");
        Mockito.when(configValue.getConfigSourceOrdinal()).thenReturn(123);

        Iterable<ConfigSource> nonEmptyResult = factory.getConfigSources(context);
        // the factory should have delegated to loadConfigSources and returned its list
        assertThat(nonEmptyResult, iterableWithSize(1));
        Iterator<ConfigSource> it = nonEmptyResult.iterator();
        assertTrue(it.hasNext());
        assertSame(dummySource, it.next());

        // verify that the conversion produced the expected String[] and ordinal
        assertArrayEquals(new String[]{"alpha", "beta"}, factory.receivedLocations);
        assertEquals(123, factory.receivedOrdinal);
    }
}
