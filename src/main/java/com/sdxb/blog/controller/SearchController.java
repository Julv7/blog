package com.sdxb.blog.controller;

import com.sdxb.blog.dto.PageDto;
import com.sdxb.blog.dto.Questiondto;
import com.sdxb.blog.entity.Question;
import com.sdxb.blog.entity.User;
import com.sdxb.blog.mapper.NotificationMapper;
import com.sdxb.blog.mapper.QuestionMapper;
import com.sdxb.blog.mapper.UserMapper;
import com.sdxb.blog.service.QuestionService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

//搜索功能
@Controller
public class SearchController {

    @Resource
    private QuestionMapper questionMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private NotificationMapper notificationMapper;

    @GetMapping("/search")
    public String search(@RequestParam(name = "keyword", defaultValue = "") String keyword,
                         @RequestParam(name = "page", defaultValue = "1") int page,
                         @RequestParam(name = "size", defaultValue = "10") int size,
                         HttpServletRequest request,
                         Model model) {
        //查找cookies，观察是否有token存在
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            User user = null;
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals("token")) {
                    String token = cookie.getValue();
                    user = userMapper.findBytoken(token);
                    if (user != null) {
                        request.getSession().setAttribute("user", user);
                        //获取未读的消息数量
                        int unreadnum = notificationMapper.getunreadcount(user.getId());
                        request.getSession().setAttribute("unreadnum", unreadnum);
                    }
                    break;
                }
            }
        }

        PageDto pageDto = new PageDto();
        List<Question> questions;
        int totalcount;
        
        // 如果关键词为空，显示所有帖子
        if (keyword == null || keyword.trim().isEmpty()) {
            totalcount = questionMapper.count();
            pageDto.setPagination(totalcount, page, size);
            int offset = size * (page - 1);
            questions = questionMapper.list(offset, size);
            model.addAttribute("keyword", "");
            model.addAttribute("isAll", true); // 标记为全包查询
        } else {
            totalcount = questionMapper.searchCount(keyword);
            pageDto.setPagination(totalcount, page, size);
            int offset = size * (page - 1);
            questions = questionMapper.search(keyword, offset, size);
            model.addAttribute("keyword", keyword);
            model.addAttribute("isAll", false);
        }
        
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

        //获取阅读量最高的十篇帖子
        List<Question> topQuestions = questionMapper.gettopten();
        model.addAttribute("topquestion", topQuestions);

        return "search";
    }
}

