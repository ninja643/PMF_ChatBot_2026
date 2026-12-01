package ni.ac.rs.pmf.oop2.chatbot.core.application;

import ni.ac.rs.pmf.oop2.chatbot.core.model.Answer;
import ni.ac.rs.pmf.oop2.chatbot.core.model.AnswerStatus;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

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
}
