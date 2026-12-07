package ni.ac.rs.pmf.oop2.chatbot.core.console;

import ni.ac.rs.pmf.oop2.chatbot.core.model.Answer;
import ni.ac.rs.pmf.oop2.chatbot.core.model.SourceReference;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class MarkdownExporter
{
    private final Path path;

    public MarkdownExporter()
    {
        this(Path.of("odgovor.md"));
    }

    public MarkdownExporter(final Path path)
    {
        this.path = path.toAbsolutePath();
    }
    public Path export(final String question, final Answer answer)
            throws IOException
    {
        final StringBuilder content = new StringBuilder();

        content.append("# Pitanje\n\n");
        content.append(question).append("\n\n");

        content.append("# Odgovor\n\n");
        content.append(answer.getContent()).append("\n\n");

        if (!answer.getSources().isEmpty())
        {
            content.append("# Izvori\n\n");

            for (final SourceReference source : answer.getSources())
            {
                content.append("- ").append(source.getTitle());

                if (source.getUri() != null)
                {
                    content.append(" (")
                            .append(source.getUri())
                            .append(")");
                }

                content.append("\n");


            }
        }

        Files.writeString(path, content.toString(), StandardCharsets.UTF_8);

        return path;
    }
}