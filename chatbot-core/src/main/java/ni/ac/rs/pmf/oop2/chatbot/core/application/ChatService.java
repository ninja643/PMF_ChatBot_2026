package ni.ac.rs.pmf.oop2.chatbot.core.application;

import lombok.RequiredArgsConstructor;
import ni.ac.rs.pmf.oop2.chatbot.core.client.LlmClient;
import ni.ac.rs.pmf.oop2.chatbot.core.model.Answer;
import org.springframework.util.StringUtils;

@RequiredArgsConstructor
public class ChatService
{
	private final LlmClient client;
	static final int maxQuestionLength = 500;

	public Answer answer(final String question)
	{
		if (!StringUtils.hasText(question))
		{
			throw new IllegalArgumentException("Question must contain text.");
		}
		String questionStripped = question.strip();
		if(questionStripped.length() > maxQuestionLength)
		{
			throw new IllegalArgumentException("Question can't be longer than " + maxQuestionLength +  " characters!");
		}
		return client.answer(questionStripped);
	}
}
