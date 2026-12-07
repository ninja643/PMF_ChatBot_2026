package ni.ac.rs.pmf.oop2.chatbot.core.console;

import ni.ac.rs.pmf.oop2.chatbot.core.model.Answer;
import ni.ac.rs.pmf.oop2.chatbot.core.model.AnswerStatus;
import ni.ac.rs.pmf.oop2.chatbot.core.model.SourceReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MarkdownExporterTest
{
    @TempDir
    Path tempDir;

    @Test
    void savesQuestionAndAnswerToMarkdownFile() throws IOException
    {
        final Path path = tempDir.resolve("odgovor.md");
        final var exporter = new MarkdownExporter(path);

        final var answer = new Answer(
                AnswerStatus.ANSWERED,
                "Java je programski jezik.",
                List.of()
        );

        final Path result = exporter.export("Šta je Java?", answer);

        assertThat(result).isEqualTo(path);
        assertThat(Files.exists(path)).isTrue();

        assertThat(Files.readString(path))
                .contains("# Pitanje")
                .contains("Šta je Java?")
                .contains("# Odgovor")
                .contains("Java je programski jezik.");
    }

    @Test
    void replacesPreviousFileContent() throws IOException
    {
        final Path path = tempDir.resolve("odgovor.md");
        final var exporter = new MarkdownExporter(path);

        final var firstAnswer = new Answer(
                AnswerStatus.ANSWERED,
                "Prvi odgovor.",
                List.of()
        );

        final var secondAnswer = new Answer(
                AnswerStatus.ANSWERED,
                "Drugi odgovor.",
                List.of()
        );

        exporter.export("Prvo pitanje?", firstAnswer);
        exporter.export("Drugo pitanje?", secondAnswer);

        assertThat(Files.readString(path))
                .contains("Drugo pitanje?")
                .contains("Drugi odgovor.")
                .doesNotContain("Prvo pitanje?")
                .doesNotContain("Prvi odgovor.");
    }

    @Test
    void includesSourcesInMarkdownFile() throws IOException
    {
        final Path path = tempDir.resolve("odgovor.md");
        final var exporter = new MarkdownExporter(path);

        final var answer = new Answer(
                AnswerStatus.ANSWERED,
                "Informacije o fakultetu.",
                List.of(
                        new SourceReference(
                                "PMF Niš",
                                "https://www.pmf.ni.ac.rs"
                        ),
                        new SourceReference(
                                "Studentski vodič",
                                null
                        )
                )
        );

        exporter.export("Gde mogu pronaći informacije?", answer);

        assertThat(Files.readString(path))
                .contains("# Izvori")
                .contains("- PMF Niš (https://www.pmf.ni.ac.rs)")
                .contains("- Studentski vodič")
                .doesNotContain("null");
    }
}