package src;

import javax.swing.plaf.IconUIResource;
import java.util.List;

import static src.Print.*;

public class CommandFunction {
    private String[] words ;

    public CommandFunction(String[] words) {
        this.words = words;
    }

    public int isValidCommand() {
        //判断是否是正确的命令
        String s = words[0];
        return switch (s) {
            case "quit" -> 1;
            case "register" -> 2;
            case "login" -> 3;
            case "logout" -> 4;
            case "printInfo" -> 5;
            case "createCourse" -> 6;
            case "listCourse" -> 7;
            case "selectCourse" -> 8;
            case "cancelCourse" -> 9;
            default -> 0;
        };
    }
    public boolean isValidNumOfData() {
        //判断命令的参数数量是否正确
        int mask = isValidCommand();
        int num = words.length;
        return switch (mask) {
            case 1 -> num == 1;
            case 2 -> num == 6;
            case 3 -> num == 3;
            case 6 -> num == 5;
            case 8, 9 -> num == 2;
            case 4, 5, 7-> (num==2)||(num==1);
            default -> false;
        };
    }

    public void handleCommand() {
        //运行命令
        int mask = isValidCommand();
        boolean flag = isValidNumOfData();

        //若指令名称不正确
        if(mask == 0) {
            println("Command '" + words[0] +"' not found");
            return ;
        }

        //若参数不正确
        if( !flag ) {
            println("Illegal argument count");
            return ;
        }

        switch (mask)
        {
            case 1:
                quit();
                break;
            case 2 :
                register();
                break;
            case 3 :
                login();
                break;
            case 4 :
                logout();
                break;
            case 5 :
                printInfo();
                break;
            case 6 :
                createCourse();
                break;
            case 7 :
                listCourse();
                break;
            case 8 :
                selectCourse();
                break;
            case 9 :
                cancelCourse();
                break;

            default: return ;
        }
    }

    public void quit() {
        UserManager userManager = UserManager.getInstance();
        userManager.quitUser();
        println("----- Good Bye! -----");
    }

    public void register() {
        User user = new User(words[1],words[2],words[3],words[4],words[5]);
        UserManager userManager = UserManager.getInstance();
        if( user.isValidUser() ) {
            userManager.insert(user);
            println("Register success");
        }
    }
    public void login() {
        String Id = words[1];
        String passwordString = words[2];
        Password password = new Password(passwordString);
        UserManager userManager = UserManager.getInstance();

        if(!isValidId(Id)) {
            println("Illegal user id");
            return ;
        }

        if(!userManager.userIsExist(Id)) {
            println("User does not exist");
            return ;
        }

        if(userManager.userIsOnline(Id)) {
            println(Id + " is online");
            return ;
        }

        if(!userManager.userIdMatchPassword(Id,password)) {
            println("Wrong password");
            return ;
        }

        println("Welcome to ACP, " + Id);
        userManager.insertOnline(Id);
    }

    public void logout() {
        int l = words.length;
        UserManager userManager = UserManager.getInstance();
        if( l == 1 ) {
            //当前用户登出
            if(userManager.nowUserIsEmpty()) {
                println("No one is online");
                return ;
            }
            userManager.logoutNowUser();
        }
        else if( l == 2) {
            //管理员指定用户登出
            if(userManager.nowUserIsEmpty()) {
                println("No one is online");
                return ;
            }
            if(!userManager.nowUserIsAdministrator() ) {
                println("Permission denied");
                return ;
            }
            String Id = words[1];
            if(!isValidId(Id)) {
                println("Illegal user id");
                return ;
            }
            else if(!userManager.userIsExist(Id)) {
                println("User does not exist");
                return ;
            }
            userManager.logoutUser(Id);
        }
    }

    public void printInfo() {
        int l = words.length;
        UserManager userManager = UserManager.getInstance();
        if( l == 1 ) {
            //打印当前用户的信息
            User nowUser = userManager.getNowUser();
            if(userManager.nowUserIsEmpty()) {
                println("No one is online");
            }
            else {
                nowUser.printUserInfo();
            }
        }
        if(l == 2) {
            if(userManager.nowUserIsEmpty()) {
                println("No one is online");
                return ;
            }
            if(!userManager.nowUserIsAdministrator()) {
                println("Permission denied");
            }
            else {
                String Id = words[1];
                if(!isValidId(Id)) {
                    println("Illegal user id");
                }
                else if(!userManager.userIsExist(Id)) {
                    println("User does not exist");
                }
                else {
                    userManager.printUserInfo(Id);
                }
            }
        }
    }

    public void createCourse() {
        //老师创建课程
        int l = words.length;
        CourseManager courseManager = CourseManager.getInstance();
        UserManager userManager = UserManager.getInstance();
        User nowUser = userManager.getNowUser();
        if(userManager.nowUserIsEmpty()) {
            println("No one is online");
            return ;
        }
        if(nowUser.getIdentity().equals("Teacher")) {

            if (!Course.isValidScoreString(words[3])) {
                println("Illegal course credit");
                return;
            }
            if (!Course.isValidPeriodString(words[4])) {
                println("Illegal course period");
                return;
            }

            Course course = new Course(words[1],words[2],words[3],words[4],nowUser.getId());
            courseManager.createCourse(course , nowUser);
        }
        else {
            println("Permission denied");
        }
    }

