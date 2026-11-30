package com.example.speechdemo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Locale;

import com.vaadin.flow.component.UI;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Every sentence the card tells visitors to say is understood by {@link VoiceCommands}. */
class VoiceCommandCardTest {

    /** Kept here: the current UI is only weakly referenced. */
    private final UI ui = new UI();

    @BeforeEach
    void ui() {
        UI.setCurrent(ui); // "save" shows a notification
    }

    @AfterEach
    void noUi() {
        UI.setCurrent(null);
    }

    @Test
    void everyPhraseOnTheCardWorks() {
        for (VoiceCommandCard.Command command : VoiceCommandCard.COMMANDS) {
            for (String sentence : command.sentences()) {
                List<String> outcome = VoiceCommands.apply(sentence, new WorkOrderForm());
                assertEquals(1, outcome.size(), sentence);
                String result = outcome.getFirst().toLowerCase(Locale.ROOT);
                assertEquals(false, result.startsWith("didn't understand")
                        || result.startsWith("no customer") || result.startsWith("could not"),
                        sentence + " -> " + outcome);
            }
        }
    }

    @Test
    void theExampleSentenceOnTheCard() {
        WorkOrderForm form = new WorkOrderForm();
        assertEquals(List.of("Customer: Borealis Dairy", "Priority: Urgent"),
                VoiceCommands.apply("customer Borealis and priority urgent", form));
    }
}
