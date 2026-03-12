package com.demo.foodbot.model;

public record StepEvent(String type, String label, String detail, String icon) {

    // Keep the builder-style static factory so StepCollector.java needs zero changes
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String type, label, detail, icon;
        public Builder type(String v)   { this.type = v;   return this; }
        public Builder label(String v)  { this.label = v;  return this; }
        public Builder detail(String v) { this.detail = v; return this; }
        public Builder icon(String v)   { this.icon = v;   return this; }
        public StepEvent build() { return new StepEvent(type, label, detail, icon); }
    }
}
