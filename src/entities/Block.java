package entities;

record Block(byte[] hash, int epoch, int length, Transaction[] transactions) {
}
