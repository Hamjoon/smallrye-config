package io.smallrye.config;

import io.smallrye.config.FallbackConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.junit.Before;
import org.mockito.InOrder;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class FallbackConfigSourceInterceptorTest {

    private ConfigSourceInterceptorContext context;

    @Before
    public void setUp() {
        context = mock(ConfigSourceInterceptorContext.class);
    }

    /**
     * Helper to create a ConfigValue with a given name and source ordinal.
     */
    private ConfigValue createConfigValue(String name, String value, int ordinal) {
        // Using the builder API provided by ConfigValue
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(ordinal)
                .build();
    }

    /* ----------------------------------------------------------------------
     *  Basic constructor tests – they mainly verify that the mapping supplied
     *  to the interceptor is stored and later used by getValue().
     *  ---------------------------------------------------------------------- */

    @Test
    public void constructor_WithFunction_StoresMapping() {
        Function<String, String> mapping = s -> s + ".fallback";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        // The mapping is protected; we can exercise it indirectly via getValue().
        ConfigValue original = createConfigValue("my.prop", "original", 100);
        ConfigValue fallback = createConfigValue("my.prop.fallback", "fallback", 200);

        when(context.proceed("my.prop")).thenReturn(original);
        when(context.proceed("my.prop.fallback")).thenReturn(fallback);

        ConfigValue result = interceptor.getValue(context, "my.prop");

        // Because fallback has higher ordinal, result should be fallback with original name.
        assertThat(result.getName(), is("my.prop"));
        assertThat(result.getValue(), is("fallback"));
    }

    @Test
    public void constructor_WithMap_StoresMapping() {
        Map<String, String> map = new HashMap<>();
        map.put("alpha", "beta");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue original = createConfigValue("alpha", "orig", 300);
        ConfigValue fallback = createConfigValue("beta", "fall", 100);

        when(context.proceed("alpha")).thenReturn(original);
        when(context.proceed("beta")).thenReturn(fallback);

        ConfigValue result = interceptor.getValue(context, "alpha");

        // Original has higher ordinal, should be returned unchanged.
        assertThat(result, sameInstance(original));
    }

    /* ----------------------------------------------------------------------
     *  Core getValue() behaviour tests
     *  ---------------------------------------------------------------------- */

    @Test
    public void getValue_NameEqualsMapping_ReturnsOriginalValue() {
        Function<String, String> mapping = s -> s; // identity mapping
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue original = createConfigValue("key", "value", 150);
        when(context.proceed("key")).thenReturn(original);

        ConfigValue result = interceptor.getValue(context, "key");

        assertThat(result, sameInstance(original));
        // Verify that fallback is never looked up
        verify(context, never()).proceed("key"); // the second call would be a fallback; we already called once
    }

    @Test
    public void getValue_BothValuesPresent_OriginalHigherOrdinal_ReturnsOriginal() {
        Function<String, String> mapping = s -> "fallback-" + s;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue original = createConfigValue("prop", "orig", 500);
        ConfigValue fallback = createConfigValue("fallback-prop", "fallback", 100);

        when(context.proceed("prop")).thenReturn(original);
        when(context.proceed("fallback-prop")).thenReturn(fallback);

        ConfigValue result = interceptor.getValue(context, "prop");

        assertThat(result, sameInstance(original));
    }

    @Test
    public void getValue_BothValuesPresent_FallbackHigherOrdinal_ReturnsFallbackWithOriginalName() {
        Function<String, String> mapping = s -> "fallback-" + s;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue original = createConfigValue("prop", "orig", 100);
        ConfigValue fallback = createConfigValue("fallback-prop", "fallback", 400);

        when(context.proceed("prop")).thenReturn(original);
        when(context.proceed("fallback-prop")).thenReturn(fallback);

        ConfigValue result = interceptor.getValue(context, "prop");

        // fallback should win, but its name must be changed back to the original property name.
        assertThat(result.getName(), is("prop"));
        assertThat(result.getValue(), is("fallback"));
        // Ensure the returned instance is *not* the original fallback object (because of withName)
        assertThat(result, not(sameInstance(fallback)));
    }

    @Test
    public void getValue_OriginalNull_FallbackPresent_ReturnsFallbackWithOriginalName() {
        Function<String, String> mapping = s -> "fb-" + s;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue fallback = createConfigValue("fb-key", "fallback", 250);

        when(context.proceed("key")).thenReturn(null);
        when(context.proceed("fb-key")).thenReturn(fallback);

        ConfigValue result = interceptor.getValue(context, "key");

        assertThat(result.getName(), is("key"));
        assertThat(result.getValue(), is("fallback"));
        assertThat(result, not(sameInstance(fallback)));
    }

    @Test
    public void getValue_FallbackNull_OriginalPresent_ReturnsOriginal() {
        Function<String, String> mapping = s -> "fb-" + s;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue original = createConfigValue("key", "original", 300);

        when(context.proceed("key")).thenReturn(original);
        when(context.proceed("fb-key")).thenReturn(null);

        ConfigValue result = interceptor.getValue(context, "key");

        assertThat(result, sameInstance(original));
    }

    @Test
    public void getValue_BothNull_ReturnsNull() {
        Function<String, String> mapping = s -> "fb-" + s;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        when(context.proceed("missing")).thenReturn(null);
        when(context.proceed("fb-missing")).thenReturn(null);

        ConfigValue result = interceptor.getValue(context, "missing");

        assertNull(result);
    }

    /* ----------------------------------------------------------------------
     *  Interaction order tests – ensure the interceptor first asks for the
     *  original name and only then for the fallback name.
     *  ---------------------------------------------------------------------- */

    @Test
    public void getValue_InteractionOrder_OriginalFirstThenFallback() {
        Function<String, String> mapping = s -> "fallback-" + s;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue original = createConfigValue("foo", "orig", 100);
        ConfigValue fallback = createConfigValue("fallback-foo", "fb", 200);

        when(context.proceed("foo")).thenReturn(original);
        when(context.proceed("fallback-foo")).thenReturn(fallback);

        interceptor.getValue(context, "foo");

        InOrder inOrder = inOrder(context);
        inOrder.verify(context).proceed("foo");
        inOrder.verify(context).proceed("fallback-foo");
    }
}
