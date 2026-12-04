package com.mycompany.parchisfuncional;

import com.mycompany.parchisfuncional.ui.VentanaInicio;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaInicio().setVisible(true));
    }
}