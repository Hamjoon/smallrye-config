package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addDiscoveredCustomizers_Test {

    private SmallRyeConfigBuilder builder;

    /* ---------- discovery flags ---------- */
    private boolean addDiscoveredCustomizers;

    private boolean addDiscoveredConverters;

    private boolean addDiscoveredInterceptors;

    private boolean addDiscoveredSources;

    private boolean addDiscoveredValidator;

    private boolean addDiscoveredSecretKeysHandlers;

    /* ---------- other builder options ---------- */
    private boolean addDefaultSources;

    /* ---------- configuration data ---------- */
    private final Map<String, String> defaultValues = new HashMap<>();

    private List<String> profiles = new ArrayList<>();

    /**
     * Dummy configuration object returned by {@link #build()}.
     */
    public static class SmallRyeConfig {
        // No behaviour required for the current test suite.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no accidental reuse occurs
        builder = null;
    }

    /* ---------- flag getters ---------- */
    public boolean isAddDiscoveredCustomizers() {
        return addDiscoveredCustomizers;
    }

    public boolean isAddDiscoveredConverters() {
        return addDiscoveredConverters;
    }

    public boolean isAddDiscoveredInterceptors() {
        return addDiscoveredInterceptors;
    }

    public boolean isAddDiscoveredSources() {
        return addDiscoveredSources;
    }

    public boolean isAddDiscoveredValidator() {
        return addDiscoveredValidator;
    }

    public boolean isAddDiscoveredSecretKeysHandlers() {
        return addDiscoveredSecretKeysHandlers;
    }

    public boolean isAddDefaultSources() {
        return addDefaultSources;
    }

    /* ---------- data accessors ---------- */
    public Map<String, String> getDefaultValues() {
        return Collections.unmodifiableMap(defaultValues);
    }

    public List<String> getProfiles() {
        return Collections.unmodifiableList(profiles);
    }

    /* ---------- build ---------- */
    public SmallRyeConfig build() {
        // For the purpose of the tests we only need a non‑null instance.
        // In a real implementation this would create an immutable configuration object.
        return new SmallRyeConfig();
    }

    /* ---------- flag setters (fluent) ---------- */
//     public SmallRyeConfigBuilder setAddDiscoveredCustomizers(boolean value) {
//         this.addDiscoveredCustomizers = value;
//         return this;
//     }

//     public SmallRyeConfigBuilder setAddDiscoveredConverters(boolean value) {
//         this.addDiscoveredConverters = value;
//         return this;
//     }

//     public SmallRyeConfigBuilder setAddDiscoveredInterceptors(boolean value) {
//         this.addDiscoveredInterceptors = value;
//         return this;
//     }

//     public SmallRyeConfigBuilder setAddDiscoveredSources(boolean value) {
//         this.addDiscoveredSources = value;
//         return this;
//     }

//     public SmallRyeConfigBuilder setAddDiscoveredValidator(boolean value) {
//         this.addDiscoveredValidator = value;
//         return this;
//     }

//     public SmallRyeConfigBuilder setAddDiscoveredSecretKeysHandlers(boolean value) {
//         this.addDiscoveredSecretKeysHandlers = value;
//         return this;
//     }

//     public SmallRyeConfigBuilder setAddDefaultSources(boolean value) {
//         this.addDefaultSources = value;
//         return this;
//     }

    /**
     * Enables the discovery of customizers. The method is idempotent and returns the
     * same builder instance to allow fluent chaining.
     */
//     public SmallRyeConfigBuilder addDiscoveredCustomizers() {
//         this.addDiscoveredCustomizers = true;
//         return this;
//     }

    /* ---------- other fluent configuration methods ---------- */
//     public SmallRyeConfigBuilder withDefaultValue(String key, String value) {
//         this.defaultValues.put(key, value);
//         return this;
//     }

//     public SmallRyeConfigBuilder withProfiles(List<String> profiles) {
//         // Defensive copy to avoid external mutation
//         this.profiles = new ArrayList<>(profiles);
//         return this;
//     }
}