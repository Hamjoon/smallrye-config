package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigLogging;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_convertValue_16_SDTest {

    @Test
    public void testConvertValue() {
        // Build a minimal SmallRyeConfig instance – no sources are required for convertValue()
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // --------------------------------------------------------------------
        // 1) Successful conversion of a valid integer value
        // --------------------------------------------------------------------
        ConfigValue valid = new ConfigValueImpl(
                "my.int",          // name
                "42",              // value
                "test-source",    // source name
                100,               // source ordinal
                null);             // ConfigSource (not needed for this test)

        Converter<Integer> intConverter = Converters.newConverter(Integer.class);
        Integer result = config.convertValue(valid, intConverter);
        assertThat("Converted value should be 42", result, is(42));

        // --------------------------------------------------------------------
        // 2) Conversion failure – the underlying converter throws IllegalArgumentException
        // --------------------------------------------------------------------
        ConfigValue invalid = new ConfigValueImpl(
                "my.int",          // name
                "not-a-number",   // value that cannot be parsed as Integer
                "test-source",
                100,
                null);

        try {
            config.convertValue(invalid, intConverter);
            fail("Expected IllegalArgumentException when converting an invalid integer string");
        } catch (IllegalArgumentException e) {
            // expected – verify the message contains the property name for better diagnostics
            assertThat(e.getMessage(), containsString("my.int"));
        }
    }

    // ------------------------------------------------------------------------
    // SmallRye's internal ConfigValue implementation – we replicate the minimal
    // constructor signature used by the library. This class is package‑private in
    // the actual library, but for the purpose of the test we can reference it
    // directly because the test resides in the same package.
    // ------------------------------------------------------------------------
    static final class ConfigValueImpl implements ConfigValue {
        private final String name;
        private final String value;
        private final String sourceName;
        private final int sourceOrdinal;
        private final org.eclipse.microprofile.config.spi.ConfigSource configSource;

        ConfigValueImpl(String name, String value, String sourceName, int sourceOrdinal,
                       org.eclipse.microprofile.config.spi.ConfigSource configSource) {
            this.name = name;
            this.value = value;
            this.sourceName = sourceName;
            this.sourceOrdinal = sourceOrdinal;
            this.configSource = configSource;
        }

        @Override public String getName() { return name; }
        @Override public String getValue() { return value; }
        @Override public String getSourceName() { return sourceName; }
        @Override public int getSourceOrdinal() { return sourceOrdinal; }
        @Override public org.eclipse.microprofile.config.spi.ConfigSource getConfigSource() { return configSource; }
    }
}
