package view;

import java.awt.Component;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;

/**
 * Asks the user for a list name. The board uses a dialog; tests can answer straight away.
 */
@FunctionalInterface
public interface ListNamePrompt {
    /**
     * Asks for a list name.
     *
     * @param question what to ask, for example "Rename list"
     * @param current the name to start with
     * @param choices list names the user can pick instead of typing one
     * @return the name the user gave, or null if they cancelled
     */
    String ask(String question, String current, List<String> choices);

    /**
     * A prompt that shows a small dialog with a box you can type in or pick an existing list from.
     *
     * @param parent the component the dialog is centred on
     * @return the dialog prompt
     */
    static ListNamePrompt dialog(Component parent) {
        return (question, current, choices) -> {
            final JComboBox<String> box = new JComboBox<>(choices.toArray(new String[0]));
            box.setEditable(true);
            box.setSelectedItem(current);
            final JPanel panel = new JPanel(new BorderLayout(0, 6));
            panel.add(new JLabel("Pick a list or type a new name:"), BorderLayout.NORTH);
            panel.add(box, BorderLayout.CENTER);
            final int answer = JOptionPane.showConfirmDialog(parent, panel, question,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) {
                return null;
            }
            final Object chosen = box.getEditor().getItem();
            return chosen == null ? null : chosen.toString().trim();
        };
    }
}
