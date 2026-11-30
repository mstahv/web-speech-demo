package com.example.speechdemo;

import com.vaadin.draiv.ai.ui.AiGoalBar;
import com.vaadin.draiv.ai.ui.UiAssistant;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.automation.indication.ChangeIndication.IndicationStyle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.ObjectProvider;
import org.vaadin.webspeech.RecognitionEngine;
import org.vaadin.webspeech.SpeechRecognition;
import org.vaadin.webspeech.SpeechSupport;
import org.vaadin.webspeech.SpeechSynthesis;
import org.vaadin.webspeech.TriggerMode;
import org.vaadin.webspeech.ui.DictationButton;
import org.vaadin.webspeech.ui.ReadAloudButton;

import java.util.List;

/**
 * The browser's Web Speech API through the WebSpeech add-on, arranged as the things only the
 * application can do: a microphone in a field, speech as a command, reading back, and a spoken
 * request to an agent. The settings (language, voice, where the audio goes) sit in a dialog.
 */
@Route("web-speech")
@PageTitle("Web Speech API")
public class WebSpeechView extends VerticalLayout {

    private final WorkOrderForm form = new WorkOrderForm();
    private final Hint status = new Hint();

    /** Push-to-talk in the address field: the spoken address replaces the value. */
    private final DictationButton dictateSite = new DictationButton(form.getSite()) {{
        setTriggerMode(TriggerMode.HOLD);
        setAppend(false);
        setIconOnly(true);
        setTexts("Hold to dictate the address", "Listening");
        addThemeVariants(ButtonVariant.TERTIARY);
        setActiveVariants();
    }};
    /** Tap to dictate into the description, tap again to stop; the text is appended. */
    private final DictationButton dictateProblem = new DictationButton(form.getProblem()) {{
        setIconOnly(true);
        setTexts("Dictate into the description", "Stop dictating");
        addThemeVariants(ButtonVariant.TERTIARY);
        setActiveVariants();
    }};
    private final ReadAloudButton readAloud = new ReadAloudButton(form::summary);
    private final VoiceCommandBar commands = new VoiceCommandBar(form);
    private SpokenGoalBar goalBar;
    private final SpeechSettingsDialog settings = new SpeechSettingsDialog(
            lang -> {
                dictateSite.setLang(lang);
                dictateProblem.setLang(lang);
                readAloud.setLang(lang);
                if (goalBar != null) {
                    goalBar.setLang(lang);
                }
            },
            readAloud::setVoice,
            this::applyEngine);

    public WebSpeechView(ObjectProvider<UiAssistant> assistant) {
        setMaxWidth("60em");
        add(new SpeechEventLog()); // first: it wraps the browser API before the add-on loads
        add(new H2("2. The browser does it: the Web Speech API"));
        add(new Paragraph(new Span("The Web Speech API frees the developer to design dictation and "
                + "read-aloud into the application itself, integrated with the screen, instead of "
                + "relying on what the operating system offers. Vaadin applications use it from "
                + "Java through the "), new Anchor(DemoLinks.WEB_SPEECH_ADDON, "WebSpeech add-on"),
                new Span(". The browser turns speech into text; the application decides what the "
                        + "text does. Everything on this page listens for US English, whatever your "
                        + "browser's language.")));
        add(new VoiceCommandCard(commands));

        form.getSite().setSuffixComponent(dictateSite);
        form.getProblem().setSuffixComponent(dictateProblem);

        Button openSettings = new Button("Settings", VaadinIcon.COG.create(), e -> settings.open());
        openSettings.addThemeVariants(ButtonVariant.TERTIARY);
        add(new H3("More ways to talk to this page"));
        add(new MoreWays());
        add(new HorizontalLayout(readAloud, openSettings, status) {{
            setWrap(true);
            setAlignItems(FlexComponent.Alignment.CENTER);
            setWidthFull();
        }});
        add(form);

        // iOS Safari only speaks later if speech was first started inside a user gesture.
        SpeechSynthesis.prime(readAloud);
        SpeechEventLog.report("Site address", dictateSite.getRecognition());
        SpeechEventLog.report("Description", dictateProblem.getRecognition());
        for (DictationButton button : List.of(dictateProblem, dictateSite)) {
            button.getRecognition().addPhaseListener(phase -> status.setText(switch (phase) {
                case SPEECH_START -> "Hearing you…";
                case SPEECH_END, AUDIO_END -> "Recognizing…";
                default -> "";
            }));
            button.getRecognition().addEndListener(t -> status.setText(""));
        }

        add(new H3("Bonus: say it in your own words, and an AI agent interprets it"));
        add(new Paragraph("Speech recognition only turns speech into text; what the text means is "
                + "up to the application. The voice commands at the top are parsed by plain code, "
                + "so they work only when said the way the code expects. Here the same recognized "
                + "text goes to an LLM agent instead, which works out what you meant and fills in "
                + "the form. No fixed wording, and no parser to write."));
        add(new Paragraph(new Span("The agent operates the form through "),
                new Anchor(DemoLinks.DRAIV, "draiv"),
                new Span(", our experiment in letting AI agents drive Vaadin applications through "
                        + "their server-side components, which makes this a few lines of code. Say "
                        + "or type a whole job: \"Borealis Dairy, cooling unit tripping, urgent, book "
                        + "it for Friday\", or \"the Duo bakery oven again, same as last week, "
                        + "Monday is fine\".")));
        UiAssistant agent = assistant.getIfAvailable();
        if (agent != null) {
            goalBar = new SpokenGoalBar(agent);
            goalBar.setLang(settings.getLanguage());   // the same language as the other microphones
            goalBar.setEnabled(agent.isEnabled());
            add(goalBar);
            if (!agent.isEnabled()) {
                add(new Hint(agent.disabledReason()));
            }
        } else {
            add(new Hint("The agent is not available on this server: it has no OpenAI API key "
                    + "(OPENAI_API_KEY)."));
        }
        add(new PageFooter(WebSpeechView.class));
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        // Chrome, Edge, Safari and Firefox (160+) recognize speech. For a browser that does not,
        // the add-on can record and let the server transcribe; this demo keeps to the browser.
        SpeechRecognition.whenSupportKnown(attachEvent.getUI(), support -> {
            if (support == SpeechSupport.UNSUPPORTED) {
                status.setText("This browser has no speech recognition. "
                        + "Chrome, Edge, Safari and Firefox 160 or newer do.");
            }
        });
    }

