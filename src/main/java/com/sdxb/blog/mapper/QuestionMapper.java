package com.sdxb.blog.mapper;

import com.sdxb.blog.entity.Question;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface QuestionMapper {
    @Insert("insert into question(title,description,createid,tag,createtime,hidden,featured) values (#{title},#{description},#{createid},#{tag},#{createtime},0,0)")
    void createquestion(Question question);

    @Select("select * from question where hidden=0 order by createtime desc limit #{offset},#{size} ")
    List<Question> list(@Param("offset") int offset, @Param("size") int size);

    @Select("select count(1) from question where hidden=0")
    int count();

    @Select("select * from question where createid=#{userid} and hidden=0 limit #{offset},#{size}")
    List<Question> listbyid(@Param("userid") int userid, @Param("offset") int offset, @Param("size") int size);

    @Select("select count(1) from question where createid=#{userid} and hidden=0")
    int countbyid(int userid);

    @Select("select * from question where id=#{id}")
    Question getbyId(int id);

    @Update("update question set title=#{title},description=#{description},tag=#{tag},createtime=#{createtime} where id=#{id}")
    void updatequestion(Question question);

    @Update("update question set view_count=view_count+1 where id=#{id}")
    void updateView(int id);

    @Update("update question set comment_count=comment_count+1 where id=#{parent_id}")
    void updatecomment(int parent_id);

    @Select("select * from question where tag REGEXP #{result} and id!=#{id} and hidden=0 limit 0,10")
    List<Question> getbytag(@Param("id") int id, @Param("result") String result);

    @Select("select title from question where id=#{outerid}")
    String gettitlebyid(int outerid);

    @Select("select * from question where hidden=0 order by view_count desc limit 0,10")
    List<Question> gettopten();

    @Delete("DELETE FROM question WHERE id = #{id}")
    void deleteById(@Param("id") int id);

    // 搜索功能
    @Select("select * from question where (title like CONCAT('%',#{keyword},'%') or description like CONCAT('%',#{keyword},'%')) and hidden=0 order by createtime desc limit #{offset},#{size}")
    List<Question> search(@Param("keyword") String keyword, @Param("offset") int offset, @Param("size") int size);

    @Select("select count(1) from question where (title like CONCAT('%',#{keyword},'%') or description like CONCAT('%',#{keyword},'%')) and hidden=0")
    int searchCount(@Param("keyword") String keyword);

    // 管理员功能
    @Update("update question set hidden=#{hidden} where id=#{id}")
    void updateHidden(@Param("id") int id, @Param("hidden") int hidden);

    @Update("update question set tag=#{tag} where id=#{id}")
    void updateTag(@Param("id") int id, @Param("tag") String tag);

    @Update("update question set featured=#{featured} where id=#{id}")
    void updateFeatured(@Param("id") int id, @Param("featured") int featured);

    // 获取所有帖子（包括隐藏的，用于管理员）
    @Select("select * from question order by createtime desc limit #{offset},#{size}")
    List<Question> listAll(@Param("offset") int offset, @Param("size") int size);

    @Select("select count(1) from question")
    int countAll();

    // 获取精选帖子
    @Select("select * from question where featured=1 and hidden=0 order by createtime desc limit #{offset},#{size}")
    List<Question> listFeatured(@Param("offset") int offset, @Param("size") int size);

    @Select("select count(1) from question where featured=1 and hidden=0")
    int countFeatured();
}