    public void listCourse() {
        int l = words.length;
        CourseManager courseManager = CourseManager.getInstance();
        UserManager userManager = UserManager.getInstance();
        User nowUser = userManager.getNowUser();
        if( l == 2 ) {
            String id = words[1];
            if(userManager.nowUserIsEmpty()) {
                println("No one is online");
                return ;
            }
            if(!nowUser.getIdentity().equals("Administrator")) {
                println("Permission denied");
                return ;
            }
            if(!isValidId(id)) {
                println("Illegal user id");
                return ;
            }
            if(!userManager.userIsExist(id)) {
                println("User does not exist");
                return;
            }
            if(!userManager.isTeacher(id)) {
                println("User id does not belong to a Teacher");
                return ;
            }
            User teacher = userManager.getUser(id);
            if(!courseManager.isHasCourse(teacher)) {
                println("Course does not exist");
                return ;
            }
            courseManager.printTeacherCourse_2(teacher);
            println("List course success");
        }
        else if( l == 1 ) {
            if(userManager.nowUserIsEmpty()) {
                println("No one is online");
                return ;
            }
            if(nowUser.isTeacher()) {
                if(!courseManager.isHasCourse(nowUser)) {
                    println("Course does not exist");
                    return ;
                }
                courseManager.printTeacherCourse(nowUser);
                println("List course success");
            }
            else {
                if(!courseManager.hasAnyCourse()) {
                    println("Course does not exist");
                    return ;
                }
                courseManager.printAllCourse();
                println("List course success");
            }
        }
    }

    public void selectCourse() {
        //学生选择课程
        String courseId = words[1];
        CourseManager courseManager = CourseManager.getInstance();
        UserManager userManager = UserManager.getInstance();
        User nowUser = userManager.getNowUser();
        Course course = courseManager.getCourse(courseId);
        if(userManager.nowUserIsEmpty()) {
            println("No one is online");
            return ;
        }
        if(!nowUser.getIdentity().equals("Student")) {
            println("Permission denied");
            return ;
        }
        if(!Course.isValidCourseId(courseId)) {
            //println(courseId);
            println("Illegal course id");
            return ;
        }
        if(!courseManager.isCourseExist(course)) {
            //println(courseId);
            println("Course does not exist");
            return ;
        }
        String timesString = course.getCourseTime();
        if(!courseManager.isValidTime(timesString,nowUser.getId())) {
            println("Course time conflicts");
            return ;
        }
        courseManager.timeUpdate(timesString,nowUser.getId());
        course.addStudentList(nowUser);
        nowUser.addCourse(course);
        println("Select course success (courseId: "+ courseId +")");
    }

    public void cancelCourse() {
        //取消选择课程或撤销课程
        String courseId = words[1];
        CourseManager courseManager = CourseManager.getInstance();
        UserManager userManager = UserManager.getInstance();
        User nowUser = userManager.getNowUser();
        Course course = courseManager.getCourse(courseId);
        if(userManager.nowUserIsEmpty()) {
            println("No one is online");
            return ;
        }
        if(!Course.isValidCourseId(courseId)) {
            println("Illegal course id");
            return ;
        }
        if(!courseManager.isCourseExist(course)) {
            println("Course does not exist");
            return ;
        }
        if(!isExistCourse(nowUser,course)) {
            println("Course does not exist");
            return ;
        }
        if(nowUser.isAdministrator()) {
            removeAllUser(course);
        } else if(nowUser.isTeacher()) {
            removeThisTeacher(nowUser,course);
        } else if(nowUser.isStudent()) {
            removeThisOne(nowUser,course);
        }
        println("Cancel course success (courseId: "+ courseId +")");
    }

    public boolean isValidId(String Id) {
        //检查学号是否合理
        int l = Id.length();
        if( l < 5 || l > 9) return false;
        User.ValidId validId = new User.ValidId();
        for (int i = 0; i < 3; i++) {
            if (Id.matches(validId.stuId[i])) return true;
        }
        if(Id.matches(validId.teacherId)) return true;
        return Id.matches(validId.adId);
    }

    public boolean isExistCourse(User nowUser , Course course) {
        //判断当前用户是否有该课程
        CourseManager courseManager = CourseManager.getInstance();
        if(nowUser.isAdministrator()) {
            return courseManager.isCourseExist(course);
        }
        else if(nowUser.isTeacher()) {
            return isHaveCourse(nowUser, course);
        }
        else if(nowUser.isStudent()) {
            return isHaveCourse(nowUser, course);
        }
        return false;
    }
    public boolean isHaveCourse(User user , Course course) {
        //判断这个人是否有这个课
        CourseManager courseManager = CourseManager.getInstance();
        for (Course i : user.getUserCourseList()) {
            if (courseManager.isSameCourse(i, course)) {
                return true;
            }
        }
        return false;
    }

    public void removeThisTeacher(User user , Course course) {
        //移除老师的这门课程
        CourseManager courseManager = CourseManager.getInstance();

        user.removeCourse(course); //移除老师的这门课程

        List<User> studentList = course.getStudentList();
        for(User student : studentList) {
            removeThisOne(student,course);
        }
        courseManager.remove(course);
        user.removeTime(course);
    }

    public void removeThisOne(User user , Course course) {
        //移除此人的这门课程
        user.removeCourse(course);
        user.removeTime(course);
    }

    public void removeAllUser(Course course) {
        CourseManager courseManager = CourseManager.getInstance();
        UserManager userManager = UserManager.getInstance();
        User teacher = userManager.getUser(course.getTeacherId());
        removeThisTeacher(teacher,course);
    }
}
