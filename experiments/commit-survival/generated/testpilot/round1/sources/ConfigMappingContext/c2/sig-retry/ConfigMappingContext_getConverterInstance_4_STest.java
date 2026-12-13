package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;          // <-- added import
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappingContext_getConverterInstance_4_STest {

    // Simple converter that just returns the supplied string
    public static class MyStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    // Converter whose constructor throws an exception – used to trigger ConfigValidationException
    public static class BadConverter implements Converter<String> {
        public BadConverter() {
            throw new IllegalStateException("boom");
        }

        @Override
        public String convert(String value) {
            return null;
        }
    }

    @Test
    public void testGetConverterInstance() throws Exception {
        // --------------------------------------------------------------------
        // Obtain a ConfigMappingContext instance.
        // The class does not expose a public constructor, so we try to create one
        // via reflection. If that fails we fall back to a Mockito mock that calls
        // real methods (CALLS_REAL_METHODS). This works for the purpose of the
        // test because getConverterInstance is a concrete method.
        // --------------------------------------------------------------------
        ConfigMappingContext ctx;
        try {
            Constructor<ConfigMappingContext> ctor = ConfigMappingContext.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            ctx = ctor.newInstance();
        } catch (NoSuchMethodException e) {
            // No zero‑arg constructor – use a mock that delegates to real methods
            ctx = Mockito.mock(ConfigMappingContext.class, Mockito.CALLS_REAL_METHODS);
        }

        // --------------------------------------------------------------------
        // 1. Successful conversion – the method should instantiate the supplied
        //    converter class using its public no‑arg constructor.
        // --------------------------------------------------------------------
        Converter<String> converter = ctx.getConverterInstance(MyStringConverter.class);
        assertNotNull("Converter instance must not be null", converter);
        assertTrue("Instance must be of type MyStringConverter", converter instanceof MyStringConverter);
        assertEquals("Converter must return the original value", "hello", converter.convert("hello"));

        // --------------------------------------------------------------------
        // 2. Failure path – when the converter class cannot be instantiated,
        //    ConfigValidationException must be thrown and contain a problem
        //    that mentions the offending class name.
        // --------------------------------------------------------------------
        try {
            ctx.getConverterInstance(BadConverter.class);
            fail("Expected ConfigValidationException because BadConverter's constructor throws");
        } catch (ConfigValidationException ex) {
            // The exception holds a list of problems; each problem has a message.
            List<ConfigValidationException.Problem> problems = ex.getProblems();
            assertThat("There must be at least one problem", problems, not(empty()));
            // Verify that one of the problem messages mentions BadConverter
            assertThat(problems,
                    hasItem(hasProperty("message", containsString(BadConverter.class.getName()))));
        }
    }
}
