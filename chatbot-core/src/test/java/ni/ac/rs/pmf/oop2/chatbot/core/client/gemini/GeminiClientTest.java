package ni.ac.rs.pmf.oop2.chatbot.core.client.gemini;

import ni.ac.rs.pmf.oop2.chatbot.core.model.AnswerStatus;
import ni.ac.rs.pmf.oop2.chatbot.core.model.SourceReference;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

class GeminiClientTest
{
	private final GeminiClient client = new GeminiClient(null, null, "model", "", "", "");
	private static final String ANSWER_JSON = """
			{"status":"ANSWERED","content":"**Odgovor**"}
			""";

	@Test
	void acceptsGeneralAnswerWithoutSources() throws Exception
	{
		final var answer = client.parse(ANSWER_JSON, List.of(), false);

		assertThat(answer.getStatus()).isEqualTo(AnswerStatus.ANSWERED);
		assertThat(answer.getContent()).isEqualTo("**Odgovor**");
		assertThat(answer.getSources()).isEmpty();
	}

	@Test
	void includesSourcesForDocumentAnswer() throws Exception
	{
		final var source = new SourceReference("Statut fakulteta", null);

		final var answer = client.parse(ANSWER_JSON, List.of(source), true);

		assertThat(answer.getStatus()).isEqualTo(AnswerStatus.ANSWERED);
		assertThat(answer.getSources()).containsExactly(source);
	}

	@Test
	void replacesUnsupportedDocumentAnswer() throws Exception
	{
		final var answer = client.parse(ANSWER_JSON, List.of(), true);

		assertThat(answer.getStatus()).isEqualTo(AnswerStatus.INSUFFICIENT_INFORMATION);
		assertThat(answer.getContent()).doesNotContain("**Odgovor**");
	}

	@Test
	void rejectsIncompleteModelAnswer()
	{
		assertThatIllegalStateException()
				.isThrownBy(() -> client.parse("{\"status\":\"ANSWERED\"}", List.of(), false));
	}
}
