package com.demo.foodbot.model;

import java.util.List;

public record StatusResponse(int activeChapter, boolean ragDocumentLoaded, String ragDocumentName,
                             boolean mcpConnected, String mcpServerUrl, List<String> enabledFeatures) {

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private int activeChapter;
        private boolean ragDocumentLoaded, mcpConnected;
        private String ragDocumentName, mcpServerUrl;
        private List<String> enabledFeatures;
        public Builder activeChapter(int v)           { this.activeChapter = v;      return this; }
        public Builder ragDocumentLoaded(boolean v)   { this.ragDocumentLoaded = v;  return this; }
        public Builder ragDocumentName(String v)      { this.ragDocumentName = v;    return this; }
        public Builder mcpConnected(boolean v)        { this.mcpConnected = v;       return this; }
        public Builder mcpServerUrl(String v)         { this.mcpServerUrl = v;       return this; }
        public Builder enabledFeatures(List<String> v){ this.enabledFeatures = v;    return this; }
        public StatusResponse build() {
            return new StatusResponse(activeChapter, ragDocumentLoaded, ragDocumentName,
                    mcpConnected, mcpServerUrl, enabledFeatures);
        }
    }
}
