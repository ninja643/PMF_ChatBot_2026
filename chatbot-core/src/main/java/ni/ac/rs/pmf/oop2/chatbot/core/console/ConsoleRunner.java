package ni.ac.rs.pmf.oop2.chatbot.core.console;

import lombok.RequiredArgsConstructor;
import ni.ac.rs.pmf.oop2.chatbot.core.application.ChatService;
import ni.ac.rs.pmf.oop2.chatbot.core.client.LlmClientException;
import ni.ac.rs.pmf.oop2.chatbot.core.model.Answer;
import ni.ac.rs.pmf.oop2.chatbot.core.model.AnswerStatus;
import ni.ac.rs.pmf.oop2.chatbot.core.model.SourceReference;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;

import java.nio.charset.StandardCharsets;
import java.util.ResourceBundle;
import java.util.Scanner;
import java.io.IOException;
import java.nio.file.Path;

@RequiredArgsConstructor
public class ConsoleRunner implements ApplicationRunner
{
	private final ChatService chatService;
	private final MarkdownExporter markdownExporter = new MarkdownExporter();

	@Override
	public void run(final ApplicationArguments args)
	{
		final ResourceBundle messages = ResourceBundle.getBundle("console");
		final Scanner input = new Scanner(System.in, StandardCharsets.UTF_8);
		System.out.println(messages.getString("intro"));
		String lastQuestion = null;
		Answer lastAnswer = null;
		while (true)
		{
			System.out.print(messages.getString("prompt"));
			System.out.flush();
			if (!input.hasNextLine())
			{
				return;
			}
			final String question = input.nextLine().strip();
			if(question.startsWith("/")) {
				if (question.equalsIgnoreCase("/help"))
				{
					System.out.println(messages.getString("help"));
				}
				else if (question.equalsIgnoreCase("/exit"))
				{
					return;
				}
				else if (question.equalsIgnoreCase("/save"))
				{
					if (lastAnswer == null)
					{
						System.out.println(messages.getString("save.empty"));
						continue;
					}

					try
					{
						final Path path = markdownExporter.export(lastQuestion, lastAnswer);
						System.out.println(messages.getString("save.success") + " " + path);
					}
					catch (final IOException exception)
					{
						System.err.println(messages.getString("save.error"));
					}

					continue;
				}
				else {
					System.out.println(messages.getString("unknownCommand"));
				}

				continue;
			}


			if (question.isEmpty())
			{
				continue;
			}
			try
			{
				final Answer answer = chatService.answer(question);
				printAnswer(answer, messages);

				if (answer.getStatus() == AnswerStatus.ANSWERED)
				{
					lastQuestion = question;
					lastAnswer = answer;
				}
			}
			catch (final LlmClientException exception)
			{
				System.err.println(messages.getString("serviceUnavailable"));
			}
		}
	}

	private void printAnswer(final Answer answer, final ResourceBundle messages)
	{
		System.out.printf("%n[%s]%n%s%n", answer.getStatus(), answer.getContent());
		if (!answer.getSources().isEmpty())
		{
			System.out.println(messages.getString("sources"));
			for (final SourceReference source : answer.getSources())
			{
				final String uri = source.getUri();
				System.out.println("- " + source.getTitle() + (uri == null ? "" : " (" + uri + ")"));
			}
		}
		System.out.println();
	}
}
