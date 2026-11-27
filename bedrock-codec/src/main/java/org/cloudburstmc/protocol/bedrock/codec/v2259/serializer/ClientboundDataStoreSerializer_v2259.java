package org.cloudburstmc.protocol.bedrock.codec.v2259.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v924.serializer.ClientboundDataStoreSerializer_v924;
import org.cloudburstmc.protocol.bedrock.data.datastore.DataStoreChange;
import org.cloudburstmc.protocol.bedrock.data.datastore.DataStoreRemoval;
import org.cloudburstmc.protocol.bedrock.data.datastore.DataStoreUpdate;
import org.cloudburstmc.protocol.bedrock.packet.ClientboundDataStorePacket;
import org.cloudburstmc.protocol.common.util.VarInts;

public class ClientboundDataStoreSerializer_v2259 extends ClientboundDataStoreSerializer_v924 {

    public static final ClientboundDataStoreSerializer_v2259 INSTANCE = new ClientboundDataStoreSerializer_v2259();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, ClientboundDataStorePacket packet) {
        helper.writeArray(buffer, packet.getUpdates(), (buf, action) -> {
            VarInts.writeUnsignedInt(buf, action.getType());

            switch (action.getType()) {
                case 0:
                    DataStoreUpdate update = (DataStoreUpdate) action;
                    helper.writeString(buf, update.getDataStoreName());
                    writeDataStoreChange(buf, helper, update.getData());
                    buf.writeIntLE(update.getUpdateCount());
                    break;
                case 1:
                    DataStoreChange change = (DataStoreChange) action;
                    helper.writeString(buf, change.getDataStoreName());
                    buf.writeIntLE(change.getUpdateCount());
                    writeDataStoreChange(buf, helper, change.getNewValue());
                    break;
                case 2:
                    helper.writeString(buf, ((DataStoreRemoval) action).getDataStoreName());
                    break;
                default:
                    throw new UnsupportedOperationException("Unknown data store action");
            }
        });
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, ClientboundDataStorePacket packet) {
        helper.readArray(buffer, packet.getUpdates(), buf -> {
            switch (VarInts.readUnsignedInt(buf)) {
                case 0:
                    DataStoreUpdate update = new DataStoreUpdate();
                    update.setDataStoreName(helper.readString(buf));
                    update.setData(readDataStoreChange(buf, helper));
                    update.setUpdateCount((int) buf.readUnsignedIntLE());
                    return update;
                case 1:
                    DataStoreChange change = new DataStoreChange();
                    change.setDataStoreName(helper.readString(buf));
                    change.setUpdateCount((int) buf.readUnsignedIntLE());
                    change.setNewValue(readDataStoreChange(buf, helper));
                    return change;
                case 2:
                    DataStoreRemoval removal = new DataStoreRemoval();
                    removal.setDataStoreName(helper.readString(buf));
                    return removal;
                default:
                    throw new UnsupportedOperationException("Unknown data store action");
            }
        });
    }

    /**
     * Updates and changes now share the same value variant: 0 double, 1 bool, 2 string.
     */
    @Override
    protected void writeDataStoreChange(ByteBuf buffer, BedrockCodecHelper helper, Object value) {
        if (value instanceof Number) {
            VarInts.writeUnsignedInt(buffer, 0);
            buffer.writeDoubleLE(((Number) value).doubleValue());
        } else if (value instanceof Boolean) {
            VarInts.writeUnsignedInt(buffer, 1);
            buffer.writeBoolean((boolean) value);
        } else if (value instanceof String) {
            VarInts.writeUnsignedInt(buffer, 2);
            helper.writeString(buffer, (String) value);
        } else {
            throw new IllegalStateException("Invalid data store value " + value);
        }
    }

    @Override
    protected Object readDataStoreChange(ByteBuf buffer, BedrockCodecHelper helper) {
        int type = VarInts.readUnsignedInt(buffer);
        switch (type) {
            case 0:
                return buffer.readDoubleLE();
            case 1:
                return buffer.readBoolean();
            case 2:
                return helper.readString(buffer);
            default:
                throw new IllegalStateException("Invalid data store data type: " + type);
        }
    }
}
