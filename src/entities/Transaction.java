package entities;

import java.io.Serializable;

record Transaction(int sender, int receiver, int id, String amount) implements Serializable {
}
