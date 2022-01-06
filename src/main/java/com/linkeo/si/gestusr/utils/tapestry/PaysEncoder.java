package com.linkeo.si.gestusr.utils.tapestry;

import org.apache.tapestry5.ValueEncoder;
import org.apache.tapestry5.services.ValueEncoderFactory;

public class PaysEncoder implements ValueEncoder<String>, ValueEncoderFactory<String> {

    @Override
    public String toClient(String value) {
        return value;
    }

    @Override
    public String toValue(String codeAlpha) {
        return codeAlpha;
    }

    @Override
    public ValueEncoder<String> create(Class<String> type) {
        return this;
    }
}
