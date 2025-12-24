package com.sdxb.blog.enums;

public enum notificationEnum {
    NOTIFICATION_COMMENT(1,"回复了评论"),
    NOTIFICATION_QUESTION(2,"回复了帖子"),
    NOTIFICATION_HIDDEN(3,"您的帖子被隐藏");
    private int type;
    private String name;
    notificationEnum(int type, String name){
        this.type=type;
        this.name=name;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
