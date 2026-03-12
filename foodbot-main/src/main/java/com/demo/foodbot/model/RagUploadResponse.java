package com.demo.foodbot.model;

public record RagUploadResponse(boolean success, String filename, int chunksIndexed, String message) {

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private boolean success;
        private String filename, message;
        private int chunksIndexed;
        public Builder success(boolean v)      { this.success = v;       return this; }
        public Builder filename(String v)      { this.filename = v;      return this; }
        public Builder chunksIndexed(int v)    { this.chunksIndexed = v; return this; }
        public Builder message(String v)       { this.message = v;       return this; }
        public RagUploadResponse build() { return new RagUploadResponse(success, filename, chunksIndexed, message); }
    }
}
