package com.projects.complaintManagementSystem.util;

/**
 * Shared validation bounds and character rules for user-supplied text fields.
 */
public final class ValidationPatterns {

    /**
     * Disallows ASCII control characters (except CR/LF/Tab) and angle brackets to mitigate HTML/script injection
     * while supporting English, Indic Unicode scripts, numbers, and standard punctuation.
     */
    public static final String SAFE_TEXT_REGEX = "^[^\\u0000-\\u0008\\u000B\\u000C\\u000E-\\u001F\\u007F<>]*$";

    public static final String SAFE_TEXT_MESSAGE =
            "must not contain unsupported control characters or angle brackets (<, >)";

    /**
     * Single-line safe text (no newlines/tabs) for names, identifiers, and short labels.
     */
    public static final String SAFE_SINGLE_LINE_REGEX = "^[^\\u0000-\\u001F\\u007F<>]*$";

    public static final String SAFE_SINGLE_LINE_MESSAGE =
            "must be a single line without control characters or angle brackets (<, >)";

    public static final String EMAIL_MOBILE_OR_PLAIN_DIGITS_MSG =
            "must be a valid phone number";

    private ValidationPatterns() {
    }
}
