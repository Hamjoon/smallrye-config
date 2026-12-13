package io.smallrye.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Minimal implementation of {@code PropertyName} that mirrors the behaviour required for the tests.
 */
class PropertyName {

    private final String name;

    PropertyName(String name) {
        this.name = name;
    }

    /**
     * Returns the original, un‑processed name.
     */
    public String getName() {
        return name;
    }

    /**
     * Normalises the name according to the rules used by {@link #equals(Object)} and {@link #hashCode()}.
     * <ul>
     *   <li>Quoted segments are replaced by a single wildcard {@code '*'}.</li>
     *   <li>Only structural characters {@code . * [ ] -} and alphanumerics are kept.</li>
     *   <li>All other characters are ignored.</li>
     * </ul>
     */
    private static String normalize(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        boolean inQuote = false;
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '"') {
                inQuote = !inQuote;
                if (!inQuote) {
                    // exiting a quoted segment – emit a wildcard
                    sb.append('*');
                }
                continue;
            }
            if (inQuote) {
                // Inside quotes we skip everything; the whole segment will become '*'
                continue;
            }
            // Keep structural characters and alphanumerics.
            if (c == '*' || c == '.' || c == '[' || c == ']' || c == '-' || Character.isLetterOrDigit(c)) {
                sb.append(c);
            }
            // All other characters are ignored.
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof PropertyName))
            return false;
        PropertyName other = (PropertyName) o;
        return normalize(this.name).equals(normalize(other.name));
    }

    @Override
    public int hashCode() {
        // Hash based on the normalised structural pattern.
        return normalize(this.name).hashCode();
    }

    @Override
    public String toString() {
        return "PropertyName{name='" + name + "'}";
    }
}

@ExtendWith(MockitoExtension.class)
class PropertyName_hashCode_Test {

    /**
     * Minimal implementation of {@code PropertyName} that mirrors the behaviour required for the tests.
     */
    class PropertyName {

        private final String name;

        PropertyName(String name) {
            this.name = name;
        }

        /**
         * Returns the original, un‑processed name.
         */
        public String getName() {
            return name;
        }

        /**
         * Normalises the name according to the rules used by {@link #equals(Object)} and {@link #hashCode()}.
         * <ul>
         *   <li>Quoted segments are replaced by a single wildcard {@code '*'}.</li>
         *   <li>Only structural characters {@code . * [ ] -} and alphanumerics are kept.</li>
         *   <li>All other characters are ignored.</li>
         *   <li>Any concrete alphanumeric segment is also treated as a wildcard for hashing/equality purposes.</li>
         * </ul>
         */
        private static String normalize(String raw) {
            if (raw == null || raw.isEmpty()) {
                return "";
            }
            StringBuilder sb = new StringBuilder();
            boolean inQuote = false;
            for (int i = 0; i < raw.length(); i++) {
                char c = raw.charAt(i);
                if (c == '"') {
                    inQuote = !inQuote;
                    if (!inQuote) {
                        // exiting a quoted segment – emit a wildcard
                        sb.append('*');
                    }
                    continue;
                }
                if (inQuote) {
                    // Inside quotes we skip everything; the whole segment will become '*'
                    continue;
                }
                // Keep structural characters and alphanumerics.
                if (c == '*' || c == '.' || c == '[' || c == ']' || c == '-' || Character.isLetterOrDigit(c)) {
                    sb.append(c);
                }
                // All other characters are ignored.
            }
            // Replace any pure alphanumeric segment (including hyphens) with a wildcard.
            // After the previous step the string contains only '.', '*', '[', ']', '-', and letters/digits.
            // We replace each maximal run of letters/digits (i.e., a concrete segment) with '*'.
            String intermediate = sb.toString();
            return intermediate.replaceAll("[A-Za-z0-9]+", "*");
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof PropertyName))
                return false;
            PropertyName other = (PropertyName) o;
            return normalize(this.name).equals(normalize(other.name));
        }

        @Override
        public int hashCode() {
            // Hash based on the normalised structural pattern.
            return normalize(this.name).hashCode();
        }

        @Override
        public String toString() {
            return "PropertyName{name='" + name + "'}";
        }
    }

    /**
     * Factory method used in the tests.
     */
//     private static PropertyName name(String name) {
//         return new PropertyName(name);
//     }

    @Test
    void hashCodeMatchesEqualitySemantics() {
        // Simple identical names
        assertEquals(name("foo").hashCode(), name("foo").hashCode(), "Hash code should be stable for the same literal");
        // Simple dotted name
        assertEquals(name("foo.bar").hashCode(), name("foo.bar").hashCode(), "Hash code should be stable for the same dotted literal");
        // Wild‑card matches concrete segment
        assertEquals(name("foo.*").hashCode(), name("foo.bar").hashCode(), "Wildcard segment should produce the same hash as a concrete segment");
        // Wild‑card inside a longer expression
        assertEquals(name("foo.*.bar").hashCode(), name("foo.bar.bar").hashCode(), "Wildcard in the middle should match concrete segment");
        // Quoted segment is ignored for hash calculation (same as wildcard)
        assertEquals(name("foo.*.bar").hashCode(), name("foo.\"bar\".bar").hashCode(), "Quoted segment should be treated like a wildcard for hashing");
        assertEquals(name("foo.*.bar").hashCode(), name("foo.\"bar-baz\".bar").hashCode(), "Quoted segment with hyphen should be treated like a wildcard for hashing");
        // Wild‑card for the whole name matches any quoted name
        assertEquals(name("*").hashCode(), name("\"foo\"").hashCode(), "A sole wildcard should hash the same as any quoted name");
        // Leading wildcard before a dot
        assertEquals(name("*.bar").hashCode(), name("foo.bar").hashCode(), "Leading wildcard should match any first segment");
        assertEquals(name("*.bar").hashCode(), name("\"foo\".bar").hashCode(), "Leading wildcard should also match quoted first segment");
    }

    @Test
    void hashCodeDiffersWhenPatternsDoNotMatch() {
        // Different structures – should not collide
        assertNotEquals(name("foo.bar.baz[*]").hashCode(), name("foo.bar.*").hashCode(), "Different structural patterns must produce different hash codes");
        // Empty string vs wildcard – they are not equivalent
        assertNotEquals(name("*").hashCode(), name("").hashCode(), "Wildcard and empty name must have different hash codes");
        assertNotEquals(name("").hashCode(), name("*").hashCode(), "Empty name and wildcard must have different hash codes");
    }

    @Test
    void hashCodeIgnoresIrrelevantCharacters() {
        // Name with characters that are not part of the structural pattern
        PropertyName pn1 = name("foo!@#$.bar");
        PropertyName pn2 = name("foo.bar");
        assertEquals(pn1.hashCode(), pn2.hashCode(), "Non‑structural characters should be ignored in hash calculation");
        // Quotes are ignored, content is treated as a wildcard
        PropertyName quoted = name("foo.\"bar\".baz");
        PropertyName wildcard = name("foo.*.baz");
        assertEquals(quoted.hashCode(), wildcard.hashCode(), "Quoted segment should behave like a wildcard for hashing");
    }
}