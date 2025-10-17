package entities;

import java.io.Serializable;

import java.util.List;

public class Message implements Serializable {
    public final MessageType type;
    public final Content content;
    public final int sender;
    public final int messageId;

    private Message(MessageType type, Content content, int sender, int messageId) {
        this.type = type;
        this.content = content;
        this.sender = sender;
        this.messageId = messageId;
    }

    public static Message propose(Block block, int sender, int messageId) {
        return new Message(MessageType.Propose, new BlockContent(block), sender, messageId);
    }

    public static Message vote(Block block, int sender, int messageId) {
        return new Message(MessageType.Vote, new BlockContent(block), sender, messageId);
    }

    public static Message echo(Message message, int sender, int messageId) {
        return new Message(MessageType.Echo, new MessageContent(message), sender, messageId);
    }

    public static Message test(String text, int sender, int messageId) {
        Transaction t = new Transaction(sender, sender, messageId, text);
        Block block = new Block(null, List.of(t), 0, 1);
        return new Message(MessageType.Echo, new BlockContent(block), sender, messageId);
    }

    @Override
    public String toString() {
        return "Message{" +
                "type=" + type +
                ", sender=" + sender +
                ", messageId=" + messageId +
                ", content=" + content +
                '}';
    }





        public Block getBlock() {
            if (content instanceof BlockContent bc) {
                return bc.block();
            }
            return null;
        }


}

