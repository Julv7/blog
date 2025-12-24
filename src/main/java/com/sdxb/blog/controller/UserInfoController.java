package com.sdxb.blog.controller;

import com.sdxb.blog.entity.User;
import com.sdxb.blog.mapper.NotificationMapper;
import com.sdxb.blog.mapper.UserMapper;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

//用户个人信息编辑
@Controller
public class UserInfoController {

    @Resource
    private UserMapper userMapper;

    @Resource
    private NotificationMapper notificationMapper;

    @GetMapping("/personal/profile")
    public String profile(HttpServletRequest request, Model model) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return "redirect:/login";
        }
        User user = null;
        for (Cookie cookie : cookies) {
            if (cookie.getName().equals("token")) {
                String token = cookie.getValue();
                user = userMapper.findBytoken(token);
                if (user != null) {
                    request.getSession().setAttribute("user", user);
                    int unreadnum = notificationMapper.getunreadcount(user.getId());
                    request.getSession().setAttribute("unreadnum", unreadnum);
                    model.addAttribute("user", user);
                }
                break;
            }
        }
        if (user == null) {
            return "redirect:/login";
        }
        return "profile";
    }

    @PostMapping("/personal/profile/update")
    public String updateProfile(@RequestParam("nickname") String nickname,
                                 @RequestParam(value = "age", required = false) Integer age,
                                 @RequestParam(value = "bio", required = false) String bio,
                                 @RequestParam(value = "email", required = false) String email,
                                 HttpServletRequest request,
                                 HttpServletResponse response) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return "redirect:/login";
        }
        User currentUser = null;
        for (Cookie cookie : cookies) {
            if (cookie.getName().equals("token")) {
                String token = cookie.getValue();
                currentUser = userMapper.findBytoken(token);
                break;
            }
        }
        if (currentUser == null) {
            return "redirect:/login";
        }

        // 更新用户信息
        currentUser.setNickname(nickname);
        currentUser.setAge(age);
        currentUser.setBio(bio);
        currentUser.setEmail(email);
        userMapper.updateUserInfo(currentUser);

        // 更新session中的用户信息
        User updatedUser = userMapper.findBytoken(currentUser.getToken());
        request.getSession().setAttribute("user", updatedUser);

        return "redirect:/personal/profile";
    }
}

