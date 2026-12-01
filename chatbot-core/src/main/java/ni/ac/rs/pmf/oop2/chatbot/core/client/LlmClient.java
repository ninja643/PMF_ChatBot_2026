package ni.ac.rs.pmf.oop2.chatbot.core.client;

import ni.ac.rs.pmf.oop2.chatbot.core.model.Answer;

public interface LlmClient
{
	Answer answer(String question);
}
