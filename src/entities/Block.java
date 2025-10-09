package entities;

import java.util.List;

public record Block(byte[] hash, int epoch, int length, List<Transaction> transactions) {
}
