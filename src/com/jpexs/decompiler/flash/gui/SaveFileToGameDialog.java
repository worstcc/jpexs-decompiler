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

import com.jpexs.decompiler.flash.configuration.Configuration;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Options for saving a SWF to the Castle Crashers game with castle-tools
 * scripts.
 *
 * @author JPEXS
 */
public class SaveFileToGameDialog extends AppDialog {

    private int result = ERROR_OPTION;

    private final JCheckBox skipStructureCheckBox;

    private final ConfigurationDirectorySelection scriptsPathSelection;

    public SaveFileToGameDialog(Window owner) {
        super(owner);
        setTitle(translate("dialog.title"));

        Container cnt = getContentPane();

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));

        skipStructureCheckBox = new JCheckBox(translate("skipStructure"), false);
        skipStructureCheckBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerPanel.add(skipStructureCheckBox);

        JPanel scriptsPathPanel = new JPanel(new BorderLayout(4, 0));
        scriptsPathPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel scriptsPathLabel = new JLabel(translate("scriptsPath"));
        scriptsPathPanel.add(scriptsPathLabel, BorderLayout.WEST);
        scriptsPathSelection = new ConfigurationDirectorySelection(Configuration.worstccLastSyncScriptsPath,
                Configuration.worstccLastSyncScriptsPath.get(), translate("scriptsPath.description"));
        scriptsPathLabel.setLabelFor(scriptsPathSelection.getTextField());
        scriptsPathPanel.add(scriptsPathSelection, BorderLayout.CENTER);
        centerPanel.add(scriptsPathPanel);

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

    public boolean isSkipStructure() {
        return skipStructureCheckBox.isSelected();
    }

    public String getScriptsPath() {
        return scriptsPathSelection.getValue().trim();
    }

    public int showDialog() {
        setVisible(true);
        return result;
    }

    private void okButtonActionPerformed(ActionEvent evt) {
        if (getScriptsPath().isEmpty()) {
            ViewMessages.showMessageDialog(this, translate("scriptsPath.required"), AppStrings.translate("error"), JOptionPane.ERROR_MESSAGE);
            scriptsPathSelection.getTextField().requestFocusInWindow();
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
