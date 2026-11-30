package com.example.speechdemo;

import java.util.List;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.OrderedList;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.dom.Style;

/**
 * The first thing to try on the Web Speech page, in your face: how to hold the button, a sentence
 * that works, and every phrase the commands understand. The commands are plain code, so a
 * visitor who improvises gets nothing; this card is there so nobody concludes it does not work.
 */
class VoiceCommandCard extends Div {

    VoiceCommandCard(VoiceCommandBar commands) {
        setWidthFull();
        getStyle().setBorder("2px solid var(--aura-accent-border-color, var(--aura-accent-color, #4F39F6))")
                .setBorderRadius("var(--vaadin-radius-l, 12px)")
                .setBackground("var(--aura-accent-surface, rgba(79, 57, 246, 0.06))")
                .setPadding("var(--vaadin-gap-l, 1.25rem)")
                .setBoxSizing(Style.BoxSizing.BORDER_BOX);

        add(new H3("Try this first: command the form by voice") {{
            getStyle().setMarginTop("0");
        }});
        add(new Steps());
        add(commands);
        add(new Paragraph("Use these exact words. There is no AI here: a few lines of plain code "
                + "match the recognized text, so other phrasings do nothing. Several commands can "
                + "go in one breath, joined with \"and\".") {{
            getStyle().setFontWeight(600);
        }});
        add(new Phrases());
        add(new Hint("With F8, click outside the fields first: when a field has focus, the words "
                + "go into that field instead. The button takes care of that by itself."));
    }

    static class Steps extends OrderedList {
        Steps() {
            getStyle().setPaddingLeft("1.5em").setFontSize("1.1em");
            add(new ListItem(new Strong("Press and hold"), new Span(" the button below (or the F8 "
                    + "key). Keep holding while you talk.")));
            add(new ListItem(new Span("Say: "), new Phrase("customer Borealis and priority urgent")));
            add(new ListItem(new Strong("Let go."), new Span(" The form changes, and a note at the "
                    + "bottom of the screen tells what was heard.")));
        }
    }

    /**
     * A command to say, and other words that can replace its last word. The card shows these, and
     * a test checks that each of them works.
     */
    record Command(String example, List<String> alternatives) {

        /** The example and the example with each alternative as its last word. */
        List<String> sentences() {
            String start = example.substring(0, example.lastIndexOf(' ') + 1);
            return java.util.stream.Stream.concat(java.util.stream.Stream.of(example),
                    alternatives.stream().map(word -> start + word)).toList();
        }
    }

    static final List<Command> COMMANDS = List.of(
            new Command("customer Borealis", List.of("Acme", "Cityline", "Duo", "Eastport")),
            new Command("priority urgent", List.of("low", "normal", "high")),
            new Command("book it for Friday", List.of("today", "tomorrow", "Monday")),
            new Command("parts two fuses", List.of()),
            new Command("mark done", List.of()),
            new Command("save", List.of()));

    /** Every command, with the words that can replace its last one. */
    static class Phrases extends UnorderedList {
        Phrases() {
            getStyle().setPaddingLeft("1.5em").setMargin("0");
            for (Command command : COMMANDS) {
                ListItem item = new ListItem(new Phrase(command.example()));
                if (!command.alternatives().isEmpty()) {
                    item.add(new Span(" (or " + String.join(", ", command.alternatives()) + ")"));
                }
                add(item);
            }
        }
    }

    /** Words to say, set apart like code. */
    static class Phrase extends Span {
        Phrase(String words) {
            super("“" + words + "”");
            getStyle().setFontWeight(600).setColor("var(--aura-accent-color, #4F39F6)");
        }
    }

    static class Strong extends Span {
        Strong(String text) {
            super(text);
            getStyle().setFontWeight(700);
        }
    }
}
