package ni.ac.rs.pmf.oop2.chatbot.core.application;

import ni.ac.rs.pmf.oop2.chatbot.core.client.LlmClient;
import ni.ac.rs.pmf.oop2.chatbot.core.client.LlmClientException;
import ni.ac.rs.pmf.oop2.chatbot.core.model.Answer;
import ni.ac.rs.pmf.oop2.chatbot.core.model.AnswerStatus;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

class ChatServiceTest
{
	@Test
	void forwardsTrimmedQuestionToSelectedClient()
	{
		final var service = new ChatService(question -> new Answer(AnswerStatus.ANSWERED, question, List.of()));

		assertThat(service.answer("  Kako se upisuje fakultet?  ").getContent())
				.isEqualTo("Kako se upisuje fakultet?");
	}

	@Test
	void rejectsBlankQuestionBeforeCallingClient()
	{
		final var service = new ChatService(question -> {
			throw new AssertionError("Client must not be called for a blank question.");
		});

		assertThatIllegalArgumentException().isThrownBy(() -> service.answer(" \t "));
	}

	@Test
	void failsFirstTimeThenSucceeds()
	{
		final var service = new ChatService(new LlmClient()
		{
			private boolean failedOnce = false;

			@Override
			public Answer answer(final String question)
			{
				if (!failedOnce)
				{
					failedOnce = true;
					throw new LlmClientException("Test", null);
				}
				return new Answer(AnswerStatus.ANSWERED, question, List.of());
			}
		});

		assertThatThrownBy(() -> service.answer("Pitanje"))
				.isInstanceOf(LlmClientException.class);

		assertThat(service.answer("Pitanje").getStatus())
				.isEqualTo(AnswerStatus.ANSWERED);
	}


}
