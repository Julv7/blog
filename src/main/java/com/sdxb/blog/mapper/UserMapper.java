package com.sdxb.blog.mapper;

import com.sdxb.blog.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper {
    @Insert("insert into user(name,password,token,nickname,role) values (#{name},#{password},#{token},#{nickname},#{role})")
    void insert(User user);

    @Select("select * from user where name=#{name} and password=#{password}")
    User select(User user);

    @Select("select  * from user where token=#{token}")
    User findBytoken(String token);

    @Select("select * from user where id=#{createid}")
    User findById(int createid);

    @Select("select * from user where id=#{id}")
    User findUserById(int id);

    // 更新用户信息
    @Update("update user set nickname=#{nickname}, age=#{age}, bio=#{bio}, email=#{email} where id=#{id}")
    void updateUserInfo(User user);
}
