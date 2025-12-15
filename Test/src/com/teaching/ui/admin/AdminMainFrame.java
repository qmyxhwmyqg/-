package com.teaching.ui.admin;

import com.teaching.model.User;
import com.teaching.service.StudentManagementService;
import com.teaching.model.Course;
import com.teaching.service.CourseService;
import com.teaching.ui.common.LoginFrame;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class AdminMainFrame extends JFrame {
    private User currentUser;
    private CourseService courseService;
    private StudentManagementService studentService;
    
    // 审批面板组件
    private JTable pendingTable;
    private DefaultTableModel pendingModel;
    private JButton btnApprove;
    private JButton btnReject;
    private JButton btnRefreshPending;
    
    // 课程安排面板组件
    private JTable arrangeTable;
    private DefaultTableModel arrangeModel;
    private JTextField txtClassTime;
    private JTextField txtClassroom;
    private JButton btnArrange;
    private JButton btnRefreshArrange;
    
    public AdminMainFrame(User user) {
        this.currentUser = user;
        this.courseService = new CourseService();
        this.studentService = new StudentManagementService();  // 初始化
        initComponents();
    }
    
    private void initComponents() {
        setTitle("教学管理系统 - 管理员 - " + currentUser.getName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        
        // 创建菜单栏
        JMenuBar menuBar = new JMenuBar();
        
        // 系统菜单
        JMenu systemMenu = new JMenu("系统");
        
        JMenuItem logoutItem = new JMenuItem("退出登录");
        logoutItem.addActionListener(e -> logout());
        
        JMenuItem exitItem = new JMenuItem("退出系统");
        exitItem.addActionListener(e -> System.exit(0));
        
        systemMenu.add(logoutItem);
        systemMenu.addSeparator();
        systemMenu.add(exitItem);
        menuBar.add(systemMenu);
        
        setJMenuBar(menuBar);
        
        // 创建选项卡
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // 1. 课程审批面板
        JPanel approvePanel = createApprovePanel();
        tabbedPane.addTab("课程审批", approvePanel);
        
        // 2. 课程安排面板
        JPanel arrangePanel = createArrangePanel();
        tabbedPane.addTab("课程安排", arrangePanel);
        
        // 3. 统计面板
        JPanel statPanel = createStatPanel();
        tabbedPane.addTab("系统统计", statPanel);
        
        // 4. 个人信息
        JPanel infoPanel = createInfoPanel();
        tabbedPane.addTab("个人信息", infoPanel);
        
        add(tabbedPane);
    }
    
    // ==================== 课程审批面板 ====================
    private JPanel createApprovePanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        
        // 标题
        JLabel lblTitle = new JLabel("待审批课程列表", SwingConstants.CENTER);
        lblTitle.setFont(new Font("微软雅黑", Font.BOLD, 16));
        lblTitle.setForeground(Color.BLUE);
        panel.add(lblTitle, BorderLayout.NORTH);
        
        // 待审批课程表格
        String[] columns = {"选择", "课程号", "课程名称", "任课教师", "学分", "学时", 
                "申请类型", "当前状态"};
        pendingModel = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Boolean.class : String.class;
            }
            
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0; // 只有选择列可编辑
            }
        };
        
        pendingTable = new JTable(pendingModel);
        pendingTable.setRowHeight(30);
        pendingTable.getColumnModel().getColumn(0).setPreferredWidth(55);
        
        JScrollPane scrollPane = new JScrollPane(pendingTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        btnApprove = new JButton("批准选中");
        btnReject = new JButton("拒绝选中");
        btnRefreshPending = new JButton("刷新列表");
        
        btnApprove.addActionListener(e -> approveSelectedCourses());
        btnReject.addActionListener(e -> rejectSelectedCourses());
        btnRefreshPending.addActionListener(e -> loadPendingCourses());
        
        buttonPanel.add(btnApprove);
        buttonPanel.add(btnReject);
        buttonPanel.add(btnRefreshPending);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        // 加载数据
        loadPendingCourses();
        
        return panel;
    }
    
    private void loadPendingCourses() {
        pendingModel.setRowCount(0);
        List<Course> pendingCourses = courseService.getPendingCourses();
        
        for (Course course : pendingCourses) {
            String applyType = getApplyTypeDescription(course.getState());
            Object[] row = {
                false,  // 选择框
                course.getId(),
                course.getName(),
                course.getTeacherName(),
                course.getCreditHour(),
                course.getPeriod(),
                applyType,
                course.getStateDescription()
            };
            pendingModel.addRow(row);
        }
    }
    
    private String getApplyTypeDescription(String state) {
        switch (state) {
            case "0": return "新增课程";
            case "1": return "删除课程";
            case "2": return "修改课程";
            default: return "未知";
        }
    }
    
    private void approveSelectedCourses() {
        int rowCount = pendingModel.getRowCount();
        if (rowCount == 0) {
            JOptionPane.showMessageDialog(this, "没有待审批的课程", 
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 获取选中的课程
        java.util.List<String> selectedCourses = new java.util.ArrayList<>();
        java.util.List<String> courseStates = new java.util.ArrayList<>();
        
        for (int i = 0; i < rowCount; i++) {
            Boolean isSelected = (Boolean) pendingModel.getValueAt(i, 0);
            if (isSelected != null && isSelected) {
                String courseId = (String) pendingModel.getValueAt(i, 1);
                String courseState = (String) pendingModel.getValueAt(i, 6);
                selectedCourses.add(courseId);
                
                // 根据申请类型决定批准后的状态
                String newState = "";
                if (courseState.equals("删除课程")) {
                    newState = "5";  // 已删除
                } else {
                    newState = "3";  // 可选
                }
                courseStates.add(newState);
            }
        }
        
        if (selectedCourses.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请先选择要批准的课程", 
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "确定要批准选中的 " + selectedCourses.size() + " 门课程吗？", 
            "确认批准", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            // 批量更新课程状态
            boolean success = courseService.batchApproveCourses(
                selectedCourses.toArray(new String[0]), 
                courseStates.toArray(new String[0]));
            
            if (success) {
                JOptionPane.showMessageDialog(this, 
                    "成功批准 " + selectedCourses.size() + " 门课程", 
                    "成功", JOptionPane.INFORMATION_MESSAGE);
                loadPendingCourses();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "批准失败，请稍后重试", 
                    "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void rejectSelectedCourses() {
        int rowCount = pendingModel.getRowCount();
        if (rowCount == 0) {
            JOptionPane.showMessageDialog(this, "没有待审批的课程", 
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 获取选中的课程
        java.util.List<String> selectedCourses = new java.util.ArrayList<>();
        
        for (int i = 0; i < rowCount; i++) {
            Boolean isSelected = (Boolean) pendingModel.getValueAt(i, 0);
            if (isSelected != null && isSelected) {
                String courseId = (String) pendingModel.getValueAt(i, 1);
                selectedCourses.add(courseId);
            }
        }
        
        if (selectedCourses.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请先选择要拒绝的课程", 
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "确定要拒绝选中的 " + selectedCourses.size() + " 门课程申请吗？", 
            "确认拒绝", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            // 批量拒绝申请（状态改为6）
            boolean success = courseService.batchUpdateCourseState(
                selectedCourses.toArray(new String[0]), "6");
            
            if (success) {
                JOptionPane.showMessageDialog(this, 
                    "成功拒绝 " + selectedCourses.size() + " 门课程申请", 
                    "成功", JOptionPane.INFORMATION_MESSAGE);
                loadPendingCourses();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "拒绝失败，请稍后重试", 
                    "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // ==================== 课程安排面板 ====================
    private JPanel createArrangePanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        
        // 顶部面板：搜索和安排表单
        JPanel topPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // 搜索课程
        gbc.gridx = 0;
        gbc.gridy = 0;
        topPanel.add(new JLabel("搜索课程:"), gbc);
        
        gbc.gridx = 1;
        JTextField txtSearch = new JTextField(15);
        topPanel.add(txtSearch, gbc);
        
        gbc.gridx = 2;
        JButton btnSearch = new JButton("搜索");
        btnSearch.addActionListener(e -> searchCourses(txtSearch.getText()));
        topPanel.add(btnSearch, gbc);
        
        gbc.gridx = 3;
        btnRefreshArrange = new JButton("刷新");
        btnRefreshArrange.addActionListener(e -> loadArrangeCourses());
        topPanel.add(btnRefreshArrange, gbc);
        
        // 安排表单
        gbc.gridx = 0;
        gbc.gridy = 1;
        topPanel.add(new JLabel("上课时间:"), gbc);
        
        gbc.gridx = 1;
        txtClassTime = new JTextField(20);
        txtClassTime.setText("周一 1-2节");
        topPanel.add(txtClassTime, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        topPanel.add(new JLabel("上课地点:"), gbc);
        
        gbc.gridx = 1;
        txtClassroom = new JTextField(15);
        txtClassroom.setText("逸夫楼201");
        topPanel.add(txtClassroom, gbc);
        
        gbc.gridx = 2;
        gbc.gridy = 2;
        btnArrange = new JButton("安排选中课程");
        btnArrange.addActionListener(e -> arrangeSelectedCourses());
        topPanel.add(btnArrange, gbc);
        
        panel.add(topPanel, BorderLayout.NORTH);
        
        // 课程表格
        String[] columns = {"选择", "课程号", "课程名称", "任课教师", "学分", 
                          "当前时间", "当前地点", "状态"};
        arrangeModel = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Boolean.class : String.class;
            }
            
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0; // 只有选择列可编辑
            }
        };
        
        arrangeTable = new JTable(arrangeModel);
        arrangeTable.setRowHeight(30);
        arrangeTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        
        JScrollPane scrollPane = new JScrollPane(arrangeTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // 加载数据
        loadArrangeCourses();
        
        return panel;
    }
    
    private void loadArrangeCourses() {
        arrangeModel.setRowCount(0);
        
        try {
            // 使用 getAllCourses 然后过滤
            List<Course> allCourses = courseService.getAllCourses();
            
            for (Course course : allCourses) {
                String state = course.getState();
                // 只显示状态为3（可选）或4（等待安排）的课程
                if ("3".equals(state) || "4".equals(state)) {
                    Object[] row = {
                        false,  // 选择框
                        course.getId(),
                        course.getName(),
                        course.getTeacherName(),
                        course.getCreditHour(),
                        course.getClassTime() != null ? course.getClassTime() : "未安排",
                        course.getClassroom() != null ? course.getClassroom() : "未安排",
                        getStateDescription(state)
                    };
                    arrangeModel.addRow(row);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "加载课程数据时出错: " + e.getMessage(), 
                "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    // 辅助方法：根据状态码获取描述
    private String getStateDescription(String state) {
        switch (state) {
            case "0": return "新增申请";
            case "1": return "删除申请";
            case "2": return "修改申请";
            case "3": return "可选";
            case "4": return "等待安排";
            case "5": return "已删除";
            case "6": return "拒绝申请";
            default: return "未知";
        }
    }
    private void searchCourses(String keyword) {
        // 简单的搜索实现
        if (keyword == null || keyword.trim().isEmpty()) {
            loadArrangeCourses();
            return;
        }
        
        keyword = keyword.trim().toLowerCase();
        int rowCount = arrangeModel.getRowCount();
        
        for (int i = 0; i < rowCount; i++) {
            String courseId = (String) arrangeModel.getValueAt(i, 1);
            String courseName = (String) arrangeModel.getValueAt(i, 2);
            String teacherName = (String) arrangeModel.getValueAt(i, 3);
            
            boolean match = courseId.toLowerCase().contains(keyword) ||
                           courseName.toLowerCase().contains(keyword) ||
                           teacherName.toLowerCase().contains(keyword);
            
            arrangeTable.setRowSelectionInterval(i, i);
            if (match) {
                arrangeTable.scrollRectToVisible(
                    arrangeTable.getCellRect(i, 0, true));
                break;
            }
        }
    }
    
    private void arrangeSelectedCourses() {
        String classTime = txtClassTime.getText().trim();
        String classroom = txtClassroom.getText().trim();
        
        if (classTime.isEmpty() || classroom.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "请填写上课时间和上课地点", 
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 获取选中的课程
        java.util.List<String> selectedCourses = new java.util.ArrayList<>();
        
        for (int i = 0; i < arrangeModel.getRowCount(); i++) {
            Boolean isSelected = (Boolean) arrangeModel.getValueAt(i, 0);
            if (isSelected != null && isSelected) {
                String courseId = (String) arrangeModel.getValueAt(i, 1);
                selectedCourses.add(courseId);
            }
        }
        
        if (selectedCourses.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "请先选择要安排的课程", 
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "确定要为选中的 " + selectedCourses.size() + " 门课程\n" +
            "安排时间：" + classTime + " 地点：" + classroom + " 吗？", 
            "确认安排", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            // 更新课程安排
            boolean success = courseService.arrangeCourses(
                selectedCourses.toArray(new String[0]), 
                classTime, classroom);
            
            if (success) {
                JOptionPane.showMessageDialog(this, 
                    "成功安排 " + selectedCourses.size() + " 门课程", 
                    "成功", JOptionPane.INFORMATION_MESSAGE);
                loadArrangeCourses();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "安排失败，请稍后重试", 
                    "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // ==================== 统计面板 ====================
    private JPanel createStatPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // 获取统计数据
        Map<String, Integer> stats = courseService.getSystemStatistics();
        
        panel.add(createStatCard("总课程数", 
            String.valueOf(stats.getOrDefault("totalCourses", 0)), 
            new Color(70, 130, 180)));
        panel.add(createStatCard("可选课程", 
            String.valueOf(stats.getOrDefault("availableCourses", 0)), 
            new Color(60, 179, 113)));
        panel.add(createStatCard("待审批课程", 
            String.valueOf(stats.getOrDefault("pendingCourses", 0)), 
            new Color(255, 140, 0)));
        panel.add(createStatCard("待安排课程", 
            String.valueOf(stats.getOrDefault("arrangeCourses", 0)), 
            new Color(220, 20, 60)));
        
        return panel;
    }
    
    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        card.setBackground(Color.WHITE);
        
        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        lblTitle.setForeground(Color.GRAY);
        
        JLabel lblValue = new JLabel(value, SwingConstants.CENTER);
        lblValue.setFont(new Font("微软雅黑", Font.BOLD, 32));
        lblValue.setForeground(color);
        
        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        
        // 添加悬停效果
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color, 2),
                    BorderFactory.createEmptyBorder(14, 14, 14, 14)));
            }
            
            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)));
            }
        });
        
        return card;
    }
    
    // ==================== 个人信息面板 ====================
    private JPanel createInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("工号:"), gbc);
        
        gbc.gridx = 1;
        JLabel lblId = new JLabel(currentUser.getId());
        lblId.setFont(new Font("微软雅黑", Font.BOLD, 14));
        panel.add(lblId, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("姓名:"), gbc);
        
        gbc.gridx = 1;
        JLabel lblName = new JLabel(currentUser.getName());
        lblName.setFont(new Font("微软雅黑", Font.BOLD, 14));
        panel.add(lblName, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("用户名:"), gbc);
        
        gbc.gridx = 1;
        JLabel lblUsername = new JLabel(currentUser.getUsername());
        lblUsername.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        panel.add(lblUsername, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("角色:"), gbc);
        
        gbc.gridx = 1;
        JLabel lblRole = new JLabel("系统管理员");
        lblRole.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        lblRole.setForeground(Color.BLUE);
        panel.add(lblRole, gbc);
        
        return panel;
    }
    
    // ==================== 退出登录 ====================
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "确定要退出登录吗？", "确认退出", 
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            
            LoginFrame loginFrame = LoginFrame.getInstance();
            if (loginFrame != null) {
                loginFrame.showLogin();
            } else {
                new LoginFrame().setVisible(true);
            }
        }
    }
    private JPanel createCourseManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 功能按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.add(new JButton("新增课程"));
        buttonPanel.add(new JButton("修改课程"));
        buttonPanel.add(new JButton("删除课程"));
        buttonPanel.add(new JButton("查询课程"));
        buttonPanel.add(new JButton("打印课程清单"));
        
        panel.add(buttonPanel, BorderLayout.NORTH);
        
        // 课程表格
        String[] columns = {"课程号", "课程名称", "任课教师", "学分", "学时", "状态"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        
        return panel;
    }
    private void printGradeReport(DefaultTableModel model, String reportTitle, String additionalInfo) {
        try {
            // 创建HTML格式的报表
            StringBuilder html = new StringBuilder();
            html.append("<html><head><title>成绩单</title>");
            html.append("<style>");
            html.append("body { font-family: 微软雅黑, Arial, sans-serif; }");
            html.append("h2 { color: #333; text-align: center; }");
            html.append("h3 { color: #555; }");
            html.append("table { border-collapse: collapse; width: 100%; margin: 20px 0; }");
            html.append("th { background-color: #4CAF50; color: white; padding: 10px; text-align: center; }");
            html.append("td { border: 1px solid #ddd; padding: 8px; text-align: left; }");
            html.append("tr:nth-child(even) { background-color: #f2f2f2; }");
            html.append(".summary { margin-top: 20px; padding: 15px; background-color: #e8f5e8; border-radius: 5px; }");
            html.append(".footer { margin-top: 30px; text-align: right; font-style: italic; color: #666; }");
            html.append("</style>");
            html.append("</head><body>");
            
            // 标题
            html.append("<h2>").append(reportTitle).append("</h2>");
            
            // 附加信息
            if (additionalInfo != null && !additionalInfo.isEmpty()) {
                html.append("<div style='text-align: center; margin-bottom: 20px;'>")
                    .append(additionalInfo)
                    .append("</div>");
            }
            
            // 统计信息（如果有成绩列）
            int totalStudents = model.getRowCount();
            int hasGradeCount = 0;
            float totalGrade = 0;
            float maxGrade = 0;
            float minGrade = 100;
            int excellent = 0, good = 0, medium = 0, pass = 0, fail = 0;
            
            // 查找成绩列的索引
            int gradeColumnIndex = -1;
            for (int i = 0; i < model.getColumnCount(); i++) {
                if (model.getColumnName(i).contains("成绩") || model.getColumnName(i).contains("分数") || 
                    model.getColumnName(i).contains("Grade") || model.getColumnName(i).contains("Score")) {
                    gradeColumnIndex = i;
                    break;
                }
            }
            
            // 如果有成绩列，计算统计信息
            if (gradeColumnIndex >= 0) {
                for (int i = 0; i < totalStudents; i++) {
                    Object gradeObj = model.getValueAt(i, gradeColumnIndex);
                    if (gradeObj != null && !gradeObj.toString().trim().isEmpty()) {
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
            }
            
            // 如果有成绩数据，显示统计摘要
            if (gradeColumnIndex >= 0 && hasGradeCount > 0) {
                html.append("<div class='summary'>");
                html.append("<h3>成绩统计摘要</h3>");
                html.append("<p>总人数: ").append(totalStudents).append(" 人 | ")
                    .append("已录入成绩: ").append(hasGradeCount).append(" 人 | ")
                    .append("未录入成绩: ").append(totalStudents - hasGradeCount).append(" 人</p>");
                html.append("<p>平均成绩: ").append(String.format("%.2f", totalGrade / hasGradeCount)).append(" | ")
                    .append("最高分: ").append(String.format("%.2f", maxGrade)).append(" | ")
                    .append("最低分: ").append(String.format("%.2f", minGrade)).append("</p>");
                html.append("<p>成绩分布: ")
                    .append("优秀(≥90): ").append(excellent).append("人 | ")
                    .append("良好(80-89): ").append(good).append("人 | ")
                    .append("中等(70-79): ").append(medium).append("人 | ")
                    .append("及格(60-69): ").append(pass).append("人 | ")
                    .append("不及格(<60): ").append(fail).append("人</p>");
                html.append("</div>");
            }
            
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
                    if (j == gradeColumnIndex && gradeColumnIndex >= 0) {
                        try {
                            if (cellValue != null && !cellValue.isEmpty()) {
                                float grade = Float.parseFloat(cellValue);
                                if (grade < 60) {
                                    html.append("<td style='color: red; font-weight: bold;'>").append(cellValue).append("</td>");
                                } else if (grade >= 90) {
                                    html.append("<td style='color: green; font-weight: bold;'>").append(cellValue).append("</td>");
                                } else {
                                    html.append("<td>").append(cellValue).append("</td>");
                                }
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
            html.append("<p>打印人：系统管理员</p>");
            html.append("</div>");
            
            html.append("</body></html>");
            
            // 显示打印预览
            JEditorPane editorPane = new JEditorPane("text/html", html.toString());
            editorPane.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(editorPane);
            scrollPane.setPreferredSize(new Dimension(900, 600));
            
            JOptionPane.showMessageDialog(this, scrollPane, 
                reportTitle + " - 打印预览", JOptionPane.INFORMATION_MESSAGE);
            
            // 提供保存为HTML文件选项
            int option = JOptionPane.showConfirmDialog(this, 
                "是否将成绩单保存为HTML文件？", "保存文件", 
                JOptionPane.YES_NO_OPTION);
                
            if (option == JOptionPane.YES_OPTION) {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setDialogTitle("保存成绩单");
                fileChooser.setSelectedFile(new java.io.File(reportTitle + ".html"));
                
                if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                    java.io.File file = fileChooser.getSelectedFile();
                    java.io.PrintWriter writer = new java.io.PrintWriter(file, "UTF-8");
                    writer.write(html.toString());
                    writer.close();
                    
                    JOptionPane.showMessageDialog(this, 
                        "成绩单已保存到: " + file.getAbsolutePath(), 
                        "保存成功", JOptionPane.INFORMATION_MESSAGE);
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "打印失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 重载方法，简化调用
    private void printGradeReport(DefaultTableModel model, String reportTitle) {
        printGradeReport(model, reportTitle, "");
    }
}
