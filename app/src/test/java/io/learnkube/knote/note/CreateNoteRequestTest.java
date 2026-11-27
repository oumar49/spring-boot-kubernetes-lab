package io.learnkube.knote.note;
import static org.junit.jupiter.api.Assertions.*;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
class CreateNoteRequestTest {
 @Test void rejectsBlankContent(){var validator=Validation.buildDefaultValidatorFactory().getValidator();assertFalse(validator.validate(new CreateNoteRequest("  ")).isEmpty());}
 @Test void acceptsMarkdown(){var validator=Validation.buildDefaultValidatorFactory().getValidator();assertTrue(validator.validate(new CreateNoteRequest("# Hello")).isEmpty());}
}
