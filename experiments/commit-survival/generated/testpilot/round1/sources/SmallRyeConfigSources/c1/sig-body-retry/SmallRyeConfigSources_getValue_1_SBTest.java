package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueConfigSource;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceWithPriority;
import io.smallrye.config.ConfigValueImpl;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the {@code SmallRyeConfigSources#getValue(ConfigSourceInterceptorContext, String)} method.
 */
public class SmallRyeConfigSources_getValue_1_SBTest {

    @Test
    public void testGetValue() {
        // ----- arrange -------------------------------------------------------
        // name of the property we are looking for
        final String propertyName = "my.prop";

        // mock the ConfigValue that will be returned by the second source
        ConfigValue configValue = Mockito.mock(ConfigValue.class);
        // mock the builder returned by ConfigValue.from()
        ConfigValueImpl.Builder builder = Mockito.mock(ConfigValueImpl.Builder.class);
        // stub the builder chain: from() -> withConfigSourcePosition(i) -> build()
        Mockito.when(configValue.from()).thenReturn(builder);
        Mockito.when(builder.withConfigSourcePosition(Mockito.anyInt())).thenReturn(builder);
        Mockito.when(builder.build()).thenReturn(configValue);

        // first config source returns null (property not found)
        ConfigValueConfigSource source0 = Mockito.mock(ConfigValueConfigSource.class);
        Mockito.when(source0.getConfigValue(propertyName)).thenReturn(null);

        // second config source returns the mocked ConfigValue
        ConfigValueConfigSource source1 = Mockito.mock(ConfigValueConfigSource.class);
        Mockito.when(source1.getConfigValue(propertyName)).thenReturn(configValue);

        // list of config sources in the order they will be consulted
        List<ConfigSourceWithPriority> sources = Arrays.<ConfigSourceWithPriority>asList(source0, source1);

        // create the SmallRyeConfigSources instance with the prepared list
        SmallRyeConfigSources configSources = new SmallRyeConfigSources(sources);

        // ----- act -----------------------------------------------------------
        ConfigValue result = configSources.getValue(null, propertyName);

        // ----- assert --------------------------------------------------------
        // the result should be the same ConfigValue that the second source supplied
        assertThat(result, is(sameInstance(configValue)));

        // verify that the builder was asked to set the correct source position (index 1)
        Mockito.verify(builder).withConfigSourcePosition(1);
        // verify that build() was finally called
        Mockito.verify(builder).build();
    }
}
