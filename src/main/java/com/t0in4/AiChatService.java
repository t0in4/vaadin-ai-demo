package com.t0in4;

import io.smallrye.mutiny.Multi;

public interface AiChatService {
    Multi<String> chat( Object chatId,  String message);
}
