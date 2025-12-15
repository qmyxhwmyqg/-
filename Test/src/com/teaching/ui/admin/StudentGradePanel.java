package com.teaching.ui.admin;

import com.teaching.model.Course;
import com.teaching.model.User;
import com.teaching.service.CourseService;
import com.teaching.service.StudentManagementService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class StudentGradePanel extends JPanel {
    private User currentUser;
    private StudentManagementService studentService;
    private CourseService courseService;
    private DefaultTableModel gradeModel;
    private JTable gradeTable;
    private JComboBox<String> courseComboBox;
    private JLabel courseInfoLabel;
    private Map<String, String> courseMap = new HashMap<>();
    
    public StudentGradePanel(User user) {
        this.currentUser = user;
        this.studentService = new StudentManagementService();
        this.courseService = new CourseService();
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        
        // 顶部面板：课程选择和基本信息
        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);
        
        // 中部：学生成绩表格
        JPanel centerPanel = createCenterPanel();
        add(centerPanel, BorderLayout.CENTER);
        
        // 底部：功能按钮
        JPanel bottomPanel = createBottomPanel();
        add(bottomPanel, BorderLayout.SOUTH);
        
        // 初始加载课程列表
        loadCourseList();
    }
    
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 课程选择部分
        JPanel courseSelectPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        courseSelectPanel.setBorder(BorderFactory.createTitledBorder("课程选择"));
        
        courseSelectPanel.add(new JLabel("选择课程:"));
        
        courseComboBox = new JComboBox<>();
        courseComboBox.setPreferredSize(new Dimension(250, 25));
        courseComboBox.addItem("--请选择课程--");
        
        courseSelectPanel.add(courseComboBox);
        
        JButton btnLoadGrades = new JButton("加载成绩");
        btnLoadGrades.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadGradesByCourse();
            }
        });
        
        JButton btnRefreshCourses = new JButton("刷新课程列表");
        btnRefreshCourses.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadCourseList();
            }
        });
        
        courseSelectPanel.add(btnLoadGrades);
        courseSelectPanel.add(btnRefreshCourses);
        
        panel.add(courseSelectPanel, BorderLayout.NORTH);
        
        // 课程信息显示
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        infoPanel.setBorder(BorderFactory.createTitledBorder("课程信息"));
        
        courseInfoLabel = new JLabel("请先选择课程并加载成绩");
        courseInfoLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        courseInfoLabel.setForeground(Color.BLUE);
        infoPanel.add(courseInfoLabel);
        
        panel.add(infoPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        // 创建表格模型
        String[] columns = {"学号", "姓名", "班级", "院系", "成绩", "成绩等级", "选课时间"};
        gradeModel = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 4) return Float.class;      // 成绩
                if (columnIndex == 6) return java.util.Date.class; // 选课时间
                return String.class;
            }
            
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 管理员只能查看，不能编辑
            }
        };
        
        // 创建表格
        gradeTable = new JTable(gradeModel);
        gradeTable.setRowHeight(25);
        gradeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置列宽
        gradeTable.getColumnModel().getColumn(0).setPreferredWidth(100); // 学号
        gradeTable.getColumnModel().getColumn(1).setPreferredWidth(80);  // 姓名
        gradeTable.getColumnModel().getColumn(2).setPreferredWidth(100); // 班级
        gradeTable.getColumnModel().getColumn(3).setPreferredWidth(120); // 院系
        gradeTable.getColumnModel().getColumn(4).setPreferredWidth(60);  // 成绩
        gradeTable.getColumnModel().getColumn(5).setPreferredWidth(80);  // 成绩等级
        gradeTable.getColumnModel().getColumn(6).setPreferredWidth(150); // 选课时间
        
        // 添加表格到滚动面板
        JScrollPane scrollPane = new JScrollPane(gradeTable);
        scrollPane.setPreferredSize(new Dimension(800, 400));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        // 打印按钮 - 移除图标
        JButton btnPrint = new JButton("打印成绩单");
        btnPrint.setPreferredSize(new Dimension(120, 30));
        btnPrint.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                printGradeReport();
            }
        });
        
        // 导出按钮（可选）
        JButton btnExport = new JButton("导出为CSV");
        btnExport.setPreferredSize(new Dimension(120, 30));
        btnExport.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportToCSV();
            }
        });
        
        // 统计按钮
        JButton btnStatistics = new JButton("查看统计");
        btnStatistics.setPreferredSize(new Dimension(120, 30));
        btnStatistics.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showStatistics();
            }
        });
        
        panel.add(btnPrint);
        panel.add(btnExport);
        panel.add(btnStatistics);
        
        return panel;
    }
    
 // 加载所有课程列表
    private void loadCourseList() {
        // 清空原有数据
        courseMap.clear();
        courseComboBox.removeAllItems();
        courseComboBox.addItem("--请选择课程--");
        
        try {
            // 从数据库获取所有课程
            List<Course> courses = courseService.getAllCourses();
            
            if (courses == null || courses.isEmpty()) {
                JOptionPane.showMessageDialog(this, "暂无课程数据", 
                    "提示", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            for (Course course : courses) {
                String courseId = course.getId();
                String courseName = course.getName();
                String teacherName = course.getTeacherName();
                String status = course.getState(); // 注意：这里是getState()不是getStatus()
                
                if (courseId != null && courseName != null && teacherName != null) {
                    // 只显示已开设的课程（状态为"3"）
                    if ("3".equals(status)) {
                        String displayText = String.format("%s (%s) - %s", courseName, courseId, teacherName);
                        courseComboBox.addItem(displayText);
                        courseMap.put(displayText, courseId);
                    }
                }
            }
            
            if (courseComboBox.getItemCount() == 1) {
                JOptionPane.showMessageDialog(this, "暂无已开设的课程", 
                    "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载课程列表失败: " + e.getMessage(), 
                "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // 加载指定课程的成绩
    private void loadGradesByCourse() {
        int selectedIndex = courseComboBox.getSelectedIndex();
        if (selectedIndex <= 0) {
            JOptionPane.showMessageDialog(this, "请先选择课程！", 
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String selectedText = (String) courseComboBox.getSelectedItem();
        String courseId = courseMap.get(selectedText);
        
        if (courseId == null) {
            JOptionPane.showMessageDialog(this, "课程信息错误！", 
                "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            // 清空表格
            gradeModel.setRowCount(0);
            
            // 从数据库获取课程成绩
            List<Map<String, Object>> students = studentService.getStudentsByCourse(courseId);
            
            if (students == null || students.isEmpty()) {
                courseInfoLabel.setText("该课程暂无学生选课");
                courseInfoLabel.setForeground(Color.RED);
                return;
            }
            
            // 获取课程详细信息
            Map<String, Object> courseInfo = studentService.getCourseInfo(courseId);
            if (courseInfo != null) {
                String courseName = (String) courseInfo.get("COURSE_NAME");
                Object creditHour = courseInfo.get("CREDIT_HOUR");
                String teacherName = (String) courseInfo.get("TEACHER_NAME");
                
                String infoText = String.format("课程: %s | 学分: %s | 教师: %s | 学生人数: %d", 
                    courseName != null ? courseName : "未知",
                    creditHour != null ? creditHour.toString() : "0",
                    teacherName != null ? teacherName : "未知",
                    students.size());
                courseInfoLabel.setText(infoText);
                courseInfoLabel.setForeground(Color.BLUE);
            }
            
            // 填充表格数据
            for (Map<String, Object> student : students) {
                Object studentId = student.get("STUDENT_ID");
                Object studentName = student.get("STUDENT_NAME");
                Object className = student.get("CLASS");
                Object department = student.get("DEPARTMENT");
                Object gradeObj = student.get("SCORE");
                Object selectTime = student.get("SELECT_TIME");
                
                float grade = 0.0f;
                if (gradeObj != null) {
                    if (gradeObj instanceof java.math.BigDecimal) {
                        grade = ((java.math.BigDecimal) gradeObj).floatValue();
                    } else if (gradeObj instanceof Number) {
                        grade = ((Number) gradeObj).floatValue();
                    }
                }
                
                String gradeLevel = getGradeLevel(grade);
                
                Object[] row = {
                    studentId != null ? studentId : "",
                    studentName != null ? studentName : "",
                    className != null ? className : "",
                    department != null ? department : "",
                    grade > 0 ? grade : null, // 成绩为0表示未录入
                    gradeLevel,
                    selectTime
                };
                gradeModel.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载成绩失败: " + e.getMessage(), 
                "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // 根据成绩获取等级
    private String getGradeLevel(float grade) {
        if (grade <= 0) return "未录入";
        if (grade >= 90) return "优秀";
        if (grade >= 80) return "良好";
        if (grade >= 70) return "中等";
        if (grade >= 60) return "及格";
        return "不及格";
    }
    
    // 打印成绩单
    private void printGradeReport() {
        if (gradeModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "没有成绩数据可打印！", 
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String courseInfo = courseInfoLabel.getText();
        printGradeReport(gradeModel, courseInfo);
    }
    
    // 打印成绩单的实现方法
    private void printGradeReport(DefaultTableModel model, String courseInfo) {
        try {
            // 创建HTML格式的报表
            StringBuilder html = new StringBuilder();
            html.append("<html><head><title>学生成绩单</title>");
            html.append("<style>");
            html.append("body { font-family: 'Microsoft YaHei', Arial, sans-serif; margin: 20px; }");
            html.append("h1 { color: #2c3e50; text-align: center; border-bottom: 2px solid #3498db; padding-bottom: 10px; }");
            html.append("h2 { color: #34495e; text-align: center; }");
            html.append(".course-info { background-color: #f8f9fa; padding: 15px; border-radius: 5px; margin: 20px 0; }");
            html.append("table { width: 100%; border-collapse: collapse; margin: 20px 0; box-shadow: 0 2px 3px rgba(0,0,0,0.1); }");
            html.append("th { background-color: #3498db; color: white; padding: 12px; text-align: center; font-weight: bold; }");
            html.append("td { border: 1px solid #ddd; padding: 10px; text-align: center; }");
            html.append("tr:nth-child(even) { background-color: #f2f2f2; }");
            html.append("tr:hover { background-color: #e8f4f8; }");
            html.append(".excellent { color: #27ae60; font-weight: bold; }");
            html.append(".fail { color: #e74c3c; font-weight: bold; }");
            html.append(".statistics { background-color: #ecf0f1; padding: 15px; border-radius: 5px; margin-top: 20px; }");
            html.append(".footer { text-align: right; margin-top: 30px; color: #7f8c8d; font-style: italic; }");
            html.append("</style>");
            html.append("</head><body>");
            
            // 标题
            html.append("<h1>学生成绩单</h1>");
            
            // 课程信息
            html.append("<div class='course-info'>");
            html.append("<h2>").append(courseInfo).append("</h2>");
            html.append("</div>");
            
            // 计算统计信息
            int totalStudents = model.getRowCount();
            int hasGradeCount = 0;
            float totalGrade = 0;
            float maxGrade = 0;
            float minGrade = 100;
            int excellent = 0, good = 0, medium = 0, pass = 0, fail = 0;
            
            for (int i = 0; i < totalStudents; i++) {
                Object gradeObj = model.getValueAt(i, 4); // 成绩列
                if (gradeObj != null) {
                    try {
                        float grade = Float.parseFloat(gradeObj.toString());
                        hasGradeCount++;
                        totalGrade += grade;
                        maxGrade = Math.max(maxGrade, grade);
                        minGrade = Math.min(minGrade, grade);
                        
                        // 成绩分布
                        if (grade >= 90) excellent++;
                        else if (grade >= 80) good++;
                        else if (grade >= 70) medium++;
                        else if (grade >= 60) pass++;
                        else fail++;
                    } catch (NumberFormatException e) {
                        // 忽略格式错误
                    }
                }
            }
            
            // 显示统计摘要
            html.append("<div class='statistics'>");
            html.append("<h3>成绩统计摘要</h3>");
            html.append("<p><strong>总人数:</strong> ").append(totalStudents).append(" 人</p>");
            html.append("<p><strong>已录入成绩:</strong> ").append(hasGradeCount).append(" 人</p>");
            html.append("<p><strong>未录入成绩:</strong> ").append(totalStudents - hasGradeCount).append(" 人</p>");
            
            if (hasGradeCount > 0) {
                html.append("<p><strong>平均成绩:</strong> ").append(String.format("%.2f", totalGrade / hasGradeCount)).append(" 分</p>");
                html.append("<p><strong>最高分:</strong> ").append(String.format("%.2f", maxGrade)).append(" 分</p>");
                html.append("<p><strong>最低分:</strong> ").append(String.format("%.2f", minGrade)).append(" 分</p>");
                
                html.append("<p><strong>成绩分布:</strong><br>");
                html.append("优秀(≥90): ").append(excellent).append(" 人 (").append(String.format("%.1f", (float) excellent / hasGradeCount * 100)).append("%)<br>");
                html.append("良好(80-89): ").append(good).append(" 人 (").append(String.format("%.1f", (float) good / hasGradeCount * 100)).append("%)<br>");
                html.append("中等(70-79): ").append(medium).append(" 人 (").append(String.format("%.1f", (float) medium / hasGradeCount * 100)).append("%)<br>");
                html.append("及格(60-69): ").append(pass).append(" 人 (").append(String.format("%.1f", (float) pass / hasGradeCount * 100)).append("%)<br>");
                html.append("不及格(<60): ").append(fail).append(" 人 (").append(String.format("%.1f", (float) fail / hasGradeCount * 100)).append("%)</p>");
            }
            html.append("</div>");
            
            // 表格开始
            html.append("<table>");
            html.append("<tr>");
            
            // 表头
            for (int i = 0; i < model.getColumnCount(); i++) {
                html.append("<th>").append(model.getColumnName(i)).append("</th>");
            }
            html.append("</tr>");
            
            // 数据行
            for (int i = 0; i < model.getRowCount(); i++) {
                html.append("<tr>");
                for (int j = 0; j < model.getColumnCount(); j++) {
                    Object value = model.getValueAt(i, j);
                    String cellValue = "";
                    
                    if (value != null) {
                        if (value instanceof java.util.Date) {
                            // 格式化日期
                            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            cellValue = sdf.format((java.util.Date) value);
                        } else if (value instanceof Float || value instanceof Double) {
                            // 格式化浮点数，保留两位小数
                            cellValue = String.format("%.2f", ((Number) value).floatValue());
                        } else {
                            cellValue = value.toString();
                        }
                    }
                    
                    // 成绩列特殊样式
                    if (j == 4 && value != null) { // 成绩列
                        try {
                            float grade = Float.parseFloat(cellValue);
                            if (grade < 60) {
                                html.append("<td class='fail'>").append(cellValue).append("</td>");
                            } else if (grade >= 90) {
                                html.append("<td class='excellent'>").append(cellValue).append("</td>");
                            } else {
                                html.append("<td>").append(cellValue).append("</td>");
                            }
                        } catch (NumberFormatException e) {
                            html.append("<td>").append(cellValue).append("</td>");
                        }
                    } else {
                        html.append("<td>").append(cellValue).append("</td>");
                    }
                }
                html.append("</tr>");
            }
            
            html.append("</table>");
            
            // 底部信息
            html.append("<div class='footer'>");
            html.append("<p>打印时间：").append(new java.util.Date()).append("</p>");
            html.append("<p>打印人：系统管理员（").append(currentUser.getName()).append("）</p>");
            html.append("</div>");
            
            html.append("</body></html>");
            
            // 显示打印预览
            JEditorPane editorPane = new JEditorPane("text/html", html.toString());
            editorPane.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(editorPane);
            scrollPane.setPreferredSize(new Dimension(900, 600));
            
            JOptionPane.showMessageDialog(this, scrollPane, 
                "打印预览 - 学生成绩单", JOptionPane.INFORMATION_MESSAGE);
            
            // 提供保存为HTML文件选项
            int option = JOptionPane.showConfirmDialog(this, 
                "是否将成绩单保存为HTML文件？", "保存文件", 
                JOptionPane.YES_NO_OPTION);
                
            if (option == JOptionPane.YES_OPTION) {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setDialogTitle("保存HTML文件");
                
                String fileName = "学生成绩单";
                if (!courseInfoLabel.getText().equals("请先选择课程并加载成绩")) {
                    String[] parts = courseInfoLabel.getText().split("\\|");
                    if (parts.length > 0) {
                        String courseName = parts[0].replace("课程:", "").trim();
                        fileName = courseName + "_成绩单";
                    }
                }
                
                fileChooser.setSelectedFile(new java.io.File(fileName + ".html"));
                
                if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                    java.io.File file = fileChooser.getSelectedFile();
                    
                    // 确保文件扩展名
                    if (!file.getName().toLowerCase().endsWith(".html") && 
                        !file.getName().toLowerCase().endsWith(".htm")) {
                        file = new java.io.File(file.getAbsolutePath() + ".html");
                    }
                    
                    try {
                        java.io.PrintWriter writer = new java.io.PrintWriter(file, "UTF-8");
                        writer.write(html.toString());
                        writer.close();
                        
                        JOptionPane.showMessageDialog(this, 
                            "HTML文件已成功保存到: \n" + file.getAbsolutePath(), 
                            "保存成功", JOptionPane.INFORMATION_MESSAGE);
                            
                    } catch (Exception e) {
                        e.printStackTrace();
                        JOptionPane.showMessageDialog(this, 
                            "保存失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "打印预览失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // 导出为CSV
    private void exportToCSV() {
        if (gradeModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "没有数据可导出！", 
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出CSV文件");
        
        String fileName = "学生成绩单";
        if (!courseInfoLabel.getText().equals("请先选择课程并加载成绩")) {
            String[] parts = courseInfoLabel.getText().split("\\|");
            if (parts.length > 0) {
                String courseName = parts[0].replace("课程:", "").trim();
                fileName = courseName + "_成绩单";
            }
        }
        
        fileChooser.setSelectedFile(new java.io.File(fileName + ".csv"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            java.io.File file = fileChooser.getSelectedFile();
            
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new java.io.File(file.getAbsolutePath() + ".csv");
            }
            
            try {
                java.io.PrintWriter pw = new java.io.PrintWriter(file, "UTF-8");
                
                // 写入表头
                for (int i = 0; i < gradeModel.getColumnCount(); i++) {
                    pw.print("\"" + gradeModel.getColumnName(i) + "\"");
                    if (i < gradeModel.getColumnCount() - 1) {
                        pw.print(",");
                    }
                }
                pw.println();
                
                // 写入数据
                for (int i = 0; i < gradeModel.getRowCount(); i++) {
                    for (int j = 0; j < gradeModel.getColumnCount(); j++) {
                        Object value = gradeModel.getValueAt(i, j);
                        if (value != null) {
                            String strValue = value.toString();
                            if (strValue.contains(",") || strValue.contains("\"")) {
                                strValue = "\"" + strValue.replace("\"", "\"\"") + "\"";
                            }
                            pw.print(strValue);
                        }
                        if (j < gradeModel.getColumnCount() - 1) {
                            pw.print(",");
                        }
                    }
                    pw.println();
                }
                
                pw.close();
                JOptionPane.showMessageDialog(this, 
                    "CSV文件已成功导出到: \n" + file.getAbsolutePath(), 
                    "导出成功", JOptionPane.INFORMATION_MESSAGE);
                    
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, 
                    "导出失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // 显示统计信息
    private void showStatistics() {
        if (gradeModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "没有数据可统计！", 
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int totalStudents = gradeModel.getRowCount();
        int hasGradeCount = 0;
        float totalGrade = 0;
        float maxGrade = 0;
        float minGrade = 100;
        int excellent = 0, good = 0, medium = 0, pass = 0, fail = 0;
        
        for (int i = 0; i < totalStudents; i++) {
            Object gradeObj = gradeModel.getValueAt(i, 4);
            if (gradeObj != null) {
                try {
                    float grade = Float.parseFloat(gradeObj.toString());
                    hasGradeCount++;
                    totalGrade += grade;
                    maxGrade = Math.max(maxGrade, grade);
                    minGrade = Math.min(minGrade, grade);
                    
                    if (grade >= 90) excellent++;
                    else if (grade >= 80) good++;
                    else if (grade >= 70) medium++;
                    else if (grade >= 60) pass++;
                    else fail++;
                } catch (NumberFormatException e) {
                    // 忽略格式错误
                }
            }
        }
        
        StringBuilder message = new StringBuilder();
        message.append("=== 成绩统计信息 ===\n\n");
        message.append("课程信息：").append(courseInfoLabel.getText()).append("\n\n");
        message.append(String.format("选课学生总数: %d 人\n", totalStudents));
        message.append(String.format("已录入成绩: %d 人\n", hasGradeCount));
        message.append(String.format("未录入成绩: %d 人\n", totalStudents - hasGradeCount));
        
        if (hasGradeCount > 0) {
            message.append(String.format("\n成绩统计:\n"));
            message.append(String.format("平均成绩: %.2f\n", totalGrade / hasGradeCount));
            message.append(String.format("最高成绩: %.2f\n", maxGrade));
            message.append(String.format("最低成绩: %.2f\n", minGrade));
            
            message.append(String.format("\n成绩分布:\n"));
            message.append(String.format("优秀(≥90): %d 人 (%.1f%%)\n", excellent, (float) excellent / hasGradeCount * 100));
            message.append(String.format("良好(80-89): %d 人 (%.1f%%)\n", good, (float) good / hasGradeCount * 100));
            message.append(String.format("中等(70-79): %d 人 (%.1f%%)\n", medium, (float) medium / hasGradeCount * 100));
            message.append(String.format("及格(60-69): %d 人 (%.1f%%)\n", pass, (float) pass / hasGradeCount * 100));
            message.append(String.format("不及格(<60): %d 人 (%.1f%%)\n", fail, (float) fail / hasGradeCount * 100));
        }
        
        JTextArea textArea = new JTextArea(message.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        
        JOptionPane.showMessageDialog(this, scrollPane, 
            "成绩统计信息", JOptionPane.INFORMATION_MESSAGE);
    }
}