package ru.yandex.practicum.repository.mapper;

import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.lang.NonNull;
import ru.yandex.practicum.model.CommentEntity;

import java.sql.ResultSet;
import java.sql.SQLException;

@Slf4j
public class CommentEntityRowMapper implements RowMapper<CommentEntity> {
    @Override
    public CommentEntity mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
        log.debug("CommentEntityRowMapper::mapRow ResultSet = {}, row = {} in", rs, rowNum);
        var postEntity = CommentEntity.builder()
                .id(rs.getLong("id"))
                .postId(rs.getLong("post_id"))
                .text(rs.getString("text"))
                .build();
        log.debug("CommentEntityRowMapper::mapRow ResultSet = {}, row = {} out. Result: {}", rs, rowNum, postEntity);
        return postEntity;
    }
}
