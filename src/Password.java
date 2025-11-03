package src;

public class Password {
    private String password ;

    public Password(String password) {
        this.password = password;
    }

    public String getPassword() {
        return password;
    }

    public boolean isValidPassword() {
        //检查密码是否合理
        int l = this.password.length();
        if( l < 6 || l > 16) return false;
        char[] chars = this.password.toCharArray();
        boolean[] visit = {false,false,false};
        for(char ch : chars ) {
            if( (ch >= 'a' && ch <='z') || (ch >='A' && ch <='Z') ) {
                visit[0] = true;
            }
            else if( (ch >= '0' && ch <= '9') ) {
                visit[1] = true;
            }
            else if( (ch=='@')||(ch=='_')||(ch=='%')||(ch=='$') ){
                visit[2] = true;
            }
            else return false;
        }
        return visit[0] && visit[1] && visit[2];
    }


}
