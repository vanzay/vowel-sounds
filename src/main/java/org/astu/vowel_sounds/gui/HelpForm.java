package org.astu.vowel_sounds.gui;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

import static org.astu.util.ResourceUtils.getResource;

/**
 * Help window
 *
 * @author ivan
 */
public class HelpForm extends JDialog {

    private static final Logger log = LoggerFactory.getLogger(HelpForm.class);

    private final JEditorPane htmlPane = new JEditorPane();
    private final JScrollPane scrollPane = new JScrollPane(htmlPane);

    public HelpForm(Frame owner, String title) {
        super(owner, title, true);
        initComponents();
    }

    public HelpForm() {
        this(null, "Помощь");
    }

    private void initComponents() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setSize((int) (screenSize.getWidth() * 0.65), (int) (screenSize.getHeight() * 0.65));

        try {
            htmlPane.setPage(getResource("/help/index.html"));
        } catch (IOException ex) {
            log.error("Error initializing help form", ex);

            htmlPane.setContentType("text/html");
            htmlPane.setText("<html>Page not found</html>");
        }

        htmlPane.setEditable(false);
        getContentPane().add(scrollPane);
    }
}
