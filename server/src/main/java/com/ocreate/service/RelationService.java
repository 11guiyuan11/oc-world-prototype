package com.ocreate.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ocreate.common.exception.BusinessException;
import com.ocreate.dto.RelationRequest;
import com.ocreate.entity.Character;
import com.ocreate.entity.Relation;
import com.ocreate.entity.World;
import com.ocreate.mapper.CharacterMapper;
import com.ocreate.mapper.RelationMapper;
import com.ocreate.vo.RelationVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RelationService {

    private final RelationMapper relationMapper;
    private final CharacterMapper characterMapper;
    private final WorldService worldService;

    public List<RelationVO> list(Long userId, Long worldId) {
        worldService.requireWorld(worldId, userId, false);
        return relationMapper.selectList(Wrappers.<Relation>lambdaQuery()
                        .eq(Relation::getWorldId, worldId)
                        .orderByAsc(Relation::getId))
                .stream()
                .map(RelationVO::from)
                .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public RelationVO create(Long userId, Long worldId, RelationRequest request) {
        World world = worldService.requireWorld(worldId, userId, true);
        validateCharacters(worldId, request);
        Relation relation = new Relation();
        relation.setWorldId(worldId);
        relation.setWorkspaceId(world.getWorkspaceId());
        relation.setUserId(userId);
        relation.setLineStyle("solid");
        relation.setColor("#7c3aed");
        apply(relation, request);
        relationMapper.insert(relation);
        return RelationVO.from(relationMapper.selectById(relation.getId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public RelationVO update(Long userId, Long relationId, RelationRequest request) {
        Relation relation = requireRelation(relationId, userId, true);
        if (request.getVersion() == null) {
            throw new BusinessException(400, "DATA_6001", "缺少版本号，请刷新后重试");
        }
        validateCharacters(relation.getWorldId(), request);
        relation.setVersion(request.getVersion());
        apply(relation, request);
        int rows = relationMapper.updateById(relation);
        if (rows == 0) {
            throw new BusinessException(409, "DATA_6001", "关系已被其他请求修改，请刷新后重试");
        }
        return RelationVO.from(relationMapper.selectById(relationId));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId, Long relationId) {
        requireRelation(relationId, userId, true);
        relationMapper.deleteById(relationId);
    }

    public Relation requireRelation(Long relationId, Long userId, boolean write) {
        Relation relation = relationMapper.selectById(relationId);
        if (relation == null) {
            throw new BusinessException(404, "DATA_6002", "关系不存在");
        }
        worldService.requireWorld(relation.getWorldId(), userId, write);
        return relation;
    }

    private void validateCharacters(Long worldId, RelationRequest request) {
        if (request.getSourceId().equals(request.getTargetId())) {
            throw new BusinessException(400, "RELATION_4001", "起点和终点不能是同一个角色");
        }
        Character source = characterMapper.selectById(request.getSourceId());
        Character target = characterMapper.selectById(request.getTargetId());
        if (source == null || target == null
                || !worldId.equals(source.getWorldId())
                || !worldId.equals(target.getWorldId())) {
            throw new BusinessException(400, "RELATION_4002", "关系两端必须是当前世界的角色");
        }
    }

    private void apply(Relation relation, RelationRequest request) {
        relation.setSourceId(request.getSourceId());
        relation.setTargetId(request.getTargetId());
        relation.setType(StringUtils.hasText(request.getType()) ? request.getType() : "其他");
        relation.setLabel(StringUtils.hasText(request.getLabel()) ? request.getLabel() : relation.getType());
        if (StringUtils.hasText(request.getColor())) {
            relation.setColor(request.getColor());
        }
        if (StringUtils.hasText(request.getLineStyle())) {
            relation.setLineStyle(request.getLineStyle());
        }
        relation.setNote(request.getNote());
    }
}
