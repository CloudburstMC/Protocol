package org.cloudburstmc.protocol.bedrock.data.command;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import lombok.Data;

import java.util.List;

@Data
public class ChainedSubCommandData {
    private final String name;
    private final List<Value> values = new ObjectArrayList<>();

    /**
     * A keyword (for example "as" in /execute) and the enum of the overload it continues with.
     */
    @Data
    public static class Value {
        private final String value;
        private final CommandEnumData enumData;
    }
}
