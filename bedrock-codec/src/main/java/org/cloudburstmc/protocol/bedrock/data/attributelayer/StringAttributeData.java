package org.cloudburstmc.protocol.bedrock.data.attributelayer;

import lombok.Value;

@Value
public class StringAttributeData implements AttributeData {

    String value;
    Operation operation;

    public enum Operation {
        OVERRIDE
    }
}
