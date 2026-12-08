package com.ocreate.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ocreate.common.exception.BusinessException;
import com.ocreate.common.result.PageResult;
import com.ocreate.dto.AiCheckRequest;
import com.ocreate.dto.AiInspirationRequest;
import com.ocreate.dto.AiTimelineDraftRequest;
import com.ocreate.entity.AiUsage;
import com.ocreate.entity.Character;
import com.ocreate.entity.TimelineEra;
import com.ocreate.entity.TimelineEvent;
import com.ocreate.entity.World;
import com.ocreate.mapper.AiUsageMapper;
import com.ocreate.mapper.CharacterMapper;
import com.ocreate.mapper.TimelineEraMapper;
import com.ocreate.mapper.TimelineEventMapper;
import com.ocreate.vo.AiCheckIssueVO;
import com.ocreate.vo.AiCheckResultVO;
import com.ocreate.vo.AiResultVO;
import com.ocreate.vo.AiTimelineDraftResultVO;
import com.ocreate.vo.AiTimelineDraftVO;
import com.ocreate.vo.AiUsageVO;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiService {

    private final CreditService creditService;
    private final WorldService worldService;
    private final CharacterMapper characterMapper;
    private final AiUsageMapper aiUsageMapper;
    private final TimelineEraMapper timelineEraMapper;
    private final TimelineEventMapper timelineEventMapper;
    private final ObjectMapper objectMapper;

    @Value("${app.ai.base-url:https://api.deepseek.com}")
    private String baseUrl;

    @Value("${app.ai.api-key:}")
    private String apiKey;

    @Value("${app.ai.model:deepseek-chat}")
    private String model;

    private RestClient restClient;

    @PostConstruct
    void init() {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public AiCheckResultVO checkConsistency(Long userId, AiCheckRequest request) {
        World world = worldService.requireWorld(request.getWorldId(), userId, false);
        if (!StringUtils.hasText(apiKey)) {
            throw new BusinessException(503, "AI_5000", "AI 未配置：请设置 DEEPSEEK_API_KEY 后重启后端");
        }
        String context = buildWorldContext(world);
        StringBuilder user = new StringBuilder(context);

        if (request.getCharacterIds() != null && !request.getCharacterIds().isEmpty()) {
            List<Character> characters = characterMapper.selectList(Wrappers.<Character>lambdaQuery()
                    .eq(Character::getWorldId, world.getId())
                    .in(Character::getId, request.getCharacterIds()));
            if (!characters.isEmpty()) {
                user.append("\n重点角色：\n");
                for (Character character : characters) {
                    user.append("- ").append(character.getName());
                    if (StringUtils.hasText(character.getIdentity())) {
                        user.append("｜").append(character.getIdentity());
                    }
                    if (StringUtils.hasText(character.getIntro())) {
                        user.append("｜").append(limit(character.getIntro(), 240));
                    }
                    if (character.getTaboos() != null && !character.getTaboos().isEmpty()) {
                        user.append("｜禁忌：").append(String.join("、", character.getTaboos()));
                    }
                    user.append("\n");
                }
            }
        }
        if (request.getFocusAreas() != null && !request.getFocusAreas().isEmpty()) {
            user.append("\n检查重点：").append(String.join("、", request.getFocusAreas())).append("\n");
        }
        user.append("\n待检查的剧情片段：\n").append(request.getText());

        String system = "你是 OCREATE 的 OC 世界观一致性检查助手。请根据给定的世界观、角色与时间线设定，"
                + "检查用户提供的剧情片段是否存在设定冲突、人物行为不一致、时间线矛盾、逻辑因果问题或信息缺失。"
                + "必须只输出一个 JSON 对象，不要 Markdown、不要解释。JSON 结构为："
                + "{\"summary\":\"一句话总体结论\",\"issues\":[{\"severity\":\"HIGH|MEDIUM|LOW\","
                + "\"category\":\"设定|人物|时间线|逻辑|信息缺失\",\"title\":\"问题标题\","
                + "\"quote\":\"剧情中的原文依据\",\"analysis\":\"为什么这是问题\","
                + "\"suggestion\":\"可执行的修改建议\",\"involved\":[\"涉及的角色或设定\"]}],"
                + "\"suggestions\":[\"整体优化建议\"]}。"
                + "只报告有依据的问题；不确定时在 analysis 中标注“需作者确认”，不要编造未提供的设定。"
                + "issues 按严重程度从高到低排列，最多 8 条。若没有发现问题，issues 为空数组并在 summary 中说明。";
        AiResultVO result = callWithCredits(userId, "CONSISTENCY", 2, system, user.toString());

        AiCheckResultVO vo = new AiCheckResultVO();
        vo.setRequestId(result.getRequestId());
        vo.setContent(result.getContent());
        vo.setCreditCost(result.getCreditCost());
        vo.setBalance(result.getBalance());
        vo.setModel(result.getModel());
        parseCheckResult(result.getContent(), vo);
        return vo;
    }

    public AiResultVO inspiration(Long userId, AiInspirationRequest request) {
        World world = worldService.requireWorld(request.getWorldId(), userId, false);
        if (!StringUtils.hasText(apiKey)) {
            throw new BusinessException(503, "AI_5000", "AI 未配置：请设置 DEEPSEEK_API_KEY 后重启后端");
        }
        StringBuilder user = new StringBuilder(buildWorldContext(world));
        if (request.getCharacterId() != null) {
            var character = characterMapper.selectById(request.getCharacterId());
            if (character != null && request.getWorldId().equals(character.getWorldId())) {
                user.append("\n聚焦角色：").append(character.getName())
                        .append("｜").append(character.getIdentity())
                        .append("｜").append(character.getIntro() == null ? "" : character.getIntro());
            }
        }
        user.append("\n\n创作者的追问：\n").append(request.getPrompt());
        String system = "你是 OCREATE 的 OC 世界观灵感助手。基于给定设定给出 3-5 条具体、可执行的创作建议，"
                + "可以提出冲突、伏笔、场景或角色弧光；不要编造与设定冲突的事实，不要写空泛套话。";
        return callWithCredits(userId, "INSPIRATION", 1, system, user.toString());
    }

    public AiTimelineDraftResultVO timelineDrafts(Long userId, AiTimelineDraftRequest request) {
        World world = worldService.requireWorld(request.getWorldId(), userId, false);
        if (!StringUtils.hasText(apiKey)) {
            throw new BusinessException(503, "AI_5000", "AI 未配置：请设置 DEEPSEEK_API_KEY 后重启后端");
        }
        List<TimelineEra> eras = timelineEraMapper.selectList(Wrappers.<TimelineEra>lambdaQuery()
                .eq(TimelineEra::getWorldId, world.getId())
                .orderByAsc(TimelineEra::getStartYear)
                .orderByAsc(TimelineEra::getSortOrder));
        Set<Long> eraIds = eras.stream().map(TimelineEra::getId).collect(java.util.stream.Collectors.toSet());
        if (request.getEraId() != null && !eraIds.contains(request.getEraId())) {
            throw new BusinessException(400, "DATA_6006", "所选纪元不属于当前世界");
        }
        List<Character> characters = characterMapper.selectList(Wrappers.<Character>lambdaQuery()
                .eq(Character::getWorldId, world.getId())
                .orderByAsc(Character::getId));
        Set<Long> characterIds = characters.stream().map(Character::getId).collect(java.util.stream.Collectors.toSet());
        List<Long> focusCharacterIds = request.getCharacterIds() == null
                ? List.of()
                : request.getCharacterIds().stream().filter(characterIds::contains).toList();
        if (!focusCharacterIds.isEmpty() && focusCharacterIds.size() != new LinkedHashSet<>(request.getCharacterIds()).size()) {
            throw new BusinessException(400, "DATA_6007", "关联角色不属于当前世界");
        }
        int count = request.getCount() == null ? 1 : Math.max(1, Math.min(3, request.getCount()));
        int defaultYear = request.getFromYear() != null
                ? request.getFromYear()
                : (world.getCalendarStart() == null ? 0 : world.getCalendarStart());
        int fromYear = request.getFromYear() == null ? defaultYear : request.getFromYear();
        int toYear = request.getToYear() == null ? fromYear + 50 : request.getToYear();
        if (fromYear > toYear) {
            throw new BusinessException(400, "DATA_6012", "起始年份不能晚于结束年份");
        }

        String tone = StringUtils.hasText(request.getTone())
                ? request.getTone().trim().toUpperCase(Locale.ROOT) : "EPIC";
        String system = "你是 OCREATE 的 OC 编年史撰写助手。请基于给定世界观、角色、纪元与既有事件，"
                + "生成可直接采用的编年史事件草稿。必须只输出一个 JSON 对象，不要 Markdown、不要解释。"
                + "JSON 结构为：{\"drafts\":[{\"calendarYear\":302,\"displayDate\":\"雾月 3 日\","
                + "\"title\":\"事件标题\",\"description\":\"80-220字事件描述\","
                + "\"eventType\":\"POLITICS|WAR|DISASTER|CHARACTER|MYSTERY|DAILY|OTHER\","
                + "\"importance\":0,\"tags\":[\"标签\"],\"characterIds\":[角色ID],\"eraId\":纪元ID,"
                + "\"reason\":\"与既有设定的关联\"}]}。"
                + "importance 只能是 0、1、2；characterIds 和 eraId 只能使用给定 ID；不要发明不存在的角色或纪元。";
        StringBuilder user = new StringBuilder(buildTimelineContext(world, eras, characters));
        user.append("\n\n生成要求：");
        user.append("\n数量：").append(count);
        user.append("\n年份范围：").append(fromYear).append("–").append(toYear);
        user.append("\n语气：").append(tone);
        if (request.getEraId() != null) {
            user.append("\n优先纪元 ID：").append(request.getEraId());
        }
        if (!focusCharacterIds.isEmpty()) {
            user.append("\n聚焦角色 ID：").append(String.join(",", focusCharacterIds.stream().map(String::valueOf).toList()));
        }
        if (StringUtils.hasText(request.getPrompt())) {
            user.append("\n创作者补充：").append(request.getPrompt().trim());
        } else {
            user.append("\n创作者补充：请基于当前世界最大的矛盾与伏笔，补充一段有因果关系的编年史。");
        }

        AiResultVO result = callWithCredits(userId, "TIMELINE_DRAFT", 2, system, user.toString());
        AiTimelineDraftResultVO vo = new AiTimelineDraftResultVO();
        vo.setRequestId(result.getRequestId());
        vo.setModel(result.getModel());
        vo.setCreditCost(result.getCreditCost());
        vo.setBalance(result.getBalance());
        vo.setRawContent(result.getContent());
        vo.setDrafts(parseDrafts(result.getContent(), world, request, eras, characters, fromYear, toYear, count));
        return vo;
    }

    public PageResult<AiUsageVO> usage(Long userId, long current, long size) {        Page<AiUsage> page = new Page<>(Math.max(current, 1), Math.min(Math.max(size, 1), 100));
        Page<AiUsage> result = aiUsageMapper.selectPage(page,
                Wrappers.<AiUsage>lambdaQuery()
                        .eq(AiUsage::getUserId, userId)
                        .orderByDesc(AiUsage::getId));
        return PageResult.of(result.convert(AiUsageVO::from));
    }

    private AiResultVO callWithCredits(Long userId, String feature, int cost, String system, String user) {
        String requestId = UUID.randomUUID().toString();
        creditService.hold(userId, cost, requestId, feature);
        long start = System.currentTimeMillis();
        try {
            AiCallResult result = callDeepSeek(system, user);
            creditService.settle(requestId);
            recordUsage(userId, feature, requestId, result, cost, (int) (System.currentTimeMillis() - start), "SUCCESS");
            AiResultVO vo = new AiResultVO();
            vo.setRequestId(requestId);
            vo.setContent(result.content());
            vo.setCreditCost(cost);
            vo.setBalance(creditService.balance(userId).getBalance());
            vo.setModel(model);
            return vo;
        } catch (BusinessException e) {
            creditService.release(userId, requestId);
            recordUsage(userId, feature, requestId, new AiCallResult("", 0, 0), cost,
                    (int) (System.currentTimeMillis() - start), "FAILED");
            throw e;
        } catch (Exception e) {
            log.error("AI call failed", e);
            creditService.release(userId, requestId);
            recordUsage(userId, feature, requestId, new AiCallResult("", 0, 0), cost,
                    (int) (System.currentTimeMillis() - start), "FAILED");
            throw new BusinessException(502, "AI_5001", "AI 服务暂不可用，点数已退回");
        }
    }

    private AiCallResult callDeepSeek(String system, String user) {
        Map<String, Object> body = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", system),
                        Map.of("role", "user", "content", user)),
                "temperature", 0.3,
                "max_tokens", 1200,
                "stream", false);
        try {
            JsonNode response = restClient.post()
                    .uri("/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(JsonNode.class);
            if (response == null) {
                throw new BusinessException(502, "AI_5001", "AI 返回为空，点数已退回");
            }
            String content = response.path("choices").path(0).path("message").path("content").asText("");
            if (!StringUtils.hasText(content)) {
                throw new BusinessException(502, "AI_5001", "AI 未返回有效内容，点数已退回");
            }
            int promptTokens = response.path("usage").path("prompt_tokens").asInt(0);
            int completionTokens = response.path("usage").path("completion_tokens").asInt(0);
            return new AiCallResult(content, promptTokens, completionTokens);
        } catch (RestClientResponseException e) {
            log.warn("DeepSeek error: status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new BusinessException(502, "AI_5001", "AI 服务返回错误，点数已退回");
        }
    }

    private void recordUsage(Long userId, String feature, String requestId, AiCallResult result,
                             int creditCost, int latencyMs, String status) {
        try {
            AiUsage usage = new AiUsage();
            usage.setUserId(userId);
            usage.setFeature(feature);
            usage.setModel(model);
            usage.setPromptTokens(result.promptTokens());
            usage.setCompletionTokens(result.completionTokens());
            usage.setCost(java.math.BigDecimal.ZERO);
            usage.setCreditCost(creditCost);
            usage.setLatencyMs(latencyMs);
            usage.setStatus(status);
            usage.setRequestId(requestId);
            aiUsageMapper.insert(usage);
        } catch (Exception e) {
            log.warn("record AI usage failed", e);
        }
    }

    private List<AiTimelineDraftVO> parseDrafts(String content, World world, AiTimelineDraftRequest request,
                                                List<TimelineEra> eras, List<Character> characters,
                                                int fromYear, int toYear, int count) {
        Set<Long> validEraIds = eras.stream().map(TimelineEra::getId).collect(java.util.stream.Collectors.toSet());
        Set<Long> validCharacterIds = characters.stream().map(Character::getId).collect(java.util.stream.Collectors.toSet());
        Set<String> validTypes = Set.of("POLITICS", "WAR", "DISASTER", "CHARACTER", "MYSTERY", "DAILY", "OTHER");
        List<AiTimelineDraftVO> drafts = new ArrayList<>();
        try {
            String json = stripCodeFence(content);
            int objectStart = json.indexOf('{');
            int arrayStart = json.indexOf('[');
            int start = objectStart >= 0 && (arrayStart < 0 || objectStart < arrayStart) ? objectStart : arrayStart;
            if (start >= 0) {
                int end = json.lastIndexOf(json.charAt(start) == '[' ? ']' : '}');
                if (end > start) {
                    json = json.substring(start, end + 1);
                }
            }
            JsonNode root = objectMapper.readTree(json);
            JsonNode array = root.isArray() ? root : root.path("drafts");
            if (!array.isArray()) {
                array = root.path("events");
            }
            if (array.isArray()) {
                for (JsonNode node : array) {
                    String title = node.path("title").asText("").trim();
                    if (!StringUtils.hasText(title)) {
                        continue;
                    }
                    int year = node.path("calendarYear").asInt(fromYear);
                    year = Math.max(fromYear, Math.min(toYear, year));
                    String type = node.path("eventType").asText("OTHER").trim().toUpperCase(Locale.ROOT);
                    if (!validTypes.contains(type)) {
                        type = "OTHER";
                    }
                    int importance = Math.max(0, Math.min(2, node.path("importance").asInt(0)));
                    Long eraId = node.hasNonNull("eraId") ? node.path("eraId").asLong() : request.getEraId();
                    if (eraId != null && !validEraIds.contains(eraId)) {
                        eraId = null;
                    }
                    if (eraId == null) {
                        final int draftYear = year;
                        eraId = eras.stream()
                                .filter(era -> draftYear >= era.getStartYear() && draftYear <= era.getEndYear())
                                .map(TimelineEra::getId)
                                .findFirst()
                                .orElse(null);
                    }
                    List<Long> characterIds = new ArrayList<>();
                    JsonNode characterNode = node.path("characterIds");
                    if (characterNode.isArray()) {
                        for (JsonNode idNode : characterNode) {
                            long id = idNode.asLong();
                            if (validCharacterIds.contains(id) && !characterIds.contains(id)) {
                                characterIds.add(id);
                            }
                        }
                    }
                    List<String> tags = new ArrayList<>();
                    JsonNode tagNode = node.path("tags");
                    if (tagNode.isArray()) {
                        for (JsonNode tag : tagNode) {
                            String value = tag.asText("").trim();
                            if (StringUtils.hasText(value) && !tags.contains(value)) {
                                tags.add(limit(value, 24));
                            }
                            if (tags.size() >= 8) {
                                break;
                            }
                        }
                    }
                    AiTimelineDraftVO draft = new AiTimelineDraftVO();
                    draft.setCalendarYear(year);
                    draft.setDisplayDate(node.path("displayDate").asText(""));
                    draft.setTitle(limit(title, 120));
                    draft.setDescription(node.path("description").asText(""));
                    draft.setEventType(type);
                    draft.setImportance(importance);
                    draft.setTags(tags);
                    draft.setCharacterIds(characterIds);
                    draft.setEraId(eraId);
                    draft.setReason(node.path("reason").asText(""));
                    drafts.add(draft);
                    if (drafts.size() >= count) {
                        break;
                    }
                }
            }
        } catch (Exception e) {
            log.warn("parse timeline AI drafts failed", e);
        }
        if (drafts.isEmpty()) {
            AiTimelineDraftVO fallback = new AiTimelineDraftVO();
            int year = request.getFromYear() == null
                    ? (world.getCalendarStart() == null ? 0 : world.getCalendarStart())
                    : request.getFromYear();
            fallback.setCalendarYear(year);
            fallback.setDisplayDate("");
            fallback.setTitle("AI 编年史草稿");
            fallback.setDescription(content == null ? "" : content);
            fallback.setEventType("OTHER");
            fallback.setImportance(0);
            fallback.setTags(List.of());
            fallback.setCharacterIds(request.getCharacterIds() == null ? List.of() : request.getCharacterIds());
            fallback.setEraId(request.getEraId());
            fallback.setReason("AI 返回了非结构化内容，已保留原文供参考");
            drafts.add(fallback);
        }
        return drafts;
    }

    private void parseCheckResult(String content, AiCheckResultVO vo) {
        List<AiCheckIssueVO> issues = new ArrayList<>();
        List<String> suggestions = new ArrayList<>();
        String summary = "";
        try {
            String text = stripCodeFence(content);
            int start = text.indexOf('{');
            int end = text.lastIndexOf('}');
            if (start < 0 || end <= start) {
                vo.setIssues(issues);
                vo.setSuggestions(suggestions);
                vo.setSummary(summary);
                return;
            }
            JsonNode root = objectMapper.readTree(text.substring(start, end + 1));
            summary = limit(root.path("summary").asText(""), 500);
            JsonNode issueNodes = root.path("issues");
            if (issueNodes.isArray()) {
                for (JsonNode node : issueNodes) {
                    if (issues.size() >= 8) {
                        break;
                    }
                    String title = limit(node.path("title").asText(""), 160);
                    if (!StringUtils.hasText(title)) {
                        continue;
                    }
                    AiCheckIssueVO issue = new AiCheckIssueVO();
                    issue.setSeverity(normalizeSeverity(node.path("severity").asText("MEDIUM")));
                    issue.setCategory(limit(node.path("category").asText("设定"), 24));
                    issue.setTitle(title);
                    issue.setQuote(limit(node.path("quote").asText(""), 300));
                    issue.setAnalysis(node.path("analysis").asText(""));
                    issue.setSuggestion(node.path("suggestion").asText(""));
                    List<String> involved = new ArrayList<>();
                    JsonNode involvedNode = node.path("involved");
                    if (involvedNode.isArray()) {
                        for (JsonNode item : involvedNode) {
                            String value = limit(item.asText(""), 40);
                            if (StringUtils.hasText(value)) {
                                involved.add(value);
                            }
                            if (involved.size() >= 8) {
                                break;
                            }
                        }
                    }
                    issue.setInvolved(involved);
                    issues.add(issue);
                }
            }
            JsonNode suggestionNodes = root.path("suggestions");
            if (suggestionNodes.isArray()) {
                for (JsonNode node : suggestionNodes) {
                    String value = limit(node.asText(""), 400);
                    if (StringUtils.hasText(value)) {
                        suggestions.add(value);
                    }
                    if (suggestions.size() >= 6) {
                        break;
                    }
                }
            }
        } catch (Exception e) {
            log.warn("parse consistency AI result failed", e);
        }
        vo.setSummary(summary);
        vo.setIssues(issues);
        vo.setSuggestions(suggestions);
    }

    private String normalizeSeverity(String value) {
        String normalized = value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "HIGH", "高", "严重" -> "HIGH";
            case "LOW", "低", "轻微" -> "LOW";
            default -> "MEDIUM";
        };
    }

    private String stripCodeFence(String content) {
        if (content == null) {
            return "";
        }
        String text = content.trim();
        if (text.startsWith("```")) {
            int firstNewline = text.indexOf('\n');
            if (firstNewline >= 0) {
                text = text.substring(firstNewline + 1);
            }
            if (text.endsWith("```")) {
                text = text.substring(0, text.length() - 3);
            }
        }
        return text.trim();
    }

    private String buildTimelineContext(World world, List<TimelineEra> eras, List<Character> characters) {
        StringBuilder sb = new StringBuilder(buildWorldContext(world));
        if (!eras.isEmpty()) {
            sb.append("\n纪元：\n");
            for (TimelineEra era : eras) {
                sb.append("- ID ").append(era.getId()).append("｜").append(era.getName())
                        .append("｜").append(era.getStartYear()).append("–").append(era.getEndYear());
                if (StringUtils.hasText(era.getDescription())) {
                    sb.append("｜").append(limit(era.getDescription(), 120));
                }
                sb.append("\n");
            }
        }
        List<TimelineEvent> events = timelineEventMapper.selectList(Wrappers.<TimelineEvent>lambdaQuery()
                .eq(TimelineEvent::getWorldId, world.getId())
                .orderByDesc(TimelineEvent::getCalendarYear)
                .orderByDesc(TimelineEvent::getId)
                .last("LIMIT 30"));
        if (!events.isEmpty()) {
            sb.append("\n既有事件（从近到远）：\n");
            for (TimelineEvent event : events) {
                sb.append("- ").append(event.getCalendarYear()).append("｜").append(event.getTitle());
                if (StringUtils.hasText(event.getEventType())) {
                    sb.append("｜").append(event.getEventType());
                }
                if (event.getImportance() != null && event.getImportance() > 0) {
                    sb.append("｜重要度").append(event.getImportance());
                }
                sb.append("\n");
            }
        }
        return limit(sb.toString(), 10000);
    }

    private String buildWorldContext(World world) {
        StringBuilder sb = new StringBuilder();
        sb.append("世界观：").append(world.getName()).append("\n");
        if (StringUtils.hasText(world.getTagline())) {
            sb.append("一句话：").append(world.getTagline()).append("\n");
        }
        if (StringUtils.hasText(world.getEra())) {
            sb.append("时代：").append(world.getEra()).append("\n");
        }
        if (StringUtils.hasText(world.getCalendarName())) {
            sb.append("纪年：").append(world.getCalendarName()).append("\n");
        }
        List<com.ocreate.entity.Character> characters = characterMapper.selectList(
                Wrappers.<com.ocreate.entity.Character>lambdaQuery()
                        .eq(com.ocreate.entity.Character::getWorldId, world.getId())
                        .orderByAsc(com.ocreate.entity.Character::getId));
        if (!characters.isEmpty()) {
            sb.append("角色设定：\n");
            for (var character : characters) {
                sb.append("- ").append(character.getName());
                if (StringUtils.hasText(character.getIdentity())) {
                    sb.append("｜").append(character.getIdentity());
                }
                if (StringUtils.hasText(character.getFaction())) {
                    sb.append("｜").append(character.getFaction());
                }
                if (character.getPersonalityTags() != null && !character.getPersonalityTags().isEmpty()) {
                    sb.append("｜").append(String.join("、", character.getPersonalityTags()));
                }
                if (StringUtils.hasText(character.getIntro())) {
                    sb.append("｜").append(limit(character.getIntro(), 200));
                }
                sb.append("\n");
            }
        }
        return limit(sb.toString(), 8000);
    }

    private String limit(String value, int max) {
        if (value == null) {
            return "";
        }
        return value.length() <= max ? value : value.substring(0, max) + "…";
    }

    private record AiCallResult(String content, int promptTokens, int completionTokens) {
    }
}
