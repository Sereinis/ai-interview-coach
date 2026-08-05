package com.realproject.aicoach.knowledge.mapper;

import com.realproject.aicoach.knowledge.entity.KnowledgeDocument;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface KnowledgeDocumentMapper{
    /**
     * 查询所有知识文档
     * @return 所有知识文档
     */
    List<KnowledgeDocument> findAll(@Param("userId") Long userId);
    /**
    * 根据id查询知识文档
    * @param id 知识文档id
    * @return 知识文档
    */
    KnowledgeDocument findByIdAndUserId(@Param("id") Long id,
                                        @Param("userId") Long userId);
    /**
    * 更新知识文档
    * @param knowledgeDocument 更新后的知识文档
    * @return 更新后的知识文档
    */
    int update(KnowledgeDocument knowledgeDocument);

    /**
    * 删除知识文档
    * @param id 知识文档id
    */
    int deleteByIdAndUserId(@Param("id") Long id,
                            @Param("userId") Long userId);

    /*
    * 插入知识文档
    * @param knowledgeDocument 知识文档
    * @return 插入的知识文档
    */
    KnowledgeDocument insertAndReturn(KnowledgeDocument knowledgeDocument);
}
