package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.spi.Converter;
import org.junit.Test;

import java.time.Duration;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converters_getImplicitConverter_3_SBDTest {

    // A simple type that has no implicit converter in SmallRye Config
    static class MyClass {
        // no fields needed
    }

    @Test
    public void testGetImplicitConverter() {
        // ----- Integer (wrapper) -----
        Converter<Integer> intConv = Converters.getImplicitConverter(Integer.class);
        assertNotNull("Implicit converter for Integer should not be null", intConv);
        assertEquals("Converter should parse integer strings correctly", Integer.valueOf(42), intConv.convert("42"));

        // ----- Boolean (wrapper) -----
        Converter<Boolean> boolConv = Converters.getImplicitConverter(Boolean.class);
        assertNotNull("Implicit converter for Boolean should not be null", boolConv);
        assertTrue("Converter should parse true string correctly", boolConv.convert("true"));
        assertFalse("Converter should parse false string correctly", boolConv.convert("false"));

        // ----- java.time.Duration -----
        Converter<Duration> durConv = Converters.getImplicitConverter(Duration.class);
        assertNotNull("Implicit converter for Duration should not be null", durConv);
        Duration expected = Duration.parse("PT20.345S"); // ISO‑8601 format
        assertEquals("Converter should parse ISO‑8601 duration strings correctly", expected, durConv.convert("PT20.345S"));

        // ----- Custom type with no implicit converter -----
        Converter<MyClass> customConv = Converters.getImplicitConverter(MyClass.class);
        assertNull("Implicit converter for an unknown type should be null", customConv);
    }
}
