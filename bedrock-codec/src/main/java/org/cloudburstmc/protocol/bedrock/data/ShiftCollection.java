package org.cloudburstmc.protocol.bedrock.data;

import lombok.Value;

import java.util.List;

@Value
public class ShiftCollection {
    String collectionName;
    List<String> steps;
}
