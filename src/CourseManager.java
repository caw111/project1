package src;

import java.util.*;

import static src.Print.print;
import static src.Print.println;

public class CourseManager {
    private static CourseManager instance ;
    private static List<User> teacherlist = new ArrayList<>();              //用来存放老师的列表
    private static Map<User,Boolean> teacherMap = new HashMap<>();          //判断老师是否出现
    private static Map<String , Course> num2CourseMap = new HashMap<>();    //从课程编号来找课程
    private static Map<Course , Boolean> courseMap = new HashMap<>();      //判断所有课程是否出现过

    //单例模式
    private CourseManager() {} // 私有构造函数

    public static CourseManager getInstance() {
        if (instance == null) {
            instance = new CourseManager();
        }
        return instance;
    }

    public Course getCourse(String courseId) {
        //通过课程id获得课程
        return num2CourseMap.get(courseId);
    }

    public boolean isValidTime(String timesString, String teacherId) {
        //判断时间是否正确
        String[] timeString = timesString.split("[_-]");
        int[] time = new int[3];
        for(int i=0;i<3;i++) {
            time[i] = Integer.parseInt(timeString[i]);
        }
        UserManager userManager = UserManager.getInstance();
        User teacher = userManager.getUser(teacherId);
        int[][] timeMap = teacher.getTime();
        for(int i=time[1];i<=time[2];i++) {
            if(timeMap[time[0]][i] == 1) return false;
        }
        return true;
    }
    public void timeUpdate(String timesString,String teacherId) {
        //调整时间表
        String[] timeString = timesString.split("[_-]");
        int[] time = new int[3];
        for(int i=0;i<3;i++) {
            time[i] = Integer.parseInt(timeString[i]);
        }
        UserManager userManager = UserManager.getInstance();
        User teacher = userManager.getUser(teacherId);
        int[][] timeMap = teacher.getTime();
        for(int i=time[1];i<=time[2];i++) {
            timeMap[time[0]][i] = 1;
        }
    }

    public boolean isCourseNameExist(String name , List<Course> list) {
        //检查课程的名称是否已经出现
        for(Course course : list) {
            if(name.equals(course.getCourseName())) return true;
        }
        return false;
    }

    public void createCourse(Course course , User teacher) {
        //创建课程
        List<Course> list = teacher.getUserCourseList();
        if( teacherMap.get(teacher) == null) {
            teacherMap.put(teacher,true);
            teacherlist.add(teacher);
        }

        int courseNum = list.size();
        if (courseNum == 10) {
            println("Course count reaches limit");
            return;
        }
        if (!course.isValidName()) {
            println("Illegal course name");
            return;
        }
        if (isCourseNameExist(course.getCourseName(), list)) {
            println("Course name exists");
            return;
        }
        if (!course.isValidTime()) {
            println("Illegal course time");
            return;
        }
        if (!course.isOkTime()) {
            println("Course time conflicts");
            return;
        }
        if (!course.isValidCScore()) {
            println("Illegal course credit");
            return;
        }
        if (!course.isValidPeriod()) {
            println("Illegal course period");
            return;
        }
        teacher.addCourse(course);
        timeUpdate(course.getCourseTime(), teacher.getId());
        num2CourseMap.put(course.getCourseNumber(), course);
        courseMap.put(course,true);
        Course.addNum();
        println("Create course success (courseId: " + course.getCourseNumber() + ")");
    }

    public boolean isHasCourse(User teacher) {
        //判断是否老师是否有课程
        List<Course> list = teacher.getUserCourseList();
        return !list.isEmpty();
    }
    public boolean hasAnyCourse() {
        // 检查所有老师的课程列表是否均为空
        for (User teacher : teacherlist) {
            if (!teacher.getUserCourseList().isEmpty()) {
                return true; // 存在至少一门课程
            }
        }
        return false; // 所有老师均无课程
    }
    public void printTeacherCourse(User teacher) {
        //打印这位老师的课程
        List<Course> list = teacher.getUserCourseList();
        for(Course course : list) {
            println(course.getCourseNumber()+" "+course.getCourseName()+" "
                    +course.getCourseTime()+" "+course.getCourseScore()+" "+course.getCoursePeriod());
        }
    }
    public void printTeacherCourse_2(User teacher) {
        List<Course> list = teacher.getUserCourseList();
        for(Course course : list) {
            println(teacher.getName() +" "+course.getCourseNumber()+" "
                    +course.getCourseName()+" " +course.getCourseTime()+" "
                    +course.getCourseScore()+" " +course.getCoursePeriod());
        }
    }

    public void listSort() {
        //对老师的列表进行排序
        Comparator<User> nameComparator = Comparator.comparing(User::getName);
        teacherlist.sort(nameComparator);
    }

    public void printAllCourse() {
        //打印所有老师的课程
        listSort();
        for(User teacher : teacherlist) {
            printTeacherCourse_2(teacher);
        }
    }

    public boolean isCourseExist(Course course) {
        //判断这门课程是否存在
        courseMap.putIfAbsent(course, false);
        return courseMap.get(course);
    }
    public boolean isSameCourse(Course course1 , Course course2) {
        //判断两节课是否一样
        return course1.getCourseNumber().equals(course2.getCourseNumber());
    }

    public void remove(Course course) {
        //在courseManager中移出course的存在
        courseMap.put(course,false);
        num2CourseMap.put(course.getCourseNumber(),null);
    }

}
