package org.cloudburstmc.protocol.bedrock.data.datastore;

import lombok.Data;

@Data
public class DataStoreUpdate implements DataStoreAction {

    /**
     * Variable Name
     */
    private String dataStoreName;
    /**
     * @deprecated since v2259
     */
    private String property;
    /**
     * @deprecated since v2259
     */
    private String path;
    private Object data;
    private int updateCount;
    /**
     * @deprecated since v2259
     */
    private int pathUpdateCount;

    @Override
    public int getType() {
        return 0;
    }
}
