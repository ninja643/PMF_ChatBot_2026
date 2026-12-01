package ni.ac.rs.pmf.oop2.chatbot.core.client.gemini;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.genai.Client;
import com.google.genai.types.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import ni.ac.rs.pmf.oop2.chatbot.core.client.LlmClient;
import ni.ac.rs.pmf.oop2.chatbot.core.client.LlmClientException;
import ni.ac.rs.pmf.oop2.chatbot.core.model.Answer;
import ni.ac.rs.pmf.oop2.chatbot.core.model.AnswerStatus;
import ni.ac.rs.pmf.oop2.chatbot.core.model.SourceReference;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
import org.springframework.util.StringUtils;

import java.util.*;

@RequiredArgsConstructor
public class GeminiClient implements LlmClient
{
	private static final ObjectMapper JSON = new ObjectMapper();

	private final GoogleGenAiChatModel chatModel;
	private final Client genAiClient;
	private final String model;
	private final String store;
	private final String generalPrompt;
	private final String documentPrompt;

	@Override
	public Answer answer(final String question)
	{
		try
		{
			if (store.isEmpty())
			{
				return generalAnswer(question);
			}
			return documentAnswer(question);
		}
		catch (final JsonProcessingException | RuntimeException exception)
		{
			throw new LlmClientException("Gemini could not answer the question.", exception);
		}
	}

	private Answer generalAnswer(final String question) throws JsonProcessingException
	{
		final var options = GoogleGenAiChatOptions.builder()
				.model(model)
				.responseMimeType("application/json")
				.build();
		final var prompt = new Prompt(
				List.of(new SystemMessage(generalPrompt), new UserMessage(question)),
				options
		);
		final var response = chatModel.call(prompt);
		return parse(response.getResult().getOutput().getText(), List.of(), false);
	}

	private Answer documentAnswer(final String question) throws JsonProcessingException
	{
		final var config = GenerateContentConfig.builder()
				.systemInstruction(Content.fromParts(Part.fromText(documentPrompt)))
				.tools(List.of(Tool.builder()
									   .fileSearch(FileSearch.builder().fileSearchStoreNames(List.of(store)).build())
									   .build()))
				.responseMimeType("application/json")
				.responseSchema(answerSchema())
				.build();
		final var response = genAiClient.models.generateContent(model, question, config);
		final var sources = response.candidates()
				.flatMap(candidates -> candidates.stream().findFirst())
				.flatMap(Candidate::groundingMetadata)
				.flatMap(GroundingMetadata::groundingChunks)
				.orElseGet(List::of)
				.stream()
				.map(GroundingChunk::retrievedContext)
				.flatMap(Optional::stream)
				.filter(context -> context.title().filter(StringUtils::hasText).isPresent()
						|| context.uri().filter(StringUtils::hasText).isPresent())
				.map(context -> new SourceReference(
						context.title().filter(StringUtils::hasText).orElseGet(() -> context.uri().orElseThrow()),
						context.uri().filter(StringUtils::hasText).orElse(null)))
				.distinct()
				.toList();
		return parse(response.text(), sources, true);
	}

	private Schema answerSchema()
	{
		return Schema.builder()
				.type("OBJECT")
				.required(List.of("status", "content"))
				.properties(Map.of(
						"status", Schema.builder()
								.type("STRING")
								.enum_(Arrays.stream(AnswerStatus.values()).map(Enum::name).toList())
								.build(),
						"content", Schema.builder().type("STRING").build()
				))
				.build();
	}

	Answer parse(
			final String json,
			final List<SourceReference> sources,
			final boolean grounded) throws JsonProcessingException
	{
		if (!StringUtils.hasText(json))
		{
			throw new IllegalStateException("Gemini returned no text.");
		}

		final ModelAnswer result = JSON.readValue(json, ModelAnswer.class);
		if (result == null || result.getStatus() == null || !StringUtils.hasText(result.getContent()))
		{
			throw new IllegalStateException("Gemini returned an incomplete answer.");
		}

		if (grounded && result.getStatus() == AnswerStatus.ANSWERED && sources.isEmpty())
		{
			final String message = ResourceBundle.getBundle("chatbot-messages").getString("insufficientInformation");
			return new Answer(AnswerStatus.INSUFFICIENT_INFORMATION, message, List.of());
		}
		return new Answer(result.getStatus(), result.getContent(), sources);
	}

	@Data
	private static class ModelAnswer
	{
		private AnswerStatus status;
		private String content;
	}
}
