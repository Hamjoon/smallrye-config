package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.function.Function;

import static org.junit.Assert.*;

public class ConfigMappingContext_propertyName_7_SBTest {

    @Test
    public void testPropertyName() throws Exception {
        // Mock a ConfigMapping – it is not used by the logic we are testing
        ConfigMapping dummyMapping = Mockito.mock(ConfigMapping.class);

        // Simple naming strategy that just prefixes the input – makes the result easy to assert
        ConfigMapping.NamingStrategy namingStrategy = new ConfigMapping.NamingStrategy() {
            @Override
            public String apply(String s) {
                return "ns-" + s;
            }
        };

        // Find a constructor that matches (ConfigMapping, ConfigMapping.NamingStrategy, boolean)
        Constructor<?> ctor = null;
        for (Constructor<?> c : ConfigMappingContext.class.getDeclaredConstructors()) {
            Class<?>[] pts = c.getParameterTypes();
            if (pts.length == 3
                    && ConfigMapping.class.isAssignableFrom(pts[0])
                    && ConfigMapping.NamingStrategy.class.isAssignableFrom(pts[1])
                    && pts[2] == boolean.class) {
                ctor = c;
                break;
            }
        }
        assertNotNull("Suitable ConfigMappingContext constructor not found", ctor);
        ctor.setAccessible(true);

        // Context with beanStyleGetters = false
        ConfigMappingContext ctxNoBean = (ConfigMappingContext) ctor.newInstance(dummyMapping, namingStrategy, false);
        Function<String, String> fnNoBean = ctxNoBean.propertyName();
        // No bean‑style conversion – the name is passed unchanged to the naming strategy
        assertEquals("ns-getFoo", fnNoBean.apply("getFoo"));
        assertEquals("ns-bar", fnNoBean.apply("bar"));

        // Context with beanStyleGetters = true
        ConfigMappingContext ctxBean = (ConfigMappingContext) ctor.newInstance(dummyMapping, namingStrategy, true);
        Function<String, String> fnBean = ctxBean.propertyName();
        // Bean‑style conversion should strip the "get"/"is" prefix and decapitalize the first character
        // Hence "getFoo" becomes "foo" before the naming strategy is applied.
        assertEquals("ns-foo", fnBean.apply("getFoo"));
        // A name that does not match bean‑style rules is left untouched
        assertEquals("ns-bar", fnBean.apply("bar"));
    }
}
