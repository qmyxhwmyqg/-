package com.teaching.ui.student;

import com.teaching.model.User;
import com.teaching.service.SelectService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class MyCoursesPanel extends JPanel {
    private User currentUser;
    private SelectService selectService;
    
    private JTable courseTable;
    private DefaultTableModel tableModel;
    private JButton btnRefresh;
    
    public MyCoursesPanel(User user) {
        this.currentUser = user;
        this.selectService = new SelectService();
        
        initComponents();
        loadMyCourses();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(5, 5));
        
        // 标题
        JLabel lblTitle = new JLabel("我的课程", SwingConstants.CENTER);
        lblTitle.setFont(new Font("微软雅黑", Font.BOLD, 18));
        add(lblTitle, BorderLayout.NORTH);
        
        // 课程表格
        String[] columns = {"课程号", "课程名称", "任课教师", "学分", "学时", 
                          "上课时间", "上课地点", "成绩"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        courseTable = new JTable(tableModel);
        courseTable.setRowHeight(25);
        
        JScrollPane scrollPane = new JScrollPane(courseTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnRefresh = new JButton("刷新");
        btnRefresh.addActionListener(e -> loadMyCourses());
        
        buttonPanel.add(btnRefresh);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void loadMyCourses() {
        tableModel.setRowCount(0);
        List<Map<String, Object>> myCourses = selectService.getMyCourses(currentUser.getId());
        
        for (Map<String, Object> course : myCourses) {
            Object[] row = {
                course.get("COURSE_ID"),
                course.get("COURSE_NAME"),
                course.get("TEACHER_NAME"),
                course.get("CREDIT_HOUR"),
                course.get("PERIOD"),
                course.get("CLASSTIME"),
                course.get("CLASSROOM"),
                course.get("SCORE") == null ? "未出成绩" : course.get("SCORE")
            };
            tableModel.addRow(row);
        }
    }
    private void printSchedule() {
        // 获取学生课表数据
        List<Map<String, Object>> myCourses = selectService.getMyCourses(currentUser.getId());
        
        if (myCourses.isEmpty()) {
            JOptionPane.showMessageDialog(this, "暂无课程数据", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 生成课表HTML
        StringBuilder html = new StringBuilder();
        html.append("<html><head><title>学生课表</title></head><body>");
        html.append("<h2>").append(currentUser.getName()).append(" 的课程表</h2>");
        html.append("<table border='1' cellpadding='5' cellspacing='0'>");
        html.append("<tr><th>课程号</th><th>课程名称</th><th>任课教师</th><th>上课时间</th><th>上课地点</th><th>学分</th></tr>");
        
        for (Map<String, Object> course : myCourses) {
            html.append("<tr>");
            html.append("<td>").append(course.get("COURSE_ID")).append("</td>");
            html.append("<td>").append(course.get("COURSE_NAME")).append("</td>");
            html.append("<td>").append(course.get("TEACHER_NAME")).append("</td>");
            html.append("<td>").append(course.get("CLASSTIME")).append("</td>");
            html.append("<td>").append(course.get("CLASSROOM")).append("</td>");
            html.append("<td>").append(course.get("CREDIT_HOUR")).append("</td>");
            html.append("</tr>");
        }
        
        html.append("</table></body></html>");
        
        // 显示打印预览
        // ... 类似教师打印功能的实现
    }
}