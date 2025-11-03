package src;

import static src.Print.println;
import src.UserManager;

import java.util.ArrayList;
import java.util.List;

public class User {
    private String identity ; //身份
    private String Id; //学工号
    private String name;
    private Password password;
    private Password password2;
    private int[][] time = new int[8][15];
    private List<Course> userCourseList = new ArrayList<>();

    public User( String Id , String name , Password password , String identity) {
        this.identity = identity;
        this.Id = Id;
        this.password = password;
        this.password2 = password;
        this.name = name;
    }

    public User( String Id , String name , String passwordString , String identity) {
        Password password = new Password(passwordString);
        this.identity = identity;
        this.Id = Id;
        this.password = password;
        this.password2 = password;
        this.name = name;
    }

    public User(User original) {
        this.identity = original.identity; // 复制身份
        this.Id = original.Id; // 复制学工号
        this.name = original.name; // 复制姓名
        // 深拷贝Password对象（避免原对象和副本共享同一Password引用）
        this.password = new Password(original.password.getPassword());
        this.password2 = new Password(original.password2.getPassword());
    }

    public User( String Id , String name , String passwordString ,String passwordString2, String identity) {
        Password password = new Password(passwordString);
        Password password2 = new Password(passwordString2);
        this.identity = identity;
        this.Id = Id;
        this.password = password;
        this.password2 = password2;
        this.name = name;
    }

    public boolean isTeacher() {
        return identity.equals("Teacher");
    }
    public boolean isStudent() {
        return identity.equals("Student");
    }
    public boolean isAdministrator() {
        return identity.equals("Administrator");
    }

    public void addCourse(Course course) {
        userCourseList.add(course);
    }

    public int[][] getTime() {
        return this.time;
    }

    public String getName() {
        return this.name;
    }

    public String getId() {
        return this.Id;
    }
    public Password getPassword() {
        return this.password;
    }
    public String getIdentity() {
        return this.identity;
    }
    public List<Course> getUserCourseList() {
        return this.userCourseList;
    }

    public boolean isValidUser() {
        //判断这个用户是否是正确的
        if(!isValidId()) {
            //println(Id);
            println("Illegal user id");
            return false;
        }
        if(isExist()) {
            println("User id exists");
            return false;
        }
        if(!isValidName()) {
            println("Illegal user name");
            return false;
        }
        if(!isValidPassword()) {
            println("Illegal password");
            return false;
        }
        if(!isSamePassword()) {
            println("Passwords do not match");
            return false;
        }
        if(!isValidIdentity()) {
            println("Illegal identity");
            return false;
        }
        return true;
    }

    public boolean isExist() {
        //判断用户是否已注册
        UserManager userManager = UserManager.getInstance();
        return userManager.userIsExist(this.Id);
    }

    public boolean isValidPassword() {
        //检查密码是否正确
        return this.password.isValidPassword();
    }

    public boolean isValidName() {
        //检查姓名是否合理
        String name = this.name;
        int l = name.length();
        if(l<4 || l>16 || name.charAt(0) =='_') return false;
        for(int i=1;i<l;i++) {
            char c = name.charAt(i);
            if((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c =='_')) continue;
            else return false;
        }
        return true;
    }

    public boolean isValidId() {
        //检查学号是否合理
        int l = this.Id.length();
        if( l < 5 || l > 9) return false;
        ValidId validId = new ValidId();
        for (int i = 0; i < 3; i++) {
            if (this.Id.matches(validId.stuId[i])) return true;
        }
        if (this.Id.matches((validId.teacherId))) return true;
        if (this.Id.matches(validId.adId)) return true;
        return false;
    }

    public boolean isValidIdentity() {
        //检查身份是否合理
        String s = identity;
        return s.equals("Student") || s.equals("Teacher") || s.equals("Administrator");
    }

    public boolean isSamePassword() {
        //检查两次的密码是否一样
        return (this.password.getPassword()).equals(this.password2.getPassword());
    }

    public void printUserInfo() {
        //打印用户的相关信息
        println("User id: " + Id);
        println("Name: " + name);
        println("Type: " + identity);
        println("Print information success");
    }

    public static class ValidId {
        //正确的学号的正则表达式
        public String[] stuId = {
                "^(19|2[0-4])(0[1-9]|[1-3][0-9]|4[0-3])([1-6])(00[1-9]|0[1-9]\\d|[1-9]\\d{2})$",
                "^(SY|ZY)(2[1-4])(0[1-9]|[1-3][0-9]|4[0-3])([1-6])(0[1-9]|[1-9]\\d)$",
                "^BY(19|2[0-4])(0[1-9]|[1-3][0-9]|4[0-3])([1-6])(0[1-9]|[1-9]\\d)$",
        };
        public String teacherId =  "^(\\d{4})([1-9])$" ;
        public String adId = "^AD([0-9][0-9][1-9])$";
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Id.equals(user.Id); // 以Id作为唯一标识
    }

    @Override
    public int hashCode() {
        return Id.hashCode();
    }
    public void removeCourse(Course course) {
        // 从用户的课程列表中移除指定课程
        userCourseList.remove(course);
    }
    public void removeTime(Course course) {
        String timesString = course.getCourseTime();
        String[] timeString = timesString.split("[_-]");
        int[] time = new int[3];
        for(int i=0;i<3;i++) {
            time[i] = Integer.parseInt(timeString[i]);
        }
        UserManager userManager = UserManager.getInstance();

        for(int i=time[1];i<=time[2];i++) {
            this.time[time[0]][i] = 0;
        }
    }

}
