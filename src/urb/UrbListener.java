package urb;

import entities.Message;

public interface UrbListener {
    void onDeliver(Message msg);
}
