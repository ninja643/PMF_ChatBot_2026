package ni.ac.rs.pmf.oop2.chatbot.core.console;

import ni.ac.rs.pmf.oop2.chatbot.core.application.ChatService;
import ni.ac.rs.pmf.oop2.chatbot.core.config.LlmClientConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import(LlmClientConfiguration.class)
public class PmfChatbotApplication
{
	public static void main(final String[] args)
	{
		SpringApplication.run(PmfChatbotApplication.class, args);
	}

	@Bean
	ConsoleRunner consoleRunner(final ChatService chatService)
	{
		return new ConsoleRunner(chatService);
	}
}
