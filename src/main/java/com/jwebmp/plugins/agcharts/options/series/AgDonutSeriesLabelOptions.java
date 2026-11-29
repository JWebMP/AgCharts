package com.jwebmp.plugins.agcharts.options.series;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonRawValue;
import com.jwebmp.core.htmlbuilder.javascript.JavaScriptPart;

/**
 * Callout label options for Donut series (labels outside sectors).
 * @param <J> the self-referencing generic type
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AgDonutSeriesLabelOptions<J extends AgDonutSeriesLabelOptions<J>> extends JavaScriptPart<J> {
    private Boolean enabled;
    private Integer fontSize;
    private String fontFamily;
    private String fontWeight;
    private String color;

    /**
     * Optional min angle (in degrees) below which labels are not shown.
     * Useful to hide labels for very small slices or 0 values when needed.
     */
    private Integer minAngle;

    /** Formatter callback as raw JS: function(params){ return String; } */
    @JsonRawValue
    private String formatter;

    public Boolean getEnabled() {
        return enabled;
    }

    public @org.jspecify.annotations.NonNull J setEnabled(Boolean enabled) {
        this.enabled = enabled;
        return (J) this;
    }

    public Integer getFontSize() {
        return fontSize;
    }

    public @org.jspecify.annotations.NonNull J setFontSize(Integer fontSize) {
        this.fontSize = fontSize;
        return (J) this;
    }

    public String getFontFamily() {
        return fontFamily;
    }

    public @org.jspecify.annotations.NonNull J setFontFamily(String fontFamily) {
        this.fontFamily = fontFamily;
        return (J) this;
    }

    public String getFontWeight() {
        return fontWeight;
    }

    public @org.jspecify.annotations.NonNull J setFontWeight(String fontWeight) {
        this.fontWeight = fontWeight;
        return (J) this;
    }

    public String getColor() {
        return color;
    }

    public @org.jspecify.annotations.NonNull J setColor(String color) {
        this.color = color;
        return (J) this;
    }

    public Integer getMinAngle() {
        return minAngle;
    }

    public @org.jspecify.annotations.NonNull J setMinAngle(Integer minAngle) {
        this.minAngle = minAngle;
        return (J) this;
    }

    public String getFormatter() {
        return formatter;
    }

    public @org.jspecify.annotations.NonNull J setFormatter(String formatter) {
        this.formatter = formatter;
        return (J) this;
    }
}
