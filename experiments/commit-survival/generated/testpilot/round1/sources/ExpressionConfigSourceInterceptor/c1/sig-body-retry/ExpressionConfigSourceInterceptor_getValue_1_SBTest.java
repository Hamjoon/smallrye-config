package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests {@link ExpressionConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class ExpressionConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() {
        // -----------------------------------------------------------------
        // Arrange – create the interceptor and a mock context
        // -----------------------------------------------------------------
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // -----------------------------------------------------------------
        // 1️⃣ Simple value (no expression) – the interceptor must return it unchanged
        // -----------------------------------------------------------------
        ConfigValue simpleValue = Mockito.mock(ConfigValue.class);
        Mockito.when(simpleValue.getName()).thenReturn("my.prop");
        Mockito.when(simpleValue.getValue()).thenReturn("simple");
        // The interceptor obtains the value via context.proceed(...)
        Mockito.when(context.proceed("my.prop")).thenReturn(simpleValue);

        ConfigValue resultSimple = interceptor.getValue(context, "my.prop");
        assertSame(
                "The interceptor should return the original ConfigValue when no expression is present",
                simpleValue, resultSimple);
        assertEquals("simple", resultSimple.getValue());

        // -----------------------------------------------------------------
        // 2️⃣ Expression value – the interceptor must resolve the expression
        //    ${other.prop} → the value of the property "other.prop"
        // -----------------------------------------------------------------
        ConfigValue exprValue = Mockito.mock(ConfigValue.class);
        ConfigValue otherValue = Mockito.mock(ConfigValue.class);

        Mockito.when(exprValue.getName()).thenReturn("my.prop");
        Mockito.when(exprValue.getValue()).thenReturn("${other.prop}");

        Mockito.when(otherValue.getName()).thenReturn("other.prop");
        Mockito.when(otherValue.getValue()).thenReturn("resolved");

        // The context must return the expression ConfigValue for "my.prop"
        // and the resolved ConfigValue for "other.prop"
        Mockito.when(context.proceed("my.prop")).thenReturn(exprValue);
        Mockito.when(context.proceed("other.prop")).thenReturn(otherValue);

        ConfigValue resultExpr = interceptor.getValue(context, "my.prop");
        assertNotNull("The resolved ConfigValue must not be null", resultExpr);
        assertEquals(
                "The interceptor should resolve the expression to the value of other.prop",
                "resolved", resultExpr.getValue());
        assertEquals(
                "The name of the returned ConfigValue should be the name of the resolved property",
                "other.prop", resultExpr.getName());
    }
}
