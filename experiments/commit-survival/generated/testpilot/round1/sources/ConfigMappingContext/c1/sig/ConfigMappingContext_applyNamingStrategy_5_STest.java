package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingContext_applyNamingStrategy_5_STest {

    @Test
    public void testApplyNamingStrategy() {
        // Create a fresh context – the default constructor is sufficient for this test.
        ConfigMappingContext context = new ConfigMappingContext();

        // 1️⃣ When a concrete NamingStrategy is supplied it should be returned unchanged.
        ConfigMapping.NamingStrategy supplied = ConfigMapping.NamingStrategy.KEBAB_CASE;
        ConfigMapping.NamingStrategy fromSupplied = context.applyNamingStrategy(supplied);
        assertSame("The supplied naming strategy should be returned unchanged", supplied, fromSupplied);

        // 2️⃣ When null is supplied the context must fall back to the default strategy (VERBATIM).
        ConfigMapping.NamingStrategy fromNull = context.applyNamingStrategy(null);
        ConfigMapping.NamingStrategy expectedDefault = ConfigMapping.NamingStrategy.VERBATIM;
        assertSame("A null naming strategy should resolve to the default VERBATIM strategy",
                expectedDefault, fromNull);
    }
}
