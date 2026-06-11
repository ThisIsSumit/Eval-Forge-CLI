package com.example.evalforgecli.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a single input/expected output test case for a prompt.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class TestCase {

    @JsonProperty("input")
    private String input;

    @JsonProperty("expected")
    private String expected;

    // Default constructor for Jackson
    public TestCase() {}

    public TestCase(String input, String expected) {
        this.input = input;
        this.expected = expected;
    }

    public String getInput() {
        return input;
    }

    public void setInput(String input) {
        this.input = input;
    }

    public String getExpected() {
        return expected;
    }

    public void setExpected(String expected) {
        this.expected = expected;
    }

    @Override
    public String toString() {
        return "TestCase{input='" + input + "', expected='" + expected + "'}";
    }
}
