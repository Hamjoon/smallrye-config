package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_toString_26_SBTest {

    @Test
    public void testToString() {
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.name")
                .withValue("myValue")
                .withRawValue("myRaw")
                .withProfile("dev")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(2)
                .withLineNumber(42)
                .build();

        String expected = "ConfigValue{name='my.name', value='myValue', rawValue='myRaw', profile='dev', configSourceName='mySource', configSourceOrdinal=100, configSourcePosition=2, lineNumber=42}";
        assertEquals(expected, configValue.toString());
    }
}
