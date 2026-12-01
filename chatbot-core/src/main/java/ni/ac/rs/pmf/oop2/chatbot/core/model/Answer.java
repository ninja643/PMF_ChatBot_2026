package ni.ac.rs.pmf.oop2.chatbot.core.model;

import lombok.Value;

import java.util.List;

@Value
public class Answer
{
	AnswerStatus status;
	String content;
	List<SourceReference> sources;
}
