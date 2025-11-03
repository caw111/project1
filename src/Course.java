package src;

import java.util.ArrayList;
import java.util.List;

public class Course {
    private List<User> studentList = new ArrayList<>(); //用来存放选这个课的学生
    private String teacherId ;   //这节课的老师的学工号
    private String courseName ;  //名称
    private String courseTime ;  //时间
    private String courseNumber; //课程编号
    private double courseScore ; //学分
    private int coursePeriod;    //学时

    private static int num = 1;

    public Course(String courseName , String courseTime , String courseScore , String coursePeriod ,String teacherId) {
        this.courseName = courseName;
        this.courseTime = courseTime;
        this.courseScore = Double.parseDouble(courseScore);
        this.coursePeriod = Integer.parseInt(coursePeriod);
        this.courseNumber = "C-" + num;
        this.teacherId = teacherId;
    }
    public String getTeacherId() {
        return teacherId;
    }
    public List<User> getStudentList() {
        return studentList;
    }
    public String getCourseNumber() {
        return courseNumber;
    }
    public String getCourseName() {
        return courseName;
    }
    public String getCourseTime() {
        return courseTime;
    }
    public double getCourseScore() {
        return courseScore;
    }
    public int getCoursePeriod() {
        return coursePeriod;
    }

    public void addStudentList(User student) {
        studentList.add(student);
    }

    public static void addNum() {
        num++;
    }

    public boolean isValidName() {
        //检查课程名称是否正确
        int l = courseName.length();
        boolean mask = false;
        if(l<1 || l>20) return false;
        for(int i=0;i<l;i++) {
            char ch = courseName.charAt(i);
            if(i==0 && !isLetter(ch)) return false;
            else {
                if(isLetter(ch) || ch=='_' || ch=='-' || isInteger(ch)) {
                    if(isLetter(ch)) mask = true;
                }
                else {
                    return false;
                }
            }
        }
        return mask;
    }
    public static boolean isLetter(char ch) {
        return (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z');
    }
    public static boolean isInteger(char ch) {
        return (ch >= '0' && ch <= '9');
    }

    public static boolean isValidCourseId(String courseId) {
        //检查课程编号是否正确
        return courseId.matches("^(?!C-0$)(C-)([1-9]*)\\d$");
    }

    public boolean isValidTime() {
        if( courseTime.matches("^([1-7])(_)([1-9]|1[0-4])(-)([1-9]|1[0-4])$") ) {
            String[] timeParts = courseTime.split("[_-]");
            int secondNum = Integer.parseInt(timeParts[1]);
            int thirdNum = Integer.parseInt(timeParts[2]);
            return secondNum <= thirdNum; // 满足大小关系则返回true
        }
        return false;
    }

    public boolean isOkTime() {
        //判断时间是否冲突
        CourseManager courseManager = CourseManager.getInstance();
        return courseManager.isValidTime(courseTime,teacherId);
    }

    // 验证字符串是否为合法的double（学分）
    public static boolean isValidScoreString(String scoreStr) {
        try {
            double score = Double.parseDouble(scoreStr);
            return true; // 能转换则合法
        } catch (NumberFormatException e) {
            return false; // 不能转换则非法
        }
    }

    // 验证字符串是否为合法的int（学时）
    public static boolean isValidPeriodString(String periodStr) {
        try {
            int period = Integer.parseInt(periodStr);
            return true; // 能转换则合法
        } catch (NumberFormatException e) {
            return false; // 不能转换则非法
        }
    }

    public boolean isValidCScore() {
        //检查学分是否正确
        return (courseScore > 0) && (courseScore <= 12);
    }

    public boolean isValidPeriod() {
        //检查学时是否正确
        return (coursePeriod > 0) && (coursePeriod <= 1280);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Course course = (Course) o;
        return courseNumber.equals(course.courseNumber); // 课程编号唯一，作为相等性判断依据
    }

    @Override
    public int hashCode() {
        return courseNumber.hashCode(); // 基于课程编号生成哈希值
    }
}
