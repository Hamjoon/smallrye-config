package io.smallrye.config;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addConverter_41_SBTest {

    /**
     * Creates a dynamic proxy that implements {@code io.smallrye.config.spi.Converter}
     * and simply returns the supplied string (identity conversion). This avoids a
     * compile‑time dependency on the {@code Converter} interface, which is not
     * present on the test classpath.
     */
    private Object createIdentityConverter(ClassLoader cl) throws Exception {
        // Load the Converter interface via reflection
        Class<?> converterInterface = Class.forName("io.smallrye.config.spi.Converter", true, cl);

        // Build a proxy that implements the interface
        InvocationHandler handler = (proxy, method, args) -> {
            // The Converter interface has a single method: T convert(String value)
            // We simply return the argument unchanged.
            if ("convert".equals(method.getName()) && args != null && args.length == 1) {
                return args[0];
            }
            // For any other method (e.g., toString, equals) delegate to Object
            return method.invoke(this, args);
        };

        return Proxy.newProxyInstance(cl, new Class<?>[]{converterInterface}, handler);
    }

    @Test
    public void testAddConverter() throws Exception {
        // Prepare the inputs
        Type targetType = String.class;
        Object converter = createIdentityConverter(this.getClass().getClassLoader());

        // The map that will receive the ConverterWithPriority entry
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();

        // -----------------------------------------------------------------
        // Invoke SmallRyeConfigBuilder.addConverter via reflection.
        // The method signature is:
        //   static void addConverter(Type targetType,
        //                             io.smallrye.config.spi.Converter<?> converter,
        //                             Map<Type, ConverterWithPriority> converters)
        // -----------------------------------------------------------------
        Class<?> builderClass = SmallRyeConfigBuilder.class;
        Class<?> converterInterface = Class.forName("io.smallrye.config.spi.Converter", true,
                this.getClass().getClassLoader());

        Method addConverterMethod = builderClass.getDeclaredMethod(
                "addConverter", Type.class, converterInterface, Map.class);
        addConverterMethod.setAccessible(true);
        addConverterMethod.invoke(null, targetType, converter, converters);
        // -----------------------------------------------------------------

        // Verify that the map now contains an entry for the target type
        assertEquals("Map should contain exactly one entry", 1, converters.size());
        assertTrue("Map should contain the target type as a key", converters.containsKey(targetType));

        // Retrieve the stored ConverterWithPriority instance
        SmallRyeConfigBuilder.ConverterWithPriority cw = converters.get(targetType);
        assertNotNull("ConverterWithPriority value must not be null", cw);

        // Use reflection to inspect the private fields of ConverterWithPriority
        Field converterField = cw.getClass().getDeclaredField("converter");
        converterField.setAccessible(true);
        Object storedConverter = converterField.get(cw);
        assertSame("Stored converter must be the same instance that was added", converter, storedConverter);

        Field priorityField = cw.getClass().getDeclaredField("priority");
        priorityField.setAccessible(true);
        Object priorityObj = priorityField.get(cw);
        assertNotNull("Priority must not be null", priorityObj);
        assertTrue("Priority should be an Integer", priorityObj instanceof Integer);
        int priority = (Integer) priorityObj;

        // The default priority used by SmallRyeConfigBuilder is 100 when no @Priority annotation is present.
        // Verify that the priority is the expected default.
        assertEquals("Default priority should be 100", 100, priority);
    }
}
