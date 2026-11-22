/*
 *  Copyright (C) 2010-2026 JPEXS
 * 
 *  This program is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 * 
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 * 
 *  You should have received a copy of the GNU General Public License
 *  along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.jpexs.decompiler.flash.gui;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Options for the Re-order depths operation.
 *
 * @author JPEXS
 */
public class ReorderDepthsDialog extends AppDialog {

    private int result = ERROR_OPTION;

    private final JTextField startingDepthTextField;

    private final JTextField objectDepthIncreaseTextField;

    private final JTextField layerDepthIncreaseTextField;

    public ReorderDepthsDialog(Window owner) {
        super(owner);
        setTitle(translate("dialog.title"));

        Container cnt = getContentPane();

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 2, 2, 2);

        JLabel startingDepthLabel = new JLabel(translate("startingDepth"));
        c.gridx = 0;
        c.gridy = 0;
        c.anchor = GridBagConstraints.LINE_END;
        centerPanel.add(startingDepthLabel, c);

        startingDepthTextField = new JTextField("1", 10);
        startingDepthLabel.setLabelFor(startingDepthTextField);
        c.gridx = 1;
        c.anchor = GridBagConstraints.LINE_START;
        centerPanel.add(startingDepthTextField, c);

        JLabel objectDepthIncreaseLabel = new JLabel(translate("objectDepthIncrease"));
        c.gridx = 0;
        c.gridy++;
        c.anchor = GridBagConstraints.LINE_END;
        centerPanel.add(objectDepthIncreaseLabel, c);

        objectDepthIncreaseTextField = new JTextField("3", 10);
        objectDepthIncreaseLabel.setLabelFor(objectDepthIncreaseTextField);
        c.gridx = 1;
        c.anchor = GridBagConstraints.LINE_START;
        centerPanel.add(objectDepthIncreaseTextField, c);

        JLabel layerDepthIncreaseLabel = new JLabel(translate("layerDepthIncrease"));
        c.gridx = 0;
        c.gridy++;
        c.anchor = GridBagConstraints.LINE_END;
        centerPanel.add(layerDepthIncreaseLabel, c);

        layerDepthIncreaseTextField = new JTextField("500", 10);
        layerDepthIncreaseLabel.setLabelFor(layerDepthIncreaseTextField);
        c.gridx = 1;
        c.anchor = GridBagConstraints.LINE_START;
        centerPanel.add(layerDepthIncreaseTextField, c);

        cnt.add(centerPanel, BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel(new FlowLayout());
        JButton okButton = new JButton(translate("button.ok"));
        okButton.addActionListener(this::okButtonActionPerformed);

        JButton cancelButton = new JButton(translate("button.cancel"));
        cancelButton.addActionListener(this::cancelButtonActionPerformed);

        buttonsPanel.add(okButton);
        buttonsPanel.add(cancelButton);

        cnt.add(buttonsPanel, BorderLayout.SOUTH);
        pack();
        View.setWindowIcon(this);
        View.centerScreen(this);
        getRootPane().setDefaultButton(okButton);
        setModal(true);
    }

    @Override
    public void setVisible(boolean b) {
        if (b) {
            result = ERROR_OPTION;
        }
        super.setVisible(b);
    }

    public int getStartingDepth() {
        return Integer.parseInt(startingDepthTextField.getText().trim());
    }

    public int getObjectDepthIncrease() {
        return Integer.parseInt(objectDepthIncreaseTextField.getText().trim());
    }

    public int getLayerDepthIncrease() {
        return Integer.parseInt(layerDepthIncreaseTextField.getText().trim());
    }

    public int showDialog() {
        setVisible(true);
        return result;
    }

    private void okButtonActionPerformed(ActionEvent evt) {
        int startingDepth;
        int objectDepthIncrease;
        int layerDepthIncrease;
        try {
            startingDepth = Integer.parseInt(startingDepthTextField.getText().trim());
            objectDepthIncrease = Integer.parseInt(objectDepthIncreaseTextField.getText().trim());
            layerDepthIncrease = Integer.parseInt(layerDepthIncreaseTextField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, translate("error.invalid"), translate("dialog.title"), JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (startingDepth < 0 || objectDepthIncrease < 1 || layerDepthIncrease < 0) {
            JOptionPane.showMessageDialog(this, translate("error.invalid"), translate("dialog.title"), JOptionPane.ERROR_MESSAGE);
            return;
        }
        result = OK_OPTION;
        setVisible(false);
    }

    private void cancelButtonActionPerformed(ActionEvent evt) {
        result = CANCEL_OPTION;
        setVisible(false);
    }
}
