package com.t0in4;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;
import io.smallrye.mutiny.Multi;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import static dev.langchain4j.data.message.UserMessage.userMessage;

@SessionScoped
public class AiChatServiceImpl implements AiChatService {
    @Inject
    @Named("giga")
    StreamingChatModel streamingModel;

    private final ChatMemory chatMemory = MessageWindowChatMemory.withMaxMessages(10);  // Add field

    @Override
    public Multi<String> chat(Object chatId, String message) {
        chatMemory.add(userMessage(message));
        return Multi.createFrom().emitter(em ->
                streamingModel.chat(chatMemory.messages(),
                        new StreamingChatResponseHandler() {
                            @Override
                            public void onPartialResponse(String partialResponse) {
                                em.emit(partialResponse);
                            }

                            @Override
                            public void onCompleteResponse(ChatResponse response) {
                                chatMemory.add(response.aiMessage());
                                em.complete();
                            }

                            @Override
                            public void onError(Throwable error) {
                                em.fail(error);
                            }
                        }
                )
        );
    }
}