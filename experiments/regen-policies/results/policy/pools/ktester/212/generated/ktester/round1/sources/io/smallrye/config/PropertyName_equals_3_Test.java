package io.smallrye.config;

import java.math.BigInteger;

class PropertyName_equals_3_Test {

    /* ---------------------------------------------------------------------- */
    private static int[] region(String whole, String sub) {
        int offset = whole.indexOf(sub);
        if (offset < 0) {
            throw new IllegalArgumentException("Sub‑string not found in whole string");
        }
        return new int[] { offset, sub.length() };
    }

    /**
     * Compares both arguments using {@link PropertyName} equals semantics for the
     * specified regions.
     *
     * @param name   a String with a configuration name.
     * @param offset the starting offset of the subregion in the String {@code name}.
     * @param len    the number of characters to compare in the String {@code name}.
     * @param other  a String with another configuration name.
     * @param ooffset the starting offset of the subregion in the String {@code other}.
     * @param olen   the number of characters to compare in the String {@code other}.
     * @return {@code true} if both arguments match the {@link PropertyName} semantics,
     *         {@code false} otherwise.
     */
//     public static boolean equals(String name, int offset, int len, String other, int ooffset, int olen) {
//         if (a == null || b == null) {
//             throw new NullPointerException();
//         }
//         return equals(a, 0, a.length(), b, 0, b.length());
//     }

    /**
     * Convenience overload that compares whole strings.
     */
    public static boolean equals(String a, String b) {
        if (a == null || b == null) {
            throw new NullPointerException();
        }
        return equals(a, 0, a.length(), b, 0, b.length());
    }

    private static boolean isNumeric(String s) {
        if (s.isEmpty()) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private static boolean isQuoted(String s) {
        return s.length() >= 2 && s.charAt(0) == '"' && s.charAt(s.length() - 1) == '"';
    }

    private static boolean isNumericIndex(String s) {
        // matches "[123]" – a left bracket, one or more digits, right bracket
        return s.matches("\\[\\d+\\]");
    }

    private static boolean match(String s1, String s2) {
        // ----- star handling -------------------------------------------------
        if (s1.equals("*") || s2.equals("*")) {
            String other = s1.equals("*") ? s2 : s1;
            // quoted segment – treat it as a single segment regardless of dots
            if (isQuoted(other)) {
                return true;
            }
            // strict semantics: star matches only a segment that does NOT contain a dot
            return !other.contains(".");
        }
        // ----- array‑index star handling --------------------------------------
        if (s1.equals("[*]") && isNumericIndex(s2)) {
            return true;
        }
        if (s2.equals("[*]") && isNumericIndex(s1)) {
            return true;
        }
        // ----- numeric normalization -----------------------------------------
        if (isNumeric(s1) && isNumeric(s2)) {
            // Use BigInteger to avoid overflow and to treat leading zeros correctly.
            return new BigInteger(s1).equals(new BigInteger(s2));
        }
        // ----- default – literal equality -------------------------------------
        return s1.equals(s2);
    }
}