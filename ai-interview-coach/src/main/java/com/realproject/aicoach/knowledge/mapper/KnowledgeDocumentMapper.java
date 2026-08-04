package com.realproject.aicoach.knowledge.mapper;

import com.realproject.aicoach.knowledge.entity.KnowledgeDocument;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface KnowledgeDocumentMapper{
    /**
     * 查询所有知识文档
     * @return 所有知识文档
     */
    @Select("""
            SELECT id, title, source_type,
                   file_name, storage_path, content_hash, status,
                   created_at , updated_at
            FROM knowledge_document
            ORDER BY id DESC
            """)
    List<KnowledgeDocument> findAll();
    /**
    * 根据id查询知识文档
    * @param id 知识文档id
    * @return 知识文档
    */
    @Select("""
            SELECT *
            FROM knowledge_document
            WHERE id = #{id}
            """)
    KnowledgeDocument findById(Long id);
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
    @Delete("""
            DELETE FROM knowledge_document
            WHERE id = #{id}
            """)
    int deleteById(Long id);

    /*
    * 插入知识文档
    * @param knowledgeDocument 知识文档
    * @return 插入的知识文档
    */
    KnowledgeDocument insertAndReturn(KnowledgeDocument knowledgeDocument);
}
