package entities;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.nio.ByteBuffer;
import java.util.List;

import util.ByteSerializable;

public record Block(byte[] parentHash, int epoch, int length, List<Transaction> transactions)
        implements ByteSerializable, Serializable {

    public byte[] toBytes() {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            baos.write(parentHash);
            baos.write(ByteBuffer.allocate(4).putInt(epoch).array());
            baos.write(ByteBuffer.allocate(4).putInt(length).array());

            for (Transaction tx : transactions) {
                baos.write(tx.toBytes());
            }

            return baos.toByteArray();

        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("!!! Error Block.toByte() !!!");
            return new byte[0];
        }
    }
}
