package org.astu.vowel_sounds.gui;

import javax.swing.*;
import java.awt.*;

import static org.astu.util.ResourceUtils.getIcon;

/**
 * About window
 *
 * @author ivan
 */
public class AboutForm extends JDialog {

    private final JPanel panel = new JPanel();
    private final JLabel imageLabel = new JLabel();
    private final JLabel titleLabel = new JLabel();
    private final JLabel developerLabel = new JLabel();
    private final JLabel fioLabel = new JLabel();
    private final JLabel workPlaceLabel = new JLabel();
    private final JLabel descriptionLabel = new JLabel();

    public AboutForm(Frame owner, String title) {
        super(owner, title, true);
        initComponents();
    }

    public AboutForm() {
        this(null, "О программе");
    }

    private void initComponents() {
        setSize(520, 220);
        setResizable(false);

        imageLabel.setIcon(getIcon("/icons/about_logo.gif"));
        imageLabel.setBounds(20, 20, imageLabel.getIcon().getIconWidth(), imageLabel.getIcon().getIconHeight());

        titleLabel.setFont(new Font("Dialog", Font.BOLD, 16));
        titleLabel.setText("<html>Сегментация и распознавание гласных звуков<br/>в системе голосовой аутентификации</html>");
        titleLabel.setBounds(100, 20, 400, 42);

        developerLabel.setFont(new Font("Dialog", Font.PLAIN, 12));
        developerLabel.setText("Разработчик:");
        developerLabel.setBounds(100, 84, 80, 15);

        fioLabel.setFont(new Font("Dialog", Font.PLAIN, 16));
        fioLabel.setText("Зайцев Иван Николаевич");
        fioLabel.setBounds(190, 80, 200, 21);

        workPlaceLabel.setFont(new Font("Dialog", Font.PLAIN, 14));
        workPlaceLabel.setText("АлтГТУ, ФИПИ, ПОВТ-12");
        workPlaceLabel.setBounds(190, 110, 200, 21);

        descriptionLabel.setFont(new Font("Dialog", Font.PLAIN, 12));
        descriptionLabel.setText("2006");
        descriptionLabel.setBounds(190, 140, 50, 15);

        panel.setLayout(null);
        panel.setBackground(Color.white);
        panel.add(imageLabel);
        panel.add(titleLabel);
        panel.add(developerLabel);
        panel.add(fioLabel);
        panel.add(workPlaceLabel);
        panel.add(descriptionLabel);

        getContentPane().add(panel);
    }
}
