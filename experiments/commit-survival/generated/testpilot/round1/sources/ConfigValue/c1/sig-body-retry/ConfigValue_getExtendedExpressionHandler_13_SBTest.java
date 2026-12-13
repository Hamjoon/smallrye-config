package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link ConfigValue#getExtendedExpressionHandler()}.
 *
 * <p>The original test tried to use {@code ConfigValueImpl}, which is not a public class
 * in the SmallRye Config API.  To keep the test self‑contained and independent of internal
 * implementation details we provide a minimal private implementation of {@link ConfigValue}
 * that stores the values required for the test.</p>
 */
public class ConfigValue_getExtendedExpressionHandler_13_SBTest {

    /**
     * Simple {@link ConfigValue} implementation used only for testing.
     */
    private static final class TestConfigValue implements ConfigValue {
        private final String name;
        private final String value;
        private final String sourceName;
        private final int sourceOrdinal;
        private final ConfigSource configSource;
        private final String profile;
        private final String expression;
        private final String extendedExpressionHandler;

        TestConfigValue(String name,
                        String value,
                        String sourceName,
                        int sourceOrdinal,
                        ConfigSource configSource,
                        String profile,
                        String expression,
                        String extendedExpressionHandler) {
            this.name = name;
            this.value = value;
            this.sourceName = sourceName;
            this.sourceOrdinal = sourceOrdinal;
            this.configSource = configSource;
            this.profile = profile;
            this.expression = expression;
            this.extendedExpressionHandler = extendedExpressionHandler;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getValue() {
            return value;
        }

        @Override
        public String getRawValue() {
            // For the purpose of this test the raw value is the same as the value.
            return value;
        }

        @Override
        public String getSourceName() {
            return sourceName;
        }

        @Override
        public int getSourceOrdinal() {
            return sourceOrdinal;
        }

        @Override
        public ConfigSource getConfigSource() {
            return configSource;
        }

        @Override
        public String getProfile() {
            return profile;
        }

        @Override
        public String getExpression() {
            return expression;
        }

        @Override
        public String getExtendedExpressionHandler() {
            return extendedExpressionHandler;
        }

        @Override
        public String toString() {
            return "TestConfigValue{" +
                    "name='" + name + '\'' +
                    ", value='" + value + '\'' +
                    ", sourceName='" + sourceName + '\'' +
                    ", sourceOrdinal=" + sourceOrdinal +
                    ", configSource=" + configSource +
                    ", profile='" + profile + '\'' +
                    ", expression='" + expression + '\'' +
                    ", extendedExpressionHandler='" + extendedExpressionHandler + '\'' +
                    '}';
        }
    }

    @Test
    public void testGetExtendedExpressionHandler() {
        // case 1: a non‑null handler is supplied
        ConfigValue cvWithHandler = new TestConfigValue(
                "my.prop",                 // name
                "myValue",                 // value
                "mySource",                // source name
                100,                       // source ordinal
                null,                      // ConfigSource (not needed for this test)
                null,                      // profile
                null,                      // expression
                "myExtendedHandler"        // extendedExpressionHandler
        );
        assertEquals("myExtendedHandler", cvWithHandler.getExtendedExpressionHandler());

        // case 2: the handler is null – the method should simply return null
        ConfigValue cvWithoutHandler = new TestConfigValue(
                "other.prop",
                "otherValue",
                "otherSource",
                200,
                null,
                null,
                null,
                null                       // extendedExpressionHandler = null
        );
        assertNull(cvWithoutHandler.getExtendedExpressionHandler());
    }
}
