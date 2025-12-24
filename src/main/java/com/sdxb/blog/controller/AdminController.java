package com.sdxb.blog.controller;

import com.sdxb.blog.dto.PageDto;
import com.sdxb.blog.dto.Questiondto;
import com.sdxb.blog.entity.Notification;
import com.sdxb.blog.entity.Question;
import com.sdxb.blog.entity.User;
import com.sdxb.blog.enums.notificationEnum;
import com.sdxb.blog.mapper.NotificationMapper;
import com.sdxb.blog.mapper.QuestionMapper;
import com.sdxb.blog.mapper.UserMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;

//管理员管理界面
@Controller
public class AdminController {

    @Resource
    private QuestionMapper questionMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private NotificationMapper notificationMapper;

    // 检查是否为管理员
    private boolean isAdmin(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return false;
        }
        User user = null;
        for (Cookie cookie : cookies) {
            if (cookie.getName().equals("token")) {
                String token = cookie.getValue();
                user = userMapper.findBytoken(token);
                break;
            }
        }
        return user != null && user.getRole() == 1;
    }

    @GetMapping("/admin")
    public String admin(HttpServletRequest request,
                        Model model,
                        @RequestParam(name = "page", defaultValue = "1") int page,
                        @RequestParam(name = "size", defaultValue = "10") int size) {
        // 获取当前用户信息
        Cookie[] cookies = request.getCookies();
        User currentUser = null;
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals("token")) {
                    String token = cookie.getValue();
                    currentUser = userMapper.findBytoken(token);
                    if (currentUser != null) {
                        request.getSession().setAttribute("user", currentUser);
                        int unreadnum = notificationMapper.getunreadcount(currentUser.getId());
                        request.getSession().setAttribute("unreadnum", unreadnum);
                    }
                    break;
                }
            }
        }
        
        // 检查是否为管理员
        if (currentUser == null || currentUser.getRole() != 1) {
            return "redirect:/index";
        }

        PageDto pageDto = new PageDto();
        int totalcount = questionMapper.countAll();
        pageDto.setPagination(totalcount, page, size);
        int offset = size * (page - 1);
        List<Question> questions = questionMapper.listAll(offset, size);
        List<Questiondto> questiondtoList = new ArrayList<>();

        for (Question question : questions) {
            User user = userMapper.findById(question.getCreateid());
            Questiondto questiondto = new Questiondto();
            BeanUtils.copyProperties(question, questiondto);
            questiondto.setUser(user);
            questiondtoList.add(questiondto);
        }
        pageDto.setData(questiondtoList);
        model.addAttribute("pagination", pageDto);

        return "admin";
    }

    // 隐藏/显示帖子
    @PostMapping("/admin/hide")
    public String hideQuestion(@RequestParam("id") int id,
                               @RequestParam("hidden") int hidden,
                               HttpServletRequest request,
                               HttpServletResponse response) {
        try {
            // 获取当前用户并确保session中有用户信息
            Cookie[] cookies = request.getCookies();
            User currentUser = null;
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if (cookie.getName().equals("token")) {
                        String token = cookie.getValue();
                        currentUser = userMapper.findBytoken(token);
                        if (currentUser != null) {
                            request.getSession().setAttribute("user", currentUser);
                            int unreadnum = notificationMapper.getunreadcount(currentUser.getId());
                            request.getSession().setAttribute("unreadnum", unreadnum);
                        }
                        break;
                    }
                }
            }
            
            if (currentUser == null || currentUser.getRole() != 1) {
                response.sendRedirect("/index");
                return null;
            }

            Question question = questionMapper.getbyId(id);
            if (question != null) {
                questionMapper.updateHidden(id, hidden);
                // 如果隐藏帖子，发送通知给贴主
                if (hidden == 1) {
                    Notification notification = new Notification();
                    notification.setNotifier(0); // 系统通知
                    notification.setReceiver(question.getCreateid());
                    notification.setOuterid(id);
                    notification.setType(notificationEnum.NOTIFICATION_HIDDEN.getType());
                    notification.setCreatetime(System.currentTimeMillis());
                    notification.setStatus(0); // 未读
                    notificationMapper.insert(notification);
                }
            }
            response.sendRedirect("/admin");
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            try {
                response.sendRedirect("/admin");
                return null;
            } catch (Exception ex) {
                return "redirect:/admin";
            }
        }
    }

    // 修改标签
    @PostMapping("/admin/updateTag")
    public String updateTag(@RequestParam("id") int id,
                            @RequestParam("tag") String tag,
                            HttpServletRequest request,
                            HttpServletResponse response) {
        try {
            // 获取当前用户并确保session中有用户信息
            Cookie[] cookies = request.getCookies();
            User currentUser = null;
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if (cookie.getName().equals("token")) {
                        String token = cookie.getValue();
                        currentUser = userMapper.findBytoken(token);
                        if (currentUser != null) {
                            request.getSession().setAttribute("user", currentUser);
                            int unreadnum = notificationMapper.getunreadcount(currentUser.getId());
                            request.getSession().setAttribute("unreadnum", unreadnum);
                        }
                        break;
                    }
                }
            }
            
            if (currentUser == null || currentUser.getRole() != 1) {
                response.sendRedirect("/index");
                return null;
            }
            questionMapper.updateTag(id, tag);
            response.sendRedirect("/admin");
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            try {
                response.sendRedirect("/admin");
                return null;
            } catch (Exception ex) {
                return "redirect:/admin";
            }
        }
    }

    // 标记/取消精选
    @PostMapping("/admin/feature")
    public String featureQuestion(@RequestParam("id") int id,
                                  @RequestParam("featured") int featured,
                                  HttpServletRequest request,
                                  HttpServletResponse response) {
        try {
            // 获取当前用户并确保session中有用户信息
            Cookie[] cookies = request.getCookies();
            User currentUser = null;
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if (cookie.getName().equals("token")) {
                        String token = cookie.getValue();
                        currentUser = userMapper.findBytoken(token);
                        if (currentUser != null) {
                            request.getSession().setAttribute("user", currentUser);
                            int unreadnum = notificationMapper.getunreadcount(currentUser.getId());
                            request.getSession().setAttribute("unreadnum", unreadnum);
                        }
                        break;
                    }
                }
            }
            
            if (currentUser == null || currentUser.getRole() != 1) {
                response.sendRedirect("/index");
                return null;
            }
            questionMapper.updateFeatured(id, featured);
            response.sendRedirect("/admin");
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            try {
                response.sendRedirect("/admin");
                return null;
            } catch (Exception ex) {
                return "redirect:/admin";
            }
        }
    }
}

