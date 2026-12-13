package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class SmallRyeConfig_convertValue_19_SBDTest {

    @Test
    public void testConvertValue() {
        // Build a minimal SmallRyeConfig instance
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // -------------------------------------------------
        // Successful conversion: "123" -> Integer 123
        // -------------------------------------------------
        ConfigValue successValue = Mockito.mock(ConfigValue.class);
        Mockito.when(successValue.getValue()).thenReturn("123");
        Mockito.when(successValue.getNameProfiled()).thenReturn("test.prop");
        Mockito.when(successValue.hasProblems()).thenReturn(false);
        Mockito.when(successValue.getProblems()).thenReturn(Collections.emptyList());

        Converter<Integer> intConverter = Integer::valueOf;
        Integer converted = config.convertValue(successValue, intConverter);
        assertEquals(Integer.valueOf(123), converted);

        // -------------------------------------------------
        // Failure conversion: "abc" cannot be parsed as Integer
        // -------------------------------------------------
        ConfigValue failureValue = Mockito.mock(ConfigValue.class);
        Mockito.when(failureValue.getValue()).thenReturn("abc");
        Mockito.when(failureValue.getNameProfiled()).thenReturn("test.prop");
        Mockito.when(failureValue.hasProblems()).thenReturn(false);
        Mockito.when(failureValue.getProblems()).thenReturn(Collections.emptyList());

        try {
            config.convertValue(failureValue, intConverter);
            fail("Expected a RuntimeException because the value cannot be converted to Integer");
        } catch (RuntimeException e) {
            // The exception message should contain the property name (as built by ConfigMessages)
            assertThat(e.getMessage(), containsString("test.prop"));
        }
    }
}
