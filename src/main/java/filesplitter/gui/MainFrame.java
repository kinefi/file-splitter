/*
 * DosyaParcalayici (FileSplitter)
 *
 * Copyright (C) 2006-2026 T. E. KALAYCI
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package filesplitter.gui;

import filesplitter.utility.FileSplitterUtilities;
import filesplitter.utility.Messages;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.dnd.*;
import java.io.File;
import java.util.List;
import java.util.Locale;

public class MainFrame extends JFrame {
    private static final long serialVersionUID = 2L;

    private JButton btnSelectFile;
    private JTextField txtFileName;
    private JLabel lblFileSize;
    private JButton btnSplit;
    private JButton btnJoin;
    private JTextArea txtNotification;
    private JTextField txtSize;
    private JComboBox<String> cmbSizeType;
    private JProgressBar progressBar;
    private final FileSplitterUtilities fileSplitter;

    public MainFrame() {
        this(detectDefaultLanguage());
    }

    public MainFrame(String language) {
        super();
        Messages.initialize(language);
        this.fileSplitter = new FileSplitterUtilities(this);
        initializeFrame();
    }

    private static String detectDefaultLanguage() {
        return "tr".equalsIgnoreCase(Locale.getDefault().getLanguage()) ? Messages.TR : Messages.EN;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fallback to default Swing Look and Feel
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }

    private void initializeFrame() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(520, 380));
        setSize(560, 420);
        setLocationByPlatform(true);
        rebuildUI();
        enableDragAndDrop();
    }

    private void rebuildUI() {
        File previouslySelected = fileSplitter.getSelectedFile();
        String existingLogs = (txtNotification != null) ? txtNotification.getText() : "";
        String existingSize = (txtSize != null) ? txtSize.getText() : "100";
        int existingUnitIdx = (cmbSizeType != null) ? cmbSizeType.getSelectedIndex() : 2;

        setTitle(Messages.getString(Messages.MAIN_FRAME_TITLE));
        setJMenuBar(generateMenuBar());
        setContentPane(buildMainPanel());

        txtSize.setText(existingSize);
        cmbSizeType.setSelectedIndex(existingUnitIdx);
        txtNotification.setText(existingLogs);

        if (previouslySelected != null) {
            setSelectedFile(previouslySelected);
        } else {
            lblFileSize.setText(Messages.getFormattedString(Messages.SIZE_INFO, "-"));
            if (existingLogs.isEmpty()) {
                notify(Messages.getString(Messages.DRAG_DROP_HINT));
            }
        }

        revalidate();
        repaint();
    }

    private void changeLanguage(String language) {
        Messages.initialize(language);
        rebuildUI();
    }

    private JPanel buildMainPanel() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Top Control Panel (GridBagLayout for responsive resizing)
        JPanel topPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: File path + Select button
        txtFileName = new JTextField();
        txtFileName.setEditable(false);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        topPanel.add(txtFileName, gbc);

        btnSelectFile = new JButton(Messages.getString(Messages.SELECT_FILE));
        btnSelectFile.setToolTipText(Messages.getString(Messages.SELECT_FILE_TOOLTIP));
        btnSelectFile.setMnemonic('s');
        btnSelectFile.addActionListener(e -> fileSplitter.selectFile());
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.0;
        topPanel.add(btnSelectFile, gbc);

        // Row 1: File size label
        lblFileSize = new JLabel(Messages.getFormattedString(Messages.SIZE_INFO, "-"));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 3;
        gbc.weightx = 1.0;
        topPanel.add(lblFileSize, gbc);

        // Row 2: Chunk size label + input + unit combo
        JLabel lblChunkSize = new JLabel(Messages.getString(Messages.SIZE_TAG));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.weightx = 0.0;
        topPanel.add(lblChunkSize, gbc);

        txtSize = new JTextField("100");
        txtSize.setHorizontalAlignment(SwingConstants.RIGHT);
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 1.0;
        topPanel.add(txtSize, gbc);

        cmbSizeType = new JComboBox<>(FileSplitterUtilities.SIZE_UNITS);
        cmbSizeType.setSelectedIndex(2); // MB default
        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.weightx = 0.0;
        topPanel.add(cmbSizeType, gbc);

        // Row 3: Split and Join action buttons
        JPanel actionPanel = new JPanel(new GridLayout(1, 2, 10, 0));

        btnSplit = new JButton(Messages.getString(Messages.SPLIT));
        btnSplit.setToolTipText(Messages.getString(Messages.SPLIT_TOOLTIP));
        btnSplit.setMnemonic('p');
        btnSplit.addActionListener(e ->
                fileSplitter.splitAsync(txtSize.getText(), (String) cmbSizeType.getSelectedItem()));

        btnJoin = new JButton(Messages.getString(Messages.JOIN));
        btnJoin.setToolTipText(Messages.getString(Messages.JOIN_TOOLTIP));
        btnJoin.setMnemonic('i');
        btnJoin.addActionListener(e -> fileSplitter.joinAsync());

        actionPanel.add(btnSplit);
        actionPanel.add(btnJoin);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 3;
        gbc.weightx = 1.0;
        topPanel.add(actionPanel, gbc);

        root.add(topPanel, BorderLayout.NORTH);

        // Center Log Area
        txtNotification = new JTextArea();
        txtNotification.setEditable(false);
        txtNotification.setLineWrap(true);
        txtNotification.setWrapStyleWord(true);
        txtNotification.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(txtNotification);
        root.add(scrollPane, BorderLayout.CENTER);

        // Bottom Progress Bar
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setValue(0);
        root.add(progressBar, BorderLayout.SOUTH);

        return root;
    }

    private void enableDragAndDrop() {
        new DropTarget(this, new DropTargetAdapter() {
            @Override
            @SuppressWarnings("unchecked")
            public void drop(DropTargetDropEvent dtde) {
                try {
                    dtde.acceptDrop(DnDConstants.ACTION_COPY);
                    Object transferData = dtde.getTransferable().getTransferData(DataFlavor.javaFileListFlavor);
                    if (transferData instanceof List) {
                        List<File> files = (List<File>) transferData;
                        if (!files.isEmpty() && files.get(0).isFile()) {
                            fileSplitter.setSelectedFile(files.get(0));
                        }
                    }
                    dtde.dropComplete(true);
                } catch (Exception ex) {
                    dtde.dropComplete(false);
                }
            }
        });
    }

    private void reset() {
        fileSplitter.clearSelection();
        txtSize.setText("100");
        cmbSizeType.setSelectedIndex(2);
        txtFileName.setText("");
        txtNotification.setText("");
        lblFileSize.setText(Messages.getFormattedString(Messages.SIZE_INFO, "-"));
        progressBar.setValue(0);
        notify(Messages.getString(Messages.DRAG_DROP_HINT));
        btnSelectFile.requestFocusInWindow();
    }

    public void notify(String message) {
        SwingUtilities.invokeLater(() -> {
            txtNotification.append(message + System.lineSeparator());
            txtNotification.setCaretPosition(txtNotification.getDocument().getLength());
        });
    }

    public void setProgress(int value) {
        SwingUtilities.invokeLater(() -> progressBar.setValue(value));
    }

    public void setSelectedFile(File selectedFile) {
        txtFileName.setText(selectedFile.getAbsolutePath());
        lblFileSize.setText(Messages.getFormattedString(
                Messages.SIZE_INFO,
                FileSplitterUtilities.formatHumanReadableSize(selectedFile.length())));
    }

    public void operationStarted(String operationName) {
        notify(operationName + " " + Messages.getString(Messages.STARTED));
        setControlsEnabled(false);
        setProgress(0);
    }

    public void operationFinished(String operationName) {
        notify(operationName + " " + Messages.getString(Messages.COMPLETE));
        setControlsEnabled(true);
    }

    private void setControlsEnabled(boolean enabled) {
        btnSelectFile.setEnabled(enabled);
        btnSplit.setEnabled(enabled);
        btnJoin.setEnabled(enabled);
        txtSize.setEnabled(enabled);
        cmbSizeType.setEnabled(enabled);
    }

    private JMenuBar generateMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.add(generateFileMenu());
        menuBar.add(generateLanguageMenu());
        return menuBar;
    }

    private JMenu generateLanguageMenu() {
        JMenu mnLanguage = new JMenu(Messages.getString(Messages.LANGUAGE));
        ButtonGroup btnGrp = new ButtonGroup();

        JRadioButtonMenuItem trItem = new JRadioButtonMenuItem(Messages.getString(Messages.TURKISH));
        trItem.setSelected(Messages.TR.equals(Messages.getLanguage()));
        trItem.addActionListener(e -> changeLanguage(Messages.TR));
        btnGrp.add(trItem);
        mnLanguage.add(trItem);

        JRadioButtonMenuItem enItem = new JRadioButtonMenuItem(Messages.getString(Messages.ENGLISH));
        enItem.setSelected(Messages.EN.equals(Messages.getLanguage()));
        enItem.addActionListener(e -> changeLanguage(Messages.EN));
        btnGrp.add(enItem);
        mnLanguage.add(enItem);

        return mnLanguage;
    }

    private JMenu generateFileMenu() {
        JMenu mnFile = new JMenu(Messages.getString(Messages.FILE));

        JMenuItem aboutItem = new JMenuItem(Messages.getString(Messages.ABOUT));
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                Messages.getString(Messages.LICENSE),
                Messages.getString(Messages.ABOUT),
                JOptionPane.INFORMATION_MESSAGE));
        mnFile.add(aboutItem);

        JMenuItem clearItem = new JMenuItem(Messages.getString(Messages.CLEAR));
        clearItem.addActionListener(e -> reset());
        mnFile.add(clearItem);

        mnFile.addSeparator();

        JMenuItem exitItem = new JMenuItem(Messages.getString(Messages.EXIT));
        exitItem.addActionListener(e -> System.exit(0));
        mnFile.add(exitItem);

        return mnFile;
    }
}
