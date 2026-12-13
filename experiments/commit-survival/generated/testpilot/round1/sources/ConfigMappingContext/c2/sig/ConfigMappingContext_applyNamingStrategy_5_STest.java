package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigMappingContext_applyNamingStrategy_5_STest {

    @Test
    public void testApplyNamingStrategy() throws Exception {
        // -----------------------------------------------------------------
        // Create a ConfigMappingContext instance via reflection.
        // The constructor is package‑private in the library, so we obtain it
        // reflectively and make it accessible.  All constructor arguments are
        // set to null/empty because the behaviour of applyNamingStrategy does
        // not depend on them.
        // -----------------------------------------------------------------
        Constructor<ConfigMappingContext> ctor = ConfigMappingContext.class
                .getDeclaredConstructor(Config.class, NamingStrategy.class, List.class);
        ctor.setAccessible(true);
        ConfigMappingContext context = ctor.newInstance(null, null, Collections.emptyList());

        // -----------------------------------------------------------------
        // First naming strategy – verify that the method returns the same
        // instance that was supplied.
        // -----------------------------------------------------------------
        NamingStrategy strategy1 = name -> "prefix." + name;
        NamingStrategy result1 = context.applyNamingStrategy(strategy1);
        assertSame("applyNamingStrategy should return the supplied strategy (first call)", strategy1, result1);

        // -----------------------------------------------------------------
        // Second naming strategy – ensure that a later call replaces the
        // previously stored strategy and again returns the supplied instance.
        // -----------------------------------------------------------------
        NamingStrategy strategy2 = String::toUpperCase;
        NamingStrategy result2 = context.applyNamingStrategy(strategy2);
        assertSame("applyNamingStrategy should return the supplied strategy (second call)", strategy2, result2);

        // -----------------------------------------------------------------
        // Null argument – the implementation is expected to reject a null
        // naming strategy.  The contract of the method (as defined in the
        // source) throws a NullPointerException, so we assert that behaviour.
        // -----------------------------------------------------------------
        try {
            context.applyNamingStrategy(null);
            fail("applyNamingStrategy should throw NullPointerException when passed null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
