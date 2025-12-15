package com.teaching.model;

import java.io.Serializable;
import com.teaching.model.Course;

public class Course implements Serializable {
    private String id;
    private String name;
    private String teacherId;
    private String teacherName;
    private int creditHour;
    private int period;
    private String classTime;
    private String classroom;
    private String intro;
    private String state;
    private String stateDescription;
    
    // 构造方法
    public Course() {}
    
    public Course(String id, String name, String teacherId, int creditHour, 
                  int period, String state) {
        this.id = id;
        this.name = name;
        this.teacherId = teacherId;
        this.creditHour = creditHour;
        this.period = period;
        this.state = state;
    }
    
    // Getter和Setter方法
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }
    
    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }
    
    public int getCreditHour() { return creditHour; }
    public void setCreditHour(int creditHour) { this.creditHour = creditHour; }
    
    public int getPeriod() { return period; }
    public void setPeriod(int period) { this.period = period; }
    
    public String getClassTime() { return classTime; }
    public void setClassTime(String classTime) { this.classTime = classTime; }
    
    public String getClassroom() { return classroom; }
    public void setClassroom(String classroom) { this.classroom = classroom; }
    
    public String getIntro() { return intro; }
    public void setIntro(String intro) { this.intro = intro; }
    
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    
    public String getStateDescription() { return stateDescription; }
    public void setStateDescription(String stateDescription) { 
        this.stateDescription = stateDescription; 
    }
    
    @Override
    public String toString() {
        return name + " (" + id + ")";
    }
    
}