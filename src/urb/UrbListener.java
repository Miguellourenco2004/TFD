package urb;

import entities.Message;

@FunctionalInterface
public interface UrbListener {
    void onDeliver(Message msg);
}
