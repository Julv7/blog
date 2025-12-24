package com.sdxb.blog.controller;

import com.sdxb.blog.dto.PageDto;
import com.sdxb.blog.dto.Questiondto;
import com.sdxb.blog.entity.Question;
import com.sdxb.blog.entity.User;
import com.sdxb.blog.mapper.NotificationMapper;
import com.sdxb.blog.mapper.QuestionMapper;
import com.sdxb.blog.mapper.UserMapper;
import com.sdxb.blog.service.QuestionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

//用户信息展示页面
@Controller
public class UserProfileController {

    @Resource
    private UserMapper userMapper;

    @Resource
    private QuestionService questionService;

    @Resource
    private NotificationMapper notificationMapper;

    @GetMapping("/user/{id}")
    public String userProfile(@PathVariable("id") int userId,
                               @RequestParam(name = "page", defaultValue = "1") int page,
                               @RequestParam(name = "size", defaultValue = "10") int size,
                               HttpServletRequest request,
                               Model model) {
        //查找cookies，观察是否有token存在
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            User currentUser = null;
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals("token")) {
                    String token = cookie.getValue();
                    currentUser = userMapper.findBytoken(token);
                    if (currentUser != null) {
                        request.getSession().setAttribute("user", currentUser);
                        //获取未读的消息数量
                        int unreadnum = notificationMapper.getunreadcount(currentUser.getId());
                        request.getSession().setAttribute("unreadnum", unreadnum);
                    }
                    break;
                }
            }
        }

        // 获取要查看的用户信息
        User profileUser = userMapper.findUserById(userId);
        if (profileUser == null) {
            return "redirect:/index";
        }

        model.addAttribute("profileUser", profileUser);
        // 获取该用户的帖子（只显示未隐藏的，已在Mapper层过滤）
        PageDto<Questiondto> pagination = questionService.list(userId, page, size);
        model.addAttribute("pagination", pagination);

        return "userProfile";
    }
}

