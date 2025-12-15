package com.teaching.ui.common;

import com.teaching.service.UserService;
import com.teaching.model.User;
import com.teaching.util.MD5Util;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbUserType;
    private JButton btnLogin;
    private JButton btnCancel;
    
    private UserService userService = new UserService();
    private static LoginFrame instance; // 添加静态实例
    
    public LoginFrame() {
        initComponents();
        setLocationRelativeTo(null);
        instance = this; // 保存实例
    }
    
    // 添加静态方法获取实例
    public static LoginFrame getInstance() {
        return instance;
    }
    
    // 添加重新显示登录窗口的方法
    public void showLogin() {
        txtUsername.setText("");
        txtPassword.setText("");
        cmbUserType.setSelectedIndex(0);
        setVisible(true);
    }
    
    private void initComponents() {
        setTitle("教学管理系统 - 登录");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setResizable(false);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // 标题
        JLabel lblTitle = new JLabel("教学管理系统", SwingConstants.CENTER);
        lblTitle.setFont(new Font("微软雅黑", Font.BOLD, 24));
        lblTitle.setForeground(new Color(0, 102, 204));
        mainPanel.add(lblTitle, BorderLayout.NORTH);
        
        // 中心面板
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("用户登录"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // 用户名
        gbc.gridx = 0;
        gbc.gridy = 0;
        centerPanel.add(new JLabel("用户名:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        txtUsername = new JTextField(15);
        centerPanel.add(txtUsername, gbc);
        
        // 密码
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        centerPanel.add(new JLabel("密码:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        txtPassword = new JPasswordField(15);
        centerPanel.add(txtPassword, gbc);
        
        // 用户类型
        gbc.gridx = 0;
        gbc.gridy = 2;
        centerPanel.add(new JLabel("用户类型:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        String[] userTypes = {"学生", "教师", "教务管理员"};
        cmbUserType = new JComboBox<>(userTypes);
        centerPanel.add(cmbUserType, gbc);
        
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btnLogin = new JButton("登录");
        btnCancel = new JButton("取消");
        
        btnLogin.setPreferredSize(new Dimension(100, 30));
        btnCancel.setPreferredSize(new Dimension(100, 30));
        
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });
        
        btnCancel.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        
        buttonPanel.add(btnLogin);
        buttonPanel.add(btnCancel);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // 回车键登录
        getRootPane().setDefaultButton(btnLogin);
    }
    
    private void login() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        int userType = cmbUserType.getSelectedIndex() + 1;
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "用户名和密码不能为空！", 
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 加密密码
        String encryptedPassword = MD5Util.encrypt(password);
        System.out.println("尝试登录 - 用户: " + username + ", 加密密码: " + encryptedPassword);
        
        // 方法1：使用用户类型登录
        User user = userService.login(username, encryptedPassword, String.valueOf(userType));
        
        // 方法2：如果方法1失败，尝试通用登录
        if (user == null) {
            System.out.println("类型特定登录失败，尝试通用登录...");
            user = userService.login(username, encryptedPassword);
        }
        
        if (user != null) {
            System.out.println("登录成功 - 用户: " + user.getName() + ", 类型: " + user.getType());
            setVisible(false); // 隐藏登录窗口
            
            switch (user.getType()) {
                case "1":
                    new com.teaching.ui.student.StudentMainFrame(user).setVisible(true);
                    break;
                case "2":
                    new com.teaching.ui.teacher.TeacherMainFrame(user).setVisible(true);
                    break;
                case "3":
                    new com.teaching.ui.admin.AdminMainFrame(user).setVisible(true);
                    break;
                default:
                    JOptionPane.showMessageDialog(this, "用户角色未知！", 
                        "错误", JOptionPane.ERROR_MESSAGE);
                    setVisible(true);
                    break;
            }
        } else {
            System.out.println("登录失败 - 用户名或密码错误");
            JOptionPane.showMessageDialog(this, "用户名或密码错误！", 
                "错误", JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
            txtPassword.requestFocus();
        }
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginFrame().setVisible(true);
            }
        });
    }
}