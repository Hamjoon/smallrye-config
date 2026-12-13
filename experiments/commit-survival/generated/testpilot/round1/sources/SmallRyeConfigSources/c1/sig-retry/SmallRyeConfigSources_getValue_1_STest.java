package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigSourceInterceptorContext;          // <-- corrected import
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.ConfigValue;                // <-- corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

/**
 * Tests {@link SmallRyeConfigSources#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class SmallRyeConfigSources_getValue_1_STest {

    @Test
    public void testGetValue() {
        // ----- arrange ---------------------------------------------------------

        // two mock ConfigSource objects – the first will return null, the second a ConfigValue
        ConfigSource source1 = Mockito.mock(ConfigSource.class);
        ConfigSource source2 = Mockito.mock(ConfigSource.class);

        // wrap them in SmallRyeConfig.ConfigSourceWithPriority (priority does not matter for this test)
        SmallRyeConfig.ConfigSourceWithPriority wp1 = new SmallRyeConfig.ConfigSourceWithPriority(source1, 100);
        SmallRyeConfig.ConfigSourceWithPriority wp2 = new SmallRyeConfig.ConfigSourceWithPriority(source2, 200);
        List<SmallRyeConfig.ConfigSourceWithPriority> sources = Arrays.asList(wp1, wp2);

        // a mock SmallRyeConfig – the implementation of SmallRyeConfigSources does not use it for getValue()
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);

        // the class under test
        SmallRyeConfigSources configSources = new SmallRyeConfigSources(config, sources);

        // a mock ConfigValue that will be returned by the second source
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);
        Mockito.when(expectedValue.getName()).thenReturn("my.prop");
        Mockito.when(expectedValue.getValue()).thenReturn("myValue");

        // mock the interceptor context
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        // first source returns null
        Mockito.when(ctx.getValue(Mockito.eq(source1), Mockito.eq("my.prop"))).thenReturn(null);
        // second source returns the expected ConfigValue
        Mockito.when(ctx.getValue(Mockito.eq(source2), Mockito.eq("my.prop"))).thenReturn(expectedValue);

        // ----- act -------------------------------------------------------------

        ConfigValue actual = configSources.getValue(ctx, "my.prop");

        // ----- assert ----------------------------------------------------------

        // the value should be the one supplied by the second source
        assertThat(actual, is(sameInstance(expectedValue)));

        // verify the order of calls: source1 first, then source2
        InOrder inOrder = Mockito.inOrder(ctx);
        inOrder.verify(ctx).getValue(source1, "my.prop");
        inOrder.verify(ctx).getValue(source2, "my.prop");
        inOrder.verifyNoMoreInteractions();
    }
}
