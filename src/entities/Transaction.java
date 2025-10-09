package entities;

import java.nio.ByteBuffer;

import util.ByteSerializable;

public record Transaction(int sender, int receiver, int id, double amount) implements ByteSerializable {

    public byte[] toBytes() {
        ByteBuffer buffer = ByteBuffer.allocate(4 + 4 + 4 + 8);
        buffer.putInt(sender);
        buffer.putInt(receiver);
        buffer.putInt(id);
        buffer.putDouble(amount);
        return buffer.array();
    }
}
