package lol.gauthier;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.apache.poi.ApachePoiDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiChatModelName;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModelName;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<Document> documents = FileSystemDocumentLoader.loadDocuments("/Users/.../texte", new ApachePoiDocumentParser());

        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();

        // Configuration explicite du modèle d'embedding
        EmbeddingModel embeddingModel = OpenAiEmbeddingModel.builder()
                .apiKey("votre-api-key")
                .modelName(OpenAiEmbeddingModelName.TEXT_EMBEDDING_3_SMALL)
                .build();

        // Configuration du modèle de chat
        ChatModel chatModel = OpenAiChatModel.builder()
                .apiKey("votre-api-key")
                .modelName(OpenAiChatModelName.GPT_4_O_MINI)
                .temperature(0.1) // Réduire la créativité pour plus de fidélité
                .build();

        // Configuration de l'ingestor avec segmentation personnalisée
        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .documentSplitter(DocumentSplitters.recursive(1000, 300)) // chunks plus grands avec overlap important
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStore)
                .build();

        ingestor.ingest(documents);

        Assistant assistant = AiServices.builder(Assistant.class)
                .chatModel(chatModel)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                .contentRetriever(EmbeddingStoreContentRetriever.from(embeddingStore))
                .build();

        String answer = assistant.chat("Quelle est l'organisation exacte du code présentée dans la classe EmplacementDesVariables ?");
        System.out.println(answer);
    }
}