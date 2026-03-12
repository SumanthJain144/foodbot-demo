package com.demo.foodbot.model;

import java.util.List;

public record ChatResponse(String reply, List<StepEvent> steps, String sessionId, String error) {

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String reply, sessionId, error;
        private List<StepEvent> steps;
        public Builder reply(String v)          { this.reply = v;      return this; }
        public Builder steps(List<StepEvent> v) { this.steps = v;      return this; }
        public Builder sessionId(String v)      { this.sessionId = v;  return this; }
        public Builder error(String v)          { this.error = v;      return this; }
        public ChatResponse build() { return new ChatResponse(reply, steps, sessionId, error); }
    }
}