    private void applyEngine(RecognitionEngine engine) {
        for (DictationButton button : List.of(dictateProblem, dictateSite)) {
            SpeechRecognition r = button.getRecognition();
            r.setOptions(r.getOptions().toBuilder().engine(engine).build());
        }
        commands.setEngine(engine);
    }

    /** The microphones in the fields, reading back, and the settings. */
    static class MoreWays extends UnorderedList {
        MoreWays() {
            getStyle().setMargin("0").setPaddingLeft("1.5em");
            add(item("The microphone in Site address:",
                    "hold it, say an address, let go. It replaces the value; Escape puts the old "
                            + "one back. F8 does the same in any text field."));
            add(item("The microphone in Problem description:",
                    "tap to start, talk as long as you like, tap again to stop. The text is added "
                            + "to the end."));
            add(item("Read aloud:", "the browser speaks the work order with the voices your "
                    + "operating system already has."));
            add(item("Settings:", "the language of the microphones, the voice, and whether "
                    + "recognition can stay on this device."));
            add(item("The AI agent at the bottom of the page:", "say or type a whole job in your "
                    + "own words, no exact phrases needed, and the agent fills in the form."));
        }

        private static ListItem item(String what, String how) {
            Span label = new Span(what);
            label.getStyle().setFontWeight(600);
            return new ListItem(label, new Span(" " + how));
        }
    }

    /**
     * draiv's goal bar with the add-on's microphone in its prompt field. A tap listens until the
     * next tap, a longer press is push-to-talk; a pause mid-sentence changes nothing. The request
     * runs when the dictation ends, or on Enter or the button, which finish it first.
     */
    static class SpokenGoalBar extends AiGoalBar {

        private static final String GOAL = """
                Fill in the work order form on screen from this spoken description: "%s". \
                Set only the fields it gives a value for. Do not save the order: the user \
                checks it and saves it.""";

        private static final String DICTATED_NOTE = " (The description was dictated through speech "
                + "recognition, so a word or a name may be misheard: interpret it leniently and match "
                + "names approximately.)";

        private final DictationButton mic = new DictationButton(getPromptField()) {{
            setAppend(false);
            setIconOnly(true);
            setTexts("Say it: tap to listen until tapped again, hold to talk", "Listening, tap to finish");
            addThemeVariants(ButtonVariant.TERTIARY, ButtonVariant.SMALL);
            setActiveVariants();
        }};
        private boolean running;
        /** What the last dictation produced, to tell the agent the text came from speech. */
        private String dictated;

        SpokenGoalBar(UiAssistant assistant) {
            super(assistant, "Fill in", GOAL);
            setPlaceholder("Say or type what the work order is about");
            setClearPromptOnSuccess(false);
            // draiv marks every field the agent changed (a tint and a ✦ after the label) until
            // the user edits it; the default is a one-shot glow.
            setChangeIndication(IndicationStyle.STICKY);
            getPromptField().setSuffixComponent(mic);
            // Fill in while still listening: the add-on finishes the session first, so the
            // server has the text; Enter in the field does the same by itself.
            mic.getRecognition().finishBefore(button());
            SpeechEventLog.report("Agent request", mic.getRecognition());
            // The prompt already has its final value when the end listener runs.
            mic.getRecognition().addEndListener(text -> {
                dictated = text == null || text.isBlank() ? null : getPromptField().getValue();
                if (!running && !getPromptField().getValue().isBlank()) {
                    button().click();
                }
            });
        }

        /** A dictated request carries a note for the agent; an edited one does not. */
        @Override
        protected String resolveGoal() {
            String goal = super.resolveGoal();
            if (dictated != null && dictated.equals(getPromptField().getValue())) {
                goal += DICTATED_NOTE;
            }
            org.slf4j.LoggerFactory.getLogger("speech.goal").info("goal: {}", goal);
            return goal;
        }

        void setLang(java.util.Locale lang) {
            mic.setLang(lang);
        }

        @Override
        protected void onBusyChanged(boolean busy) {
            super.onBusyChanged(busy);
            running = busy;
        }
    }
}
