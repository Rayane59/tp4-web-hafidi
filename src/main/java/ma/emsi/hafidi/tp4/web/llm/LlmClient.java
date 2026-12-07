package ma.emsi.hafidi.tp4.web.llm;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.router.LanguageModelQueryRouter;
import dev.langchain4j.rag.query.transformer.CompressingQueryTransformer;
import dev.langchain4j.service.AiServices;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;

import java.io.Serializable;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.stream.Collectors;

@Dependent
public class LlmClient implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int MAX_ECHANGES = 9;

    @Inject
    private CatalogueRag catalogue;

    private String systemRole;
    private final ArrayDeque<Echange> historique = new ArrayDeque<>();
    private transient Assistant assistant;

    public void setSystemRole(String systemRole) {
        this.systemRole = systemRole;
        historique.clear();
        assistant = null;
    }

    public String envoyer(String question) {
        if (assistant == null) {
            initialiser();
        }
        try {
            var resultat = assistant.chat(question);
            String reponse = resultat.content();
            historique.addLast(new Echange(question, reponse));
            if (historique.size() > MAX_ECHANGES) {
                historique.removeFirst();
            }
            String sources = resultat.sources().stream()
                    .map(source -> source.textSegment().metadata().getString("document"))
                    .filter(Objects::nonNull).distinct().sorted().collect(Collectors.joining(", "));
            return sources.isEmpty() ? reponse : reponse + "\n\nSources du RAG : " + sources;
        } catch (RuntimeException e) {
            assistant = null;
            throw e;
        }
    }

    private void initialiser() {
        String cle = System.getenv("GEMINI_KEY");
        if (cle == null || cle.isBlank()) {
            throw new IllegalStateException("GEMINI_KEY est absente. Configurez-la et redémarrez Payara.");
        }

        var model = GoogleGenAiChatModel.builder().apiKey(cle).modelName("gemini-3.5-flash-lite")
                .temperature(0.1).timeout(Duration.ofSeconds(45)).maxRetries(2).build();

        var memoire = MessageWindowChatMemory.withMaxMessages(2 * MAX_ECHANGES + 2);
        if (systemRole != null && !systemRole.isBlank()) {
            memoire.add(SystemMessage.from(systemRole));
        }
        for (var echange : historique) {
            memoire.add(UserMessage.from(echange.question()));
            memoire.add(AiMessage.from(echange.reponse()));
        }

        var sources = new LinkedHashMap<ContentRetriever, String>();
        sources.put(catalogue.rag(), "Cours sur le RAG, le fine-tuning et la recherche dans les documents.");
        sources.put(catalogue.machineLearning(),
                "Cours Machine learning : apprentissage supervisé, non supervisé, modèles et données.");
        var routeur = new LanguageModelQueryRouter(model, sources);
        var augmentation = DefaultRetrievalAugmentor.builder()
                .queryTransformer(new CompressingQueryTransformer(model))
                .queryRouter(routeur).build();
        assistant = AiServices.builder(Assistant.class).chatModel(model).chatMemory(memoire)
                .retrievalAugmentor(augmentation).build();
    }

    private record Echange(String question, String reponse) implements Serializable {
    }
}
