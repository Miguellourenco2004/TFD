package entities;

import java.util.List;
import java.io.Serializable;

public record Block(byte[] hash, int epoch, int length, List<Transaction> transactions) implements Serializable {
}
