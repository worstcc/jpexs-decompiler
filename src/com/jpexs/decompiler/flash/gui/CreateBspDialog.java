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
import com.jpexs.decompiler.flash.worstcc.CastleCrashersGame;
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
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Options for creating a BSP with castle-tools bsp.rb.
 *
 * @author JPEXS
 */
public class CreateBspDialog extends AppDialog {

    private int result = ERROR_OPTION;

    private final JCheckBox saveToGameCheckBox;

    private final JCheckBox autoCheckBox;

    private final JTextField nameTextField;

    private final JCheckBox saveLevelSwfCheckBox;

    private final JCheckBox vanillaCheckBox;

    private final JCheckBox unbalancedCheckBox;

    private final JCheckBox brecCheckBox;

    private final JButton okButton;

    public CreateBspDialog(Window owner) {
        super(owner);
        setTitle(translate("dialog.title"));

        Container cnt = getContentPane();

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));

        JPanel namePanel = new JPanel(new BorderLayout(4, 0));
        namePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel nameLabel = new JLabel(translate("name"));
        namePanel.add(nameLabel, BorderLayout.WEST);
        nameTextField = new JTextField(Configuration.worstccLastBspName.get(), 20);
        nameLabel.setLabelFor(nameTextField);
        namePanel.add(nameTextField, BorderLayout.CENTER);
        centerPanel.add(namePanel);

        saveToGameCheckBox = createCheckBox(translate("saveToGame"), Configuration.worstccLastBspSaveToGame.get());
        centerPanel.add(saveToGameCheckBox);

        saveLevelSwfCheckBox = createCheckBox(translate("saveLevelSwf"), Configuration.worstccLastBspSaveLevelSwf.get());
        centerPanel.add(saveLevelSwfCheckBox);

        autoCheckBox = createCheckBox(translate("auto"), Configuration.worstccLastBspAuto.get());
        centerPanel.add(autoCheckBox);

        vanillaCheckBox = createCheckBox(translate("vanilla"), false);
        centerPanel.add(vanillaCheckBox);

        unbalancedCheckBox = createCheckBox(translate("unbalanced"), false);
        centerPanel.add(unbalancedCheckBox);

        brecCheckBox = createCheckBox(translate("brec"), false);
        centerPanel.add(brecCheckBox);

        cnt.add(centerPanel, BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel(new FlowLayout());
        okButton = new JButton(translate("button.ok"));
        okButton.addActionListener(this::okButtonActionPerformed);
        okButton.setEnabled(false);

        JButton cancelButton = new JButton(translate("button.cancel"));
        cancelButton.addActionListener(this::cancelButtonActionPerformed);

        buttonsPanel.add(okButton);
        buttonsPanel.add(cancelButton);

        cnt.add(buttonsPanel, BorderLayout.SOUTH);
        pack();
        View.centerScreen(this);
        getRootPane().setDefaultButton(okButton);
        setModal(true);

        nameTextField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateOkButton();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateOkButton();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateOkButton();
            }
        });
        updateOkButton();
    }

    private JCheckBox createCheckBox(String text, boolean selected) {
        JCheckBox checkBox = new JCheckBox(text, selected);
        checkBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        return checkBox;
    }

    private void updateOkButton() {
        okButton.setEnabled(!nameTextField.getText().trim().isEmpty());
    }

    @Override
    public void setVisible(boolean b) {
        if (b) {
            result = ERROR_OPTION;
        }
        super.setVisible(b);
    }

    public boolean isSaveToGame() {
        return saveToGameCheckBox.isSelected();
    }

    public boolean isSaveLevelSwf() {
        return saveLevelSwfCheckBox.isSelected();
    }

    public boolean isAuto() {
        return autoCheckBox.isSelected();
    }

    public String getBspName() {
        return nameTextField.getText().trim();
    }

    public boolean isVanilla() {
        return vanillaCheckBox.isSelected();
    }

    public boolean isUnbalanced() {
        return unbalancedCheckBox.isSelected();
    }

    public boolean isBrec() {
        return brecCheckBox.isSelected();
    }

    public int showDialog() {
        setVisible(true);
        return result;
    }

    private void okButtonActionPerformed(ActionEvent evt) {
        String name = getBspName();
        if (name.isEmpty()) {
            return;
        }
        if (!name.matches("[A-Za-z0-9_-]+")) {
            ViewMessages.showMessageDialog(this, translate("name.invalid"), AppStrings.translate("error"), JOptionPane.ERROR_MESSAGE);
            nameTextField.requestFocusInWindow();
            return;
        }
        if (saveToGameCheckBox.isSelected()) {
            String castleCrashersPath = Configuration.worstccCastleCrashersPath.get();
            if (castleCrashersPath == null || castleCrashersPath.trim().isEmpty()) {
                ViewMessages.showMessageDialog(this, translate("castleCrashersPath.notSet"), AppStrings.translate("error"), JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!CastleCrashersGame.isValidPath(castleCrashersPath)) {
                ViewMessages.showMessageDialog(this, translate("castleCrashersPath.invalid"), AppStrings.translate("error"), JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        result = OK_OPTION;
        setVisible(false);
    }

    private void cancelButtonActionPerformed(ActionEvent evt) {
        result = CANCEL_OPTION;
        setVisible(false);
    }
}
