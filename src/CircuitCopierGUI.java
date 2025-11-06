import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.dnd.DropTargetEvent;
import java.awt.dnd.DropTargetListener;
import java.io.*;
import java.nio.file.*;
import java.util.List;

public class CircuitCopierGUI {

    public static void main(String[] args) {
        // 使用Swing GUI替代控制台
        SwingUtilities.invokeLater(() -> createAndShowGUI());
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("电路复制工具");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        // 创建输入面板
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建拖拽感知的文本框
        JTextField sourceField = createDropTextField("将源文件拖拽到这里");
        JTextField circuitField = new JTextField();
        JTextField targetField = createDropTextField("将目标文件拖拽到这里");

        inputPanel.add(new JLabel("源文件路径:"));
        inputPanel.add(sourceField);
        inputPanel.add(new JLabel("电路名称:"));
        inputPanel.add(circuitField);
        inputPanel.add(new JLabel("目标文件路径:"));
        inputPanel.add(targetField);

        JButton browseSourceBtn = new JButton("浏览...");
        JButton browseTargetBtn = new JButton("浏览...");

        // 将浏览按钮添加到输入面板
        inputPanel.add(browseSourceBtn);
        inputPanel.add(browseTargetBtn);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton executeBtn = new JButton("执行复制");
        JButton exitBtn = new JButton("退出");
        JButton clearBtn = new JButton("清空输出");

        buttonPanel.add(executeBtn);
        buttonPanel.add(clearBtn);
        buttonPanel.add(exitBtn);

        // 创建输出区域
        JTextArea outputArea = new JTextArea(10, 50);
        outputArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(outputArea);

        // 添加组件到主窗口
        frame.add(inputPanel, BorderLayout.NORTH);
        frame.add(buttonPanel, BorderLayout.CENTER);
        frame.add(scrollPane, BorderLayout.SOUTH);

        // 添加事件处理
        executeBtn.addActionListener(e -> {
            // 清理路径中的不可见字符
            String sourcePath = cleanPath(sourceField.getText().trim());
            String circuitName = circuitField.getText().trim();
            String targetPath = cleanPath(targetField.getText().trim());

            // 检查占位符文本
            if (sourcePath.equals("将源文件拖拽到这里") || targetPath.equals("将目标文件拖拽到这里")) {
                JOptionPane.showMessageDialog(frame, "请选择源文件和目标文件", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (sourcePath.isEmpty() || circuitName.isEmpty() || targetPath.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "请填写所有字段", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                copyCircuit(sourcePath, targetPath, circuitName);
                outputArea.append("电路 '" + circuitName + "' 复制成功！\n");
                JOptionPane.showMessageDialog(frame, "电路复制成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                outputArea.append("操作失败: " + ex.getMessage() + "\n");
                JOptionPane.showMessageDialog(frame, "操作失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });

        exitBtn.addActionListener(e -> System.exit(0));

        clearBtn.addActionListener(e -> outputArea.setText(""));

        browseSourceBtn.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Logisim文件", "circ"));
            if (fileChooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                sourceField.setText(fileChooser.getSelectedFile().getAbsolutePath());
                sourceField.setForeground(Color.BLACK);
            }
        });

        browseTargetBtn.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Logisim文件", "circ"));
            if (fileChooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                targetField.setText(fileChooser.getSelectedFile().getAbsolutePath());
                targetField.setForeground(Color.BLACK);
            }
        });

        frame.pack();
        frame.setLocationRelativeTo(null); // 居中显示
        frame.setVisible(true);
    }

    // 创建支持拖拽的文本框
    private static JTextField createDropTextField(String placeholder) {
        JTextField textField = new JTextField();
        textField.setDragEnabled(true);

        // 设置拖拽目标
        new DropTarget(textField, new DropTargetListener() {
            @Override
            public void drop(DropTargetDropEvent dtde) {
                try {
                    dtde.acceptDrop(DnDConstants.ACTION_COPY);
                    java.util.List<java.io.File> files = (java.util.List<java.io.File>)
                            dtde.getTransferable().getTransferData(DataFlavor.javaFileListFlavor);
                    if (files != null && files.size() > 0) {
                        String filePath = files.get(0).getAbsolutePath();
                        if (filePath.toLowerCase().endsWith(".circ")) {
                            textField.setText(filePath);
                            textField.setForeground(Color.BLACK);
                        } else {
                            JOptionPane.showMessageDialog(null, "请选择.circ文件", "错误", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                    dtde.dropComplete(true);
                } catch (Exception ex) {
                    dtde.dropComplete(false);
                    JOptionPane.showMessageDialog(null, "拖拽文件失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                }
            }

            @Override
            public void dragEnter(java.awt.dnd.DropTargetDragEvent dtde) {}

            @Override
            public void dragOver(java.awt.dnd.DropTargetDragEvent dtde) {}

            @Override
            public void dropActionChanged(java.awt.dnd.DropTargetDragEvent dtde) {}

            @Override
            public void dragExit(java.awt.dnd.DropTargetEvent dte) {}
        });

        // 设置占位符文本
        if (!placeholder.isEmpty()) {
            textField.setText(placeholder);
            textField.setForeground(Color.GRAY);

            textField.addFocusListener(new java.awt.event.FocusAdapter() {
                public void focusGained(java.awt.event.FocusEvent evt) {
                    if (textField.getText().equals(placeholder)) {
                        textField.setText("");
                        textField.setForeground(Color.BLACK);
                    }
                }

                public void focusLost(java.awt.event.FocusEvent evt) {
                    if (textField.getText().isEmpty()) {
                        textField.setText(placeholder);
                        textField.setForeground(Color.GRAY);
                    }
                }
            });
        }

        return textField;
    }

    // 清理路径字符串中的不可见字符
    private static String cleanPath(String path) {
        if (path == null || path.isEmpty()) {
            return path;
        }

        // 移除不可见的Unicode控制字符和格式字符
        String cleaned = path.replaceAll("[\\p{C}\\p{Z}]", "");

        // 如果清理后路径为空，返回原始路径
        if (cleaned.isEmpty()) {
            return path;
        }

        return cleaned;
    }

    // 原有的copyCircuit方法保持不变
    public static void copyCircuit(String sourcePath, String targetPath, String circuitName) throws IOException {
        if (!Files.exists(Paths.get(sourcePath))) {
            throw new IOException("源文件不存在: " + sourcePath);
        }

        if (!Files.exists(Paths.get(targetPath))) {
            throw new IOException("目标文件不存在: " + targetPath);
        }

        String sourceContent = readFile(sourcePath);
        String circuitContent = extractCircuit(sourceContent, circuitName);
        if (circuitContent == null) {
            throw new IOException("在源文件中未找到名为 '" + circuitName + "' 的电路");
        }

        String targetContent = readFile(targetPath);
        String newContent = insertCircuit(targetContent, circuitContent);

        writeFile(targetPath, newContent);
    }

    private static String readFile(String filePath) throws IOException {
        return Files.readString(Paths.get(filePath));
    }

    private static void writeFile(String filePath, String content) throws IOException {
        Files.write(Paths.get(filePath), content.getBytes(), StandardOpenOption.TRUNCATE_EXISTING);
    }

    private static String extractCircuit(String content, String circuitName) {
        String startTag = "<circuit name=\"" + circuitName + "\">";
        int startIndex = content.indexOf(startTag);

        if (startIndex == -1) {
            startIndex = content.toLowerCase().indexOf(startTag.toLowerCase());
            if (startIndex == -1) {
                return null;
            }
        }

        int depth = 0;
        int currentIndex = startIndex;
        int endIndex = -1;

        while (currentIndex < content.length()) {
            int circuitStart = content.indexOf("<circuit", currentIndex);
            int circuitEnd = content.indexOf("</circuit>", currentIndex);

            if (circuitStart != -1 && (circuitEnd == -1 || circuitStart < circuitEnd)) {
                depth++;
                currentIndex = circuitStart + 1;
            } else if (circuitEnd != -1) {
                depth--;
                currentIndex = circuitEnd + 1;

                if (depth == 0) {
                    endIndex = circuitEnd + "</circuit>".length();
                    break;
                }
            } else {
                break;
            }
        }

        if (endIndex == -1) {
            return null;
        }

        return content.substring(startIndex, endIndex);
    }

    private static String insertCircuit(String targetContent, String circuitContent) {
        int lastCircuitEnd = targetContent.lastIndexOf("</circuit>");

        if (lastCircuitEnd == -1) {
            throw new IllegalArgumentException("目标文件中未找到任何电路结束标签");
        }

        int insertPosition = lastCircuitEnd + "</circuit>".length();

        StringBuilder newContent = new StringBuilder();
        newContent.append(targetContent, 0, insertPosition);
        newContent.append("\n");
        newContent.append(circuitContent);
        newContent.append(targetContent.substring(insertPosition));

        return newContent.toString();
    }
}