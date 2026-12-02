package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2.impl.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IssueKeyValidatorTest {

    @Test
    void blankThrowsIllegalArgumentExceptionWithActionableMessage() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> IssueKeyValidator.validate("   "));
        assertEquals(true, ex.getMessage().contains("Issue Key/Id"));
        assertEquals(true, ex.getMessage().contains("PROJ-123"));
    }

    @Test
    void nullThrows() {
        assertThrows(IllegalArgumentException.class, () -> IssueKeyValidator.validate(null));
    }

    @Test
    void validKeyIsTrimmedAndReturned() {
        assertEquals("PROJ-123", IssueKeyValidator.validate("  PROJ-123  "));
    }

    @Test
    void validNumericIdIsReturned() {
        assertEquals("10001", IssueKeyValidator.validate("10001"));
    }
}
