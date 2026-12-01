package ni.ac.rs.pmf.oop2.chatbot.core.client;

public class LlmClientException extends RuntimeException
{
	public LlmClientException(final String message, final Throwable cause)
	{
		super(message, cause);
	}
}
