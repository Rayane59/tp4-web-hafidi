package ma.emsi.hafidi.tp4.web.llm;

import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.parser.apache.tika.ApacheTikaDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.bgesmallenv15q.BgeSmallEnV15QuantizedEmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CatalogueRag {
    private final ContentRetriever rag;
    private final ContentRetriever machineLearning;

    public CatalogueRag() {
        EmbeddingModel modele = new BgeSmallEnV15QuantizedEmbeddingModel();
        rag = indexer("rag.pdf", modele);
        machineLearning = indexer("ml.pdf", modele);
    }

    public ContentRetriever rag() {
        return rag;
    }

    public ContentRetriever machineLearning() {
        return machineLearning;
    }

    private ContentRetriever indexer(String fichier, EmbeddingModel modele) {
        var document = ClassPathDocumentLoader.loadDocument(fichier, new ApacheTikaDocumentParser());
        document.metadata().put("document", fichier);
        var segments = DocumentSplitters.recursive(1000, 100).split(document);
        var magasin = new InMemoryEmbeddingStore<TextSegment>();
        magasin.addAll(modele.embedAll(segments).content(), segments);
        return EmbeddingStoreContentRetriever.builder().embeddingStore(magasin)
                .embeddingModel(modele).maxResults(2).minScore(0.5).build();
    }
}
