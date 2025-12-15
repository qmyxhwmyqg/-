package com.teaching.ui.student;

import com.teaching.model.User;
import com.teaching.ui.common.LoginFrame;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class StudentMainFrame extends JFrame {
    private User currentUser;
    
    public StudentMainFrame(User user) {
        this.currentUser = user;
        initComponents();
    }
    
    private void initComponents() {
        setTitle("学生选课系统 - " + currentUser.getName());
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
        
        // 1. 课程选择面板
        CourseSelectPanel selectPanel = new CourseSelectPanel(currentUser);
        tabbedPane.addTab("选课", selectPanel);
        
        // 2. 我的课程面板
        MyCoursesPanel myCoursesPanel = new MyCoursesPanel(currentUser);
        tabbedPane.addTab("我的课程", myCoursesPanel);
        
        // 3. 个人信息面板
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
                // 如果获取不到实例，创建新的登录窗口
                new LoginFrame().setVisible(true);
            }
        }
    }
    
    private JPanel createInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("学号:"), gbc);
        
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
        
        return panel;
    }
}
