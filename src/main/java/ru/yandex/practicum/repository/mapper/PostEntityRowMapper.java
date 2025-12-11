package ru.yandex.practicum.repository.mapper;

import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.lang.NonNull;
import ru.yandex.practicum.model.PostEntity;
import ru.yandex.practicum.repository.jdbc.util.DbUtil;

import java.sql.ResultSet;
import java.sql.SQLException;

@Slf4j
public class PostEntityRowMapper implements RowMapper<PostEntity> {
    @Override
    public PostEntity mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
        log.debug("PostEntityRowMapper::mapRow ResultSet = {}, row = {} in", rs, rowNum);
        var postEntity = PostEntity.builder()
                .id(rs.getLong("p_id"))
                .title(rs.getString("p_title"))
                .text(rs.getString("p_text"))
                .build();
        if (DbUtil.hasColumn(rs, "p_total_comments")) {
            postEntity.setCommentsCount(rs.getInt("p_total_comments"));
        }
        if (DbUtil.hasColumn(rs, "p_likes")) {
            postEntity.setLikesCount(rs.getInt("p_likes"));
        }

        log.debug("PostEntityRowMapper::mapRow ResultSet = {}, row = {} out. Result: {}", rs, rowNum, postEntity);
        return postEntity;
    }
}
