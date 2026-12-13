package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigValue#getExtendedExpressionHandler()}.
 *
 * The original test failed because {@code ConfigValue} does not have a public
 * no‑arg constructor.  In SmallRye the concrete implementation provides a
 * package‑private constructor with the following signature:
 *
 * <pre>
 * ConfigValue(String name,
 *             String value,
 *             int configSourceOrdinal,
 *             String configSourceName,
 *             boolean secret,
 *             String expression,
 *             String extendedExpressionHandler)
 * </pre>
 *
 * The fixed test obtains that constructor via reflection, creates an instance
 * with dummy values and then exercises the {@code getExtendedExpressionHandler()}
 * method.
 */
public class ConfigValue_getExtendedExpressionHandler_13_SBTest {

    @Test
    public void testGetExtendedExpressionHandler() throws Exception {
        // --------------------------------------------------------------------
        // 1. Obtain the package‑private constructor of ConfigValue.
        // --------------------------------------------------------------------
        Constructor<ConfigValue> ctor = ConfigValue.class.getDeclaredConstructor(
                String.class,          // name
                String.class,          // value
                int.class,              // configSourceOrdinal
                String.class,          // configSourceName
                boolean.class,          // secret
                String.class,          // expression
                String.class           // extendedExpressionHandler
        );
        ctor.setAccessible(true);

        // --------------------------------------------------------------------
        // 2. Create a ConfigValue instance with dummy data.
        // --------------------------------------------------------------------
        ConfigValue configValue = ctor.newInstance(
                "dummyName",          // name
                "dummyValue",         // value
                0,                    // configSourceOrdinal
                "dummySource",        // configSourceName
                false,                // secret
                null,                 // expression
                null                  // extendedExpressionHandler (will be set later)
        );

        // --------------------------------------------------------------------
        // 3. Set the private field 'extendedExpressionHandler' to a known value.
        // --------------------------------------------------------------------
        Field handlerField = ConfigValue.class.getDeclaredField("extendedExpressionHandler");
        handlerField.setAccessible(true);
        String expectedHandler = "my.custom.Handler";
        handlerField.set(configValue, expectedHandler);

        // --------------------------------------------------------------------
        // 4. Verify that the getter returns the value we set.
        // --------------------------------------------------------------------
        String actualHandler = configValue.getExtendedExpressionHandler();
        assertEquals("The extended expression handler should be returned unchanged",
                     expectedHandler, actualHandler);

        // --------------------------------------------------------------------
        // 5. Verify that a null value is handled correctly.
        // --------------------------------------------------------------------
        handlerField.set(configValue, null);
        assertNull("When the handler is null the getter should return null",
                   configValue.getExtendedExpressionHandler());
    }
}
