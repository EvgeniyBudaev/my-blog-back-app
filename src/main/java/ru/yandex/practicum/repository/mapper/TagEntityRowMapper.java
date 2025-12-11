package ru.yandex.practicum.repository.mapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.model.TagEntity;

import java.sql.ResultSet;
import java.sql.SQLException;

@RequiredArgsConstructor
@Slf4j
@Repository
public class TagEntityRowMapper implements RowMapper<TagEntity> {
    @Override
    public TagEntity mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
        log.debug("TagEntityRowMapper::mapRow ResultSet = {}, row = {} in", rs, rowNum);
        var tagEntity = TagEntity.builder()
                .id(rs.getLong("id"))
                .title(rs.getString("title"))
                .build();
        log.debug("TagEntityRowMapper::mapRow ResultSet = {}, row = {} out. Result: {}", rs, rowNum, tagEntity);
        return tagEntity;
    }
}