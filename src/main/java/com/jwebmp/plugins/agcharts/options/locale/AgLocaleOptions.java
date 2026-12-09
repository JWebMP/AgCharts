package com.jwebmp.plugins.agcharts.options.locale;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRawValue;
import com.jwebmp.core.htmlbuilder.javascript.JavaScriptPart;

import java.util.Map;

/**
 * Locale options for AG Charts (community).
 *
 * Supports either providing a map of key/value pairs via {@code localeText},
 * or a raw JavaScript identifier referencing a provided locale object (e.g.,
 * AG_CHARTS_LOCALE_FR_FR from the 'ag-charts-locale' package).
 *
 * A {@code getLocaleText} callback can be used to integrate external i18n frameworks.
 * @param <J> the self-referencing generic type
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AgLocaleOptions<J extends AgLocaleOptions<J>> extends JavaScriptPart<J> {
    /**
     * Locale text as a Java Map which serializes to an object of key/value pairs.
     */
    @JsonIgnore
    private Map<String, String> localeTextMap;

    /**
     * Locale text as a raw JS reference (e.g., AG_CHARTS_LOCALE_EN_US), serialized without quotes.
     */
    @JsonIgnore
    private String localeTextJs;

    /**
     * Raw JS callback: function({ key, defaultValue, variables }) { ... }
     */
    @JsonRawValue
    private String getLocaleText;

    // --- getters/setters ---

    public Map<String, String> getLocaleTextMap() {
        return localeTextMap;
    }

    /**
     * Set localeText using a Java Map. Clears any previously set raw JS reference.
     */
    public @org.jspecify.annotations.NonNull J setLocaleText(Map<String, String> localeTextMap) {
        this.localeTextMap = localeTextMap;
        this.localeTextJs = null;
        return (J) this;
    }

    public String getLocaleTextJs() {
        return localeTextJs;
    }

    /**
     * Set localeText using a raw JS identifier (e.g., 'AG_CHARTS_LOCALE_FR_FR').
     * This string should NOT be quoted and must be a valid JavaScript expression.
     * Clears any previously set Map.
     */
    public @org.jspecify.annotations.NonNull J setLocaleTextJs(String localeTextJs) {
        this.localeTextJs = localeTextJs;
        this.localeTextMap = null;
        return (J) this;
    }

    public String getGetLocaleText() {
        return getLocaleText;
    }

    /**
     * Provide a raw JS function for getLocaleText. Example:
     * "function({ key, defaultValue, variables }) { return i18n.t(key) ?? defaultValue; }"
     */
    public @org.jspecify.annotations.NonNull J setGetLocaleText(String getLocaleText) {
        this.getLocaleText = getLocaleText;
        return (J) this;
    }

    /**
     * Serialises the single upstream <code>localeText</code> property: the raw JS reference is emitted unquoted
     * when present, otherwise the key/value map is emitted as a JSON object. Both Java fields cannot be mapped
     * to the same JSON property directly (Jackson rejects duplicate property mappings).
     *
     * @return the raw JSON value for <code>localeText</code>, or null when neither is set
     */
    @JsonProperty("localeText")
    @JsonRawValue
    private String localeTextJson() {
        if (localeTextJs != null) {
            return localeTextJs;
        }
        if (localeTextMap != null) {
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<String, String> e : localeTextMap.entrySet()) {
                if (!first) {
                    sb.append(',');
                }
                first = false;
                sb.append(quote(e.getKey())).append(':').append(quote(e.getValue()));
            }
            return sb.append('}').toString();
        }
        return null;
    }

    private static String quote(String s) {
        if (s == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case '"' -> sb.append("\\\"");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.append('"').toString();
    }
}
