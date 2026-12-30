package com.mediaportal.cms.validation;

public final class MediaValidation {

    public static final String URL_PATTERN = "^https?://"
                    + "(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+"
                    + "[A-Za-z]{2,63}"
                    + "(?:/(?:[A-Za-z0-9._~!$&'()*+,;=:@-]|%[0-9A-Fa-f]{2})+)+"
                    + "(?:\\?(?:[A-Za-z0-9._~!$&'()*+,;=:@/?-]|%[0-9A-Fa-f]{2})*)?$";
    public static final String URL_MESSAGE =
            "Укажите URL с протоколом http или https, доменом и путём";

    // PostgreSQL numeric(21) stores the duration in nanoseconds.
    public static final long MAX_DURATION_SECONDS = 999_999_999_999L;
    public static final long MAX_DURATION_NANOS = 999_999_999L;
    public static final String MAX_DURATION_MESSAGE =
            "Длительность не должна превышать PT999999999999.999999999S";

    private MediaValidation() {
    }
}
