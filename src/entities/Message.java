package entities;

public class Message {
    MessageType type;
    Content content;
    int sender;

    private Message(MessageType type, Content content, int sender) {
        this.type = type;
        this.content = content;
        this.sender = sender;
    }

    public static Message propose(Block block, int sender) {
        return new Message(MessageType.Propose, new BlockContent(block), sender);
    }

    public static Message vote(Block block, int sender) {
        return new Message(MessageType.Vote, new BlockContent(block), sender);
    }

    public static Message echo(Message message, int sender) {
        return new Message(MessageType.Vote, new MessageContent(message), sender);
    }
}

enum MessageType {
    Propose,
    Vote,
    Echo
}
