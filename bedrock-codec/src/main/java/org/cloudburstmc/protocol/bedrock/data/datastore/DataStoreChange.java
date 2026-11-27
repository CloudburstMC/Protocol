package org.cloudburstmc.protocol.bedrock.data.datastore;

import lombok.Data;

@Data
public class DataStoreChange implements DataStoreAction {

    /**
     * Variable Name
     */
    private String dataStoreName;
    /**
     * @deprecated since v2259
     */
    private String property;
    private Object newValue;
    private int updateCount;

    @Override
    public int getType() {
        return 1;
    }
}
