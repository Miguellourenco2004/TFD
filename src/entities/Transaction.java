package entities;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.nio.ByteBuffer;

import util.ByteSerializable;

public record Transaction(int sender, int receiver, int id, String amount) implements ByteSerializable, Serializable {

    public byte[] toBytes() {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            baos.write(ByteBuffer.allocate(4).putInt(sender).array());
            baos.write(ByteBuffer.allocate(4).putInt(receiver).array());
            baos.write(ByteBuffer.allocate(4).putInt(id).array());
            baos.write(amount.getBytes());

            return baos.toByteArray();

        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("!!! Error Transaction.toByte() !!!");
            return new byte[0];
        }
    }

    @Override
    public String toString() {
        return String.format(
                "Transaction[sender=%d,receiver=%d,id=%d,amount=%s]",
                sender, receiver, id, amount);
    }

}
