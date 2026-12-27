import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.io.File;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.util.stream.Stream;
import service.Converter;

public class DesktopApp {
    private final JFrame frame = new JFrame("NCM 音乐转换");
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"文件名称", "状态", "来源路径"}, 0) {
        public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JLabel folderLabel = new JLabel();
    private final JLabel status = new JLabel("等待添加文件");
    private final JProgressBar progress = new JProgressBar();
    private final JButton add = new JButton("添加文件");
    private final JButton clear = new JButton("清空列表");
    private final JButton convert = new JButton("开始转换");
    private final JButton folder = new JButton("选择目录");
    private File output;
    private boolean busy;
    private final Set<String> paths = new HashSet<>();

    private DesktopApp() {
        UIManager.put("Button.arc", 12);
        Color bg = new Color(244, 247, 251), ink = new Color(30, 46, 68);
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(bg);
        root.setBorder(new EmptyBorder(24, 26, 20, 26));
        JPanel header = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setPaint(new GradientPaint(0, 0, new Color(39, 83, 190), getWidth(), getHeight(), new Color(129, 66, 199)));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                g.setColor(new Color(255, 255, 255, 28));
                for (int i = 0; i < 9; i++) {
                    int x = getWidth() - 205 + i * 15;
                    g.fillRoundRect(x, getHeight() / 2 - (i % 4 + 1) * 5, 6, (i % 4 + 1) * 10, 6, 6);
                }
                g.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(17, 20, 17, 20));
        JLabel title = new JLabel("NCM 音乐转换");
        title.setFont(new Font("Microsoft YaHei UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        JPanel dest = new JPanel(new BorderLayout(12, 0));
        dest.setBackground(Color.WHITE);
        dest.setBorder(new EmptyBorder(12, 14, 12, 14));
        JPanel destText = new JPanel(new BorderLayout(0, 4));
        destText.setOpaque(false);
        destText.add(new JLabel("输出目录"), BorderLayout.NORTH);
        folderLabel.setForeground(new Color(70, 92, 120));
        destText.add(folderLabel, BorderLayout.CENTER);
        dest.add(destText, BorderLayout.CENTER); dest.add(folder, BorderLayout.EAST);
        center.add(dest, BorderLayout.NORTH);
        table.setRowHeight(34);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(231, 236, 242));
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                if (!selected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(244, 247, 255));
                    String s = String.valueOf(value);
                    c.setForeground(col == 1 && s.equals("已完成") ? new Color(22, 139, 100)
                        : col == 1 && s.equals("转换失败") ? new Color(190, 61, 78) : ink);
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(0).setPreferredWidth(220);
        table.getColumnModel().getColumn(1).setPreferredWidth(85);
        table.getColumnModel().getColumn(2).setPreferredWidth(380);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(218, 226, 236)));
        center.add(scroll, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setOpaque(false);
        JPanel info = new JPanel(new BorderLayout(12, 0));
        info.setOpaque(false);
        info.add(status, BorderLayout.CENTER);
        progress.setPreferredSize(new Dimension(180, 16));
        info.add(progress, BorderLayout.EAST);
        bottom.add(info, BorderLayout.NORTH);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        convert.setBackground(new Color(39, 99, 210));
        convert.setForeground(Color.WHITE);
        actions.add(add); actions.add(clear); actions.add(convert);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JLabel author = new JLabel("作者：lin");
        author.setForeground(new Color(105, 83, 155));
        author.setFont(new Font("Microsoft YaHei UI", Font.PLAIN, 12));
        footer.add(author, BorderLayout.WEST);
        footer.add(actions, BorderLayout.EAST);
        bottom.add(footer, BorderLayout.SOUTH);
        root.add(bottom, BorderLayout.SOUTH);
        frame.setContentPane(root);
        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (!busy) frame.dispose();
                else JOptionPane.showMessageDialog(frame, "转换进行中，请等待完成。");
            }
        });
        folder.addActionListener(e -> chooseFolder());
        add.addActionListener(e -> chooseFiles());
        clear.addActionListener(e -> { model.setRowCount(0); paths.clear(); progress.setValue(0); status.setText("等待添加文件"); });
        convert.addActionListener(e -> start());
        table.setTransferHandler(new TransferHandler() {
            public boolean canImport(TransferSupport s) { return !busy && s.isDataFlavorSupported(DataFlavor.javaFileListFlavor); }
            public boolean importData(TransferSupport s) {
                if (!canImport(s)) return false;
                try {
                    for (Object f : (List<?>)s.getTransferable().getTransferData(DataFlavor.javaFileListFlavor))
                        if (f instanceof File) addFile((File)f);
                    return true;
                } catch (Exception ex) { return false; }
            }
        });
        frame.setSize(820, 540);
        frame.setMinimumSize(new Dimension(650, 420));
        frame.setLocationRelativeTo(null);
    }
    private boolean chooseFolder() {
        JFileChooser chooser = new JFileChooser(output);
        chooser.setDialogTitle("选择本次运行的输出目录");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (chooser.showOpenDialog(frame) != JFileChooser.APPROVE_OPTION) return false;
        output = chooser.getSelectedFile();
        folderLabel.setText(output.getAbsolutePath());
        folderLabel.setToolTipText(output.getAbsolutePath());
        return true;
    }
    private void chooseFiles() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("添加 NCM 文件");
        chooser.setMultiSelectionEnabled(true);
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("NCM 音乐 (*.ncm)", "ncm"));
        if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION)
            for (File f : chooser.getSelectedFiles()) addFile(f);
    }
    private void addFile(File f) {
        if (!f.isFile() || !f.getName().toLowerCase(Locale.ROOT).endsWith(".ncm")) return;
        String path = f.getAbsolutePath();
        if (paths.add(path.toLowerCase(Locale.ROOT))) model.addRow(new Object[]{f.getName(), "待转换", path});
        status.setText("列表共 " + model.getRowCount() + " 个文件");
    }
    private void setBusy(boolean value) {
        busy = value;
        add.setEnabled(!value); clear.setEnabled(!value); folder.setEnabled(!value); convert.setEnabled(!value);
    }
    private void start() {
        if (busy || model.getRowCount() == 0) {
            if (!busy) JOptionPane.showMessageDialog(frame, "请先添加 NCM 文件。");
            return;
        }
        if (output == null && !chooseFolder()) return;
        final File dest = output;
        final int count = model.getRowCount();
        final String[] inputs = new String[count];
        for (int i = 0; i < count; i++) inputs[i] = (String)model.getValueAt(i, 2);
        setBusy(true); progress.setMaximum(count); progress.setValue(0);
        new SwingWorker<Integer, Object[]>() {
            protected Integer doInBackground() {
                int success = 0;
                for (int i = 0; i < count; i++) {
                    publish(new Object[]{i, "转换中", i});
                    Path temp = null;
                    String result = "转换失败";
                    try {
                        temp = Files.createTempDirectory(dest.toPath(), ".ncm-");
                        boolean ok = new Converter().ncm2Mp3(inputs[i], temp.toString());
                        List<Path> files = new ArrayList<>();
                        try (Stream<Path> stream = Files.list(temp)) { stream.filter(Files::isRegularFile).forEach(files::add); }
                        if (ok && files.size() == 1) {
                            Path target = dest.toPath().resolve(files.get(0).getFileName());
                            if (Files.exists(target)) result = "已跳过（同名）";
                            else { Files.move(files.get(0), target); result = "已完成"; success++; }
                        }
                    } catch (Exception ex) { result = "转换失败"; }
                    finally {
                        if (temp != null) {
                            try (Stream<Path> stream = Files.list(temp)) {
                                for (Path p : (Iterable<Path>)stream::iterator) Files.deleteIfExists(p);
                            } catch (Exception ignored) {}
                            try { Files.deleteIfExists(temp); } catch (Exception ignored) {}
                        }
                    }
                    publish(new Object[]{i, result, i + 1});
                }
                return success;
            }
            protected void process(List<Object[]> chunks) {
                for (Object[] row : chunks) {
                    model.setValueAt(row[1], (Integer)row[0], 1);
                    progress.setValue((Integer)row[2]);
                }
            }
            protected void done() {
                setBusy(false);
                try { status.setText("处理完成，成功 " + get() + " / " + count + " 个文件"); }
                catch (Exception ex) { status.setText("处理未完成"); }
            }
        }.execute();
    }
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf"); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> {
            DesktopApp app = new DesktopApp();
            if (app.chooseFolder()) app.frame.setVisible(true);
            else app.frame.dispose();
        });
    }
}
