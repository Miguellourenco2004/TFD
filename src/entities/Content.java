package entities;

import java.io.Serializable;

public sealed interface Content extends Serializable permits BlockContent, MessageContent {
}

record BlockContent(Block block) implements Content {
}

record MessageContent(Message message) implements Content {
}
