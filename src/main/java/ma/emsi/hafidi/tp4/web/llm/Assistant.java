package ma.emsi.hafidi.tp4.web.llm;

import dev.langchain4j.service.Result;

public interface Assistant {
    Result<String> chat(String question);
}
