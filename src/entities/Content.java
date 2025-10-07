package entities;

public sealed interface Content permits BlockContent, MessageContent {
}

record BlockContent(Block block) implements Content {
}

record MessageContent(Message message) implements Content {
}
