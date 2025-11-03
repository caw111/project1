package src;
import src.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static src.Print.println;

public class UserManager {
    private static UserManager instance;
    private static List<User> userList = new ArrayList<>();
    private static Map<String,Boolean> userIdMap = new HashMap<>();
    private static Map<String,User> userMap = new HashMap<>(); //通过Id获得学生的信息

    private static List<User> onlineUserList = new ArrayList<>();
    private static Map<String,Boolean> onlineuserIdMap = new HashMap<>();

    private static User nowUser = null; //当前用户
    private static boolean nowUserState = false;

    //单例模式
    private UserManager() {} // 私有构造函数

    public static UserManager getInstance() {
        if (instance == null) {
            instance = new UserManager();
        }
        return instance;
    }

    public void insert(User user) {
        userList.add(user);
        userIdMap.put(user.getId() , true );
        userMap.put(user.getId() , user);
    }

    public void delete(User user) {
        userList.remove(user);
        userIdMap.put(user.getId() , false);
        userMap.remove(user.getId());
    }

    public static List<User> getUserList() {
        return userList;
    }

    public boolean userIsOnline(String Id) {
        //判断用户是否在线
        if(onlineuserIdMap.get(Id) == null) return false;
        return onlineuserIdMap.get(Id) != false;
    }

    public boolean userIdMatchPassword(String Id , Password password) {
        //学号与密码是否匹配
        User user = userMap.get(Id);
        Password rightPassword = user.getPassword();
        return rightPassword.getPassword().equals(password.getPassword());
    }

    public void insertOnline(String Id) {
        //向正在上网的列表中插入学生
        User user = userMap.get(Id);
        onlineUserList.add(user);
        onlineuserIdMap.put(Id,true) ;

        nowUser = user;
        nowUserState = true;
    }

    public boolean userIsExist(String id) {
        //判断该学工号是否注册
        if(userIdMap.get(id) == null ) return false;
        return userIdMap.get(id) != false;
    }

    public User getNowUser() {
        //获取当前用户
        return nowUser;
    }

    public void logoutNowUser() {
        //当前用户登出
        onlineUserList.remove(nowUser);
        onlineuserIdMap.remove(nowUser.getId());
        println(nowUser.getId() + " Bye~");
        nowUserState = false;
    }

    public boolean nowUserIsEmpty() {
        return !nowUserState;
    }

    public boolean nowUserIsAdministrator() {
        //判断当前用户是否为管理员
        if( nowUserState )
            return nowUser.getIdentity().equals("Administrator");
        return false;
    }

    public void logoutUser(String Id) {
        User user = userMap.get(Id);
        if( userIsExist(Id) ) {
            if(userIsOnline(Id)) {
                println(Id + " Bye~");
                onlineUserList.remove(user);
                onlineuserIdMap.remove(Id);
            }
            else {
                println(Id + " is not online");
            }
        }
        else {
            println("User does not exist");
        }
    }

    public void printUserInfo(String Id) {
        User user = userMap.get(Id);
        user.printUserInfo();
    }

    public void quitUser() {
        int l = onlineUserList.size();
        if( l==0 ) {
            //println("No one is online");
            return ;
        }
        for(int i=0;i<l;i++) {
            if(onlineUserList.get(i) != null)
                logoutUser(onlineUserList.get(i).getId());
        }
        onlineUserList.clear();
        onlineuserIdMap.clear();
        nowUserState = false;
    }

    public boolean isTeacher(String id) {
        if(userMap.get(id) != null) {
            return userMap.get(id).getIdentity().equals("Teacher");
        }
        return false;
    }

    public User getUser(String id) {
        return userMap.get(id);
    }

}
