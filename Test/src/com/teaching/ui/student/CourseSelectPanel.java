package com.teaching.ui.student;

import com.teaching.model.Course;
import com.teaching.model.User;
import com.teaching.service.CourseService;
import com.teaching.service.SelectService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CourseSelectPanel extends JPanel {
    private User currentUser;
    private CourseService courseService;
    private SelectService selectService;
    
    private JTable courseTable;
    private DefaultTableModel tableModel;
    private JButton btnSelect;
    private JButton btnDrop;
    private JButton btnRefresh;
    private JTextField txtSearch;
    
    public CourseSelectPanel(User user) {
        this.currentUser = user;
        this.courseService = new CourseService();
        this.selectService = new SelectService();
        
        initComponents();
        loadCourseData();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(5, 5));
        
        // 搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("课程搜索:"));
        txtSearch = new JTextField(20);
        searchPanel.add(txtSearch);
        
        btnRefresh = new JButton("刷新");
        btnRefresh.addActionListener(e -> loadCourseData());
        searchPanel.add(btnRefresh);
        
        add(searchPanel, BorderLayout.NORTH);
        
        // 课程表格
        String[] columns = {"课程号", "课程名称", "任课教师", "学分", "学时", 
                          "上课时间", "上课地点", "状态"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        courseTable = new JTable(tableModel);
        courseTable.setRowHeight(25);
        courseTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane scrollPane = new JScrollPane(courseTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btnSelect = new JButton("选课");
        btnDrop = new JButton("退课");
        
        btnSelect.addActionListener(e -> selectCourse());
        btnDrop.addActionListener(e -> dropCourse());
        
        buttonPanel.add(btnSelect);
        buttonPanel.add(btnDrop);
        
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void loadCourseData() {
        tableModel.setRowCount(0);
        List<Course> courses = courseService.getAvailableCourses();  
        
        for (Course course : courses) {
            Object[] row = {
                course.getId(),
                course.getName(),
                course.getTeacherName(),
                course.getCreditHour(),
                course.getPeriod(),
                course.getClassTime(),
                course.getClassroom(),
                course.getStateDescription()
            };
            tableModel.addRow(row);
        }
    }
    
    private void selectCourse() {
        int selectedRow = courseTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要选的课程！", 
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String courseId = (String) tableModel.getValueAt(selectedRow, 0);
        String courseName = (String) tableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "确定要选《" + courseName + "》课程吗？", 
            "确认选课", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            // 使用 CourseService 的新方法
            boolean success = courseService.selectCourse(currentUser.getId(), courseId);
            if (success) {
                JOptionPane.showMessageDialog(this, "选课成功！", 
                    "成功", JOptionPane.INFORMATION_MESSAGE);
                loadCourseData();
            } else {
                JOptionPane.showMessageDialog(this, "选课失败！可能已选过该课程。", 
                    "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void dropCourse() {
        int selectedRow = courseTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要退的课程！", 
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String courseId = (String) tableModel.getValueAt(selectedRow, 0);
        String courseName = (String) tableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "确定要退选《" + courseName + "》课程吗？", 
            "确认退课", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            // 使用 CourseService 的新方法
            boolean success = courseService.dropCourse(currentUser.getId(), courseId);
            if (success) {
                JOptionPane.showMessageDialog(this, "退课成功！", 
                    "成功", JOptionPane.INFORMATION_MESSAGE);
                loadCourseData();
            } else {
                JOptionPane.showMessageDialog(this, "退课失败！请稍后重试。", 
                    "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}