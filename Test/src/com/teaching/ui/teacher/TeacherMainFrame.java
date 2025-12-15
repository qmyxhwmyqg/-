package com.teaching.ui.teacher;

import com.teaching.model.User;
import com.teaching.model.Course;
import com.teaching.service.CourseService;
import com.teaching.service.StudentManagementService;
import com.teaching.ui.common.LoginFrame;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class TeacherMainFrame extends JFrame {
    private User currentUser;
    private CourseService courseService;
    private StudentManagementService studentService;
    private String currentSelectedCourseId = null;
    
    public TeacherMainFrame(User user) {
        this.currentUser = user;
        this.courseService = new CourseService();
        this.studentService = new StudentManagementService();
        initComponents();
    }
    
    private void initComponents() {
        setTitle("教师管理系统 - " + currentUser.getName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        
        // 创建菜单栏
        JMenuBar menuBar = new JMenuBar();
        
        // 系统菜单
        JMenu systemMenu = new JMenu("系统");
        
        // 退出登录菜单项
        JMenuItem logoutItem = new JMenuItem("退出登录");
        logoutItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                logout();
            }
        });
        
        // 退出系统菜单项
        JMenuItem exitItem = new JMenuItem("退出系统");
        exitItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        
        systemMenu.add(logoutItem);
        systemMenu.addSeparator();
        systemMenu.add(exitItem);
        menuBar.add(systemMenu);
        
        setJMenuBar(menuBar);
        
        // 创建选项卡
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // 1. 我的课程面板
        JPanel myCoursesPanel = createMyCoursesPanel();
        tabbedPane.addTab("我的课程", myCoursesPanel);
        
        // 2. 课程申请面板
        JPanel applyPanel = createApplyPanel();
        tabbedPane.addTab("课程申请", applyPanel);
        
        // 3. 学生管理面板
        JPanel studentPanel = createStudentPanel();
        tabbedPane.addTab("学生管理", studentPanel);
        
        // 4. 个人信息
        JPanel infoPanel = createInfoPanel();
        tabbedPane.addTab("个人信息", infoPanel);
        
        add(tabbedPane);
    }
    
    // 退出登录方法
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "确定要退出登录吗？", "确认退出", 
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            // 关闭当前窗口
            dispose();
            
            // 显示登录窗口
            LoginFrame loginFrame = LoginFrame.getInstance();
            if (loginFrame != null) {
                loginFrame.showLogin();
            } else {
                new LoginFrame().setVisible(true);
            }
        }
    }
    
    private JPanel createMyCoursesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 获取教师课程
        List<Course> courses = courseService.getTeacherCourses(currentUser.getId());
        
        // 创建表格
        String[] columns = {"选择", "课程号", "课程名称", "学分", "学时", "上课时间", "上课地点", "状态", "选课人数"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0; // 只有选择列可编辑
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Boolean.class : String.class;
            }
        };
        
        // 获取每门课程的选课人数
        for (Course course : courses) {
            int studentCount = getStudentCountByCourse(course.getId());
            
            Object[] row = {
                false, // 选择框
                course.getId(),
                course.getName(),
                course.getCreditHour(),
                course.getPeriod(),
                course.getClassTime(),
                course.getClassroom(),
                course.getStateDescription(),
                studentCount
            };
            model.addRow(row);
        }
        
        JTable table = new JTable(model);
        table.setRowHeight(25);
        
        // 设置列宽
        table.getColumnModel().getColumn(0).setPreferredWidth(50);   // 选择
        table.getColumnModel().getColumn(1).setPreferredWidth(80);   // 课程号
        // ... 其他列宽设置保持不变
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // 添加底部按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        
        JButton btnPrint = new JButton("打印课程列表");
        btnPrint.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                printCourseList(model);
            }
        });
        
        JButton btnDelete = new JButton("申请删除选中课程");
        btnDelete.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteSelectedCourses(table, model);
            }
        });
        
        JButton btnRefresh = new JButton("刷新");
        btnRefresh.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshMyCoursesPanel(panel);
            }
        });
        
        buttonPanel.add(btnPrint);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    private void deleteSelectedCourses(JTable table, DefaultTableModel model) {
        int rowCount = model.getRowCount();
        if (rowCount == 0) {
            JOptionPane.showMessageDialog(this, "没有课程数据", 
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 获取选中的课程
        java.util.List<String> selectedCourses = new java.util.ArrayList<>();
        java.util.List<String> selectedCourseNames = new java.util.ArrayList<>();
        
        for (int i = 0; i < rowCount; i++) {
            Boolean isSelected = (Boolean) model.getValueAt(i, 0);
            if (isSelected != null && isSelected) {
                String courseId = (String) model.getValueAt(i, 1);
                String courseName = (String) model.getValueAt(i, 2);
                selectedCourses.add(courseId);
                selectedCourseNames.add(courseName);
            }
        }
        
        if (selectedCourses.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的课程", 
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "确定要申请删除选中的 " + selectedCourses.size() + " 门课程吗？\n" +
            "课程列表: " + String.join(", ", selectedCourseNames), 
            "确认删除", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean allSuccess = true;
            int successCount = 0;
            
            for (String courseId : selectedCourses) {
                boolean success = courseService.applyDeleteCourse(courseId);
                if (success) {
                    successCount++;
                } else {
                    allSuccess = false;
                    JOptionPane.showMessageDialog(this, 
                        "课程 " + courseId + " 删除申请失败！可能已有学生选课。", 
                        "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
            
            if (allSuccess) {
                JOptionPane.showMessageDialog(this, 
                    "成功提交 " + successCount + " 门课程的删除申请，等待管理员审核。", 
                    "成功", JOptionPane.INFORMATION_MESSAGE);
                refreshMyCoursesPanel((JPanel) table.getParent().getParent().getParent());
            } else if (successCount > 0) {
                JOptionPane.showMessageDialog(this, 
                    "部分课程删除申请提交成功，共 " + successCount + " 门。", 
                    "提示", JOptionPane.INFORMATION_MESSAGE);
                refreshMyCoursesPanel((JPanel) table.getParent().getParent().getParent());
            }
        }
    }
    
    // 获取课程选课人数
    private int getStudentCountByCourse(String courseId) {
        // 这里调用学生管理服务获取选课人数
        List<Map<String, Object>> students = studentService.getStudentsByCourse(courseId);
        return students.size();
    }
    
    // 刷新我的课程面板
    private void refreshMyCoursesPanel(JPanel panel) {
        panel.removeAll();
        JPanel newPanel = createMyCoursesPanel();
        panel.add(newPanel, BorderLayout.CENTER);
        panel.revalidate();
        panel.repaint();
    }
    
    // 打印课程列表
    private void printCourseList(DefaultTableModel model) {
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "没有课程数据可打印", 
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            // 创建HTML格式的报表
            StringBuilder html = new StringBuilder();
            html.append("<html><head><title>教师课程列表</title></head><body>");
            html.append("<h2>").append(currentUser.getName()).append(" 老师课程列表</h2>");
            html.append("<table border='1' cellpadding='5' cellspacing='0'>");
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
                    html.append("<td>").append(value != null ? value.toString() : "").append("</td>");
                }
                html.append("</tr>");
            }
            
            html.append("</table>");
            html.append("<p>打印时间：").append(new java.util.Date()).append("</p>");
            html.append("</body></html>");
            
            // 显示打印预览
            JEditorPane editorPane = new JEditorPane("text/html", html.toString());
            editorPane.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(editorPane);
            scrollPane.setPreferredSize(new Dimension(800, 500));
            
            JOptionPane.showMessageDialog(this, scrollPane, 
                "课程列表 - 打印预览", JOptionPane.INFORMATION_MESSAGE);
            
            // 提供保存为HTML文件选项
            int option = JOptionPane.showConfirmDialog(this, 
                "是否将课程列表保存为HTML文件？", "保存文件", 
                JOptionPane.YES_NO_OPTION);
                
            if (option == JOptionPane.YES_OPTION) {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setDialogTitle("保存课程列表");
                fileChooser.setSelectedFile(new java.io.File("教师课程列表.html"));
                
                if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                    java.io.File file = fileChooser.getSelectedFile();
                    java.io.PrintWriter writer = new java.io.PrintWriter(file, "UTF-8");
                    writer.write(html.toString());
                    writer.close();
                    
                    JOptionPane.showMessageDialog(this, 
                        "课程列表已保存到: " + file.getAbsolutePath(), 
                        "保存成功", JOptionPane.INFORMATION_MESSAGE);
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "打印失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private JPanel createApplyPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // 课程号
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("课程号:"), gbc);
        
        gbc.gridx = 1;
        JTextField txtCourseId = new JTextField(15);
        panel.add(txtCourseId, gbc);
        
        // 课程名称
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("课程名称:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        JTextField txtCourseName = new JTextField(15);
        panel.add(txtCourseName, gbc);
        gbc.gridwidth = 1;
        
        // 学分
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("学分:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        JTextField txtCredit = new JTextField(10);
        panel.add(txtCredit, gbc);
        gbc.gridwidth = 1;
        
        // 学时
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("学时:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        JTextField txtPeriod = new JTextField(10);
        panel.add(txtPeriod, gbc);
        gbc.gridwidth = 1;
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        // 申请新课程按钮
        JButton btnApply = new JButton("申请新课程");
        btnApply.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                applyNewCourse(txtCourseId, txtCourseName, txtCredit, txtPeriod);
            }
        });
        
        // 申请修改课程按钮
        JButton btnModify = new JButton("申请修改课程");
        btnModify.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                applyModifyCourse(txtCourseId, txtCourseName, txtCredit, txtPeriod);
            }
        });
        
        buttonPanel.add(btnApply);
        buttonPanel.add(btnModify);
        
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(buttonPanel, gbc);
        
        return panel;
    }
    
    private void applyNewCourse(JTextField txtId, JTextField txtName, 
                               JTextField txtCredit, JTextField txtPeriod) {
        String courseId = txtId.getText().trim();
        String courseName = txtName.getText().trim();
        String creditStr = txtCredit.getText().trim();
        String periodStr = txtPeriod.getText().trim();
        
        if (courseId.isEmpty() || courseName.isEmpty() || 
            creditStr.isEmpty() || periodStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写所有字段！", 
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            int credit = Integer.parseInt(creditStr);
            int period = Integer.parseInt(periodStr);
            
            // 创建课程对象
            Course course = new Course();
            course.setId(courseId);
            course.setName(courseName);
            course.setTeacherId(currentUser.getId());
            course.setCreditHour(credit);
            course.setPeriod(period);
            course.setState("0"); // 申请状态
            
            // 调用服务申请课程
            boolean success = courseService.applyNewCourse(course);
            
            if (success) {
                JOptionPane.showMessageDialog(this, "课程申请提交成功！等待管理员审核。", 
                    "成功", JOptionPane.INFORMATION_MESSAGE);
                
                // 清空输入框
                txtId.setText("");
                txtName.setText("");
                txtCredit.setText("");
                txtPeriod.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "课程申请失败！可能课程号已存在。", 
                    "错误", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "学分和学时必须为数字！", 
                "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
//申请修改课程
private void applyModifyCourse(JTextField txtId, JTextField txtName, 
		JTextField txtCredit, JTextField txtPeriod) {
	String courseId = txtId.getText().trim();
	String courseName = txtName.getText().trim();
	String creditStr = txtCredit.getText().trim();
	String periodStr = txtPeriod.getText().trim();

	if (courseId.isEmpty() || courseName.isEmpty() || 
		creditStr.isEmpty() || periodStr.isEmpty()) {
	JOptionPane.showMessageDialog(this, "请填写所有字段！", 
		"提示", JOptionPane.WARNING_MESSAGE);
	return;
	}

	try {
	int credit = Integer.parseInt(creditStr);
	int period = Integer.parseInt(periodStr);

	// 创建课程对象
	Course course = new Course();
	course.setId(courseId);
	course.setName(courseName);
	course.setTeacherId(currentUser.getId());
	course.setCreditHour(credit);
	course.setPeriod(period);
	course.setState("2"); // 修改申请状态

	// 调用服务申请修改课程
	boolean success = courseService.applyModifyCourse(course);

	if (success) {
	JOptionPane.showMessageDialog(this, "课程修改申请提交成功！等待管理员审核。", 
		"成功", JOptionPane.INFORMATION_MESSAGE);

	// 清空输入框
	txtId.setText("");
	txtName.setText("");
	txtCredit.setText("");
	txtPeriod.setText("");
	} else {
	JOptionPane.showMessageDialog(this, "课程修改申请失败！", 
		"错误", JOptionPane.ERROR_MESSAGE);
	}

	} catch (NumberFormatException e) {
	JOptionPane.showMessageDialog(this, "学分和学时必须为数字！", 
		"错误", JOptionPane.ERROR_MESSAGE);
	}
}
    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        
        // 顶部面板：课程选择和基本信息
        JPanel topPanel = new JPanel(new BorderLayout());
        
        // 课程选择部分
        JPanel courseSelectPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        courseSelectPanel.add(new JLabel("选择课程:"));
        
        // 获取教师所授课程
        List<Course> courses = courseService.getTeacherCourses(currentUser.getId());
        JComboBox<String> courseComboBox = new JComboBox<>();
        courseComboBox.addItem("--请选择课程--");
        
        // 存储课程ID和显示文本的映射
        Map<String, String> courseMap = new HashMap<>();
        for (Course course : courses) {
            String displayText = course.getName() + " (" + course.getId() + ")";
            courseComboBox.addItem(displayText);
            courseMap.put(displayText, course.getId());
        }
        
        courseSelectPanel.add(courseComboBox);
        
        JButton btnLoadStudents = new JButton("加载学生名单");
        courseSelectPanel.add(btnLoadStudents);
        
        JButton btnPrintList = new JButton("打印学生名单");
        courseSelectPanel.add(btnPrintList);
        
        topPanel.add(courseSelectPanel, BorderLayout.NORTH);
        
        // 课程信息显示部分
        JPanel courseInfoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JLabel lblCourseInfo = new JLabel("请先选择课程");
        lblCourseInfo.setFont(new Font("微软雅黑", Font.BOLD, 12));
        courseInfoPanel.add(lblCourseInfo);
        
        topPanel.add(courseInfoPanel, BorderLayout.CENTER);
        
        panel.add(topPanel, BorderLayout.NORTH);
        
        // 中部：学生表格
        String[] columns = {"学号", "姓名", "班级", "选课时间", "成绩"};
        DefaultTableModel studentModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // 只有成绩列可以编辑
                return column == 4;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 3) return java.util.Date.class;
                if (columnIndex == 4) return Float.class;
                return String.class;
            }
        };
        
        JTable studentTable = new JTable(studentModel);
        studentTable.setRowHeight(25);
        
        // 设置列宽
        studentTable.getColumnModel().getColumn(0).setPreferredWidth(100); // 学号
        studentTable.getColumnModel().getColumn(1).setPreferredWidth(80);  // 姓名
        studentTable.getColumnModel().getColumn(2).setPreferredWidth(120); // 班级
        studentTable.getColumnModel().getColumn(3).setPreferredWidth(150); // 选课时间
        studentTable.getColumnModel().getColumn(4).setPreferredWidth(80);  // 成绩
        
        JScrollPane scrollPane = new JScrollPane(studentTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // 底部：功能按钮
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        JButton btnSaveGrades = new JButton("保存成绩");
        JButton btnExport = new JButton("导出名单");
        JButton btnStatistics = new JButton("统计信息");
        
        btnSaveGrades.setEnabled(false);
        btnExport.setEnabled(false);
        btnStatistics.setEnabled(false);
        
        bottomPanel.add(btnSaveGrades);
        bottomPanel.add(btnExport);
        bottomPanel.add(btnStatistics);
        
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        // 按钮事件处理
        btnLoadStudents.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedIndex = courseComboBox.getSelectedIndex();
                if (selectedIndex > 0) {
                    String selectedText = (String) courseComboBox.getSelectedItem();
                    String courseId = courseMap.get(selectedText);
                    currentSelectedCourseId = courseId;
                    
                    // 更新课程信息显示
                    Map<String, Object> courseInfo = studentService.getCourseInfo(courseId);
                    if (courseInfo != null) {
                        String infoText = String.format("课程: %s | 学分: %d | 教师: %s", 
                            courseInfo.get("COURSE_NAME"),
                            (Integer) courseInfo.get("CREDIT_HOUR"),
                            courseInfo.get("TEACHER_NAME"));
                        lblCourseInfo.setText(infoText);
                    }
                    
                    loadStudentsByCourse(courseId, studentModel);
                    
                    // 启用功能按钮
                    btnSaveGrades.setEnabled(true);
                    btnExport.setEnabled(true);
                    btnStatistics.setEnabled(true);
                    btnPrintList.setEnabled(true);
                } else {
                    JOptionPane.showMessageDialog(panel, "请先选择课程！", 
                        "提示", JOptionPane.WARNING_MESSAGE);
                }
            }
        });
        
        btnPrintList.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (studentModel.getRowCount() == 0) {
                    JOptionPane.showMessageDialog(panel, "没有学生数据可打印！", 
                        "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                printStudentList(studentModel, lblCourseInfo.getText());
            }
        });
        
        btnSaveGrades.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (currentSelectedCourseId == null) {
                    JOptionPane.showMessageDialog(panel, "请先加载学生名单！", 
                        "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                saveStudentGrades(studentTable, studentModel);
            }
        });
        
        btnExport.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (studentModel.getRowCount() == 0) {
                    JOptionPane.showMessageDialog(panel, "没有数据可导出！", 
                        "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                exportStudentList(studentModel);
            }
        });
        
        btnStatistics.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (studentModel.getRowCount() == 0) {
                    JOptionPane.showMessageDialog(panel, "没有数据可统计！", 
                        "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                showStatistics(studentModel);
            }
        });
        
        return panel;
    }
    
    // 加载选课学生的方法
    private void loadStudentsByCourse(String courseId, DefaultTableModel model) {
        model.setRowCount(0); // 清空表格
        
        List<Map<String, Object>> students = studentService.getStudentsByCourse(courseId);
        
        for (Map<String, Object> student : students) {
            Object[] row = {
                student.get("STUDENT_ID"),
                student.get("STUDENT_NAME"),
                student.get("CLASS"),
                // 移除 SELECT_TIME，因为COURSE_SELECT视图没有这个字段
                student.get("SCORE") == null ? null : ((java.math.BigDecimal) student.get("SCORE")).floatValue()
            };
            model.addRow(row);
        }
        
        if (students.isEmpty()) {
            JOptionPane.showMessageDialog(this, "该课程暂无学生选课", 
                "提示", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    // 打印学生名单
    private void printStudentList(DefaultTableModel model, String courseInfo) {
        try {
            // 创建HTML格式的报表
            StringBuilder html = new StringBuilder();
            html.append("<html><head><title>学生名单</title></head><body>");
            html.append("<h2>").append(courseInfo).append("</h2>");
            html.append("<h3>学生名单</h3>");
            html.append("<table border='1' cellpadding='5' cellspacing='0'>");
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
                    html.append("<td>").append(value != null ? value.toString() : "").append("</td>");
                }
                html.append("</tr>");
            }
            
            html.append("</table>");
            html.append("<p>总人数：").append(model.getRowCount()).append(" 人</p>");
            html.append("<p>打印时间：").append(new java.util.Date()).append("</p>");
            html.append("</body></html>");
            
            // 显示打印预览
            JEditorPane editorPane = new JEditorPane("text/html", html.toString());
            editorPane.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(editorPane);
            scrollPane.setPreferredSize(new Dimension(800, 500));
            
            JOptionPane.showMessageDialog(this, scrollPane, 
                "学生名单 - 打印预览", JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "打印失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // 保存学生成绩
    private void saveStudentGrades(JTable table, DefaultTableModel model) {
        int rowCount = model.getRowCount();
        if (rowCount == 0) {
            JOptionPane.showMessageDialog(this, "没有学生数据可保存", 
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "确定要保存" + rowCount + "名学生的成绩吗？", 
            "确认保存", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = true;
            int savedCount = 0;
            
            for (int i = 0; i < rowCount; i++) {
                String studentId = (String) model.getValueAt(i, 0);
                Object gradeObj = model.getValueAt(i, 4);
                
                if (gradeObj != null) {
                    try {
                        float grade = Float.parseFloat(gradeObj.toString());
                        boolean saved = studentService.updateStudentGrade(studentId, currentSelectedCourseId, grade);
                        if (saved) {
                            savedCount++;
                        } else {
                            JOptionPane.showMessageDialog(this, 
                                "保存学生 " + studentId + " 的成绩失败！", 
                                "错误", JOptionPane.ERROR_MESSAGE);
                            success = false;
                        }
                    } catch (NumberFormatException e) {
                        JOptionPane.showMessageDialog(this, 
                            "第" + (i+1) + "行成绩格式错误，请输入数字！", 
                            "错误", JOptionPane.ERROR_MESSAGE);
                        success = false;
                        break;
                    }
                }
            }
            
            if (success) {
                JOptionPane.showMessageDialog(this, 
                    "成功保存" + savedCount + "名学生的成绩！", 
                    "成功", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
    
    // 导出学生名单
    private void exportStudentList(DefaultTableModel model) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出学生名单");
        fileChooser.setSelectedFile(new java.io.File("学生名单.csv"));
        
        // 设置文件过滤器
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(java.io.File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".csv");
            }
            
            @Override
            public String getDescription() {
                return "CSV文件 (*.csv)";
            }
        });
        
        int userSelection = fileChooser.showSaveDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            java.io.File fileToSave = fileChooser.getSelectedFile();
            
            // 确保文件扩展名
            if (!fileToSave.getName().toLowerCase().endsWith(".csv")) {
                fileToSave = new java.io.File(fileToSave.getAbsolutePath() + ".csv");
            }
            
            try {
                java.io.PrintWriter pw = new java.io.PrintWriter(fileToSave, "UTF-8");
                
                // 写入表头
                for (int i = 0; i < model.getColumnCount(); i++) {
                    pw.print("\"" + model.getColumnName(i) + "\"");
                    if (i < model.getColumnCount() - 1) {
                        pw.print(",");
                    }
                }
                pw.println();
                
                // 写入数据
                for (int i = 0; i < model.getRowCount(); i++) {
                    for (int j = 0; j < model.getColumnCount(); j++) {
                        Object value = model.getValueAt(i, j);
                        if (value != null) {
                            String strValue = value.toString();
                            // 处理可能包含逗号或引号的情况
                            if (strValue.contains(",") || strValue.contains("\"")) {
                                strValue = "\"" + strValue.replace("\"", "\"\"") + "\"";
                            }
                            pw.print(strValue);
                        }
                        if (j < model.getColumnCount() - 1) {
                            pw.print(",");
                        }
                    }
                    pw.println();
                }
                
                pw.close();
                JOptionPane.showMessageDialog(this, 
                    "学生名单已成功导出到: \n" + fileToSave.getAbsolutePath(), 
                    "导出成功", JOptionPane.INFORMATION_MESSAGE);
                    
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, 
                    "导出失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // 显示统计信息
    private void showStatistics(DefaultTableModel model) {
        int totalStudents = model.getRowCount();
        int hasGradeCount = 0;
        float totalGrade = 0;
        float maxGrade = 0;
        float minGrade = 100;
        List<String> noGradeStudents = new java.util.ArrayList<>();
        
        for (int i = 0; i < totalStudents; i++) {
            Object gradeObj = model.getValueAt(i, 4);
            String studentName = (String) model.getValueAt(i, 1);
            
            if (gradeObj != null && !gradeObj.toString().trim().isEmpty()) {
                try {
                    float grade = Float.parseFloat(gradeObj.toString());
                    hasGradeCount++;
                    totalGrade += grade;
                    maxGrade = Math.max(maxGrade, grade);
                    minGrade = Math.min(minGrade, grade);
                } catch (NumberFormatException e) {
                    // 忽略格式错误
                }
            } else {
                noGradeStudents.add(studentName);
            }
        }
        
        // 构建统计信息
        StringBuilder message = new StringBuilder();
        message.append("=== 课程统计信息 ===\n\n");
        message.append(String.format("选课学生总数: %d 人\n", totalStudents));
        message.append(String.format("已录入成绩: %d 人\n", hasGradeCount));
        message.append(String.format("未录入成绩: %d 人\n", totalStudents - hasGradeCount));
        
        if (hasGradeCount > 0) {
            message.append(String.format("\n成绩统计:\n"));
            message.append(String.format("平均成绩: %.2f\n", totalGrade / hasGradeCount));
            message.append(String.format("最高成绩: %.2f\n", maxGrade));
            message.append(String.format("最低成绩: %.2f\n", minGrade));
            
            // 成绩分布
            if (hasGradeCount > 0) {
                message.append(String.format("\n成绩分布:\n"));
                int excellent = 0, good = 0, medium = 0, pass = 0, fail = 0;
                for (int i = 0; i < totalStudents; i++) {
                    Object gradeObj = model.getValueAt(i, 4);
                    if (gradeObj != null && !gradeObj.toString().trim().isEmpty()) {
                        try {
                            float grade = Float.parseFloat(gradeObj.toString());
                            if (grade >= 90) excellent++;
                            else if (grade >= 80) good++;
                            else if (grade >= 70) medium++;
                            else if (grade >= 60) pass++;
                            else fail++;
                        } catch (NumberFormatException e) {
                            // 忽略
                        }
                    }
                }
                message.append(String.format("优秀(≥90): %d 人 (%.1f%%)\n", excellent, (float) excellent / hasGradeCount * 100));
                message.append(String.format("良好(80-89): %d 人 (%.1f%%)\n", good, (float) good / hasGradeCount * 100));
                message.append(String.format("中等(70-79): %d 人 (%.1f%%)\n", medium, (float) medium / hasGradeCount * 100));
                message.append(String.format("及格(60-69): %d 人 (%.1f%%)\n", pass, (float) pass / hasGradeCount * 100));
                message.append(String.format("不及格(<60): %d 人 (%.1f%%)\n", fail, (float) fail / hasGradeCount * 100));
            }
        }
        
        if (!noGradeStudents.isEmpty()) {
            message.append(String.format("\n未录入成绩的学生(%d人):\n", noGradeStudents.size()));
            for (int i = 0; i < Math.min(noGradeStudents.size(), 5); i++) {
                message.append("  " + noGradeStudents.get(i) + "\n");
            }
            if (noGradeStudents.size() > 5) {
                message.append("  ... 等" + (noGradeStudents.size() - 5) + "人\n");
            }
        }
        
        // 显示在对话框中
        JTextArea textArea = new JTextArea(message.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        
        JOptionPane.showMessageDialog(this, scrollPane, 
            "课程统计信息", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private JPanel createInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("工号:"), gbc);
        
        gbc.gridx = 1;
        panel.add(new JLabel(currentUser.getId()), gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("姓名:"), gbc);
        
        gbc.gridx = 1;
        panel.add(new JLabel(currentUser.getName()), gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("用户名:"), gbc);
        
        gbc.gridx = 1;
        panel.add(new JLabel(currentUser.getUsername()), gbc);
        
        // 显示教师所授课程数量
        List<Course> courses = courseService.getTeacherCourses(currentUser.getId());
        int courseCount = courses.size();
        int activeCourses = 0;
        for (Course course : courses) {
            if ("3".equals(course.getState())) { // 状态为'3'表示可选课程
                activeCourses++;
            }
        }
        
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("所授课程总数:"), gbc);
        
        gbc.gridx = 1;
        panel.add(new JLabel(String.valueOf(courseCount)), gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("可选课程数:"), gbc);
        
        gbc.gridx = 1;
        panel.add(new JLabel(String.valueOf(activeCourses)), gbc);
        
        return panel;
    }
    
}