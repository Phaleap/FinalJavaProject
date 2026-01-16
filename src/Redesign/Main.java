package Redesign;

import javax.swing.*;
import java.awt.*;

public class Main extends JFrame {
    public Main(){
        //Frame
        setSize(420,600);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        //Main Panel
        JPanel panel = new JPanel();
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(30,30,30,30));
        //Card Panel


        setVisible(true);
    }
    public static void main(String[] args) {
        new Main();
    }
}
